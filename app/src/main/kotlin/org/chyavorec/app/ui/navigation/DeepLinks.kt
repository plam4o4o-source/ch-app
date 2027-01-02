package org.chyavorec.app.ui.navigation

import android.net.Uri
import org.chyavorec.core.ScanCodes
import org.chyavorec.core.ScanTarget
import org.chyavorec.core.TrustedLinks
import java.time.LocalDate

/** Къде води една връзка — от известие, пряк път на иконата или адрес от сайта. */
sealed interface LinkTarget {
    /**
     * [tab] — разделът от долната лента под екрана (за да води „Назад“ към него, а не
     * извън приложението); [stack] — екраните над раздела (празно — самият раздел);
     * [segment] — сегментът вътре в раздела (напр. [Routes.SEGMENT_CALENDAR] в „Новини“).
     */
    data class Screen(val tab: String, val stack: List<String> = emptyList(), val segment: String? = null) : LinkTarget

    /**
     * Денят от известието за празник/имен ден — лист над текущия екран (без навигация): празникът и
     * всички имена или, при [greeting], направо редакторът на честитката за [date].
     */
    data class Day(val date: LocalDate, val greeting: Boolean = false) : LinkTarget {
        /** Известието е от последните дни: до седмица назад и ден напред (друга часова зона). */
        fun isCurrent(today: LocalDate): Boolean = !date.isBefore(today.minusDays(7)) && !date.isAfter(today.plusDays(1))
    }

    /** Диалогът за нова версия (без навигация). */
    data object UpdatePrompt : LinkTarget
}

/**
 * Вътрешните връзки на приложението. Известията носят в extra „deep_link“ (а преките
 * пътища — в `chyavorec://app/<връзка>`) низ от вида:
 * - `article/<id>` — новина по идентификатора ѝ от news.json (или по публичния ѝ адрес);
 * - `event/<id>` — събитие по идентификатора му от index.json;
 * - `message/<id>` — съобщенията, превъртени до това съобщение;
 * - `book/<инв. №>` — книга от „Искам да прочета“ (над списъка, отворена като лична);
 * - `catalog/book/<инв. №>` — книга от публичния каталог (над каталога; динамичният пряк път);
 * - `book-of-the-day/<инв. №>` — същата книга, но от уиджета „Книга на деня“ (само от него);
 * - `day/<ГГГГ-ММ-ДД>` и `day/<ГГГГ-ММ-ДД>/greeting` — листът за деня и честитката му (само от известието);
 * - `home`, `events`, `messages`, `catalog`, `scan`, `login`, `my`, `my/loans`, `my/card`, `my/history`,
 *   `my/membership`, `my/want-to-read`, `update`;
 * - `https://chyavorec.org/...` — адрес от сайта (App Links), виж [forUrl].
 * Идентификаторите се кодират ([Uri.encode]), както в [Routes].
 */
object DeepLinks {
    /** „Начало“, от началото си — само от общия ред на събраните от системата известия ([LaunchIntents.isNoticeGroup]). */
    const val HOME = "home"
    const val EVENTS = "events"
    const val MESSAGES = "messages"
    const val UPDATE = "update"
    /** Разделът „Моето“ (поканата в уиджета „Моята карта“ — входът и картите са там). */
    const val MY = "my"
    const val WANT_TO_READ = "my/want-to-read"
    /** „Членство в библиотеката“ — до кога е валидна читателската карта и как се подновява (напомнянето, че изтича). */
    const val MEMBERSHIP = "my/membership"
    /** Електронната членска карта на читалището и „Членски внос“ (напомнянето през декември). */
    const val MEMBER_CARD = "my/member-card"
    const val MEMBER_DUES = "my/member-dues"
    /** „Проверка на членска карта“ (служители). */
    const val MEMBER_VERIFY = "my/member-verify"
    /** „Извези шевица“ — само за закачен пряк път ([LaunchIntents.ACTION_PIN]). */
    const val EMBROIDERY = "embroidery"
    /** „Дари спомен“ — снимки, споделени към приложението от галерията (виж DonateIntake). */
    const val DONATE = "donate"

    private const val ARTICLE_PREFIX = "article/"
    private const val EVENT_PREFIX = "event/"
    private const val MESSAGE_PREFIX = "message/"
    private const val BOOK_PREFIX = "book/"
    private const val CATALOG_BOOK_PREFIX = "catalog/book/"
    private const val BOOK_OF_THE_DAY_PREFIX = "book-of-the-day/"

    /** Само цяла ISO дата — нищо друго не минава. */
    private val DAY = Regex("day/([0-9]{4}-[0-9]{2}-[0-9]{2})(/greeting)?")

    /** Страницата на електронния каталог на сайта (App Link към раздела „Каталог“). */
    private const val CATALOG_PATH = "/elektronen-katalog"

    /** Страницата „За нас“ на сайта (екранът „За читалището“). */
    private const val ABOUT_PATH = "/about"

