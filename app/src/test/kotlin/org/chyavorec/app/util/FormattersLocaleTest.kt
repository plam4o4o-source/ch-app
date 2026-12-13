package org.chyavorec.app.util

import android.app.Application
import android.content.res.Configuration
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.chyavorec.app.ui.screens.events.eventClock
import org.junit.After
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import java.time.Instant
import java.time.ZoneId
import java.util.Locale
import kotlin.test.assertEquals

/**
 * „Последна синхронизация: преди 5 минути“ — на езика на приложението, не на телефона; часовете —
 * с латински цифри и при език по подразбиране с други цифри (напр. арабски).
 */
@RunWith(AndroidJUnit4::class)
@Config(application = Application::class, qualifiers = "bg")
class FormattersLocaleTest {
    private val app get() = ApplicationProvider.getApplicationContext<Application>()
    private val zone = ZoneId.of("Europe/Sofia")
    private val now = Instant.parse("2026-11-27T10:00:00Z")
    private val defaultLocale = Locale.getDefault()

    @After fun restore() = Locale.setDefault(defaultLocale)

    private fun rel(context: android.content.Context, ago: Long) =
        Formatters.relative(context, now.minusSeconds(ago), now.toEpochMilli(), zone)

    @Test fun relativeFollowsTheAppLanguage() {
        // Телефонът е на английски, приложението — на български: текстът е български.
        Locale.setDefault(Locale.ENGLISH)
        assertEquals("току-що", rel(app, 20))
        assertEquals("преди 1 минута", rel(app, 60))
        assertEquals("преди 5 минути", rel(app, 5 * 60))
        assertEquals("преди 3 часа", rel(app, 3 * 3600))
        assertEquals("вчера", rel(app, 30 * 3600))
        assertEquals("преди 3 дни", rel(app, 3 * 24 * 3600))
        assertEquals(Formatters.shortDate(app, now.minusSeconds(10 * 24 * 3600).atZone(zone).toLocalDate()), rel(app, 10 * 24 * 3600))
        assertEquals("никога", Formatters.relative(app, null, now.toEpochMilli(), zone))
        // И обратно: английско приложение на български телефон.
        Locale.setDefault(Locale.forLanguageTag("bg"))
        val en = app.createConfigurationContext(Configuration(app.resources.configuration).apply { setLocale(Locale.ENGLISH) })
        assertEquals("5 minutes ago", rel(en, 5 * 60))
        assertEquals("1 hour ago", rel(en, 3600))
        assertEquals("yesterday", rel(en, 30 * 3600))
    }

    @Test fun clockTimesUseLatinDigits() {
        Locale.setDefault(Locale.forLanguageTag("ar-EG"))
        assertEquals("09:05", eventClock(" 9:05 "))
        assertEquals(true, Formatters.dateTime(app, now).endsWith(", 12:00"))
    }
}
