package org.chyavorec.app.util

import android.content.ActivityNotFoundException
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.CalendarContract
import android.widget.Toast
import androidx.browser.customtabs.CustomTabColorSchemeParams
import androidx.browser.customtabs.CustomTabsIntent
import org.chyavorec.app.R
import org.chyavorec.core.TrustedLinks
import org.chyavorec.domain.model.Event
import org.chyavorec.domain.model.EventSource
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId

/** Външни действия: браузър, телефон, имейл, карта, споделяне, календар, клипборд. */
object Intents {

    /** Публична страница за искане на изтриване на акаунта и данните (изискване на Google Play). */
    const val ACCOUNT_DELETION_URL = "https://chyavorec.org/app-delete"

    /** Страницата на приложението в Google Play. */
    const val PLAY_URL = "https://play.google.com/store/apps/details?id=org.chyavorec.app"

    private fun Context.safeStart(intent: Intent) {
        startOrToast(intent)
    }

    /** `true` — приложението е отворено; `false` — няма такова (кратко съобщение [missing]). */
    private fun Context.startOrToast(intent: Intent, missing: Int = R.string.error_no_app): Boolean =
        try {
            startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
            true
        } catch (_: ActivityNotFoundException) {
            Toast.makeText(this, getString(missing), Toast.LENGTH_SHORT).show()
            false
        }

    /** Отваря адрес в Custom Tab (в цветовете на приложението), а не в WebView. */
    fun openUrl(context: Context, url: String) {
        val uri = Uri.parse(url)
        when (uri.scheme) {
            "tel" -> return dial(context, uri.schemeSpecificPart)
            "mailto" -> return email(context, uri.schemeSpecificPart)
            "https" -> Unit
            else -> return
        }
        // Адресите на сайта са App Links на самото приложение — без изричен браузър
        // „Отвори в сайта“ би отворило пак приложението (и екрана, от който е натиснато).
        val browser = if (isOwnAppLink(uri, url)) browserPackage(context) else null
        try {
            CustomTabsIntent.Builder()
                .setShowTitle(true)
                .setDefaultColorSchemeParams(CustomTabColorSchemeParams.Builder().setToolbarColor(0xFF1A1208.toInt()).build())
                .build()
                .apply { browser?.let { intent.setPackage(it) } }
                .launchUrl(context, uri)
        } catch (_: ActivityNotFoundException) {
            context.safeStart(Intent(Intent.ACTION_VIEW, uri).apply { browser?.let { setPackage(it) } })
        }
    }

    /**
     * Адресът би стигнал пак до приложението (App Link за chyavorec.org). Проверява се и как
     * го чете Android ([Uri.getHost] взима хоста след последното `@`, напр. в
     * `https://evil.com\@chyavorec.org/`), и строгото [TrustedLinks] — при което и да е от
     * двете се отваря изрично в браузъра, без да се върне в приложението.
     */
    private fun isOwnAppLink(uri: Uri, url: String): Boolean =
        uri.host.equals(TrustedLinks.SITE_HOST, ignoreCase = true) || TrustedLinks.hostOf(url) == TrustedLinks.SITE_HOST

    /**
     * Браузърът за адресите на сайта: този по подразбиране (ако не е самото приложение),
     * иначе първият инсталиран. `null` — няма браузър (тогава системата избира).
     */
    private fun browserPackage(context: Context): String? {
        val pm = context.packageManager
        val probe = Intent(Intent.ACTION_VIEW, Uri.parse("https://example.org/")).addCategory(Intent.CATEGORY_BROWSABLE)
        val own = context.packageName
        val default = pm.resolveActivity(probe, PackageManager.MATCH_DEFAULT_ONLY)?.activityInfo?.packageName
        if (default != null && default != own && default != "android") return default
        return pm.queryIntentActivities(probe, PackageManager.MATCH_DEFAULT_ONLY)
            .map { it.activityInfo.packageName }
            .firstOrNull { it != own }
    }