    /** Страницата „Членство“ на сайта (формата „Стани член“). */
    private const val JOIN_PATH = "/chlenstvo"

    fun article(id: String) = ARTICLE_PREFIX + Uri.encode(id)
    fun event(id: String) = EVENT_PREFIX + Uri.encode(id)
    fun message(id: String) = MESSAGE_PREFIX + Uri.encode(id)
    fun book(inv: Long) = BOOK_PREFIX + inv
    fun catalogBook(inv: Long) = CATALOG_BOOK_PREFIX + inv
    fun bookOfTheDay(inv: Long) = BOOK_OF_THE_DAY_PREFIX + inv

    /** Инвентарният номер от връзка на уиджета „Книга на деня“ или `null`. */
    fun bookOfTheDayInv(link: String): Long? =
        if (link.startsWith(BOOK_OF_THE_DAY_PREFIX)) link.removePrefix(BOOK_OF_THE_DAY_PREFIX).toLongOrNull()?.takeIf { it > 0 } else null
    fun day(date: LocalDate) = "day/$date"
    fun dayGreeting(date: LocalDate) = "day/$date/greeting"

    /** Денят от връзката или `null` — не е такава връзка или датата е невъзможна. */
    fun dayOf(link: String): LinkTarget.Day? {
        val m = DAY.matchEntire(link) ?: return null
        val date = runCatching { LocalDate.parse(m.groupValues[1]) }.getOrNull() ?: return null
        return LinkTarget.Day(date, greeting = m.groupValues[2].isNotEmpty())
    }

    /**
     * Публичният адрес на книга — същият, който споделя каталогът на сайта
     * (`/elektronen-katalog#zapis=<инв. №>`). В браузър отваря книгата в сайта, а на
     * телефон с приложението — екрана на книгата (App Link, виж [forUrl]).
     */
    fun bookUrl(siteBaseUrl: String, inv: Long) = siteBaseUrl.trimEnd('/') + CATALOG_PATH + "#zapis=" + inv

    /** Целта на връзката [link] или `null` — непозната връзка (пренебрегва се, без срив). */
    fun target(link: String, siteBaseUrl: String): LinkTarget? {
        if (link.startsWith("https://", ignoreCase = true) || link.startsWith("http://", ignoreCase = true)) {
            return forUrl(link, siteBaseUrl)
        }
        return when {
            link == "login" -> LinkTarget.Screen(Routes.MY, listOf(Routes.LOGIN))
            link == HOME -> LinkTarget.Screen(Routes.HOME)
            link == MY -> LinkTarget.Screen(Routes.MY)
            link == "my/loans" -> LinkTarget.Screen(Routes.MY, listOf(Routes.LOANS))
            link == "my/card" -> LinkTarget.Screen(Routes.MY, listOf(Routes.CARD))
            link == MEMBERSHIP -> LinkTarget.Screen(Routes.MY, listOf(Routes.MEMBERSHIP))
            link == MEMBER_CARD -> LinkTarget.Screen(Routes.MY, listOf(Routes.MEMBER_CARD))
            // Напомнянето за вноса: „Членски внос“ над картата („Назад“ — към нея, там е и входът).
            link == MEMBER_DUES -> LinkTarget.Screen(Routes.MY, listOf(Routes.MEMBER_CARD, Routes.MEMBER_DUES))
            link == MEMBER_VERIFY -> LinkTarget.Screen(Routes.MY, listOf(Routes.MEMBER_VERIFY))
            link == "my/history" -> LinkTarget.Screen(Routes.MY, listOf(Routes.HISTORY))
            link == WANT_TO_READ -> LinkTarget.Screen(Routes.MY, listOf(Routes.WANT_TO_READ))
            link == "catalog" -> LinkTarget.Screen(Routes.CATALOG)
            link == EMBROIDERY -> LinkTarget.Screen(Routes.MORE, listOf(Routes.EMBROIDERY))
            link == DONATE -> LinkTarget.Screen(Routes.MORE, listOf(Routes.DONATE))
            link == "scan" -> LinkTarget.Screen(Routes.CATALOG, listOf(Routes.SCAN))
            // Книга от публичния каталог (не лична) — над каталога, както App Link-ът към нея.
            link.startsWith(CATALOG_BOOK_PREFIX) -> link.removePrefix(CATALOG_BOOK_PREFIX).toLongOrNull()?.takeIf { it > 0 }
                ?.let { LinkTarget.Screen(Routes.CATALOG, listOf(Routes.book(it))) }
                ?: LinkTarget.Screen(Routes.CATALOG)
            // Книгата на деня от уиджета — същата страница, над каталога.
            link.startsWith(BOOK_OF_THE_DAY_PREFIX) ->
                LinkTarget.Screen(Routes.CATALOG, listOfNotNull(bookOfTheDayInv(link)?.let { Routes.book(it) }))
            link == EVENTS -> eventsTab()
            link == MESSAGES -> LinkTarget.Screen(Routes.HOME, listOf(Routes.MESSAGES))
            link == UPDATE -> LinkTarget.UpdatePrompt
            link.startsWith("day/") -> dayOf(link)
            // Под новината — „Новини и събития“ на сегмента „Новини“ („Назад“ води към списъка).
            link.startsWith(ARTICLE_PREFIX) -> idOf(link, ARTICLE_PREFIX)
                ?.let { newsTab(listOf(Routes.article(it))) }
                ?: newsTab()
            // Под събитието — „Новини и събития“ на сегмента „Календар“.
            link.startsWith(EVENT_PREFIX) -> idOf(link, EVENT_PREFIX)
                ?.let { eventsTab(listOf(Routes.event(it))) }
                ?: eventsTab()
            link.startsWith(MESSAGE_PREFIX) -> idOf(link, MESSAGE_PREFIX)
                ?.let { LinkTarget.Screen(Routes.HOME, listOf(Routes.message(it))) }
                ?: LinkTarget.Screen(Routes.HOME, listOf(Routes.MESSAGES))
            // Известието „вече е на рафта“: книгата над „Искам да прочета“ („Назад“ води до списъка).
            link.startsWith(BOOK_PREFIX) -> link.removePrefix(BOOK_PREFIX).toLongOrNull()
                ?.let { LinkTarget.Screen(Routes.MY, listOf(Routes.WANT_TO_READ, Routes.book(it, personal = true))) }
                ?: LinkTarget.Screen(Routes.MY, listOf(Routes.WANT_TO_READ))
            // Известия от по-стари версии („news/<хеш>“) — разделът „Новини“.
            link == "news" || link.startsWith("news/") -> newsTab()
            else -> null
        }
    }

