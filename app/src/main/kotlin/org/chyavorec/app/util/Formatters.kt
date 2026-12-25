package org.chyavorec.app.util

import android.content.Context
import org.chyavorec.app.R
import org.chyavorec.core.BulgarianDates
import org.chyavorec.core.FileSize
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import java.util.Locale

object Formatters {
    private val sofia = ZoneId.of("Europe/Sofia")

    /**
     * Езикът, на който реално е интерфейсът (според ресурсите, а не първия език на системата):
     * при напр. немски телефон текстовете са българските по подразбиране — и датите с тях.
     */
    fun isBulgarian(context: Context): Boolean =
        context.getString(R.string.ui_language) == "bg"

    /** Езикът за имена на месеци и дни — същият като на текстовете (не непременно на системата). */
    fun uiLocale(context: Context): Locale = if (isBulgarian(context)) BULGARIAN else Locale.ENGLISH
    private val BULGARIAN: Locale = Locale.forLanguageTag("bg")

    fun date(context: Context, iso: String?): String? {
        val d = iso?.let { runCatching { LocalDate.parse(it.take(10)) }.getOrNull() } ?: return null
        return date(context, d)
    }

    /**
     * Дълга дата — една за всички „текстови“ дати (събития, новини, членство):
     * „5 декември 2026 г.“ на български (както в текстовете на приложението), „5 December 2026“ на английски.
     * „г.“ е с неразделен интервал — не остава сам на нов ред.
     */
    fun date(context: Context, d: LocalDate): String =
        if (isBulgarian(context)) BulgarianDates.formatLong(d) + "\u00A0г."
        else d.format(LONG_EN)

    /**
     * Кратка дата — за записите на библиотеката (заемане, срок, наличност „към“, синхронизация):
     * „07.10.2026“ на български, „7 Oct 2026“ на английски (британски ред, както дългата).
     */
    fun shortDate(context: Context, iso: String?): String? =
        iso?.let { runCatching { LocalDate.parse(it.take(10)) }.getOrNull() }?.let { shortDate(context, it) }

    fun shortDate(context: Context, d: LocalDate): String =
        if (isBulgarian(context)) BulgarianDates.formatShort(d)
        else d.format(SHORT_EN)

    /**
     * Кратката дата без година: „21.10“ / „21 Oct“ — за близки срокове (същият вид като [shortDate],
     * за да не стоят „21 октомври“ и „21.10.2026“ за един и същ срок на един екран).
     */
    fun dayMonth(context: Context, d: LocalDate): String =
        if (isBulgarian(context)) "%02d.%02d".format(Locale.ROOT, d.dayOfMonth, d.monthValue)
        else d.format(DAY_MONTH_EN)

    /** Денят и месецът с думи, без година — повтарящите се дни (имени дни): „27 декември“ / „27 December“. */
    fun dayAndMonth(context: Context, d: LocalDate): String =
        if (isBulgarian(context)) "${d.dayOfMonth} ${BulgarianDates.monthName(d.monthValue)}"
        else d.format(DAY_AND_MONTH_EN)

    private val DAY_AND_MONTH_EN: DateTimeFormatter = DateTimeFormatter.ofPattern("d MMMM", Locale.ENGLISH)
    private val LONG_EN: DateTimeFormatter = DateTimeFormatter.ofPattern("d MMMM yyyy", Locale.ENGLISH)
    private val SHORT_EN: DateTimeFormatter = DateTimeFormatter.ofPattern("d MMM yyyy", Locale.ENGLISH)
    private val DAY_MONTH_EN: DateTimeFormatter = DateTimeFormatter.ofPattern("d MMM", Locale.ENGLISH)

    /**
     * „Последна синхронизация“: до седмица — относително („преди 5 минути“, [relative]); по-старо —
     * кратката дата ([shortDate]), а не датата на DateUtils („26.09.2026 г.“ / „Sep 26, 2026“).
     */
    fun lastSynced(context: Context, instant: Instant?, now: Long = System.currentTimeMillis()): String =
        if (instant != null && now - instant.toEpochMilli() >= WEEK_MS) shortDate(context, instant.atZone(sofia).toLocalDate())
        else relative(context, instant, now)

