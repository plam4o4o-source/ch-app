package org.chyavorec.app.notifications

import android.app.NotificationManager
import android.content.res.Configuration
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.work.ListenableWorker
import androidx.work.testing.TestListenableWorkerBuilder
import androidx.work.workDataOf
import kotlinx.coroutines.runBlocking
import org.chyavorec.app.TestBackend
import org.chyavorec.app.WorkerTestApp
import org.chyavorec.app.util.Formatters
import org.chyavorec.core.FixedClock
import org.chyavorec.core.Outcome
import org.chyavorec.domain.model.LoanReminderKind
import org.chyavorec.domain.model.LoanReminderPlan
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDateTime
import java.util.Locale
import java.util.UUID
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertTrue

/**
 * Напомнянето за срок ([LoanReminderWorker]): показва се само ако книгата още е заета със
 * същия срок и без чакащо удължаване (по най-пресните данни), само в своя ден и през деня,
 * и най-много веднъж; без вход — нищо и без заявки.
 */
@RunWith(AndroidJUnit4::class)
@Config(application = WorkerTestApp::class)
class LoanReminderWorkerTest {
    private val app get() = ApplicationProvider.getApplicationContext<WorkerTestApp>()
    private val nm get() = app.getSystemService(NotificationManager::class.java)
    private val backend = TestBackend()
    // 18.10.2026, 10:00 в София — денят на напомнянето „2 дни преди“ срока 20.10.
    private val clock = FixedClock(Instant.parse("2026-10-18T07:00:00Z"))
    /** Уникално за теста — дневникът на известията (DataStore) се споделя между тестовете. */
    private val loanId = "L-" + UUID.randomUUID()

    @Before fun setUp() = runBlocking<Unit> {
        backend.start()
        TestBackend.allowNotificationsAndNetwork(app)
        backend.reader()
        app.container = backend.container(app, clock)
        app.container.settings.setNotifyLoans(true)
    }

    @After fun tearDown() = backend.shutdown()

    private fun loan(due: String = "2026-10-20", pending: Boolean = false, canRenew: Boolean = false) =
        """{"loanId":"$loanId","inv":7,"title":"Под игото","author":"Иван Вазов","dateOut":"2026-09-20","dateDue":"$due","renewPending":$pending,"canRenew":$canRenew}"""

    private fun signIn() = runBlocking<Unit> {
        assertIs<Outcome.Success<Unit>>(app.container.authRepository.login("0042", "1234".toCharArray(), remember = false))
    }

    private fun run(kind: LoanReminderKind = LoanReminderKind.BEFORE, due: String = "2026-10-20", attempt: Int = 0): ListenableWorker.Result = runBlocking {
        TestListenableWorkerBuilder<LoanReminderWorker>(app)
            .setRunAttemptCount(attempt)
            .setInputData(
                workDataOf(
                    LoanReminderScheduler.KEY_LOAN to loanId,
                    LoanReminderScheduler.KEY_DUE to due,
                    LoanReminderScheduler.KEY_KIND to kind.name,
                ),
            )
            .build()
            .doWork()
    }

    private fun reminders() = nm.activeNotifications.filter { it.id == NotificationIds.dueSoon(loanId) }

    @Test fun remindsTwoDaysBeforeWithTitleAndDate() {
        signIn()
        backend.loans(loan())
        assertIs<ListenableWorker.Result.Success>(run())
        val n = reminders().single()
        assertEquals(Channel.LOANS.id, n.notification.channelId)
        val text = n.notification.extras.getCharSequence(android.app.Notification.EXTRA_TEXT).toString()
        // Датата — като в „Моите книги“ и на езика на текстовете („20.10“ / „20 Oct“), не винаги „20.10“.
        val due = Formatters.dayMonth(app, java.time.LocalDate.of(2026, 10, 20))
        assertTrue("Под игото" in text && due in text, text)
        // Вече показано — повторното пускане (напр. след рестарт) не го повтаря.
        nm.cancelAll()
        run()
        assertTrue(reminders().isEmpty())
    }

