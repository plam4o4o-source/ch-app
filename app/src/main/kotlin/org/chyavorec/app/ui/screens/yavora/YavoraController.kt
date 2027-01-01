package org.chyavorec.app.ui.screens.yavora

import androidx.compose.runtime.Immutable
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import org.chyavorec.app.data.local.YavoraConsentStore
import org.chyavorec.core.Diagnostics
import org.chyavorec.data.yavora.YavoraAi
import org.chyavorec.data.yavora.YavoraAiOffer
import org.chyavorec.data.yavora.YavoraAiReply
import org.chyavorec.data.yavora.YavoraBrain
import org.chyavorec.data.yavora.YavoraEngine
import org.chyavorec.data.yavora.YavoraLocalAnswer
import org.chyavorec.data.yavora.YavoraOrigin
import org.chyavorec.data.yavora.YavoraReady
import org.chyavorec.data.yavora.YavoraReport
import org.chyavorec.data.yavora.YavoraReportReason
import org.chyavorec.data.yavora.YavoraReportResult
import org.chyavorec.data.yavora.YavoraReports
import org.chyavorec.data.yavora.YavoraRules
import org.chyavorec.data.yavora.YavoraStep

/** Едно съобщение в разговора. [id] е ключът на реда в списъка. */
@Immutable
sealed interface YavoraMessage {
    val id: Long

    data class Question(override val id: Long, val text: String) : YavoraMessage

    /**
     * Собственият отговор на ЯВОРА за [question]; `null` — търсенето се провали. [seen] — вече е
     * показан: TalkBack го казва веднъж, не и след завъртане или връщане към екрана.
     */
    data class Local(override val id: Long, val question: String, val answer: YavoraLocalAnswer?, val seen: Boolean = false) : YavoraMessage

    /** Отговорът на изкуствения интелект: [reply] е [YavoraAiReply.Found] или [YavoraAiReply.NotFound]. [seen] — думите вече са се появили. */
    data class Ai(
        override val id: Long,
        val question: String,
        val reply: YavoraAiReply,
        val seen: Boolean = false,
        val report: YavoraReportState = YavoraReportState.NONE,
    ) : YavoraMessage {
        /**
         * Какво се докладва — точно написаното от модела; `null` — в отговора няма нищо негово
         * („Не открих сигурен отговор“ без тема е текст на приложението).
         */
        val reportable: Pair<String, YavoraOrigin>?
            get() = when (reply) {
                is YavoraAiReply.Found -> reply.answer to reply.origin
                is YavoraAiReply.NotFound -> reply.article?.let { it to YavoraOrigin.WIKI }
                is YavoraAiReply.Failed -> null
            }

        /** Кой е отговорил наистина — при питане към Claude може да е и резервата BgGPT. */
        val engine: YavoraEngine
            get() = when (reply) {
                is YavoraAiReply.Found -> reply.engine
                is YavoraAiReply.NotFound -> reply.engine
                is YavoraAiReply.Failed -> YavoraEngine.BGGPT
            }
    }
}

/** Докладът за един отговор на изкуствения интелект. */
enum class YavoraReportState { NONE, SENDING, SENT, OFFLINE, UNAVAILABLE }

/** Какво има под последния отговор — най-много едно нещо. */
@Immutable
sealed interface YavoraPanel {
    /** „Попитай Claude“ или „Попитай BgGPT“; [small] — дискретно („Питахте за друго?“). Показва се само когато е включен. */
    data class Offer(val question: String, val small: Boolean) : YavoraPanel

    /**
     * Условията на [engine] преди първото питане (или при нова версия). [id] — всяко показване е с празна отметка.
     * [canPickBgGpt] — към условията на Claude има и „Само BgGPT“; [picked] — той вече е избран.
     */
    data class Consent(
        val question: String,
        val id: Long,
        val engine: YavoraEngine = YavoraEngine.BGGPT,
        val canPickBgGpt: Boolean = false,
        val picked: Boolean = false,
    ) : YavoraPanel