    private const val WEEK_MS = 7 * 24 * 60 * 60 * 1000L

    /** Кратък месец с главни букви за календарни значки: „ОКТ“ / „OCT“. */
    fun monthShort(context: Context, d: LocalDate): String =
        if (isBulgarian(context)) BulgarianDates.monthName(d.monthValue).take(3).uppercase()
        else d.format(DateTimeFormatter.ofPattern("MMM", Locale.ENGLISH)).uppercase(Locale.ENGLISH)

    fun millisDate(context: Context, millis: Long?): String? =
        millis?.let { date(context, Instant.ofEpochMilli(it).atZone(sofia).toLocalDate()) }

    /** Като [millisDate], но кратко („25.11.2026“ / „25 Nov 2026“). */
    fun millisShortDate(context: Context, millis: Long?): String? =
        millis?.let { shortDate(context, Instant.ofEpochMilli(it).atZone(sofia).toLocalDate()) }

    /** Само ден и месец („25.11“ / „25 Nov“) — когато и кратката дата не се събира. */
    fun millisDayMonth(context: Context, millis: Long?): String? =
        millis?.let { dayMonth(context, Instant.ofEpochMilli(it).atZone(sofia).toLocalDate()) }

    /**
     * „преди 5 минути“ / „вчера“ — за „Последна синхронизация“. От ресурсите на [context] (езикът
     * на приложението), не от DateUtils — той следва езика на телефона: английски интерфейс на
     * български телефон би показал „Last synced: преди 5 минути“. „Вчера“ и дните — по календарния
     * ден на телефона ([zone]); над седмица — кратката дата.
     */
    fun relative(context: Context, instant: Instant?, now: Long = System.currentTimeMillis(), zone: ZoneId = ZoneId.systemDefault()): String {
        if (instant == null) return context.getString(R.string.sync_never)
        val res = context.resources
        val minutes = ((now - instant.toEpochMilli()) / 60_000L).coerceAtLeast(0L)
        val hours = minutes / 60
        val days = ChronoUnit.DAYS.between(instant.atZone(zone).toLocalDate(), Instant.ofEpochMilli(now).atZone(zone).toLocalDate())
        fun plural(id: Int, n: Long) = n.toInt().let { res.getQuantityString(id, it, it) }
        return when {
            minutes < 1 -> res.getString(R.string.sync_just_now)
            minutes < 60 -> plural(R.plurals.sync_minutes_ago, minutes)
            hours < 24 -> plural(R.plurals.sync_hours_ago, hours)
            days <= 1 -> res.getString(R.string.sync_yesterday)
            days < 7 -> plural(R.plurals.sync_days_ago, days)
            else -> shortDate(context, instant.atZone(zone).toLocalDate())
        }
    }

    /**
     * Размерът на файл от сайта („988.2 Kb“, „4.1 MB“) — еднакво: „988,2 КБ“ / „988.2 KB“.
     * Неразпознат текст — какъвто е (без празно); `null` — няма размер.
     */
    fun fileSize(context: Context, raw: String?): String? {
        val size = FileSize.parse(raw) ?: return raw?.trim()?.ifBlank { null }
        val unit = when (size.unit) {
            FileSize.SizeUnit.B -> R.string.file_size_b
            FileSize.SizeUnit.KB -> R.string.file_size_kb
            FileSize.SizeUnit.MB -> R.string.file_size_mb
            FileSize.SizeUnit.GB -> R.string.file_size_gb
        }
        return context.getString(unit, size.number(if (isBulgarian(context)) ',' else '.'))
    }

    fun dateTime(context: Context, instant: Instant): String {
        val z = instant.atZone(sofia)
        return date(context, z.toLocalDate()) + ", " + String.format(Locale.ROOT, "%02d:%02d", z.hour, z.minute)
    }
}
