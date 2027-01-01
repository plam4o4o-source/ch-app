package org.chyavorec.data.yavora

import org.chyavorec.data.site.QuickAnswer
import org.chyavorec.domain.model.CatalogBook
import org.chyavorec.domain.model.Event

/** Стъпките, които сървърът съобщава, докато изкуственият интелект отговаря (редовете на потока). [DEEP] и [WEB] са само при Claude. */
enum class YavoraStep { SITE, DEEP, WIKI, WEB, WRITE }

/** Откъде е отговорът: от нашия сайт, от българската Уикипедия или от страница в интернет (само при Claude). */
enum class YavoraOrigin { SITE, WIKI, WEB }

/** Кой изкуствен интелект отговаря. И двата са зад същия адрес на сайта; кой — решават приетите условия. */
enum class YavoraEngine(
    /** Версията на условията, с която се пита той — същата като в `api/javora.js`. */
    val terms: String,
    /** Най-дългият въпрос, който сървърът приема при тези условия. */
    val maxQuestion: Int,
) {
    /** BgGPT 4 на INSAIT — за лица на поне 14 години. */
    BGGPT(YavoraRules.TERMS, YavoraRules.MAX_QUESTION),

    /** Claude на Anthropic, с BgGPT като резерва — за лица на поне 18 години. */
    CLAUDE(YavoraRules.TERMS_CLAUDE, YavoraRules.MAX_QUESTION_CLAUDE),
}

/** Кои са включени на сървъра (`GET /api/javora`); без връзка — никой. */
data class YavoraReady(val bggpt: Boolean = false, val claude: Boolean = false) {
    val any: Boolean get() = bggpt || claude
}

/** Източник под отговор: [url] е пълен адрес (на сайта, на bg.wikipedia.org или на страница в интернет), [kind] — „новина“, „страница“, името на сайта…, [date] — с думи или празно. */
data class YavoraSource(val title: String, val url: String, val kind: String = "", val date: String = "")

/** Какво върна сървърът на читалището за въпрос към BgGPT (`/api/javora`). */
sealed interface YavoraAiReply {
    /** Проверен отговор; [answer] е обикновен текст (абзаците са с празен ред) — никога не се тълкува като HTML или Markdown. [engine] — кой наистина е отговорил. */
    data class Found(
        val answer: String,
        val origin: YavoraOrigin,
        val sources: List<YavoraSource>,
        val engine: YavoraEngine = YavoraEngine.BGGPT,
    ) : YavoraAiReply

    /** Няма сигурен отговор; [article] — тема за търсене в Уикипедия (ако има), [near] — най-близката страница от сайта, когато изпъква. */
    data class NotFound(val article: String?, val near: YavoraSource? = null, val engine: YavoraEngine = YavoraEngine.BGGPT) : YavoraAiReply

    /** [message] — готовият текст на сървъра (на български); null — няма връзка или прекъснат поток. */
    data class Failed(val reason: Reason, val message: String?) : YavoraAiReply

    enum class Reason {
        /** Лични данни във въпроса — не е изпратено нищо. */
        PERSONAL,

        /** Условията са с нова версия — съгласието се иска пак. */
        TERMS,

        /** Твърде много въпроси (429). */
        BUSY,

        /** Сървърът или BgGPT не отговаря (4xx/5xx, неразбираем отговор). */
        SERVER,

        /** Няма връзка, прекъснат поток или изтекло време. */
        OFFLINE,
    }
}

/** Въпросът в разговора: колко да се предлага BgGPT под собствения отговор на ЯВОРА. */
enum class YavoraAiOffer {
    /** Не се предлага (поздрав, благодарност, „какво можеш“). */
    NONE,

    /** Имаше точен отговор — само дискретно „Питахте за друго?“. */
    SMALL,

    /** Няма точен отговор — BgGPT се предлага, а след съгласие се пита сам. */
    FULL,
}

/** Близък откъс от сайта: самото изречение, което най-добре отговаря на въпроса. */
data class YavoraNear(val source: YavoraSource, val snippet: String)

