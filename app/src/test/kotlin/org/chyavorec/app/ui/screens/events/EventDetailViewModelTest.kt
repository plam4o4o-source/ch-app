package org.chyavorec.app.ui.screens.events

import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.chyavorec.app.MainDispatcherRule
import org.chyavorec.app.TestBackend
import org.chyavorec.app.WorkerTestApp
import org.chyavorec.core.FixedClock
import org.chyavorec.core.Outcome
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import java.time.Instant
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** Отворена от известие проява, която телефонът още не знае: пресен списък, а без връзка — „Опитай отново“. */
@RunWith(AndroidJUnit4::class)
@Config(application = WorkerTestApp::class)
class EventDetailViewModelTest {
    @get:Rule val main = MainDispatcherRule()
    private val app get() = ApplicationProvider.getApplicationContext<WorkerTestApp>()
    private val backend = TestBackend()
    private val clock = FixedClock(Instant.parse("2026-11-02T10:00:00Z"))
    private val c get() = app.container

    @Before fun setUp() {
        backend.start()
        TestBackend.allowNotificationsAndNetwork(app)
        app.container = backend.container(app, clock)
    }

    @After fun tearDown() = backend.shutdown()

    private fun site(vararg titles: String) = backend.json(
        "/javora/index.json",
        """{"generated":"2026-11-01","docs":[""" + titles.mapIndexed { i, t ->
            """{"id":"event-$i","type":"event","title":"$t","url":"/events","day":"${20 + i}","monthNum":"11","year":2026,"excerpt":"","time":"18:30"}"""
        }.joinToString(",") + "]}",
    )

    private fun open(id: String) = EventDetailViewModel(id, c.eventsRepository, c.reminders)

    @Test fun eventFromANoticeIsFoundInTheFreshList() = runBlocking<Unit> {
        site("Стара")
        assertIs<Outcome.Success<*>>(c.eventsRepository.events(force = true))
        // Минута по-късно е добавена нова проява: и списъкът, и запасът в паметта още са „пресни“.
        clock.advanceSeconds(60)
        site("Стара", "Нова")
        val vm = open("ev:2026-11-21:нова")
        withTimeout(10_000) { vm.loaded.first { it } }
        assertEquals("Нова", vm.event.value?.title)
    }

    @Test fun withoutConnectionItOffersToTryAgain() = runBlocking<Unit> {
        site("Стара")
        assertIs<Outcome.Success<*>>(c.eventsRepository.events(force = true))
        clock.advanceSeconds(60)
        backend.json("/javora/index.json", "boom", code = 503)
        val vm = open("ev:2026-11-21:нова")
        assertNotNull(withTimeout(10_000) { vm.error.first { it != null } })
        assertTrue(!vm.loaded.value, "не „няма такава“")
        clock.advanceSeconds(60)
        site("Стара", "Нова")
        vm.retry()
        withTimeout(10_000) { vm.loaded.first { it } }
        assertEquals("Нова", vm.event.value?.title)
        // Наистина я няма — казва се от пресния списък.
        clock.advanceSeconds(60)
        val gone = open("ev:2026-11-25:друга")
        withTimeout(10_000) { gone.loaded.first { it } }
        assertNull(gone.event.value)
        assertNull(gone.error.value)
    }
}
