package org.chyavorec.app.ui.navigation

import android.annotation.SuppressLint
import android.net.Uri
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.SavedStateHandle
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavController
import androidx.navigation.NavGraph.Companion.findStartDestination

/**
 * Смяна на раздел от долната лента: подстекът на напуснатия раздел се запазва, а този
 * на избрания — възстановява (както е бил оставен).
 */
fun NavController.navigateTab(route: String) = navigate(route) {
    popUpTo(graph.findStartDestination().id) { saveState = true }
    launchSingleTop = true
    restoreState = true
}

/**
 * Дали докосване може да навигира (като dropUnlessResumed, но за екрана най-отгоре): [top] —
 * състоянието на текущия екран, [host] — на активността. Докато тече преход, текущият екран е
 * само STARTED — вторият тап по ред или второто „Назад“ (по излизащия екран) се пренебрегва,
 * вместо да отвори втори екран или да махне и екрана отдолу. Активността не е на преден план
 * (резултат от друга активност, системен диалог) — навигира: тогава не е двоен тап.
 */
fun navigationSettled(top: Lifecycle.State?, host: Lifecycle.State): Boolean =
    top == null || top.isAtLeast(Lifecycle.State.RESUMED) || !host.isAtLeast(Lifecycle.State.RESUMED)

/**
 * Връзка от известие, пряк път или адрес от сайта: разделът отдолу, но БЕЗ стария му
 * подстек, после екраните над него — всеки веднъж. Иначе, ако разделът е оставен напр. на
 * „Заеми“, известие за заемите би дало НАЧАЛО › МОЕТО › ЗАЕМИ › ЗАЕМИ, а новина при
 * отворена друга статия — НОВИНИ › А › Б (и „Назад“ — към нещо, което не е избирано).
 *
 * Разделът се отваря чрез [navigateTab] (запазеното му състояние се „изразходва“ и не
 * изскача по-късно при смяна на раздела), а подстекът му веднага се маха без запазване.
 * Подстекът на раздела, от който се идва, се запазва както при обикновена смяна.
 */
fun NavController.openLinkTarget(target: LinkTarget.Screen, twoPane: Boolean = false) {
    navigateTab(target.tab)
    popBackStack(target.tab, inclusive = false, saveState = false)
    target.segment?.let { requestSegment(target.tab, it) }
    // Без избрания отпреди детайл (както и без стария подстек).
    requestDetail(target.tab, null)
    // Таблет: последният екран (книга, статия) — отдясно на списъка под него, не върху него.
    val host = target.stack.getOrNull(target.stack.lastIndex - 1) ?: target.tab
    val detail = target.stack.lastOrNull()?.takeIf { twoPane && ListDetail.accepts(host, it) }
    (if (detail != null) target.stack.dropLast(1) else target.stack).forEach { navigate(it) { launchSingleTop = true } }
    detail?.let { requestDetail(host, it) }
}

/**
 * Връзка от съдържанието на сайта към native екран: екраните ѝ — над текущия („Назад“ се
 * връща към страницата с връзката); раздел без екрани над него (`/events`, `/news`,
 * каталогът) — като от известие ([openLinkTarget]): без стария подстек на раздела и на
 * искания сегмент. Иначе [navigateTab] би възстановил напр. оставена отворена статия.
 */
fun NavController.openSiteLink(target: LinkTarget.Screen) {
    if (target.stack.isEmpty()) openLinkTarget(target) else target.stack.forEach { navigate(it) }
}

/** Ключът в SavedStateHandle на раздела, под който връзката оставя искания сегмент. */
const val SEGMENT_KEY = "segment"

/**
 * Раздел със сегменти („Новини | Календар“) да покаже [segment]. Искането се оставя в
 * състоянието на самия раздел (не в глобален обект) — разделът го взима и изчиства, както
 * при първа композиция, така и ако вече е отворен. Разделът трябва да е в стека.
 */
fun NavController.requestSegment(tab: String, segment: String) {
    runCatching { getBackStackEntry(tab).savedStateHandle[SEGMENT_KEY] = segment }
}

/** Ключът в SavedStateHandle на списъка, под който е маршрутът на детайла до него (виж [ListDetail]). */
const val DETAIL_KEY = "detail"

/**
 * Списък и детайл един до друг (таблет, хоризонтално): кои екрани списъкът показва отдясно,
 * вместо върху себе си. На телефон (и на тесен прозорец) — отделни екрани, както досега.
 */
object ListDetail {
    /** Дали списъкът [host] (маршрутът на дестинацията) показва [route] до себе си. */
    fun accepts(host: String?, route: String): Boolean = when (host) {
        Routes.CATALOG, Routes.WANT_TO_READ -> route.startsWith("book/")
        Routes.NEWS -> route.startsWith("article/")
        // „Още“ и „Моето“: разделите им (плочките) — отдясно; по-дълбоките екрани — на цял екран.
        Routes.MORE -> route in MoreSections || route.startsWith("page?")
        // Книга от раздел на „Моето“ („Искам да прочета“, заетите) — в панела над него („Назад“ се връща).
        Routes.MY -> route in MySections || route.startsWith("book/")
        else -> false
    }