/** Собственият отговор на ЯВОРА — само от данните на сайта и каталога, без изкуствен интелект. Текстовете се сглобяват в интерфейса. */
sealed interface YavoraLocalAnswer {
    val offer: YavoraAiOffer

    data object Greeting : YavoraLocalAnswer { override val offer get() = YavoraAiOffer.NONE }
    data object HowAreYou : YavoraLocalAnswer { override val offer get() = YavoraAiOffer.NONE }
    data object Thanks : YavoraLocalAnswer { override val offer get() = YavoraAiOffer.NONE }
    data object Goodbye : YavoraLocalAnswer { override val offer get() = YavoraAiOffer.NONE }
    data object Help : YavoraLocalAnswer { override val offer get() = YavoraAiOffer.NONE }

    /** Готов отговор от сайта, дословно и с източник. */
    data class Quick(val answer: QuickAnswer, override val offer: YavoraAiOffer) : YavoraLocalAnswer

    /**
     * Проявите за период: [events] са първите няколко от общо [total]; празен — няма обявени, а [upcoming] са
     * най-близките предстоящи. Период отпреди днес — календарът за следващата година още не е публикуван.
     */
    data class Events(
        val period: YavoraPeriod,
        val events: List<Event>,
        val total: Int,
        val upcoming: List<Event>,
        override val offer: YavoraAiOffer,
    ) : YavoraLocalAnswer

    /** „Кога е Никулден?“ — една проява от календара. */
    data class When(val event: Event, override val offer: YavoraAiOffer) : YavoraLocalAnswer

    /** Книги от каталога по вид („детски книги“, „налични от Вазов“): [books] са първите от [titles] заглавия с [copies] екземпляра. */
    data class Books(
        val filter: YavoraBookFilter,
        val books: List<CatalogBook>,
        val titles: Int,
        val copies: Int,
        val available: Int,
        override val offer: YavoraAiOffer,
    ) : YavoraLocalAnswer

    /** „Най-близкото до въпроса, което намерих на сайта“. */
    data class Near(val hits: List<YavoraNear>) : YavoraLocalAnswer { override val offer get() = YavoraAiOffer.FULL }

    /** Обикновено търсене: брой и няколко най-близки; [query] — за „Покажи всички“ (отваря търсенето). */
    data class Results(
        val query: String,
        val books: List<CatalogBook>,
        val bookCount: Int,
        val pages: List<YavoraNear>,
        val pageCount: Int,
    ) : YavoraLocalAnswer { override val offer get() = YavoraAiOffer.FULL }

    /** „Покажи всички“ — отваря се търсенето с предишния въпрос. */
    data class OpenSearch(val query: String) : YavoraLocalAnswer { override val offer get() = YavoraAiOffer.NONE }

    data class Nothing(val query: String) : YavoraLocalAnswer { override val offer get() = YavoraAiOffer.FULL }

    /** Данните от сайта още ги няма на телефона и не можаха да се изтеглят — не е „няма такова“. */
    data object NoData : YavoraLocalAnswer { override val offer get() = YavoraAiOffer.FULL }
}

/** Периодът от въпроса („този уикенд“, „през декември“): [from]..[to] включително и как го е нарекъл читателят. */
data class YavoraPeriod(val label: String, val from: java.time.LocalDate, val to: java.time.LocalDate)

enum class YavoraBookKind { ALL, CHILDREN, LOCAL_HISTORY, REFERENCE, NEWEST }

/** [newest] — подредени от най-новите („нови детски книги“); при [YavoraBookKind.NEWEST] е винаги `true`. */
data class YavoraBookFilter(
    val kind: YavoraBookKind,
    val onlyAvailable: Boolean = false,
    val author: String? = null,
    val newest: Boolean = kind == YavoraBookKind.NEWEST,
)

/**
 * BgGPT и Claude през сървъра на читалището. Приложението не знае никакъв ключ и не говори направо с моделите.
 * Истинската реализация е [YavoraAiService]; тестовете ползват фалшива.
 */
interface YavoraAi {
    /** Кой е включен на сървъра; без връзка — никой. */
    suspend fun ready(): YavoraReady

