package org.chyavorec.app.notifications

import android.app.NotificationManager
import androidx.core.app.NotificationCompat
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.runBlocking
import org.chyavorec.app.FakeMemberBridge
import org.chyavorec.app.TestBackend
import org.chyavorec.app.TestResources
import org.chyavorec.app.WorkerTestApp
import org.chyavorec.app.data.local.WantToReadEntity
import org.chyavorec.core.FixedClock
import org.chyavorec.core.Outcome
import org.chyavorec.core.Synced
import org.chyavorec.domain.model.Loan
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import java.time.LocalDateTime
import java.time.ZoneId
import java.util.TimeZone
import kotlin.test.assertEquals
import kotlin.test.assertIs

/**
 * Читател в чужбина: 10:00 в Яворец е 3:00 в Ню Йорк. Личните известия идват в часа си по българско време, но докато на
 * телефона е нощ — без звук; когато и там е ден (в България — винаги) — със звук, както досега.
 */
@RunWith(AndroidJUnit4::class)
@Config(application = WorkerTestApp::class, qualifiers = "bg")
class NightAbroadTest {
    private val app get() = ApplicationProvider.getApplicationContext<WorkerTestApp>()
    private val nm get() = app.getSystemService(NotificationManager::class.java)
    private val c get() = app.container
    private val backend = TestBackend()
    private val zoneBefore = TimeZone.getDefault()
    private lateinit var clock: FixedClock

    /** 10:00 на [date] в Яворец. */
    private fun container(date: String) {
        clock = FixedClock(LocalDateTime.parse("${date}T10:00:00").atZone(ZoneId.of("Europe/Sofia")).toInstant())
        app.container = backend.container(app, clock)
    }

    @Before fun setUp() {
        backend.start()
        TestBackend.allowNotificationsAndNetwork(app)
    }

    @After fun tearDown() {
        TimeZone.setDefault(zoneBefore)
        backend.shutdown()
    }

    /** [notice] (показва известието и връща номера му) — на телефон в България, после на телефон в Ню Йорк. */
    private fun soundsOnlyByDay(notice: suspend () -> Int) = runBlocking {
        val silent = listOf("Europe/Sofia", "America/New_York").map { zone ->
            TimeZone.setDefault(TimeZone.getTimeZone(zone))
            val id = notice()
            val n = nm.activeNotifications.single { it.id == id }.notification
            nm.cancelAll()
            NotificationCompat.getGroupAlertBehavior(n) == NotificationCompat.GROUP_ALERT_SUMMARY
        }
        assertEquals(listOf(false, true), silent)
    }

    @Test fun expiringReaderCard() {
        backend.reader()
        backend.json(
            "${TestBackend.API}/v1/me",
            """{"readerId":"R1","cardNumber":"0042","fullName":"Мария","membership":{"memberNumber":"0042","holderName":"Мария","validUntil":"2027-03-31","status":"active"}}""",
        )
        container("2027-03-01")
        runBlocking {
            c.settings.clearPersonal()
            assertIs<Outcome.Success<Unit>>(c.authRepository.login("0042", "1234".toCharArray(), remember = false))
            assertIs<Outcome.Success<*>>(c.profileRepository.profile(force = true))
        }
        soundsOnlyByDay {
            c.settings.clearPersonal()
            CardExpiryStep.run(app, c)
            NotificationIds.READER_CARD
        }
    }

    @Test fun memberDues() {
        val bridge = FakeMemberBridge().apply { install(backend) }
        container("2026-12-05")
        runBlocking { assertIs<Outcome.Success<Unit>>(c.memberCardRepository.login(bridge.memberNumber, FakeMemberBridge.PIN)) }
        soundsOnlyByDay {
            c.settings.setMemberDuesReminded(2026, bridge.memberNumber, 0)
            MemberDuesStep.run(app, c)
            NotificationIds.MEMBER_DUES
        }
    }

    @Test fun bookBackOnTheShelf() {
        val inv = 624L
        backend.json("/katalog.json", TestResources.text("katalog-sample.json").replace(Regex("(\"inv\": $inv,[^}]*\"av\": )0")) { it.groupValues[1] + "1" })
        container("2026-10-17")
        soundsOnlyByDay {
            c.settings.setNotifyLibrary(true)
            c.database.wantToRead().upsert(WantToReadEntity(inv, "Белият дома", "Николай Симеонов", c.clock.now().toEpochMilli(), true, lastKnownAvailable = false))
            assertIs<Outcome.Success<*>>(c.catalogRepository.refreshHomeSummary(force = false))
            WantToReadAlerts.check(app, c, checkNotNull(c.catalogRepository.latestLookup()).data)
            NotificationIds.wantToRead(inv)
        }
    }

    /** Всяка седмица — по една проява: за една и съща „Утре: …“ идва веднъж. */
    @Test fun eventTomorrow() {
        fun doc(day: Int) = """{"id":"event-$day","type":"event","title":"Зимно четене","url":"/events","day":"$day","monthNum":"12","year":2026,"excerpt":"","time":"18:30"}"""
        backend.json("/javora/index.json", """{"generated":"2026-12-01","docs":[${doc(10)},${doc(17)}]}""")
        container("2026-12-09")
        var day = 10
        soundsOnlyByDay {
            c.settings.setTomorrowReminder(true)
            assertIs<Outcome.Success<*>>(c.eventsRepository.events(force = true))
            WeeklyDigestStep.runTomorrow(app, c)
            val id = NotificationIds.tomorrow("ev:2026-12-$day:зимно-четене")
            day += 7
            clock.advanceSeconds(7 * 24 * 3600)
            id
        }
    }

    @Test fun answerToARenewal() {
        backend.reader()
        container("2026-10-17")
        runBlocking { assertIs<Outcome.Success<Unit>>(c.authRepository.login("0042", "1234".toCharArray(), remember = false)) }
        fun loan(due: String, rest: String) =
            """{"loanId":"L1","inv":7,"title":"Под игото","author":"Иван Вазов","dateOut":"2026-09-20","dateDue":"$due","canRenew":true,$rest}"""
        soundsOnlyByDay {
            c.settings.setNotifyLoans(true)
            c.settings.setRenewState(emptySet(), emptySet())
            for (answer in listOf(
                loan("2026-10-21", """"renewPending":true"""),
                loan("2026-11-12", """"renewPending":false,"renewResult":{"status":"done","at":"2026-10-17T06:30:00Z"}"""),
            )) {
                backend.loans(answer)
                RenewOutcomeNotifier.check(app, c, assertIs<Outcome.Success<Synced<List<Loan>>>>(c.libraryRepository.loans(force = true)).value.data)
            }
            NotificationIds.renew("L1")
        }
    }
}
