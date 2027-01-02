package org.chyavorec.app.notifications

import android.Manifest
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationChannelGroup
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import org.chyavorec.app.ui.navigation.LaunchIntents
import org.chyavorec.app.R

/**
 * Групи на каналите в системните настройки. Android ги подрежда по ID, затова „1_“…„3_“:
 * „Моята библиотека“, „Читалището“, „Приложението“. ID-тата на каналите не се променят.
 *
 * Android сменя групата само на канал без група, а изтриването на група изтрива и каналите ѝ
 * (възстановен, каналът пак сочи старата група и изчезва от настройките). Затова канал от по-стара
 * версия остава в старата си група ([legacyId]) — с новото ѝ име; новият ред е за новите инсталации.
 */
enum class ChannelGroup(val id: String, val legacyId: String, val nameRes: Int) {
    MY_LIBRARY("1_my_library", "group_my_library", R.string.channel_group_my_library),
    CENTRE("2_centre", "group_centre", R.string.channel_group_centre),
    APP("3_app", "group_app", R.string.channel_group_app),
}

/** Канали за известия — потребителят ги управлява и от системните настройки. */
enum class Channel(val id: String, val nameRes: Int, val descRes: Int, val importance: Int, val group: ChannelGroup) {
    /*
     * HIGH остава: всички известия за срокове вече са само през деня — напомнянията
     * в 10:00 (и наваксване до 20:00), просрочието от фоновата задача не и в 21:00–08:00
     * (LoanReminderPlan.isQuiet/deliverable). Каквото все пак дойде преди 8:00 (единствената за деня аларма) или
     * докато на телефона е нощ (читател в чужбина), е без звук (ReminderAlarm.isNight) — той не може да събуди нощем.
     */
    LOANS("loans", R.string.channel_loans, R.string.channel_loans_desc, NotificationManager.IMPORTANCE_HIGH, ChannelGroup.MY_LIBRARY),
    EVENTS("events", R.string.channel_events, R.string.channel_events_desc, NotificationManager.IMPORTANCE_DEFAULT, ChannelGroup.CENTRE),
    /**
     * Новините — с обикновен звук (от 1.2.62; нощем не идват — NewsPollPolicy). Важността на вече създаден
     * канал не може да се вдигне от приложението, затова ID-то е ново; предишният тих канал ([QUIET_NEWS])
     * се маха, а ако човекът го е спрял, новият също е спрян ([Notifier.createChannels]).
     */
    NEWS("news_sound", R.string.channel_news, R.string.channel_news_desc, NotificationManager.IMPORTANCE_DEFAULT, ChannelGroup.CENTRE),
    /** Читателската карта изтича — 30 и 7 дни преди датата ([CardExpiryStep]). */
    READER_CARD("reader_card", R.string.channel_reader_card, R.string.channel_reader_card_desc, NotificationManager.IMPORTANCE_DEFAULT, ChannelGroup.MY_LIBRARY),
    LIBRARY("library", R.string.channel_library, R.string.channel_library_desc, NotificationManager.IMPORTANCE_DEFAULT, ChannelGroup.MY_LIBRARY),
    MESSAGES("messages", R.string.channel_messages, R.string.channel_messages_desc, NotificationManager.IMPORTANCE_DEFAULT, ChannelGroup.CENTRE),
    MESSAGES_IMPORTANT("messages_important", R.string.channel_messages_important, R.string.channel_messages_important_desc, NotificationManager.IMPORTANCE_HIGH, ChannelGroup.CENTRE),
    /** „Тази седмица в Яворец“ — тих седмичен преглед: без звук и вибрация. */
    DIGEST("digest", R.string.channel_digest, R.string.channel_digest_desc, NotificationManager.IMPORTANCE_LOW, ChannelGroup.CENTRE),
    /** Празници и имени дни — едно известие сутринта в 8:00 ([DayNoticeWork]). */
    HOLIDAYS("holidays", R.string.channel_holidays, R.string.channel_holidays_desc, NotificationManager.IMPORTANCE_DEFAULT, ChannelGroup.CENTRE),
    /** Членският внос на читалището — най-много две напомняния през декември ([MemberDuesStep]). */
    MEMBER_DUES("member_dues", R.string.channel_member_dues, R.string.channel_member_dues_desc, NotificationManager.IMPORTANCE_DEFAULT, ChannelGroup.CENTRE),
    UPDATES("updates", R.string.channel_updates, R.string.channel_updates_desc, NotificationManager.IMPORTANCE_DEFAULT, ChannelGroup.APP),
    ;

    companion object {
        /** Тихият канал „Новини“ до версия 1.2.61. */
        const val QUIET_NEWS = "news"
        internal const val QUIET_NEWS_IMPORTANCE = NotificationManager.IMPORTANCE_LOW
    }
}