    private val MoreSections = setOf(
        Routes.MESSAGES, Routes.ACTIVITIES, Routes.ABOUT_CHITALISHTE, Routes.GALLERY, Routes.DOCUMENTS, Routes.CONTACTS,
        Routes.EMBROIDERY, Routes.NEWSPAPER, Routes.TIMELINE, Routes.QUIZ, Routes.SETTINGS, Routes.PRIVACY, Routes.ABOUT, Routes.YAVORA,
    )

    private val MySections = setOf(Routes.CARD, Routes.LOANS, Routes.WANT_TO_READ, Routes.HISTORY, Routes.MEMBERSHIP, Routes.PROFILE, Routes.NOTIFICATIONS)
}

/** Списъкът [host] да покаже [route] отдясно (`null` — без детайл). Списъкът трябва да е в стека. */
fun NavController.requestDetail(host: String, route: String?) {
    runCatching { getBackStackEntry(host).savedStateHandle.showDetail(route) }
}

/**
 * Ключът в SavedStateHandle на списъка: екраните под показания детайл (отворени с връзка от
 * самия детайл, напр. „Настройки“ › „Поверителност“) — „Назад“ се връща към тях, не затваря панела.
 */
const val DETAIL_STACK_KEY = "detailStack"

/** Временен знак (по време на едно извикване): навигацията идва от детайла, не от списъка (виж [openDetail]). */
const val FROM_DETAIL_KEY = "fromDetail"

/** Най-много толкова екрана под детайла — по-старите отпадат. */
private const val DETAIL_STACK_MAX = 8

/** Екраните под показания детайл (най-долният — първи). */
fun SavedStateHandle.detailStack(): List<String> = get<List<String>>(DETAIL_STACK_KEY).orEmpty()

/** Детайлът отдясно — [route] наново (избор от списъка, връзка отвън): без екраните под стария. */
fun SavedStateHandle.showDetail(route: String?) {
    this[DETAIL_STACK_KEY] = ArrayList<String>()
    this[DETAIL_KEY] = route
}

/**
 * Връзка от показания детайл към друг екран на панела: над него — „Назад“ се връща. Екран,
 * който вече е отдолу, не се повтаря: връзката се връща до него.
 */
fun SavedStateHandle.pushDetail(route: String) {
    val current = get<String>(DETAIL_KEY) ?: return showDetail(route)
    if (current == route) return
    val stack = detailStack()
    val at = stack.indexOf(route)
    this[DETAIL_STACK_KEY] = ArrayList(if (at >= 0) stack.take(at) else (stack + current).takeLast(DETAIL_STACK_MAX))
    this[DETAIL_KEY] = route
}

/** „Назад“ в панела: предишният екран, а без такъв — панелът се затваря. */
fun SavedStateHandle.popDetail() {
    val stack = detailStack()
    this[DETAIL_STACK_KEY] = ArrayList(stack.dropLast(1))
    this[DETAIL_KEY] = stack.lastOrNull()
}

/** Отдясно на списъка: от детайла ([FROM_DETAIL_KEY]) — над него ([pushDetail]), иначе — наново ([showDetail]). */
fun SavedStateHandle.openDetail(route: String) {
    if (get<Boolean>(FROM_DETAIL_KEY) == true) pushDetail(route) else showDetail(route)
}

/** Маршрутът на книга или статия на цял екран, както го познава панелът ([ListDetail]); друг екран — `null`. */
private fun NavBackStackEntry.detailRoute(): String? {
    val args = arguments ?: return null
    return when (destination.route) {
        Routes.BOOK -> {
            val inv = args.getLong("inv", 0L).takeIf { it > 0L } ?: args.getString("inv")?.toLongOrNull() ?: return null
            Routes.book(inv, args.getBoolean("personal", false))
        }
        Routes.ARTICLE -> args.getString("id")?.let { Routes.article(it) }
        else -> null
    }
}

/**
 * Прозорецът стана широк (завъртане, разгънат телефон), а най-отгоре е книга или статия на цял екран
 * над списъка си: отива отдясно на списъка — заедно с книгите под нея (книга, отворена от друга
 * книга), за да води „Назад“ към тях, както преди. Обратното на прибирането в [ListDetailPane]
 * (org.chyavorec.app.ui.components). `false` — отдолу няма списък, който ги показва до себе си.
 */
@SuppressLint("RestrictedApi") // currentBackStack: само четене; previousBackStackEntry дава едва един екран надолу.
fun NavController.moveDetailIntoPane(): Boolean {
    val entries = currentBackStack.value
    val details = entries.reversed().map { it.detailRoute() }.takeWhile { it != null }.filterNotNull().reversed()
    if (details.isEmpty()) return false
    val host = entries.getOrNull(entries.lastIndex - details.size) ?: return false
    val list = host.destination.route ?: return false
    if (details.any { !ListDetail.accepts(list, it) }) return false
    host.savedStateHandle.showDetail(null)
    details.forEach(host.savedStateHandle::pushDetail)
    return popBackStack(list, inclusive = false)
}

/**
 * Аргументът на маршрута, какъвто е бил подаден: навигацията вече го е декодирала. Второ декодиране разваля „100%“ в
 * заглавие и прави „%20“ в адрес на интервал (такъв адрес проверката за доверени връзки отказва).
 */
internal fun NavBackStackEntry.arg(name: String): String = arguments?.getString(name).orEmpty()