    /** „Удължи“ — само за заемане, което може да се удължи онлайн; напомнянето е в категория „напомняне“. */
    @Test fun renewableLoanReminderHasRenewAction() {
        signIn()
        backend.loans(loan(canRenew = true))
        run()
        val n = reminders().single().notification
        assertEquals(android.app.Notification.CATEGORY_REMINDER, n.category)
        val action = n.actions.single()
        assertEquals(app.getString(org.chyavorec.app.R.string.notif_action_renew), action.title.toString())
        assertTrue(!action.isAuthenticationRequired, "без настройката — както досега")
    }

    /** „Искай отключване за личните екрани“: от заключен екран „Удължи“ първо иска отключване. */
    @Test fun renewActionAsksToUnlockWhenTheReaderWantsIt() = runBlocking<Unit> {
        signIn()
        backend.loans(loan(canRenew = true))
        val settings = app.container.settings
        try {
            settings.setRequireUnlock(true)
            this@LoanReminderWorkerTest.run(LoanReminderKind.BEFORE)
            assertTrue(reminders().single().notification.actions.single().isAuthenticationRequired)
        } finally {
            settings.setRequireUnlock(false)
        }
    }

    @Test fun nonRenewableLoanReminderHasNoAction() {
        signIn()
        backend.loans(loan())
        run()
        assertTrue(reminders().single().notification.actions.isNullOrEmpty())
    }

    @Test fun returnedBookIsNotReminded() {
        signIn()
        backend.loans()
        run()
        assertEquals(1, backend.count("${TestBackend.API}/v1/me/loans"))
        assertTrue(reminders().isEmpty())
    }

    @Test fun renewedOrPendingLoanIsNotReminded() {
        signIn()
        backend.loans(loan(due = "2026-11-10"))
        run()
        assertTrue(reminders().isEmpty())
        backend.loans(loan(pending = true))
        clock.advanceSeconds(31 * 60) // кешът вече е стар → нова заявка
        run()
        assertEquals(2, backend.count("${TestBackend.API}/v1/me/loans"))
        assertTrue(reminders().isEmpty())
    }

    @Test fun freshCacheIsUsedWithoutNetwork() {
        signIn()
        backend.loans(loan())
        runBlocking { app.container.libraryRepository.loans(force = true) }
        clock.advanceSeconds(10 * 60)
        run()
        assertEquals(1, backend.count("${TestBackend.API}/v1/me/loans"))
        assertEquals(1, reminders().size)
    }

    @Test fun signedOutMeansNothingAndNoRequests() {
        backend.loans(loan())
        assertIs<ListenableWorker.Result.Success>(run())
        assertEquals(0, backend.count("${TestBackend.API}/v1/me/loans"))
        assertTrue(reminders().isEmpty())
    }

    /**
     * Временно нечетима сесия (Keystore) не е изход: напомнянето не се „изразходва“ с успех
     * (планът го води за насрочено и не би го пренасрочил), а се опитва пак — до краен брой опити.
     */
    @Test fun unreadableSessionRetriesInsteadOfConsuming() = runBlocking<Unit> {
        backend.loans(loan())
        val cipher = backend.unreadableSession(app, clock)
        try {
            app.container.settings.setNotifyLoans(true)
            assertIs<ListenableWorker.Result.Retry>(run())
            assertTrue(reminders().isEmpty())
            assertEquals(0, backend.count("${TestBackend.API}/v1/me/loans"))
            assertTrue(app.container.settings.loanNotificationLog().none { loanId in it }, "нищо не е записано като показано")
            // Опитите са ограничени — последният приключва без известие.
            assertIs<ListenableWorker.Result.Success>(run(attempt = LoanReminderWorker.MAX_UNAVAILABLE_RETRIES))
            // Keystore-ът отговаря при поредния опит — напомнянето идва.
            cipher.broken = false
            app.container = backend.container(app, clock, cipher)
            assertIs<ListenableWorker.Result.Success>(run(attempt = 1))
            assertEquals(1, reminders().size)
        } finally {
            app.container.authRepository.signOutLocally()
        }
    }