    /** Неуспех; [message] — готовият текст на сървъра, а без него екранът казва своя за [reason]. */
    data class Failed(val question: String, val reason: YavoraAiReply.Reason, val message: String?) : YavoraPanel

    /** Лични данни във въпроса — не е изпратено нищо. */
    data object Personal : YavoraPanel

    /** Сървърът иска условия, които тази версия на приложението не познава. */
    data object Outdated : YavoraPanel
}

/** [step] — докъде е изкуственият интелект (`null` — не се пита), [asking] — кой е попитан; [searching] — ЯВОРА търси в данните на сайта. */
@Immutable
data class YavoraUi(
    val messages: List<YavoraMessage> = emptyList(),
    val searching: Boolean = false,
    val step: YavoraStep? = null,
    val asking: YavoraEngine = YavoraEngine.BGGPT,
    val panel: YavoraPanel? = null,
    /** Кой е включен на сървъра (и има връзка); иначе никъде не се споменава. */
    val available: YavoraReady = YavoraReady(),
    /** „Покажи всички“ — търсенето да се отвори с тази заявка (веднъж, [YavoraController.searchOpened]). */
    val openSearch: String? = null,
) {
    val busy: Boolean get() = searching || step != null
    val ready: Boolean get() = available.any
}

/**
 * Разговорът с ЯВОРА — държи го приложението ([org.chyavorec.app.di.AppContainer]), не екранът:
 * разговорът, недописаният въпрос и вървящото питане оцеляват при смяна на екрана и завъртане.
 * Само в паметта: нищо от него не се записва на диска и не влиза в дневника.
 *
 * Редът е като на сайта (javora-chat.js): първо отговаря самата ЯВОРА ([brain]); Claude или BgGPT ([ai]) —
 * само ако няма точен отговор, след прието съгласие и ако въпросът е без лични данни.
 *
 * Функциите се викат от главната нишка и [scope] е на нея; търсенето върви на [worker].
 */