/**
 * ID-та на известията. Всеки вид има собствен, непрепокриващ се диапазон
 * (база + 13 бита от хеша), затова известие за срок не може да замени
 * известие за събитие или съобщение. ID-то служи и за requestCode на
 * PendingIntent-а, така че и той е уникален за вида.
 */
object NotificationIds {
    const val NEWS = 500
    /** Седмичният преглед „Тази седмица в Яворец“ — най-много един; следващият подменя предишния. */
    const val DIGEST = 510
    /** Напомнянето за членския внос — едно; второто (от 20 декември) подменя първото. */
    const val MEMBER_DUES = 520
    /** Празникът и/или именният ден — най-много едно; следващият ден подменя предишния. */
    const val DAY_NOTICE = 530
    /** „Читателската карта изтича“ — едно; второто (7 дни преди датата) подменя първото. */
    const val READER_CARD = 540
    /** Пробно известие от админ панела (само на „Тестово устройство“). */
    const val PUSH_TEST = 550
    const val UPDATE = 700
    /** Хода на изтеглянето на нова версия ([org.chyavorec.app.update.UpdateDownloadWorker]); резултатът е под [UPDATE]. */
    const val UPDATE_PROGRESS = 701
    private const val DUE_SOON_BASE = 10_000
    private const val OVERDUE_BASE = 20_000
    private const val EVENT_BASE = 30_000
    private const val MESSAGE_BASE = 40_000
    private const val RENEW_BASE = 50_000
    private const val WANT_TO_READ_BASE = 60_000
    private const val TOMORROW_BASE = 70_000
    private const val MASK = 0x1FFF
    /** Обобщението на групата известия за заемания ([Notifier.LOANS_GROUP]). */
    const val LOANS_SUMMARY = 600
    /** Краткото известие на бързата задача за удължаване (Android 8–11, [RenewActionWorker]). */
    const val RENEW_PROGRESS = 601

    fun dueSoon(loanId: String): Int = DUE_SOON_BASE + (loanId.hashCode() and MASK)
    fun overdue(loanId: String): Int = OVERDUE_BASE + (loanId.hashCode() and MASK)
    fun event(eventId: String): Int = EVENT_BASE + (eventId.hashCode() and MASK)
    fun message(messageId: String): Int = MESSAGE_BASE + (messageId.hashCode() and MASK)
    /** Отговорът на библиотеката на заявка за удължаване. */
    fun renew(loanId: String): Int = RENEW_BASE + (loanId.hashCode() and MASK)
    /** „Вече е на рафта“ — книга от „Искам да прочета“. */
    fun wantToRead(inv: Long): Int = WANT_TO_READ_BASE + (inv.hashCode() and MASK)
    /** „Утре: …“ — напомняне ден преди събитие на читалището. */
    fun tomorrow(eventId: String): Int = TOMORROW_BASE + (eventId.hashCode() and MASK)
}

object Notifier {
    const val EXTRA_DEEP_LINK = "deep_link"
    /** Групата на известията за заемания — при 2 и повече се показват под общо обобщение. */
    const val LOANS_GROUP = "org.chyavorec.loans"
    /** В известието: данни на влезлия читател (срок на заемане, лично съобщение) — махат се при изход. */
    private const val EXTRA_PERSONAL = "org.chyavorec.personal"

    fun createChannels(context: Context) {
        val nm = context.getSystemService(NotificationManager::class.java) ?: return
        val channels = Channel.entries.filter { it != Channel.UPDATES || org.chyavorec.app.BuildConfig.SELF_UPDATE }
        // Каналът от по-стара версия остава в групата, в която е (виж [ChannelGroup]).
        val quietNews = nm.getNotificationChannel(Channel.QUIET_NEWS)
        val groupIds = channels.associateWith { c ->
            val existing = nm.getNotificationChannel(c.id) ?: quietNews.takeIf { c == Channel.NEWS }
            existing?.group?.takeIf { it == c.group.legacyId } ?: c.group.id
        }
        // Групите — преди каналите и в реда на показване; празна група (без обновяване в Play) не се създава.
        nm.createNotificationChannelGroups(
            ChannelGroup.entries.flatMap { g -> channels.filter { it.group == g }.map { groupIds.getValue(it) }.distinct().map { it to g } }
                .map { (id, g) -> NotificationChannelGroup(id, context.getString(g.nameRes)) },
        )
        channels.forEach { c ->
            // Спрян или сведен до минимум от човека канал „Новини“ остава такъв и с новото ID.
            val importance = quietNews?.importance?.takeIf { c == Channel.NEWS && it < Channel.QUIET_NEWS_IMPORTANCE } ?: c.importance
            nm.createNotificationChannel(
                NotificationChannel(c.id, context.getString(c.nameRes), importance).apply {
                    description = context.getString(c.descRes)
                    group = groupIds.getValue(c)
                },
            )
        }
        if (quietNews != null) nm.deleteNotificationChannel(Channel.QUIET_NEWS)
    }

