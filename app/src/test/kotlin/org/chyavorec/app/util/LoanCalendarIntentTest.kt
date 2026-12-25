package org.chyavorec.app.util

import android.app.Application
import android.content.Intent
import android.provider.CalendarContract
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.chyavorec.app.R
import org.chyavorec.app.registerActivityFor
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowToast
import java.time.Instant
import java.time.LocalDate
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/** „Добави срока в календара“: целият ден на срока, книгата и библиотеката; без приложение за календар — съобщение. */
@RunWith(AndroidJUnit4::class)
@Config(application = Application::class, qualifiers = "bg")
class LoanCalendarIntentTest {
    private val app get() = ApplicationProvider.getApplicationContext<Application>()
    private val due = LocalDate.of(2026, 12, 30)

    @Test fun wholeDayWithTheBookAndTheLibrary() {
        val i = Intents.loanCalendarIntent(app, "Под игото", due)
        assertEquals(Intent.ACTION_INSERT, i.action)
        assertEquals(CalendarContract.Events.CONTENT_URI, i.data)
        assertEquals("Да върна „Под игото“", i.getStringExtra(CalendarContract.Events.TITLE))
        assertTrue(app.getString(R.string.org_library_name) in i.getStringExtra(CalendarContract.Events.DESCRIPTION)!!)
        assertTrue(i.getBooleanExtra(CalendarContract.EXTRA_EVENT_ALL_DAY, false))
        // Целодневните събития са с граници в UTC: от 30.12 до началото на 31.12.
        assertEquals(Instant.parse("2026-12-30T00:00:00Z").toEpochMilli(), i.getLongExtra(CalendarContract.EXTRA_EVENT_BEGIN_TIME, 0))
        assertEquals(Instant.parse("2026-12-31T00:00:00Z").toEpochMilli(), i.getLongExtra(CalendarContract.EXTRA_EVENT_END_TIME, 0))
    }

    @Test fun opensTheCalendarOrSaysThereIsNone() {
        shadowOf(app).checkActivities(true)
        assertFalse(Intents.addLoanToCalendar(app, "Под игото", due))
        assertEquals(app.getString(R.string.error_no_calendar), ShadowToast.getTextOfLatestToast())
        registerActivityFor(app, Intent(Intent.ACTION_INSERT, CalendarContract.Events.CONTENT_URI), "com.example.calendar")
        assertTrue(Intents.addLoanToCalendar(app, "Под игото", due))
        assertEquals(Intent.ACTION_INSERT, shadowOf(app).nextStartedActivity.action)
    }
}
