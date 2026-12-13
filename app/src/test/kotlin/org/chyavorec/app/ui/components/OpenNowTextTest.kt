package org.chyavorec.app.ui.components

import android.app.Application
import android.content.res.Configuration
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.chyavorec.domain.model.OpenStatus
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.util.Locale
import kotlin.test.assertEquals
import kotlin.test.assertNull

/** Надписите на „Отворено сега“ ([OpenNowBadge]): днес / утре / ден от седмицата. */
@RunWith(AndroidJUnit4::class)
@Config(application = Application::class, qualifiers = "bg")
class OpenNowTextTest {
    private val app get() = ApplicationProvider.getApplicationContext<Application>()
    /** 27.11.2026 е петък. */
    private val friday = LocalDate.of(2026, 11, 27)

    @Test fun bulgarianTexts() {
        val res = app.resources
        assertEquals("Отворено до 16:30", openNowText(res, OpenStatus.Open(LocalTime.of(16, 30)), friday))
        assertEquals("Затваря скоро — до 16:00", openNowText(res, OpenStatus.ClosingSoon(LocalTime.of(16, 0)), friday))
        assertEquals("Затворено · отваря днес в 13:00", openNowText(res, OpenStatus.Closed(friday.atTime(13, 0)), friday))
        assertEquals("Затворено · отваря утре в 08:00", openNowText(res, OpenStatus.Closed(friday.plusDays(1).atTime(8, 0)), friday))
        assertEquals(
            "Затворено · отваря в понеделник в 08:00",
            openNowText(res, OpenStatus.Closed(LocalDateTime.of(2026, 11, 30, 8, 0)), friday),
        )
        assertEquals(
            "Затворено · отваря във вторник в 08:00",
            openNowText(res, OpenStatus.Closed(LocalDateTime.of(2026, 12, 1, 8, 0)), friday),
        )
        assertNull(openNowText(res, OpenStatus.Unknown, friday))
    }

    @Test fun englishTexts() {
        val res = app.createConfigurationContext(Configuration(app.resources.configuration).apply { setLocale(Locale.ENGLISH) }).resources
        assertEquals("Open until 16:30", openNowText(res, OpenStatus.Open(LocalTime.of(16, 30)), friday))
        assertEquals("Closing soon — until 16:00", openNowText(res, OpenStatus.ClosingSoon(LocalTime.of(16, 0)), friday))
        assertEquals("Closed · opens tomorrow at 08:00", openNowText(res, OpenStatus.Closed(friday.plusDays(1).atTime(8, 0)), friday))
        assertEquals(
            "Closed · opens on Monday at 08:00",
            openNowText(res, OpenStatus.Closed(LocalDateTime.of(2026, 11, 30, 8, 0)), friday),
        )
    }

    /**
     * „Начало“ ([CentreOpenNowBadge]): работното време на читалището с името му и кратко за
     * библиотеката (по вграденото — понеделник–петък 08:00–12:00), само когато се различава.
     */
    @Test fun centreTextWithTheLibraryHint() {
        val res = app.resources
        val monday = LocalDateTime.of(2026, 11, 30, 8, 0)
        // Петък 10:00 — и двете отворени, библиотеката затваря по-рано.
        assertEquals(
            "Читалище · Отворено до 16:00 · библиотеката до 12:00",
            centreOpenNowText(res, OpenStatus.Open(LocalTime.of(16, 0)), OpenStatus.Open(LocalTime.of(12, 0)), friday),
        )
        assertEquals(
            "Читалище · Отворено до 16:00 · библиотеката до 12:00",
            centreOpenNowText(res, OpenStatus.Open(LocalTime.of(16, 0)), OpenStatus.ClosingSoon(LocalTime.of(12, 0)), friday),
        )
        // Петък 13:00 — читалището работи, библиотеката вече не.
        assertEquals(
            "Читалище · Отворено до 16:00 · библиотеката е затворена",
            centreOpenNowText(res, OpenStatus.Open(LocalTime.of(16, 0)), OpenStatus.Closed(monday), friday),
        )
        // Еднакви часове, затворено и двете или без часове на библиотеката — само за читалището.
        assertEquals("Читалище · Отворено до 16:00", centreOpenNowText(res, OpenStatus.Open(LocalTime.of(16, 0)), OpenStatus.Open(LocalTime.of(16, 0)), friday))
        assertEquals(
            "Читалище · Затворено · отваря в понеделник в 08:00",
            centreOpenNowText(res, OpenStatus.Closed(monday), OpenStatus.Closed(monday), friday),
        )
        assertEquals("Читалище · Отворено до 16:00", centreOpenNowText(res, OpenStatus.Open(LocalTime.of(16, 0)), null, friday))
        assertNull(centreOpenNowText(res, OpenStatus.Unknown, OpenStatus.Open(LocalTime.of(12, 0)), friday))
        val en = app.createConfigurationContext(Configuration(res.configuration).apply { setLocale(Locale.ENGLISH) }).resources
        assertEquals(
            "Community centre · Open until 16:00 · library closed",
            centreOpenNowText(en, OpenStatus.Open(LocalTime.of(16, 0)), OpenStatus.Closed(monday), friday),
        )
    }
}
