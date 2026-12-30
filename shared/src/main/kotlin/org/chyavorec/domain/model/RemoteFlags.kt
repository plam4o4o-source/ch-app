package org.chyavorec.domain.model

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull
import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import java.time.OffsetDateTime
import java.time.ZoneId

/** Коя украса се показва: по календара, никаква или определена (напр. за удължени празници). */
enum class RemoteSeason { AUTO, OFF, CHRISTMAS, EASTER, HARVEST }

/**
 * Съобщение в приложението, зададено дистанционно. Само обикновен текст; [url] се отваря единствено
 * ако е от сайта на читалището (проверява се при показване). [until] — след него изчезва само.
 */
data class RemoteNotice(val id: String, val bg: String, val en: String, val url: String?, val until: Instant?) {
    fun text(bulgarian: Boolean): String = if (bulgarian || en.isEmpty()) bg else en
}

/**
 * Дистанционните настройки (Firebase Remote Config, docs/FIREBASE.md) — вече проверени и ограничени.
 *
 * Стойностите по подразбиране са обичайното поведение: без връзка, без Firebase и при сгрешена стойност
 * приложението работи точно както без тях. Настройките само украсяват, информират или изключват — никоя не
 * отваря достъп, не сменя адрес и не отменя избор на читателя или проверка на сървъра.
 */