class YavoraController(
    private val ai: YavoraAi,
    private val brain: YavoraBrain,
    private val reports: YavoraReports,
    private val consent: YavoraConsentStore,
    private val scope: CoroutineScope,
    private val worker: CoroutineDispatcher = Dispatchers.Default,
) {
    private val _ui = MutableStateFlow(YavoraUi())
    val ui: StateFlow<YavoraUi> = _ui.asStateFlow()

    /** Недописаният въпрос (полето го чете при показване и го връща при всяка промяна). */
    var draft: String = ""

    /** Вървящият отговор (на ЯВОРА или на изкуствения интелект) — най-много един. */
    private var job: Job? = null
    private var readyJob: Job? = null

    /** Номерът на разговора: отговор от предишния се изхвърля. */
    @Volatile private var talk = 0

    /**
     * Номерата започват от часовника, а не от 1: след спрян процес екранът се възстановява с нов разговор и
     * отметката под условията не бива да намери запомненото за някогашното съобщение със същия номер.
     */
    private var lastId = System.currentTimeMillis()

    // ── Кой е включен ─────────────────────────────────────────────────────

    /** При отваряне на екрана и при върната връзка. Дотогава важи последното известно. */
    fun checkReady() {
        readyJob?.cancel()
        readyJob = scope.launch {
            val on = try {
                ai.ready()
            } catch (e: Exception) {
                rethrowIfCancelled()
                note("ready", e)
                YavoraReady()
            }
            _ui.update { it.copy(available = on) }
            if (on.any && consent.yavoraConsent.first().agreed(on.claude)) ai.prepare()
        }
    }

    /** Няма връзка — изкуственият интелект не се предлага. */
    fun offline() {
        readyJob?.cancel()
        _ui.update { it.copy(available = YavoraReady()) }
    }

    // ── Въпросът ──────────────────────────────────────────────────────────

    /** `false` — не е попитано (празно или още се отговаря на предишния въпрос). */
    fun ask(raw: String): Boolean {
        val q = raw.trim()
        if (q.isEmpty() || job?.isActive == true) return false
        val my = talk
        if (draft.trim() == q) draft = ""
        val message = YavoraMessage.Question(nextId(), q)
        _ui.update { it.copy(messages = capped(it.messages + message), searching = true, panel = null, openSearch = null) }
        job = scope.launch {
            val answer = localAnswer(q)
            val agreement = consent.yavoraConsent.first()
            if (my != talk) return@launch
            val available = _ui.value.available
            val engine = agreement.engine(available.claude)
            val offer = offerFor(q, answer, engine)
            val auto = offer?.small == false && available.any && agreement.agreed(available.claude) && agreement.auto && !YavoraRules.isPersonal(q)
            val local = YavoraMessage.Local(nextId(), q, answer)
            _ui.update {
                it.copy(
                    messages = capped(it.messages + local),
                    searching = false,
                    // Пита се сам — без предложението, което иначе би мигнало.
                    step = if (auto) YavoraStep.SITE else null,
                    asking = engine,
                    panel = if (auto) null else offer,
                    openSearch = (answer as? YavoraLocalAnswer.OpenSearch)?.query,
                )
            }
            if (auto) askAi(q, my, engine)
        }
        return true
    }

    /** Въпрос от друго място (търсенето): ако сега се отговаря на друг — остава в полето. */
    fun askOrKeep(q: String) {
        if (ask(q)) return
        // Двоен тап по същия въпрос — той вече е зададен.
        val asked = _ui.value.messages.lastOrNull { it is YavoraMessage.Question } as? YavoraMessage.Question
        if (asked?.text != q.trim()) draft = q
    }

    private suspend fun localAnswer(q: String): YavoraLocalAnswer? = try {
        withTimeoutOrNull(LOCAL_TIMEOUT_MS) { withContext(worker) { brain.answer(q) } }
    } catch (e: Exception) {
        rethrowIfCancelled()
        note("answer", e)
        null
    }

    /** Без връзка или изключен изкуствен интелект предложението се помни и се появява, щом [checkReady] каже „да“. */
    private fun offerFor(q: String, answer: YavoraLocalAnswer?, engine: YavoraEngine): YavoraPanel.Offer? {
        if (q.length !in YavoraRules.MIN_QUESTION..engine.maxQuestion) return null
        return when (answer?.offer) {
            YavoraAiOffer.FULL -> YavoraPanel.Offer(q, small = false)
            YavoraAiOffer.SMALL -> YavoraPanel.Offer(q, small = true)
            YavoraAiOffer.NONE, null -> null
        }
    }

    // ── Claude и BgGPT ────────────────────────────────────────────────────

    /** „Попитай …“ и „Опитай пак“. Без прието съгласие — първо условията. */
    fun askModel(question: String) = start { my ->
        if (YavoraRules.isPersonal(question)) {
            _ui.update { it.copy(panel = YavoraPanel.Personal) }
            return@start
        }
        val agreement = consent.yavoraConsent.first()
        val claude = _ui.value.available.claude
        val engine = agreement.engine(claude)
        if (agreement.agreed(claude)) return@start askAi(question, my, engine)
        val panel = consentPanel(question, engine)
        if (my == talk) _ui.update { it.copy(panel = panel) }
    }

    private fun consentPanel(question: String, engine: YavoraEngine) =
        YavoraPanel.Consent(question, nextId(), engine, canPickBgGpt = engine == YavoraEngine.CLAUDE && _ui.value.available.bggpt)

    /** „Само BgGPT“ под условията на Claude: показват се неговите условия. Запомня се едва когато бъдат приети. */
    fun pickBgGpt() {
        val panel = _ui.value.panel as? YavoraPanel.Consent ?: return
        val own = YavoraPanel.Consent(panel.question, nextId(), YavoraEngine.BGGPT, picked = true)
        _ui.update { if (it.panel == panel) it.copy(panel = own) else it }
    }

    /** „Приемам и питам“ — само с отбелязана отметка (проверява я екранът). */
    fun accept(question: String) {
        // Приема се точно показаното — и ако междувременно на сървъра е включен друг.
        val shown = _ui.value.panel as? YavoraPanel.Consent ?: return
        start { my ->
            // Незаписано съгласие (пълна памет) не е съгласие: нищо не тръгва и условията остават на екрана.
            if (consent.acceptYavoraTerms(shown.engine.terms, onlyBgGpt = shown.picked)) askAi(question, my, shown.engine, justAccepted = true)
        }
    }

    /** „Не, благодаря“. */
    fun decline() = _ui.update { if (it.panel is YavoraPanel.Consent) it.copy(panel = null) else it }

    fun setAuto(on: Boolean) {
        scope.launch { consent.setYavoraAuto(on) }
    }

    /** Оттегляне на съгласието от „Настройки“: и вървящото питане спира. [onDone] — само ако наистина е записано. */
    fun withdrawConsent(onDone: () -> Unit = {}) {
        if (_ui.value.step != null) {
            job?.cancel()
            _ui.update { it.copy(step = null) }
        }
        scope.launch { if (consent.withdrawYavoraTerms()) onDone() }
    }

    /**
     * „Спри“: търсенето или питането се прекъсва (и заявката към сървъра), а разговорът остава. Спреният въпрос
     * към изкуствения интелект може да се зададе пак с бутона под отговора.
     */
    fun stop() {
        val now = _ui.value
        if (!now.busy) return
        job?.cancel()
        job = null
        val asked = if (now.step == null) null else now.messages.lastOrNull { it is YavoraMessage.Question } as? YavoraMessage.Question
        _ui.update { it.copy(searching = false, step = null, panel = asked?.let { q -> YavoraPanel.Offer(q.text, small = true) }) }
    }

    private fun start(block: suspend (my: Int) -> Unit) {
        if (job?.isActive == true) return
        val my = talk
        job = scope.launch { block(my) }
    }

    private suspend fun askAi(q: String, my: Int, engine: YavoraEngine, justAccepted: Boolean = false) {
        if (my != talk) return
        // Последната врата: въпрос с лични данни не напуска телефона, откъдето и да е дошъл.
        if (YavoraRules.isPersonal(q)) return _ui.update { it.copy(step = null, panel = YavoraPanel.Personal) }
        _ui.update { it.copy(step = YavoraStep.SITE, asking = engine, panel = null) }
        val reply = try {
            withTimeoutOrNull(REPLY_TIMEOUT_MS) {
                ai.ask(q, previous(q), engine) { step ->
                    // Стъпка от предишен разговор или след края на питането — нищо.
                    _ui.update { if (my == talk && it.step != null) it.copy(step = step) else it }
                }
            }
        } catch (e: Exception) {
            rethrowIfCancelled()
            note("ask", e)
            null
        } ?: YavoraAiReply.Failed(YavoraAiReply.Reason.OFFLINE, null)
        if (my != talk) return
        if (reply !is YavoraAiReply.Failed) {
            val message = YavoraMessage.Ai(nextId(), q, reply)
            _ui.update { it.copy(messages = capped(it.messages + message), step = null) }
            return
        }
        val panel = when (reply.reason) {
            YavoraAiReply.Reason.PERSONAL -> YavoraPanel.Personal
            YavoraAiReply.Reason.TERMS -> {
                consent.withdrawYavoraTerms()
                // Току-що приетите условия пак не стигат — новите са за по-нова версия на приложението.
                if (justAccepted) YavoraPanel.Outdated else consentPanel(q, engine)
            }
            YavoraAiReply.Reason.BUSY, YavoraAiReply.Reason.SERVER, YavoraAiReply.Reason.OFFLINE -> YavoraPanel.Failed(q, reply.reason, reply.message)
        }
        if (my == talk) _ui.update { it.copy(step = null, panel = panel) }
    }

    /** До два предишни въпроса от разговора — без личните и без самия въпрос. */
    private fun previous(q: String): List<String> = _ui.value.messages
        .filterIsInstance<YavoraMessage.Question>().map { it.text }
        .filter { it != q && !YavoraRules.isPersonal(it) }
        .takeLast(YavoraRules.MAX_PREVIOUS)

    // ── Докладът за отговор ───────────────────────────────────────────────

    fun report(id: Long, reason: YavoraReportReason) {
        val message = _ui.value.messages.firstOrNull { it.id == id } as? YavoraMessage.Ai ?: return
        val (answer, origin) = message.reportable ?: return
        if (message.report == YavoraReportState.SENDING || message.report == YavoraReportState.SENT) return
        setReport(id, YavoraReportState.SENDING)
        scope.launch {
            val result = try {
                reports.send(YavoraReport(reason, message.question, answer, origin, message.engine))
            } catch (e: Exception) {
                rethrowIfCancelled()
                note("report", e)
                YavoraReportResult.OFFLINE
            }
            setReport(
                id,
                when (result) {
                    YavoraReportResult.SENT -> YavoraReportState.SENT
                    YavoraReportResult.OFFLINE -> YavoraReportState.OFFLINE
                    YavoraReportResult.UNAVAILABLE -> YavoraReportState.UNAVAILABLE
                },
            )
        }
    }

    /** Листът е затворен: неуспехът се забравя — следващия път пак с избор на причина. */
    fun reportClosed(id: Long) {
        val state = (_ui.value.messages.firstOrNull { it.id == id } as? YavoraMessage.Ai)?.report
        if (state == YavoraReportState.OFFLINE || state == YavoraReportState.UNAVAILABLE) setReport(id, YavoraReportState.NONE)
    }

    private fun setReport(id: Long, state: YavoraReportState) = change(id) { if (it is YavoraMessage.Ai) it.copy(report = state) else it }

    // ── Екранът ───────────────────────────────────────────────────────────

    /** Отговорът е показан — думите му не се появяват втори път и TalkBack не го повтаря. */
    fun seen(id: Long) = change(id) {
        when (it) {
            is YavoraMessage.Ai -> it.copy(seen = true)
            is YavoraMessage.Local -> it.copy(seen = true)
            is YavoraMessage.Question -> it
        }
    }

    fun searchOpened() = _ui.update { it.copy(openSearch = null) }

    /** „Нов разговор“: всичко се чисти, вървящото питане спира, закъснял отговор се изхвърля. */
    fun reset() {
        talk++
        job?.cancel()
        job = null
        draft = ""
        brain.forget()
        _ui.update { YavoraUi(available = it.available) }
    }

    private fun change(id: Long, block: (YavoraMessage) -> YavoraMessage) =
        _ui.update { s -> s.copy(messages = s.messages.map { if (it.id == id) block(it) else it }) }

    private fun nextId(): Long = ++lastId

    /** Отменен ли е самият разговор — спира; изтекло време вътре в услугата е обикновен неуспех. */
    private suspend fun rethrowIfCancelled() = currentCoroutineContext().ensureActive()

    /** Само видът на грешката: в текста ѝ може да има от въпроса. */
    private fun note(what: String, e: Exception) = Diagnostics.note("yavora.$what", e.javaClass.simpleName)

    companion object {
        /** Най-много толкова съобщения; по-старите отпадат, започва се от въпрос. */
        const val MAX_MESSAGES = 40

        /** Данните може още да се зареждат — въпросът ги чака, но не безкрай. */
        const val LOCAL_TIMEOUT_MS = 20_000L

        /** Над времето, което услугата сама чака сървъра (60 s). */
        const val REPLY_TIMEOUT_MS = 75_000L

        internal fun capped(list: List<YavoraMessage>): List<YavoraMessage> =
            if (list.size <= MAX_MESSAGES) list else list.takeLast(MAX_MESSAGES).dropWhile { it !is YavoraMessage.Question }
    }
}