    fun dial(context: Context, phone: String) =
        context.safeStart(Intent(Intent.ACTION_DIAL, Uri.parse("tel:" + phone.filter { it.isDigit() || it == '+' })))

    fun email(context: Context, address: String, subject: String? = null, body: String? = null) =
        context.safeStart(
            Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:")).apply {
                putExtra(Intent.EXTRA_EMAIL, arrayOf(address))
                subject?.let { putExtra(Intent.EXTRA_SUBJECT, it) }
                body?.let { putExtra(Intent.EXTRA_TEXT, it) }
            },
        )

    /**
     * Копира [text] в клипборда. От Android 13 системата сама показва какво е копирано —
     * собственото потвърждение (Toast) е само за по-старите версии, за да не се дублира.
     */
    fun copy(context: Context, label: String, text: String) {
        val clipboard = context.getSystemService(ClipboardManager::class.java) ?: return
        clipboard.setPrimaryClip(ClipData.newPlainText(label, text))
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
            Toast.makeText(context, context.getString(R.string.copied, text), Toast.LENGTH_SHORT).show()
        }
    }

    /** Абонаментът за календара на сайта (iCalendar, сглобява се при всеки build на сайта). */
    fun eventsFeedUrl(siteBaseUrl: String) = siteBaseUrl.trimEnd('/') + "/events.ics"

    /**
     * Абонира за календара [httpsUrl]: първо като `webcal://` (така го приемат приложенията за
     * календар с абонаменти), после като `text/calendar` по https, накрая — в браузъра.
     * По изключение, а не с resolveActivity: от Android 11 той не вижда чуждите приложения
     * без <queries> в манифеста.
     */
    fun subscribeCalendar(context: Context, httpsUrl: String) {
        val https = Uri.parse(httpsUrl)
        val webcal = https.buildUpon().scheme("webcal").build()
        val attempts = listOf(
            Intent(Intent.ACTION_VIEW, webcal),
            Intent(Intent.ACTION_VIEW).setDataAndType(https, "text/calendar"),
        )
        for (intent in attempts) {
            try {
                context.startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                return
            } catch (_: ActivityNotFoundException) {
                // следващият начин
            }
        }
        openUrl(context, httpsUrl)
    }

    fun map(context: Context, query: String) = context.safeStart(mapIntent(query))

    /** Адресът на читалището — мястото по подразбиране на проявите от календара (както LOCATION в events.ics на сайта). */
    const val CENTRE_ADDRESS = "НЧ „Васил Левски – 1922“, пл. 9-ти септември 3, 5334 с. Яворец"

    /** Мястото за картата и календара: „<място>, с. Яворец“, освен ако селото вече е в него (адресът от сайта). */
    fun placeQuery(place: String): String = if (place.contains("Яворец", ignoreCase = true)) place else "$place, с. Яворец"

    /** Картата с търсене на [query] (и за бутона „Маршрут“ в известията за събития). */
    fun mapIntent(query: String): Intent = Intent(Intent.ACTION_VIEW, Uri.parse("geo:0,0?q=" + Uri.encode(query)))

    /** Authority-то на FileProvider-а (AndroidManifest.xml, res/xml/file_paths.xml). */
    fun fileProviderAuthority(context: Context): String = context.packageName + ".files"

    /**
     * Отваря свален PDF (в cacheDir/documents) с приложение за PDF на телефона — през
     * FileProvider, с временно право само за четене на този файл. `false` — няма такова
     * приложение (тогава документът се отваря в браузъра).
     */
    fun openPdf(context: Context, file: java.io.File): Boolean {
        val uri = runCatching { androidx.core.content.FileProvider.getUriForFile(context, fileProviderAuthority(context), file) }
            .getOrNull() ?: return false
        val view = Intent(Intent.ACTION_VIEW)
            .setDataAndType(uri, "application/pdf")
            .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
        if (context.packageManager.queryIntentActivities(view, 0).isEmpty()) return false
        return try {
            context.startActivity(view)
            true
        } catch (_: ActivityNotFoundException) {
            false
        }
    }

    fun share(context: Context, title: String, text: String) = context.safeStart(shareIntent(context, title, text))

    /** Системният избор „Сподели“ за текст (и за бутона в известието за новина). */
    fun shareIntent(context: Context, title: String, text: String): Intent {
        val send = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, title)
            putExtra(Intent.EXTRA_TEXT, text)
        }
        return Intent.createChooser(send, context.getString(R.string.action_share))
    }

    /**
     * Добавя събитие в календара на Android (без разрешения — през системния екран).
     * `true` — календарът е отворен с новото събитие.
     */
    fun addToCalendar(context: Context, event: Event, zone: ZoneId): Boolean =
        calendarIntent(event, zone)?.let { context.startOrToast(it) } ?: false

    /** Системният екран „ново събитие в календара“ за [event]; `null` — събитието е без дата. */
    fun calendarIntent(event: Event, zone: ZoneId): Intent? {
        val date = event.date?.let { runCatching { LocalDate.parse(it) }.getOrNull() } ?: return null
        val time = event.time?.let { runCatching { LocalTime.parse(it) }.getOrNull() }
        return Intent(Intent.ACTION_INSERT).setData(CalendarContract.Events.CONTENT_URI).apply {
            putExtra(CalendarContract.Events.TITLE, event.title)
            putExtra(CalendarContract.Events.DESCRIPTION, event.description + "\n\n" + event.sourceUrl)
            // Без място — проявите от календара на сайта са в читалището.
            (event.place?.takeIf { it.isNotBlank() }?.let(::placeQuery) ?: CENTRE_ADDRESS.takeIf { event.source == EventSource.CALENDAR })
                ?.let { putExtra(CalendarContract.Events.EVENT_LOCATION, it) }
            if (time != null) {
                val start = date.atTime(time).atZone(zone)
                putExtra(CalendarContract.EXTRA_EVENT_BEGIN_TIME, start.toInstant().toEpochMilli())
                putExtra(CalendarContract.EXTRA_EVENT_END_TIME, start.plusHours(2).toInstant().toEpochMilli())
            } else {
                // Многодневна („18–23 декември“) — до края на последния ден.
                putAllDay(date, org.chyavorec.domain.model.EventCalendar.end(event) ?: date)
            }
        }
    }

    /** Целодневно от [first] до края на [last] — календарът на Android иска границите в UTC. */
    private fun Intent.putAllDay(first: LocalDate, last: LocalDate) {
        putExtra(CalendarContract.EXTRA_EVENT_ALL_DAY, true)
        putExtra(CalendarContract.EXTRA_EVENT_BEGIN_TIME, first.atStartOfDay(ZoneId.of("UTC")).toInstant().toEpochMilli())
        putExtra(CalendarContract.EXTRA_EVENT_END_TIME, last.plusDays(1).atStartOfDay(ZoneId.of("UTC")).toInstant().toEpochMilli())
    }

    /**
     * Срокът на заета книга в календара: системният екран „ново събитие“, попълнен със заглавието,
     * библиотеката и целия ден на [dueOn]. Без разрешение за календара — записва го (или не) самият
     * читател. `false` — няма приложение за календар (кратко съобщение).
     */
    fun addLoanToCalendar(context: Context, title: String, dueOn: LocalDate): Boolean =
        context.startOrToast(loanCalendarIntent(context, title, dueOn), missing = R.string.error_no_calendar)

    internal fun loanCalendarIntent(context: Context, title: String, dueOn: LocalDate): Intent =
        Intent(Intent.ACTION_INSERT).setData(CalendarContract.Events.CONTENT_URI).apply {
            putExtra(CalendarContract.Events.TITLE, context.getString(R.string.loan_calendar_event, title))
            putExtra(CalendarContract.Events.DESCRIPTION, context.getString(R.string.loan_calendar_note, context.getString(R.string.org_library_name)))
            putAllDay(dueOn, dueOn)
            // Денят не е „зает“ — това е само напомняне.
            putExtra(CalendarContract.Events.AVAILABILITY, CalendarContract.Events.AVAILABILITY_FREE)
        }
}
