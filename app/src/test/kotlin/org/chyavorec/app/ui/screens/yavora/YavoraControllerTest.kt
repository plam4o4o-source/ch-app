package org.chyavorec.app.ui.screens.yavora

import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.chyavorec.app.data.local.YavoraConsent
import org.chyavorec.data.site.QuickAnswer
import org.chyavorec.data.yavora.YavoraAiOffer
import org.chyavorec.data.yavora.YavoraAiReply
import org.chyavorec.data.yavora.YavoraLocalAnswer
import org.chyavorec.data.yavora.YavoraEngine
import org.chyavorec.data.yavora.YavoraOrigin
import org.chyavorec.data.yavora.YavoraReady
import org.chyavorec.data.yavora.YavoraReport
import org.chyavorec.data.yavora.YavoraReportReason
import org.chyavorec.data.yavora.YavoraReportResult
import org.chyavorec.data.yavora.YavoraRules
import org.chyavorec.data.yavora.YavoraSource
import org.chyavorec.data.yavora.YavoraStep
import org.junit.Test
import java.io.IOException
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * Разговорът с ЯВОРА без екран и без мрежа: кога се пита BgGPT, съгласието, личните данни, всички
 * видове отговори на сървъра, „Нов разговор“ по средата и докладването.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class YavoraControllerTest {
    private val ai = FakeYavoraAi()
    private val reports = FakeYavoraReports()
    private val consent = MemoryYavoraConsent()
    private val hours = QuickAnswer("hours", listOf("работно време"), "Работно време", "Понеделник – петък: 08:00 – 17:00 ч.", "Контакти", "https://chyavorec.org/kontakti")
    private val brain = FakeYavoraBrain(
        mapOf(
            "здравейте" to YavoraLocalAnswer.Greeting,
            "какво е работното време днес" to YavoraLocalAnswer.Quick(hours, YavoraAiOffer.SMALL),
            "покажи всички" to YavoraLocalAnswer.OpenSearch("детски книги"),
        ),
    )

    private val question = "Какви награди има фолклорната група?"
    private val site = YavoraAiReply.Found(
        "Групата има златен медал.", YavoraOrigin.SITE, listOf(YavoraSource("Златен медал", "https://chyavorec.org/news/zlaten-medal", "новина", "май 2026")),
    )
    private val wiki = YavoraAiReply.Found(
        "Никулден е на 6 декември.", YavoraOrigin.WIKI, listOf(YavoraSource("Никулден", "https://bg.wikipedia.org/wiki/Никулден", "Уикипедия")),
    )

    private fun TestScope.controller(ready: Boolean = true, agreed: Boolean = false, auto: Boolean = true): YavoraController {
        ai.on = ready
        consent.state.value = YavoraConsent(terms = if (agreed) YavoraRules.TERMS else null, auto = auto)
        val dispatcher = UnconfinedTestDispatcher(testScheduler)
        return YavoraController(ai, brain, reports, consent, CoroutineScope(SupervisorJob() + dispatcher), dispatcher).also { it.checkReady() }
    }

    private val YavoraController.state get() = ui.value
    private val YavoraController.last get() = ui.value.messages.last()

    // ── ready ─────────────────────────────────────────────────────────────

    @Test fun notReadyAnswersLocallyAndSendsNothing() = runTest {
        val c = controller(ready = false, agreed = true)
        assertTrue(c.ask(question))
        assertIs<YavoraMessage.Local>(c.last)
        assertFalse(c.state.ready)
        assertTrue(ai.sent.isEmpty())
        // Предложението е запомнено (екранът не го показва), а щом BgGPT се включи — излиза под последния отговор.
        assertEquals(YavoraPanel.Offer(question, small = false), c.state.panel)
        ai.on = true
        c.checkReady()
        assertTrue(c.state.ready)
        assertEquals(YavoraPanel.Offer(question, small = false), c.state.panel)
        assertTrue(ai.sent.isEmpty(), "закъснялата проверка не пита сама")
    }

    @Test fun offlineHidesBgGpt() = runTest {
        val c = controller()
        assertTrue(c.state.ready)
        c.offline()
        assertFalse(c.state.ready)
        c.ask(question)
        assertTrue(ai.sent.isEmpty())
    }

    // ── Съгласие ──────────────────────────────────────────────────────────

    @Test fun nothingIsSentBeforeTheConsent() = runTest {
        ai.reply = site
        val c = controller()
        c.ask(question)
        assertEquals(YavoraPanel.Offer(question, small = false), c.state.panel)
        c.askModel(question)
        assertEquals(question, assertIs<YavoraPanel.Consent>(c.state.panel).question)
        assertTrue(ai.sent.isEmpty())
        c.accept(question)
        assertEquals(YavoraRules.TERMS, consent.state.value.terms)
        assertEquals(listOf(FakeYavoraAi.Sent(question, emptyList())), ai.sent.toList())
        assertEquals(site, assertIs<YavoraMessage.Ai>(c.last).reply)
        assertNull(c.state.panel)
    }

    @Test fun declinedConsentSendsNothing() = runTest {
        val c = controller()
        c.ask(question)
        c.askModel(question)
        c.decline()
        assertNull(c.state.panel)
        assertNull(consent.state.value.terms)
        assertTrue(ai.sent.isEmpty())
    }

    // ── Claude ────────────────────────────────────────────────────────────

    @Test fun claudeHasItsOwnConsent() = runTest {
        ai.claude = true
        ai.reply = site.copy(engine = YavoraEngine.CLAUDE)
        val c = controller()
        c.ask(question)
        c.askModel(question)
        val panel = assertIs<YavoraPanel.Consent>(c.state.panel)
        assertEquals(listOf(YavoraEngine.CLAUDE, true, false), listOf(panel.engine, panel.canPickBgGpt, panel.picked))
        assertTrue(ai.sent.isEmpty())
        c.accept(question)
        assertEquals(YavoraConsent(terms = YavoraRules.TERMS_CLAUDE), consent.state.value)
        assertEquals(YavoraEngine.CLAUDE, ai.sent.single().engine)
        assertEquals(YavoraEngine.CLAUDE, assertIs<YavoraMessage.Ai>(c.last).engine)
        // И следващият въпрос отива сам при него.
        c.ask("Кога е следващата репетиция?")
        assertEquals(listOf(YavoraEngine.CLAUDE, YavoraEngine.CLAUDE), ai.sent.map { it.engine })
    }

    /** 14–17 години или нежелание за Claude: пита се само BgGPT, със собственото му съгласие. */
    @Test fun onlyBgGptIsRememberedAfterItsConsent() = runTest {
        ai.claude = true
        ai.reply = site
        val c = controller()
        c.ask(question)
        c.askModel(question)
        c.pickBgGpt()
        val panel = assertIs<YavoraPanel.Consent>(c.state.panel)
        assertEquals(listOf(YavoraEngine.BGGPT, false, true), listOf(panel.engine, panel.canPickBgGpt, panel.picked))
        assertEquals(YavoraConsent(), consent.state.value)
        assertTrue(ai.sent.isEmpty())
        c.accept(question)
        assertEquals(YavoraConsent(terms = YavoraRules.TERMS, onlyBgGpt = true), consent.state.value)
        c.ask("Кога е следващата репетиция?")
        assertEquals(listOf(YavoraEngine.BGGPT, YavoraEngine.BGGPT), ai.sent.map { it.engine })
        // Оттеглянето връща избора.
        c.withdrawConsent()
        c.askModel(question)
        assertEquals(YavoraEngine.CLAUDE, assertIs<YavoraPanel.Consent>(c.state.panel).engine)
    }

    @Test fun consentForBgGptIsNotConsentForClaude() = runTest {
        ai.claude = true
        val c = controller(agreed = true)
        c.ask(question)
        assertIs<YavoraPanel.Offer>(c.state.panel)
        assertTrue(ai.sent.isEmpty(), "сменен изкуствен интелект не се пита сам")
        c.askModel(question)
        assertEquals(YavoraEngine.CLAUDE, assertIs<YavoraPanel.Consent>(c.state.panel).engine)
    }

    @Test fun consentForClaudeCoversTheReserve() = runTest {
        ai.reply = site
        val c = controller()
        consent.state.value = YavoraConsent(terms = YavoraRules.TERMS_CLAUDE)
        c.ask(question)
        assertEquals(YavoraEngine.BGGPT, ai.sent.single().engine)
    }

    @Test fun withoutBgGptThereIsNoOtherChoice() = runTest {
        ai.claude = true
        val c = controller(ready = false)
        assertTrue(c.state.ready)
        c.ask(question)
        c.askModel(question)
        assertFalse(assertIs<YavoraPanel.Consent>(c.state.panel).canPickBgGpt)
    }

    @Test fun claudeTakesLongerQuestions() = runTest {
        ai.claude = true
        val c = controller()
        consent.state.value = YavoraConsent(terms = YavoraRules.TERMS_CLAUDE)
        c.ask("а".repeat(YavoraRules.MAX_QUESTION + 1))
        assertEquals(1, ai.sent.size)
        c.ask("а".repeat(YavoraRules.MAX_QUESTION_CLAUDE + 1))
        assertEquals(1, ai.sent.size)
        assertNull(c.state.panel)
    }

    @Test fun theReportNamesWhoAnswered() = runTest {
        ai.claude = true
        ai.reply = site.copy(engine = YavoraEngine.CLAUDE)
        val c = controller()
        consent.state.value = YavoraConsent(terms = YavoraRules.TERMS_CLAUDE)
        c.ask(question)
        c.report(c.last.id, YavoraReportReason.WRONG)
        assertEquals(YavoraEngine.CLAUDE, reports.sent.single().engine)
    }

    @Test fun oldTermsAreAskedAgain() = runTest {
        val c = controller()
        consent.state.value = YavoraConsent(terms = "2026-12-w")
        c.ask(question)
        assertIs<YavoraPanel.Offer>(c.state.panel)
        c.askModel(question)
        assertIs<YavoraPanel.Consent>(c.state.panel)
        assertTrue(ai.sent.isEmpty())
    }

    @Test fun serverAskingForNewTermsBringsTheConsentBack() = runTest {
        ai.reply = YavoraAiReply.Failed(YavoraAiReply.Reason.TERMS, "Нужно е първо да приемете условията.")
        val c = controller(agreed = true)
        c.ask(question)
        val first = assertIs<YavoraPanel.Consent>(c.state.panel)
        assertNull(consent.state.value.terms)
        assertFalse(c.state.busy)
        // Приетото пак не стига — условията са за по-нова версия; без безкрайно питане.
        c.accept(question)
        assertEquals(YavoraPanel.Outdated, c.state.panel)
        assertNull(consent.state.value.terms)
        assertEquals(2, ai.sent.size)
        c.askModel(question)
        assertTrue(assertIs<YavoraPanel.Consent>(c.state.panel).id != first.id, "отметката започва наново")
    }

    @Test fun withdrawnConsentStopsTheRunningRequest() = runTest {
        ai.hold = true
        val c = controller(agreed = true)
        c.ask(question)
        assertEquals(YavoraStep.SITE, c.state.step)
        c.withdrawConsent()
        assertNull(c.state.step)
        assertNull(consent.state.value.terms)
        ai.reply = site
        ai.release()
        assertIs<YavoraMessage.Local>(c.last)
        c.ask("Друг въпрос за групата")
        assertEquals(1, ai.sent.size)
    }

    /** Пълна памет: неприето съгласие не е съгласие, а неуспешното оттегляне не се обявява за успешно. */
    @Test fun unsavedConsentSendsNothing() = runTest {
        ai.reply = site
        val c = controller()
        c.ask(question)
        c.askModel(question)
        consent.full = true
        c.accept(question)
        assertTrue(ai.sent.isEmpty())
        assertIs<YavoraPanel.Consent>(c.state.panel, "условията остават на екрана")
        assertFalse(c.state.busy)
        consent.full = false
        c.accept(question)
        assertEquals(1, ai.sent.size)
        var withdrawn = 0
        consent.full = true
        c.withdrawConsent { withdrawn++ }
        assertEquals(0, withdrawn)
        assertEquals(YavoraRules.TERMS, consent.state.value.terms)
        consent.full = false
        c.withdrawConsent { withdrawn++ }
        assertEquals(1, withdrawn)
        assertNull(consent.state.value.terms)
    }

    /** Google проверява телефона само за човек, приел условията — не при всяко отваряне на ЯВОРА. */
    @Test fun theAppIsCheckedOnlyAfterTheConsent() = runTest {
        controller()
        assertEquals(0, ai.prepared)
        controller(ready = false, agreed = true)
        assertEquals(0, ai.prepared, "изключен изкуствен интелект")
        controller(agreed = true)
        assertEquals(1, ai.prepared)
    }

    // ── „Спри“ ────────────────────────────────────────────────────────────

    @Test fun stoppedRequestKeepsTheConversation() = runTest {
        ai.hold = true
        ai.reply = site
        val c = controller(agreed = true)
        c.draft = "недописано"
        c.ask(question)
        val late = ai.step!!
        c.stop()
        assertFalse(c.state.busy)
        assertEquals(listOf("Question", "Local"), c.state.messages.map { it.javaClass.simpleName })
        assertEquals("недописано", c.draft)
        assertEquals(YavoraPanel.Offer(question, small = true), c.state.panel, "спреният въпрос може да се зададе пак")
        // Закъснелите стъпка и отговор не променят нищо.
        late(YavoraStep.WRITE)
        ai.release()
        assertFalse(c.state.busy)
        assertEquals(2, c.state.messages.size)
        c.askModel(question)
        assertEquals(site, assertIs<YavoraMessage.Ai>(c.last).reply)
    }

    @Test fun stoppedSearchLetsTheNextQuestionIn() = runTest {
        brain.gate = CompletableDeferred()
        val c = controller()
        c.ask(question)
        assertTrue(c.state.searching)
        assertFalse(c.ask("здравейте"))
        c.stop()
        assertFalse(c.state.busy)
        assertNull(c.state.panel)
        brain.gate = null
        assertTrue(c.ask("здравейте"))
        assertEquals(YavoraLocalAnswer.Greeting, assertIs<YavoraMessage.Local>(c.last).answer)
        c.stop()
        assertEquals(3, c.state.messages.size, "без вървящ отговор „Спри“ не прави нищо")
    }

    // ── Сам или с бутон ───────────────────────────────────────────────────

    @Test fun afterConsentBgGptAnswersByItself() = runTest {
        ai.reply = site
        ai.steps = listOf(YavoraStep.SITE, YavoraStep.WRITE)
        val c = controller(agreed = true)
        c.ask(question)
        assertEquals(listOf(question), ai.sent.map { it.question })
        assertEquals(listOf("Question", "Local", "Ai"), c.state.messages.map { it.javaClass.simpleName })
        assertNull(c.state.step)
    }

    @Test fun autoSwitchedOffOnlyOffers() = runTest {
        val c = controller(agreed = true)
        c.setAuto(false)
        assertFalse(consent.state.value.auto)
        c.ask(question)
        assertEquals(YavoraPanel.Offer(question, small = false), c.state.panel)
        assertTrue(ai.sent.isEmpty())
        c.askModel(question)
        assertEquals(1, ai.sent.size)
        c.setAuto(true)
        c.ask("А кога е създадена групата?")
        assertEquals(2, ai.sent.size)
    }

    @Test fun exactAnswerOffersDiscreetlyAndNeverAsksByItself() = runTest {
        val c = controller(agreed = true)
        c.ask("какво е работното време днес")
        assertEquals(YavoraPanel.Offer("какво е работното време днес", small = true), c.state.panel)
        assertTrue(ai.sent.isEmpty())
    }

    @Test fun smallTalkOffersNothing() = runTest {
        val c = controller(agreed = true)
        c.ask("здравейте")
        assertNull(c.state.panel)
        assertTrue(ai.sent.isEmpty())
    }

    @Test fun tooShortAndTooLongQuestionsStayLocal() = runTest {
        val c = controller(agreed = true)
        c.ask("аб")
        assertNull(c.state.panel)
        c.ask("а".repeat(YavoraRules.MAX_QUESTION + 1))
        assertNull(c.state.panel)
        assertTrue(ai.sent.isEmpty())
    }

    // ── Лични данни ───────────────────────────────────────────────────────

    @Test fun personalDataInUnusualWritingNeverLeaves() = runTest {
        val c = controller(agreed = true)
        for (q in listOf("Телефонът ми е (0888) 123 456, кога да дойда?", "Пишете ми на ivan @ abv.bg, моля", "ЕГН 75 0102 0018 записан ли е?")) {
            c.ask(q)
            c.askModel(q)
            assertEquals(YavoraPanel.Personal, c.state.panel, q)
        }
        assertTrue(ai.sent.isEmpty())
        c.ask(question)
        assertEquals(listOf(FakeYavoraAi.Sent(question, emptyList())), ai.sent.toList())
    }

    @Test fun personalDataNeverLeaves() = runTest {
        val c = controller(agreed = true)
        val personal = "Моят телефон е 0888 123 456, кога да дойда?"
        c.ask(personal)
        assertTrue(ai.sent.isEmpty())
        assertIs<YavoraPanel.Offer>(c.state.panel)
        c.askModel(personal)
        assertEquals(YavoraPanel.Personal, c.state.panel)
        c.accept(personal)
        assertEquals(YavoraPanel.Personal, c.state.panel)
        assertTrue(ai.sent.isEmpty())
        // И като предишен въпрос отпада.
        c.ask(question)
        assertEquals(listOf(FakeYavoraAi.Sent(question, emptyList())), ai.sent.toList())
    }

    @Test fun personalFromTheServerHasNoRetry() = runTest {
        ai.reply = YavoraAiReply.Failed(YavoraAiReply.Reason.PERSONAL, "Във въпроса има лични данни.")
        val c = controller(agreed = true)
        c.ask(question)
        assertEquals(YavoraPanel.Personal, c.state.panel)
    }

    @Test fun atMostTwoPreviousQuestions() = runTest {
        ai.reply = site
        val c = controller(agreed = true)
        listOf("Първи въпрос", "Втори въпрос", "Трети въпрос", "Четвърти въпрос").forEach { c.ask(it) }
        assertEquals(listOf("Втори въпрос", "Трети въпрос"), ai.sent.last().previous)
    }

    // ── Отговорите на сървъра ─────────────────────────────────────────────

    @Test fun everyReplyBecomesAMessage() = runTest {
        val c = controller(agreed = true)
        listOf(site, wiki, YavoraAiReply.NotFound("Васил Левски"), YavoraAiReply.NotFound(null)).forEachIndexed { i, reply ->
            ai.reply = reply
            c.ask("Въпрос номер $i")
            assertEquals(reply, assertIs<YavoraMessage.Ai>(c.last).reply)
            assertNull(c.state.panel)
        }
    }

    @Test fun busyServerMessageIsShownAndCanBeRetried() = runTest {
        ai.reply = YavoraAiReply.Failed(YavoraAiReply.Reason.BUSY, "Твърде много въпроси наведнъж. Опитайте пак след минута.")
        val c = controller(agreed = true)
        c.ask(question)
        assertEquals(YavoraPanel.Failed(question, YavoraAiReply.Reason.BUSY, "Твърде много въпроси наведнъж. Опитайте пак след минута."), c.state.panel)
        assertFalse(c.state.busy)
        ai.reply = site
        c.askModel(question)
        assertIs<YavoraMessage.Ai>(c.last)
        assertNull(c.state.panel)
    }

    @Test fun brokenStreamOfflineAndUnexpectedErrorsHaveNoServerText() = runTest {
        ai.reply = YavoraAiReply.Failed(YavoraAiReply.Reason.OFFLINE, null)
        val c = controller(agreed = true)
        c.ask(question)
        assertEquals(YavoraPanel.Failed(question, YavoraAiReply.Reason.OFFLINE, null), c.state.panel)
        ai.error = IOException("прекъснат поток")
        c.askModel(question)
        assertEquals(YavoraPanel.Failed(question, YavoraAiReply.Reason.OFFLINE, null), c.state.panel)
        assertNull(c.state.step)
    }

    @Test fun silentServerTimesOut() = runTest {
        ai.hold = true
        val c = controller(agreed = true)
        c.ask(question)
        testScheduler.advanceTimeBy(YavoraController.REPLY_TIMEOUT_MS + 1)
        assertEquals(YavoraPanel.Failed(question, YavoraAiReply.Reason.OFFLINE, null), c.state.panel)
        assertFalse(c.state.busy)
    }

    // ── Разговорът ────────────────────────────────────────────────────────

    @Test fun stepsFollowTheServer() = runTest {
        ai.hold = true
        val c = controller(agreed = true)
        c.ask(question)
        assertEquals(YavoraStep.SITE, c.state.step)
        ai.step!!(YavoraStep.WIKI)
        assertEquals(YavoraStep.WIKI, c.state.step)
        ai.step!!(YavoraStep.WRITE)
        assertEquals(YavoraStep.WRITE, c.state.step)
        assertFalse(c.ask("Още нещо"), "докато се отговаря, нов въпрос не тръгва")
        ai.reply = wiki
        ai.release()
        assertNull(c.state.step)
        assertIs<YavoraMessage.Ai>(c.last)
        ai.step!!(YavoraStep.SITE)
        assertNull(c.state.step, "закъсняла стъпка не връща ромбовете")
    }

    @Test fun newTalkClearsEverythingAndDropsTheLateReply() = runTest {
        ai.hold = true
        ai.reply = site
        val c = controller(agreed = true)
        c.ask(question)
        val lateStep = ai.step!!
        c.draft = "недописано"
        c.reset()
        assertEquals(YavoraUi(available = YavoraReady(bggpt = true)), c.state)
        assertEquals("", c.draft)
        assertEquals(1, brain.forgotten)
        ai.release()
        lateStep(YavoraStep.WRITE)
        assertEquals(YavoraUi(available = YavoraReady(bggpt = true)), c.state)
        // Новият разговор не носи нищо от стария.
        c.ask("Нов въпрос за клуба")
        assertEquals(emptyList(), ai.sent.last().previous)
        assertEquals(3, c.state.messages.size)
    }

    @Test fun conversationIsLimited() = runTest {
        ai.reply = site
        val c = controller(agreed = true)
        repeat(30) { c.ask("Въпрос номер $it") }
        assertTrue(c.state.messages.size <= YavoraController.MAX_MESSAGES)
        assertIs<YavoraMessage.Question>(c.state.messages.first())
        assertEquals("Въпрос номер 29", assertIs<YavoraMessage.Ai>(c.last).question)
        assertEquals(c.state.messages.size, c.state.messages.map { it.id }.toSet().size)
    }

    @Test fun draftSurvivesOtherQuestions() = runTest {
        val c = controller()
        c.draft = "започнах да пиша"
        c.ask("здравейте")
        assertEquals("започнах да пиша", c.draft)
        c.draft = "здравейте "
        c.ask("здравейте")
        assertEquals("", c.draft)
    }

    @Test fun questionFromTheSearchIsAskedOrKept() = runTest {
        ai.hold = true
        val c = controller(agreed = true)
        c.askOrKeep(question)
        c.askOrKeep(question)
        assertEquals("", c.draft, "двоен тап")
        c.askOrKeep("Друг въпрос")
        assertEquals("Друг въпрос", c.draft)
        assertEquals(1, ai.sent.size)
    }

    @Test fun showAllOpensTheSearchOnce() = runTest {
        val c = controller()
        c.ask("покажи всички")
        assertEquals("детски книги", c.state.openSearch)
        c.searchOpened()
        assertNull(c.state.openSearch)
    }

    @Test fun failedSearchIsAdmitted() = runTest {
        brain.error = IllegalStateException("повредени данни")
        val c = controller(agreed = true)
        c.ask(question)
        assertNull(assertIs<YavoraMessage.Local>(c.last).answer)
        assertFalse(c.state.busy)
        assertTrue(ai.sent.isEmpty())
    }

    @Test fun shownAnswersAreRemembered() = runTest {
        ai.reply = site
        val c = controller(agreed = true)
        c.ask(question)
        c.state.messages.forEach { c.seen(it.id) }
        assertTrue(assertIs<YavoraMessage.Ai>(c.last).seen)
        assertTrue(assertIs<YavoraMessage.Local>(c.state.messages[1]).seen)
    }

    // ── Докладване ────────────────────────────────────────────────────────

    @Test fun reportSendsExactlyTheQuestionTheAnswerAndTheReason() = runTest {
        ai.reply = site
        val c = controller(agreed = true)
        c.ask(question)
        val id = c.last.id
        c.report(id, YavoraReportReason.WRONG)
        assertEquals(listOf(YavoraReport(YavoraReportReason.WRONG, question, site.answer, YavoraOrigin.SITE)), reports.sent.toList())
        assertEquals(YavoraReportState.SENT, assertIs<YavoraMessage.Ai>(c.last).report)
        c.report(id, YavoraReportReason.OTHER)
        assertEquals(1, reports.sent.size, "докладваният отговор не се докладва пак")
        c.reportClosed(id)
        assertEquals(YavoraReportState.SENT, assertIs<YavoraMessage.Ai>(c.last).report)
    }

    @Test fun offlineReportCanBeRetried() = runTest {
        ai.reply = wiki
        reports.result = YavoraReportResult.OFFLINE
        val c = controller(agreed = true)
        c.ask(question)
        val id = c.last.id
        c.report(id, YavoraReportReason.OFFENSIVE)
        assertEquals(YavoraReportState.OFFLINE, assertIs<YavoraMessage.Ai>(c.last).report)
        reports.result = YavoraReportResult.SENT
        c.report(id, YavoraReportReason.OFFENSIVE)
        assertEquals(YavoraReportState.SENT, assertIs<YavoraMessage.Ai>(c.last).report)
    }

    @Test fun unavailableReportIsForgottenWithTheSheet() = runTest {
        ai.reply = YavoraAiReply.NotFound("Васил Левски")
        reports.result = YavoraReportResult.UNAVAILABLE
        val c = controller(agreed = true)
        c.ask(question)
        val id = c.last.id
        c.report(id, YavoraReportReason.OTHER)
        assertEquals(YavoraReport(YavoraReportReason.OTHER, question, "Васил Левски", YavoraOrigin.WIKI), reports.sent.single())
        assertEquals(YavoraReportState.UNAVAILABLE, assertIs<YavoraMessage.Ai>(c.last).report)
        c.reportClosed(id)
        assertEquals(YavoraReportState.NONE, assertIs<YavoraMessage.Ai>(c.last).report)
    }

    @Test fun nothingOfTheModelMeansNothingToReport() = runTest {
        val c = controller(agreed = true)
        c.ask(question)
        assertNull(assertIs<YavoraMessage.Ai>(c.last).reportable)
        c.report(c.last.id, YavoraReportReason.WRONG)
        assertTrue(reports.sent.isEmpty())
    }
}
