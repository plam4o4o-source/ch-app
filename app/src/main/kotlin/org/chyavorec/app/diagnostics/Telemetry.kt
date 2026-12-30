package org.chyavorec.app.diagnostics

import org.chyavorec.core.Diagnostics
import org.chyavorec.core.NonFatalFilter
import org.chyavorec.core.SafeThrowable
import org.chyavorec.core.Timings

/**
 * Отчетите извън телефона (Firebase Crashlytics и Performance Monitoring — само в prod). И двете са
 * изключени, докато читателят не ги включи; без име, номер на карта, ПИН, въпроси и адреси с параметри.
 */
interface Telemetry : Timings.Sink {
    val available: Boolean

    /** Прилага избора на читателя. Изключено — и събраното, но неизпратено, се изтрива. */
    fun configure(crashes: Boolean, performance: Boolean)

    /** Прихваната, но значима грешка — вече почистена. */
    fun nonFatal(place: String, error: Throwable)

    /** Измерване с готови стойности (в ms или бройки). */
    fun sample(name: String, metrics: Map<String, Long>, attributes: Map<String, String> = emptyMap())

    /** Мрежова заявка; [url] е постоянен шаблон ([NetworkLabel]), не истинският адрес. */
    fun beginRequest(url: String, method: String): Request?

    fun interface Request {
        fun stop(code: Int, bytes: Long)
    }

    object None : Telemetry {
        override val available = false
        override fun configure(crashes: Boolean, performance: Boolean) = Unit
        override fun nonFatal(place: String, error: Throwable) = Unit
        override fun sample(name: String, metrics: Map<String, Long>, attributes: Map<String, String>) = Unit
        override fun beginRequest(url: String, method: String): Request? = null
        override fun begin(work: Timings.Work): Timings.Span? = null
    }
}

/** Отчетите на ниво процес: включва измерванията само докато има съгласие. */
object AppTelemetry {
    /** Отчетите за бързодействие, докато са включени; `null` — нищо не се мери. */
    @Volatile var performance: Telemetry? = null
        private set

    /** Стартът е измерен, преди да е ясен изборът на читателя — чака го. */
    private var waiting: (() -> Unit)? = null
    private var decided = false

    @Synchronized
    fun configure(telemetry: Telemetry, crashes: Boolean, performance: Boolean) {
        if (!telemetry.available) return
        telemetry.configure(crashes, performance)
        val filter = NonFatalFilter()
        Diagnostics.reporter = if (!crashes) null else { tag, error ->
            // Сривът („crash“) стига до отчетите през обработчика на системата, не оттук.
            if (tag != AppDiagnostics.CRASH_TAG && filter.accept(tag, error)) telemetry.nonFatal(tag, SafeThrowable.clean(error))
        }
        this.performance = telemetry.takeIf { performance }
        Timings.sink = this.performance
        decided = true
        waiting?.invoke()
        waiting = null
    }

    @Synchronized
    fun startup(cold: Boolean, firstFrameMs: Long, fullyDrawnMs: Long?) {
        val send = {
            performance?.sample(
                if (cold) "app_cold_start" else "app_warm_start",
                listOfNotNull("first_frame_ms" to firstFrameMs, fullyDrawnMs?.let { "fully_drawn_ms" to it }).toMap(),
            )
            Unit
        }
        if (decided) send() else waiting = send
    }

    /** Насечените екрани от последното показване — само осезаемите ([JANK_PERCENT]) и най-много [JANK_ROUTES]. */
    fun frames(delta: List<RouteFrames>) {
        val t = performance ?: return
        janky(delta).forEach { r ->
            t.sample("ui_jank", mapOf("frames" to r.frames, "janky" to r.janky, "worst_ms" to r.worstMs), mapOf("screen" to r.route.take(MAX_ATTRIBUTE)))
        }
    }

    internal fun janky(delta: List<RouteFrames>): List<RouteFrames> =
        delta.filter { it.frames >= JANK_MIN_FRAMES && it.jankyPercent >= JANK_PERCENT }.sortedByDescending { it.jankyPercent }.take(JANK_ROUTES)

    /** Само за тестовете. */
    @Synchronized
    internal fun reset() {
        performance = null
        waiting = null
        decided = false
        Timings.sink = null
        Diagnostics.reporter = null
    }

    private const val JANK_MIN_FRAMES = 120L
    private const val JANK_PERCENT = 5.0
    private const val JANK_ROUTES = 3
    private const val MAX_ATTRIBUTE = 100
}