    fun canNotify(context: Context): Boolean =
        (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED) &&
            NotificationManagerCompat.from(context).areNotificationsEnabled()

    /**
     * Може ли да се види известие от поне един от [channels]: разрешени са и каналът не е спрян в системните настройки
     * (на Android това е най-лесният начин: задържане на известието). Липсващ канал тепърва ще се създаде.
     */
    fun canNotify(context: Context, vararg channels: Channel): Boolean {
        if (!canNotify(context)) return false
        val nm = NotificationManagerCompat.from(context)
        return channels.any { nm.getNotificationChannelCompat(it.id)?.importance != NotificationManagerCompat.IMPORTANCE_NONE }
    }

    /**
     * Показва известие. Текстът е кратък и НЕ съдържа лични данни извън заглавието на книгата
     * или личното съобщение. За скритите известия има публична версия с общ текст
     * ([lockScreenTitle]), но Android я показва на заключен екран само при системната настройка
     * „скриване на чувствителното съдържание“; при „цялото съдържание“ се вижда и заглавието.
     */
    fun show(
        context: Context,
        channel: Channel,
        id: Int,
        title: String,
        text: String,
        deepLink: String?,
        /** Лично съдържание (лично съобщение, списъкът „Искам да прочета“) — скрито на заключен екран (VISIBILITY_PRIVATE). */
        sensitive: Boolean = false,
        /** Данни на влезлия читател — махат се при изход ([cancelPersonal]); списъкът „Искам да прочета“ остава. */
        readerData: Boolean = sensitive,
        /** Общият текст на заключен екран за лично известие; `null` — според канала (срок / лично съобщение). */
        lockScreenTitle: String? = null,
        /** Бутони в известието (напр. „Удължи“ — [RenewActionReceiver]). */
        actions: List<NotificationCompat.Action> = emptyList(),
        /** Без звук и вибрация — напр. резултатът, който подменя вече показано известие. */
        silent: Boolean = false,
        /** Категорията за системата; известията за заемания по подразбиране са напомняния. */
        category: String? = if (channel == Channel.LOANS) NotificationCompat.CATEGORY_REMINDER else null,
        /** Снимката на новината/събитието ([RichNotifications.image]) — само в общите известия; иначе само текст. */
        image: Bitmap? = null,
        /** Текстът на разгънатото известие, ако е различен от кратката [text] (седмичният преглед). */
        bigText: String? = null,
        /**
         * Рисунка от самото приложение ([DayNoticeArt]) — нищо лично в нея, затова стои и в скрито
         * известие (публичната му версия за заключен екран е без картинка).
         */
        art: Bitmap? = null,
        /** След толкова (ms) системата маха известието — напр. в края на деня, за който е. */
        timeoutAfter: Long? = null,
    ) {
        if (!canNotify(context)) return
        // Каналите се създават във фон веднъж за версия (ChitalishteApp) — при много ранно
        // известие или изтрит от системата канал може още да ги няма.
        context.getSystemService(NotificationManager::class.java)?.let { nm ->
            if (nm.getNotificationChannel(channel.id) == null) createChannels(context)
        }
        val hidden = channel == Channel.LOANS || sensitive
        val personal = channel == Channel.LOANS || readerData
        // Връзката — само през собствения (неекспортиран) вход; виж LaunchIntents.linkOf.
        val intent = LaunchIntents.openLink(context, deepLink).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pending = PendingIntent.getActivity(
            context, id, intent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        // VISIBILITY_PRIVATE не скрива нищо само по себе си: при „скриване на чувствителното
        // съдържание“ Android показва тази версия (без нея — само името на приложението), а при
        // „цялото съдържание“ (често по подразбиране) — пълното известие. Приложението не може да го наложи.
        val publicVersion = if (hidden) {
            val generic = lockScreenTitle
                ?: context.getString(if (channel == Channel.LOANS) R.string.notif_public_loan else R.string.notif_public_message)
            NotificationCompat.Builder(context, channel.id)
                .setSmallIcon(R.drawable.ic_notification)
                .setColor(ContextCompat.getColor(context, R.color.brand_gold_dark))
                .setContentTitle(generic)
                .build()
        } else null
        // Снимка — никога в известие с данни на читателя (заемания, лични съобщения) или скрито съдържание.
        val picture = art ?: image?.takeIf { !hidden && !personal }
        val style = if (picture != null) {
            // Разгънато — голямата снимка и текстът (без малката снимка вдясно); свито — малката снимка.
            NotificationCompat.BigPictureStyle().bigPicture(picture).bigLargeIcon(null as Bitmap?).setSummaryText(text)
        } else {
            NotificationCompat.BigTextStyle().bigText(bigText ?: text)
        }
        val notification = NotificationCompat.Builder(context, channel.id)
            .setSmallIcon(R.drawable.ic_notification)
            .setColor(ContextCompat.getColor(context, R.color.brand_gold_dark))
            .setContentTitle(title)
            .setContentText(text)
            .setStyle(style)
            .apply { picture?.let { setLargeIcon(it) } }
            .setContentIntent(pending)
            .setAutoCancel(true)
            // Съобщенията: повторно показване със същото ID (напр. две проверки една след друга)
            // само подменя известието — без втори звук/вибрация.
            .setOnlyAlertOnce(channel == Channel.MESSAGES || channel == Channel.MESSAGES_IMPORTANT)
            // Заглавията на книги и личните съобщения — чувствително съдържание (вместо тях — publicVersion).
            .setVisibility(if (hidden) NotificationCompat.VISIBILITY_PRIVATE else NotificationCompat.VISIBILITY_PUBLIC)
            .apply { publicVersion?.let { setPublicVersion(it) } }
            // По този белег известията на читателя се махат при изход ([cancelPersonal]).
            .apply { if (personal) addExtras(android.os.Bundle().apply { putBoolean(EXTRA_PERSONAL, true) }) }
            .apply { category?.let { setCategory(it) } }
            .apply { actions.forEach { addAction(it) } }
            .apply { if (silent) setSilent(true) }
            .apply { timeoutAfter?.let { setTimeoutAfter(it) } }
            // Няколко книги за връщане — една група с обобщение, а не отделни редове в лентата.
            .apply { if (channel == Channel.LOANS) setGroup(LOANS_GROUP) }
            .build()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) return
        runCatching { NotificationManagerCompat.from(context).notify(id, notification) }
        if (channel == Channel.LOANS) runCatching { updateLoansSummary(context) }
    }