data class RemoteFlags(
    val season: RemoteSeason = RemoteSeason.AUTO,
    val seasonalAnimations: Boolean = true,
    val bookAnimation: Boolean = true,
    /** Включените нови функционалности — непознатите имена се пренебрегват там, където се питат. */
    val features: Set<String> = emptySet(),
    val banner: RemoteNotice? = null,
    /** Техническа профилактика: съобщение и пауза на фоновите проверки до [RemoteNotice.until]. */
    val maintenance: RemoteNotice? = null,
    /** Препоръчителната най-ниска версия (versionCode); 0 — няма. Старата версия продължава да работи. */
    val recommendedVersion: Int = 0,
    val yavora: Boolean = true,
    /** Аварийно изключване на незабавните известия — остава проверката на сайта. */
    val push: Boolean = true,
    val pollMessagesMinutes: Int = POLL_DEFAULT_MINUTES,
    val pollNewsMinutes: Int = POLL_DEFAULT_MINUTES,
) {
    fun feature(id: String): Boolean = id in features

    val pollMessagesMillis: Long get() = pollMessagesMinutes * 60_000L
    val pollNewsMillis: Long get() = pollNewsMinutes * 60_000L

    fun bannerAt(now: Instant): RemoteNotice? = banner?.takeIf { it.until == null || it.until > now }

    /** Само с обявен край и най-много [MAINTENANCE_MAX] напред: забравена настройка не спира проверките завинаги. */
    fun maintenanceAt(now: Instant): RemoteNotice? =
        maintenance?.takeIf { m -> m.until != null && m.until > now && Duration.between(now, m.until) <= MAINTENANCE_MAX }

    fun updateRecommended(versionCode: Int): Boolean = versionCode in 2 until recommendedVersion

    companion object {
        const val SEASON = "season"
        const val SEASONAL_ANIMATIONS = "seasonal_animations"
        const val BOOK_ANIMATION = "book_animation"
        const val FEATURES = "features"
        const val BANNER = "banner"
        const val MAINTENANCE = "maintenance"
        const val RECOMMENDED_VERSION = "recommended_version"
        const val YAVORA = "yavora_enabled"
        const val PUSH = "push_enabled"
        const val POLL_MESSAGES = "poll_messages_minutes"
        const val POLL_NEWS = "poll_news_minutes"

        /** Имената на параметрите; всичко друго от конзолата се пренебрегва. */
        val KEYS: Set<String> = setOf(
            SEASON, SEASONAL_ANIMATIONS, BOOK_ANIMATION, FEATURES, BANNER, MAINTENANCE, RECOMMENDED_VERSION, YAVORA, PUSH, POLL_MESSAGES, POLL_NEWS,
        )

        const val POLL_DEFAULT_MINUTES = 60
        /** По-често би товарило сайта и батерията, по-рядко — известията биха закъснели с дни. */
        val POLL_RANGE = 30..24 * 60
        val MAINTENANCE_MAX: Duration = Duration.ofDays(3)
        private const val MAX_VALUE = 4_000
        private const val MAX_TEXT = 300
        private const val MAX_FEATURES = 50

        private val featureId = Regex("[a-z0-9_]{1,40}")
        private val noticeId = Regex("[A-Za-z0-9_.-]{1,40}")
        private val space = Regex("""[\s\p{Cntrl}]+""")

        /** Стойностите от конзолата → настройки. Липсваща или негодна стойност — тази по подразбиране. */
        fun of(values: Map<String, String>, zone: ZoneId = ZoneId.of("Europe/Sofia")): RemoteFlags {
            fun raw(key: String) = values[key]?.trim()?.takeIf { it.isNotEmpty() && it.length <= MAX_VALUE }
            fun on(key: String) = raw(key)?.lowercase()?.toBooleanStrictOrNull() ?: true
            fun minutes(key: String) = raw(key)?.toIntOrNull()?.coerceIn(POLL_RANGE) ?: POLL_DEFAULT_MINUTES
            return RemoteFlags(
                season = RemoteSeason.entries.firstOrNull { it.name.equals(raw(SEASON), ignoreCase = true) } ?: RemoteSeason.AUTO,
                seasonalAnimations = on(SEASONAL_ANIMATIONS),
                bookAnimation = on(BOOK_ANIMATION),
                features = raw(FEATURES).orEmpty().split(',', ' ', '\n').filter(featureId::matches).take(MAX_FEATURES).toSet(),
                banner = notice(raw(BANNER), zone),
                maintenance = notice(raw(MAINTENANCE), zone),
                recommendedVersion = raw(RECOMMENDED_VERSION)?.toIntOrNull()?.coerceAtLeast(0) ?: 0,
                yavora = on(YAVORA),
                push = on(PUSH),
                pollMessagesMinutes = minutes(POLL_MESSAGES),
                pollNewsMinutes = minutes(POLL_NEWS),
            )
        }

        /** Запазеният на телефона вид ([encode]) → настройки; повреден — по подразбиране. */
        fun decode(stored: String?): RemoteFlags {
            if (stored.isNullOrEmpty()) return DEFAULT
            val o = runCatching { Json.parseToJsonElement(stored) as? JsonObject }.getOrNull() ?: return DEFAULT
            return of(o.mapNotNull { (k, v) -> (v as? JsonPrimitive)?.contentOrNull?.let { k to it } }.toMap())
        }

        /** Само познатите параметри с разумна дължина, винаги в един и същ ред. */
        fun encode(values: Map<String, String>): String =
            JsonObject(KEYS.sorted().mapNotNull { k -> values[k]?.takeIf { it.length <= MAX_VALUE }?.let { k to JsonPrimitive(it) } }.toMap()).toString()

        val DEFAULT = RemoteFlags()

        private fun notice(raw: String?, zone: ZoneId): RemoteNotice? {
            val o = raw?.let { runCatching { Json.parseToJsonElement(it) as? JsonObject }.getOrNull() } ?: return null
            fun field(key: String) = (o[key] as? JsonPrimitive)?.contentOrNull?.replace(space, " ")?.trim().orEmpty()
            val bg = field("bg").take(MAX_TEXT)
            if (bg.isEmpty()) return null
            val until = field("until")
            val end = instant(until, zone)
            // Сгрешен срок: по-добре без съобщение, отколкото безкрайно.
            if (until.isNotEmpty() && end == null) return null
            return RemoteNotice(
                id = field("id").takeIf(noticeId::matches) ?: Integer.toHexString((bg + until).hashCode()),
                bg = bg, en = field("en").take(MAX_TEXT), url = field("url").ifEmpty { null }, until = end,
            )
        }

        /** „2027-01-07“ — до края на деня в Яворец; или пълен момент „2027-01-07T18:00:00+02:00“. */
        private fun instant(text: String, zone: ZoneId): Instant? =
            runCatching { LocalDate.parse(text).plusDays(1).atStartOfDay(zone).toInstant() }.getOrNull()
                ?: runCatching { OffsetDateTime.parse(text).toInstant() }.getOrNull()
    }
}