    /** Събитията — разделът „Новини и събития“ със сегмента „Календар“ (и [stack] над него). */
    fun eventsTab(stack: List<String> = emptyList()) = LinkTarget.Screen(Routes.NEWS, stack, Routes.SEGMENT_CALENDAR)

    /** Новините — същият раздел, но със сегмента „Новини“ (и [stack] над него). */
    fun newsTab(stack: List<String> = emptyList()) = LinkTarget.Screen(Routes.NEWS, stack, Routes.SEGMENT_NEWS)

    private fun idOf(link: String, prefix: String): String? =
        Uri.decode(link.removePrefix(prefix)).takeIf { it.isNotBlank() }

    /**
     * Адрес от сайта → native екран; `null` — файл, външен или непознат адрес (отваря се в
     * браузъра). Пътищата, заявени като App Links в AndroidManifest.xml, трябва всички да
     * водят до екран тук (проверява го DeepLinksTest).
     */
    fun forUrl(url: String, siteBaseUrl: String): LinkTarget.Screen? {
        // Само строго разчетен https адрес от сайта (TrustedLinks) — иначе браузърът.
        val link = TrustedLinks.siteLink(url, siteBaseUrl) ?: return null
        val path = link.path.trimEnd('/').ifEmpty { "/" }
        if (path.substringAfterLast('/').contains('.')) return null
        return when {
            path == "/" -> LinkTarget.Screen(Routes.HOME)
            // Връзка към книга (`#zapis=`/`?inv=`) — книгата над каталога; иначе самият каталог.
            path == CATALOG_PATH -> (ScanCodes.resolve(url, siteBaseUrl) as? ScanTarget.Inventory)
                ?.let { LinkTarget.Screen(Routes.CATALOG, listOf(Routes.book(it.inv))) }
                ?: LinkTarget.Screen(Routes.CATALOG)
            path == "/news" -> newsTab()
            // По публичния адрес без заявка/котва (така е и в кеша на новините).
            path.startsWith("/news/") -> newsTab(listOf(Routes.article(siteBaseUrl.trimEnd('/') + path)))
            path == "/events" -> eventsTab()
            path == "/kontakti" -> LinkTarget.Screen(Routes.HOME, listOf(Routes.CONTACTS))
            path == "/load" || path == "/istoricheski-publikacii" -> LinkTarget.Screen(Routes.MORE, listOf(Routes.DOCUMENTS))
            path == "/policy" -> LinkTarget.Screen(Routes.MORE, listOf(Routes.PRIVACY))
            // „За нас“ — разказът „За читалището“ (историята, групите, проектите в една страница).
            path == ABOUT_PATH -> LinkTarget.Screen(Routes.MORE, listOf(Routes.ABOUT_CHITALISHTE))
            // Заявлението за членство — формата в приложението (изпраща през същата функция на сайта).
            path == JOIN_PATH -> LinkTarget.Screen(Routes.MORE, listOf(Routes.JOIN))
            // Страницата се зарежда от адреса на сайта (произходът е от конфигурацията, не от връзката).
            path.count { it == '/' } == 1 -> TrustedLinks.canonicalSiteUrl(url, siteBaseUrl)
                ?.let { LinkTarget.Screen(Routes.MORE, listOf(Routes.page(it, ""))) }
            else -> null
        }
    }
}