    /**
     * Обобщението на групата [LOANS_GROUP] — при 2 и повече показани известия за заемания.
     * Само общ текст (без заглавия) и без собствен звук: алармират самите известия. Не се
     * маха при по-малко: отмяната на обобщение маха и известията под него.
     */
    private fun updateLoansSummary(context: Context) {
        val nm = context.getSystemService(NotificationManager::class.java) ?: return
        val children = nm.activeNotifications.count { it.id != NotificationIds.LOANS_SUMMARY && it.notification.group == LOANS_GROUP }
        if (children < 2) return
        val intent = LaunchIntents.openLink(context, "my/loans").apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pending = PendingIntent.getActivity(
            context, NotificationIds.LOANS_SUMMARY, intent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        val summary = NotificationCompat.Builder(context, Channel.LOANS.id)
            .setSmallIcon(R.drawable.ic_notification)
            .setColor(ContextCompat.getColor(context, R.color.brand_gold_dark))
            .setContentTitle(context.getString(R.string.notif_loans_summary))
            .setContentIntent(pending)
            .setAutoCancel(true)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setGroup(LOANS_GROUP)
            .setGroupSummary(true)
            .setGroupAlertBehavior(NotificationCompat.GROUP_ALERT_CHILDREN)
            .setOnlyAlertOnce(true)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .addExtras(android.os.Bundle().apply { putBoolean(EXTRA_PERSONAL, true) })
            .build()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) return
        NotificationManagerCompat.from(context).notify(NotificationIds.LOANS_SUMMARY, summary)
    }

    /**
     * При изход (или смяна на читателя): премахва показаните известия с данни на читателя —
     * за заемания (каналът LOANS) и личните съобщения от библиотеката. Общите (новини,
     * събития, съобщения от сайта, обновяване) и „вече е на рафта“ (списъкът „Искам да
     * прочета“ е на устройството и остава след изход) остават.
     */
    fun cancelPersonal(context: Context) {
        val nm = context.getSystemService(NotificationManager::class.java) ?: return
        runCatching {
            nm.activeNotifications.filter { isPersonal(it.notification) }.forEach { nm.cancel(it.tag, it.id) }
        }
    }

    /** Личните съобщения отпреди белега [EXTRA_PERSONAL] се познават по скритото съдържание (VISIBILITY_PRIVATE). */
    internal fun isPersonal(n: Notification): Boolean =
        n.channelId == Channel.LOANS.id ||
            n.extras?.getBoolean(EXTRA_PERSONAL) == true ||
            (n.channelId in MESSAGE_CHANNELS && n.visibility == Notification.VISIBILITY_PRIVATE)

    private val MESSAGE_CHANNELS = setOf(Channel.MESSAGES.id, Channel.MESSAGES_IMPORTANT.id)
}