    @Test fun lateOrNightDeliveryIsDropped() {
        signIn()
        backend.loans(loan())
        // Закъсняла задача: денят на „2 дни преди“ е минал.
        clock.advanceSeconds(24 * 3600)
        run()
        assertTrue(reminders().isEmpty())
        // В деня на срока, но в 22:00 — тихите часове.
        clock.advanceSeconds(24 * 3600 + 12 * 3600)
        run(LoanReminderKind.DUE_DAY)
        assertTrue(reminders().isEmpty())
        assertEquals(0, backend.count("${TestBackend.API}/v1/me/loans"))
    }

    @Test fun dueDayReminderReplacesTheEarlierOne() {
        signIn()
        backend.loans(loan())
        run()
        assertEquals(1, reminders().size)
        // В деня на срока, 10:00 — едно и също ID: „днес“ сменя „наближава“.
        clock.advanceSeconds(2 * 24 * 3600)
        run(LoanReminderKind.DUE_DAY)
        val n = reminders().single()
        assertEquals("Под игото", n.notification.extras.getCharSequence(android.app.Notification.EXTRA_TEXT).toString())
    }

    /**
     * Срок в събота (почивен ден по вграденото работно време на библиотеката) — в разгънатото известие
     * има бележка: „върни книгата до петък 12:00“ — по часовете на библиотеката (само сутрин), не на читалището (16:00).
     */
    @Test fun dueOnClosedDayAddsReturnByNote() {
        signIn()
        backend.loans(loan(due = "2026-10-24"))
        // Четвъртък 22.10, 10:00 — „2 дни преди“ срока в събота.
        clock.advanceSeconds(4 * 24 * 3600)
        run(due = "2026-10-24")
        val extras = reminders().single().notification.extras
        val text = extras.getCharSequence(android.app.Notification.EXTRA_TEXT).toString()
        val note = LoanReminderWorker.closedDueNote(
            app, LoanReminderPlan.ClosedDue(DayOfWeek.SATURDAY, LocalDateTime.of(2026, 10, 23, 12, 0)),
        )
        assertEquals("$text\n$note", extras.getCharSequence(android.app.Notification.EXTRA_BIG_TEXT).toString())
        assertTrue("12:00" in note, note)
    }

    @Test fun dueOnOpenDayHasNoNote() {
        signIn()
        backend.loans(loan())
        run()
        val extras = reminders().single().notification.extras
        assertEquals(
            extras.getCharSequence(android.app.Notification.EXTRA_TEXT).toString(),
            extras.getCharSequence(android.app.Notification.EXTRA_BIG_TEXT).toString(),
        )
    }

    @Test fun closedDueNoteInBulgarian() {
        val bg = app.createConfigurationContext(Configuration(app.resources.configuration).apply { setLocale(Locale.forLanguageTag("bg")) })
        assertEquals(
            "В петък библиотеката не работи — върни книгата до четвъртък 16:30",
            LoanReminderWorker.closedDueNote(bg, LoanReminderPlan.ClosedDue(DayOfWeek.FRIDAY, LocalDateTime.of(2026, 10, 22, 16, 30))),
        )
        assertEquals(
            "Във вторник библиотеката не работи",
            LoanReminderWorker.closedDueNote(bg, LoanReminderPlan.ClosedDue(DayOfWeek.TUESDAY, null)),
        )
        // Последният работен ден е днес — „до днес“, а не „до петък“.
        assertEquals(
            "В събота библиотеката не работи — върни книгата до днес 16:00",
            LoanReminderWorker.closedDueNote(bg, LoanReminderPlan.ClosedDue(DayOfWeek.SATURDAY, LocalDateTime.of(2026, 10, 23, 16, 0), returnByToday = true)),
        )
    }

    @Test fun disabledLoanNotificationsShowNothing() = runBlocking<Unit> {
        app.container.settings.setNotifyLoans(false)
        try {
            signIn()
            backend.loans(loan())
            run()
            assertTrue(reminders().isEmpty())
            assertEquals(0, backend.count("${TestBackend.API}/v1/me/loans"))
        } finally {
            app.container.settings.setNotifyLoans(true)
        }
    }
}
