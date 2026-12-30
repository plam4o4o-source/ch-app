package org.chyavorec.domain.model

import java.time.Duration
import java.time.Instant
import java.time.ZoneId

/** Темите във Firebase Cloud Messaging, за които телефонът се абонира ([PushTopics.wanted]). */
enum class PushTopic(val id: String) {
    NEWS("news"),
    EVENTS("events"),
    ANNOUNCEMENTS("announcements"),

    /** Само за пробните известия от админ панела — „Тестово устройство“ в „Диагностика“. */
    TEST("test"),
}

/** За кои теми да е абониран телефонът: както са включени известията; без разрешение — за никоя. */
object PushTopics {
    fun wanted(canNotify: Boolean, news: Boolean, events: Boolean, messages: Boolean, test: Boolean): Set<PushTopic> =
        if (!canNotify) emptySet()
        else buildSet {
            if (news) add(PushTopic.NEWS)
            if (events) add(PushTopic.EVENTS)
            if (messages) add(PushTopic.ANNOUNCEMENTS)
            if (test) add(PushTopic.TEST)
        }
}

/**
 * Известие от читалището, пристигнало през Firebase (само данни, без готово „notification“). Носи
 * единствено публичното заглавие и кратък текст — никога имена, номера на карти, заемания или
 * разговори с ЯВОРА. Договорът със сайта — `api/_lib/push` в хранилището на сайта.
 */
data class PushMessage(
    val kind: Kind,
    /** Новината, събитието ([EventKeys]) или съобщението, което докосването отваря. */
    val id: String,
    /** Празно — само при [membersOnly]: приложението само сваля и решава. */
    val title: String,
    val body: String,
    /** Едно изпращане — един номер, и при повторен опит на сървъра: по него се маха двойното. */
    val sendId: String,
    val sentAt: Instant?,
    val high: Boolean = false,
    /** Изрично разрешено от администратора и нощем. */
    val urgent: Boolean = false,
    /** Изрично повторено от администратора — показва се, макар и вече обявено. */
    val resend: Boolean = false,
    /** Пробно — от темата [PushTopic.TEST]; не пипа „видяното“. */
    val test: Boolean = false,
    /** Съобщение само за членове: без текст в известието. */
    val membersOnly: Boolean = false,
) {
    enum class Kind(val wire: String) { NEWS("news"), EVENT("event"), MESSAGE("message") }

    /** Обратно в полетата на съобщението — за отложената задача. */
    fun toData(): Map<String, String> = buildMap {
        put("v", VERSION)
        put("type", kind.wire)
        put("id", id)
        put("title", title)
        put("body", body)
        put("sendId", sendId)
        sentAt?.let { put("sentAt", it.toString()) }
        put("priority", if (high) "high" else "normal")
        if (urgent) put("urgent", "1")
        if (resend) put("resend", "1")
        if (test) put("test", "1")
        if (membersOnly) put("members", "1")
    }

    companion object {
        private const val VERSION = "1"
        private const val MAX_ID = 400
        private const val MAX_TITLE = 200
        private const val MAX_BODY = 500

        /** `null` — непознат вид, липсващо поле или по-нова версия на договора: нищо не се показва. */
        fun parse(data: Map<String, String>): PushMessage? {
            if (data["v"] != VERSION) return null
            val kind = Kind.entries.firstOrNull { it.wire == data["type"] } ?: return null
            val id = data["id"]?.trim()?.takeIf { it.isNotEmpty() && it.length <= MAX_ID && it.none(Char::isISOControl) } ?: return null
            val sendId = data["sendId"]?.trim()?.takeIf { it.isNotEmpty() && it.length <= MAX_ID } ?: return null
            val members = data["members"] == "1" && kind == Kind.MESSAGE
            val title = clean(data["title"], MAX_TITLE)
            if (title.isEmpty() && !members) return null
            return PushMessage(
                kind = kind, id = id, title = title, body = clean(data["body"], MAX_BODY), sendId = sendId,
                sentAt = data["sentAt"]?.let { runCatching { Instant.parse(it) }.getOrNull() },
                high = data["priority"] == "high",
                urgent = data["urgent"] == "1",
                resend = data["resend"] == "1",
                test = data["test"] == "1",
                membersOnly = members,
            )
        }

        private fun clean(text: String?, max: Int): String {
            val t = text.orEmpty().trim()
            if (t.length <= max) return t
            // Не разделя емоджи (сурогатна двойка) на две.
            val end = if (t[max - 1].isHighSurrogate()) max - 1 else max
            return t.substring(0, end)
        }
    }
}

/** Кога да се покаже пристигналото: нощем (21:00–08:00) чака сутринта, както при проверката за новини. */
object PushPolicy {
    /** Застояло (телефонът е бил без връзка дълго) — не се показва. */
    val MAX_AGE: Duration = Duration.ofDays(3)

    fun isStale(m: PushMessage, now: Instant): Boolean = m.sentAt != null && Duration.between(m.sentAt, now) > MAX_AGE

    /** Милисекунди до показването; 0 — веднага. Пробните и изрично спешните не чакат. */
    fun delayMillis(m: PushMessage, now: Instant, zone: ZoneId): Long =
        if (m.test || m.urgent) 0 else quietDelayMillis(now, zone)

    fun quietDelayMillis(now: Instant, zone: ZoneId): Long {
        if (!LoanReminderPlan.isQuiet(now, zone)) return 0
        val local = now.atZone(zone)
        val day = if (local.toLocalTime() >= LoanReminderPlan.QUIET_FROM) local.toLocalDate().plusDays(1) else local.toLocalDate()
        return Duration.between(now, day.atTime(LoanReminderPlan.QUIET_UNTIL).atZone(zone).toInstant()).toMillis().coerceAtLeast(0)
    }
}