    /**
     * Подготвя проверката на приложението (App Check), за да не чака въпросът. Google проверява телефона — затова
     * само за човек, който вече е приел условията, а не при всяко отваряне на ЯВОРА.
     */
    suspend fun prepare() {}

    /**
     * [engine] — според приетите от човека условия ([YavoraEngine.terms]). [previous] — до два предишни въпроса;
     * личните отпадат. [onStep] — стъпките, докато отговорът се пише.
     */
    suspend fun ask(question: String, previous: List<String>, engine: YavoraEngine, onStep: (YavoraStep) -> Unit = {}): YavoraAiReply
}

/** ЯВОРА: отговаря от данните на сайта и каталога. Помни последното търсене за „а само наличните?“. */
interface YavoraBrain {
    suspend fun answer(question: String): YavoraLocalAnswer

    /** „Нов разговор“. */
    fun forget()
}

/** Защо читателят докладва отговор на BgGPT. */
enum class YavoraReportReason { WRONG, OFFENSIVE, OTHER }

/** Доклад за лош отговор на изкуствения интелект — праща се само когато читателят сам го поиска. */
data class YavoraReport(
    val reason: YavoraReportReason,
    val question: String,
    val answer: String,
    val origin: YavoraOrigin,
    val engine: YavoraEngine = YavoraEngine.BGGPT,
)

/** Какво стана с доклада: приет, сървърът не приема доклади в момента или няма връзка. */
enum class YavoraReportResult { SENT, UNAVAILABLE, OFFLINE }

/**
 * Докладване на лош отговор от самото приложение (изискване на Google Play за съдържание от ИИ).
 *
 * Договорът (`api/javora/report.js` на сайта; докладът стига като писмо до читалището):
 * `POST <сайта>/api/javora/report` със заглавие `X-Yavora-App: 1` и JSON тяло
 * `{"reason": "wrong|offensive|other", "q": …, "answer": …, "from": "site|wiki|web", "engine": "bggpt|claude"}` → 200 `{"ok": true}`.
 * Въпрос с лични данни ([YavoraRules.isPersonal]) не се изпраща — `q` тогава е празен.
 * Истинската реализация е [YavoraReportService]; тестовете ползват фалшива.
 */
interface YavoraReports {
    suspend fun send(report: YavoraReport): YavoraReportResult
}

object YavoraRules {
    /** Версията на условията за BgGPT, която приложението е показало (същата като `TERMS` на сървъра). */
    const val TERMS = "2026-12-a"

    /** Условията за Claude с BgGPT като резерва (`TERMS_CLAUDE` на сървъра); важат и само за BgGPT. */
    const val TERMS_CLAUDE = "2026-12-c"
    const val TERMS_URL = "https://bggpt.ai/terms"
    const val MIN_QUESTION = 3
    const val MAX_QUESTION = 300
    const val MAX_QUESTION_CLAUDE = 600
    const val MAX_PREVIOUS = 2

    private val EMAIL = Regex("[^\\s@]+@[^\\s@]+\\.[^\\s@]+")
    private val TEN_DIGITS = Regex("(^|\\D)\\d{10}(?!\\d)")
    private val PHONE = Regex("(\\+|00)\\s?359[\\s\\d/().-]{7,}|(^|\\D)0\\d([\\s/().-]?\\d){7,8}(?!\\d)")
    private val IBAN = Regex("(^|[^A-Za-z0-9_])BG\\d{2}\\s?[A-Z]{4}", RegexOption.IGNORE_CASE)

    /**
     * Имейл, ЕГН (10 цифри), телефон или IBAN — същите правила като `personal()` в `api/javora.js`, и отгоре
     * необичайните изписвания, които те пропускат ([YavoraPersonalData]).
     * Интервалите първо стават обикновени („0888\u00A0123 456“ също е телефон — и на JVM, и на Android).
     */
    fun isPersonal(text: String): Boolean {
        val s = YavoraText.question(text)
        return EMAIL.containsMatchIn(s) || TEN_DIGITS.containsMatchIn(s) || PHONE.containsMatchIn(s) || IBAN.containsMatchIn(s) ||
            YavoraPersonalData.isIn(s)
    }
}
