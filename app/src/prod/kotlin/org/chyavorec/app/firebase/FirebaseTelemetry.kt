package org.chyavorec.app.firebase

import android.content.Context
import com.google.firebase.FirebaseApp
import com.google.firebase.crashlytics.CustomKeysAndValues
import com.google.firebase.crashlytics.FirebaseCrashlytics
import com.google.firebase.perf.FirebasePerformance
import org.chyavorec.app.diagnostics.Telemetry
import org.chyavorec.core.Timings

/**
 * Crashlytics (сривове, замръзвания и значими грешки) и Performance Monitoring (безплатният план). И двете са
 * изключени в манифеста; [configure] ги включва само по избор на читателя. Без Analytics и без потребителски
 * номер. Мрежата се мери ръчно ([org.chyavorec.app.network.NetworkTimings]) — без плъгина на Firebase, който би
 * записвал истинските адреси.
 */
class FirebaseTelemetry(private val context: Context) : Telemetry {
    override val available: Boolean by lazy { runCatching { FirebaseApp.getApps(context).isNotEmpty() }.getOrDefault(false) }

    private val crashlytics get() = FirebaseCrashlytics.getInstance()
    private val perf get() = FirebasePerformance.getInstance()

    override fun configure(crashes: Boolean, performance: Boolean) {
        // Записаното преди съгласието не се изпраща и после: трие се и при включване, и докато е изключено.
        if (!crashes || !crashlytics.isCrashlyticsCollectionEnabled) crashlytics.deleteUnsentReports()
        crashlytics.isCrashlyticsCollectionEnabled = crashes
        if (perf.isPerformanceCollectionEnabled != performance) perf.isPerformanceCollectionEnabled = performance
    }

    override fun nonFatal(place: String, error: Throwable) =
        crashlytics.recordException(error, CustomKeysAndValues.Builder().putString("place", place).build())

    override fun sample(name: String, metrics: Map<String, Long>, attributes: Map<String, String>) {
        val trace = perf.newTrace(name)
        trace.start()
        metrics.forEach { (k, v) -> trace.putMetric(k, v) }
        attributes.forEach { (k, v) -> trace.putAttribute(k, v) }
        trace.stop()
    }

    override fun begin(work: Timings.Work): Timings.Span {
        val trace = perf.newTrace(work.id).apply { start() }
        return Timings.Span { result ->
            trace.putAttribute("result", result)
            trace.stop()
        }
    }

    override fun beginRequest(url: String, method: String): Telemetry.Request {
        val metric = perf.newHttpMetric(url, method).apply { start() }
        return Telemetry.Request { code, bytes ->
            metric.setHttpResponseCode(code)
            if (bytes >= 0) metric.setResponsePayloadSize(bytes)
            metric.stop()
        }
    }
}
