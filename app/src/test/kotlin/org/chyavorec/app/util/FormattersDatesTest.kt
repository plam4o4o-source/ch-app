package org.chyavorec.app.util

import android.app.Application
import android.content.Context
import android.content.res.Configuration
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import java.time.LocalDate
import java.time.ZoneId
import java.util.Locale
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals

/**
 * Един формат за един вид дата: дълга „5 декември 2026 г.“ / „5 December 2026“, кратка „05.12.2026“ /
 * „5 Dec 2026“, без година „05.12“ / „5 Dec“ — на английски винаги британски ред (не „December 5, 2026“).
 */
@RunWith(AndroidJUnit4::class)
@Config(application = Application::class, qualifiers = "bg")
class FormattersDatesTest {
    private val app get() = ApplicationProvider.getApplicationContext<Application>()
    private val en: Context get() = app.createConfigurationContext(Configuration(app.resources.configuration).apply { setLocale(Locale.ENGLISH) })
    private val day = LocalDate.of(2026, 12, 5)

    @Test fun bulgarianDates() {
        assertEquals("5 декември 2026\u00A0г.", Formatters.date(app, day))
        assertEquals("05.12.2026", Formatters.shortDate(app, day))
        assertEquals("05.12", Formatters.dayMonth(app, day))
        assertEquals("21.10.2026", Formatters.shortDate(app, "2026-10-21"))
    }

    @Test fun englishDatesAreBritish() {
        assertEquals("5 December 2026", Formatters.date(en, day))
        assertEquals("5 Dec 2026", Formatters.shortDate(en, day))
        assertEquals("5 Dec", Formatters.dayMonth(en, day))
        assertEquals("21 October 2026", Formatters.date(en, "2026-10-21"))
    }

    /** „Последна синхронизация“ отпреди повече от седмица — кратката дата, не „26.09.2026 г.“ на DateUtils. */
    @Test fun lastSyncedLongAgoIsTheShortDate() {
        val synced = LocalDate.of(2026, 9, 26).atTime(12, 0).atZone(ZoneId.of("Europe/Sofia")).toInstant()
        val now = LocalDate.of(2026, 10, 19).atTime(12, 0).atZone(ZoneId.of("Europe/Sofia")).toInstant().toEpochMilli()
        assertEquals("26.09.2026", Formatters.lastSynced(app, synced, now))
        assertEquals("26 Sep 2026", Formatters.lastSynced(en, synced, now))
        // До седмица — относително (DateUtils), не датата.
        val recent = Formatters.lastSynced(app, synced, synced.toEpochMilli() + 2 * 60 * 60 * 1000L)
        assertNotEquals("26.09.2026", recent)
        assertEquals(Formatters.relative(app, synced, synced.toEpochMilli() + 2 * 60 * 60 * 1000L), recent)
        assertEquals(app.getString(org.chyavorec.app.R.string.sync_never), Formatters.lastSynced(app, null, now))
    }
}
