package org.chyavorec.app.ui.screens.gallery

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import org.chyavorec.domain.model.GalleryAlbum

/**
 * Адреси на снимки с отметка за времето ѝ, валидна най-много [ttlMs]. С нея се помнят:
 * - [PhotoMisses] — снимките, за които сайтът е отговорил окончателно „няма я“ (HTTP 404/410,
 *   [PhotoFailure.Missing]) — по адреса на миниатюрата. Такава снимка не се показва в мрежата
 *   на албума, не се брои (и на корицата в галерията) и не се прелиства в прегледа; албум без
 *   нито една снимка изчезва от галерията. Пази се ден: ако сайтът върне снимката, тя се
 *   появява сама след деня — пропускът не е завинаги. Грешка на връзката (без мрежа, timeout,
 *   5xx) НЕ е пропуск — там плочката е с „Опитай отново“;
 * - [PhotoChecks] — снимките, които проверката ([PhotoProbe]) е намерила на сайта: не се питат
 *   отново цяла седмица (сайтът е малък — без излишни заявки).
 *
 * И двата списъка се пазят и на диска ([PhotoMissStore]) — след смърт на процеса броят на
 * корицата, на албума и „x / n“ в прегледа са същите. Записите са най-много [maxEntries]
 * (при препълване отпадат най-старите).
 */
internal class TimedUrlSet(
    private val ttlMs: Long = DAY_MS,
    private val maxEntries: Int = MAX_ENTRIES,
    private val now: () -> Long = System::currentTimeMillis,
) {
    /** Записът на диска ([PhotoMissStore]); `null` — само в паметта (тестове, преди зареждането). */
    interface Persistence {
        fun put(url: String, at: Long)
        fun remove(url: String)
    }

    @Volatile var persistence: Persistence? = null

    private val _marks = MutableStateFlow<Map<String, Long>>(emptyMap())
    /** Адрес → кога е отбелязан (за наблюдение от композицията). */
    val marks: StateFlow<Map<String, Long>> = _marks.asStateFlow()

    /** Отбелязва адреса; повторението (още валидно) не сменя нищо, остарелите се махат. */
    fun record(url: String?) {
        if (url.isNullOrBlank()) return
        val t = now()
        var added = false
        _marks.update { m ->
            added = false
            if (m[url]?.let { fresh(it, t) } == true) m
            else {
                added = true
                bounded(m.filterValues { fresh(it, t) } + (url to t))
            }
        }
        if (added) persistence?.put(url, t)
    }

    /** Маха отметката (напр. снимка, отбелязана като налична, а сайтът вече казва „няма я“). */
    fun forget(url: String?) {
        if (url.isNullOrBlank()) return
        var removed = false
        _marks.update { m -> removed = url in m; if (removed) m - url else m }
        if (removed) persistence?.remove(url)
    }

    /** Отбелязан ли е [url] в момента (без изтеклите). */
    fun isActive(url: String): Boolean = _marks.value[url]?.let { fresh(it, now()) } == true

    /** Отбелязаните в момента (без изтеклите). */
    fun active(): Set<String> = activeIn(_marks.value)

    /** Отбелязаните от [snapshot] към този момент. */
    fun activeIn(snapshot: Map<String, Long>): Set<String> {
        val t = now()
        return snapshot.filterValues { fresh(it, t) }.keys
    }

    /**
     * Прибавя записаното на диска [saved] към отбелязаното в паметта (то е по-ново и остава);
     * изтеклите и излишните отпадат. Връща какво трябва да остане на диска.
     */
    fun restore(saved: Map<String, Long>): Map<String, Long> {
        val t = now()
        var result: Map<String, Long> = emptyMap()
        _marks.update { m ->
            val merged = saved.filterValues { fresh(it, t) } + m.filterValues { fresh(it, t) }
            bounded(merged).also { result = it }
        }
        return result
    }

    /** Забравя всичко (тестове). */
    fun clear() {
        _marks.value = emptyMap()
    }

    private fun bounded(m: Map<String, Long>): Map<String, Long> =
        if (m.size <= maxEntries) m
        else m.entries.sortedByDescending { it.value }.take(maxEntries).associate { it.key to it.value }

    // Върнат назад часовник не удължава отметката над срока.
    private fun fresh(at: Long, t: Long): Boolean = t - at in 0..ttlMs

    companion object {
        const val DAY_MS = 24L * 60 * 60 * 1000
        const val WEEK_MS = 7 * DAY_MS
        /** Горна граница на записите (галерията на сайта е няколкостотин снимки). */
        const val MAX_ENTRIES = 2_000
    }
}

/** Липсващите на сайта снимки — общи за процеса (галерията, албумът, прегледът и проверката). */
internal val PhotoMisses = TimedUrlSet(ttlMs = TimedUrlSet.DAY_MS)

/** Снимките, които проверката е намерила на сайта — не се питат отново седмица. */
internal val PhotoChecks = TimedUrlSet(ttlMs = TimedUrlSet.WEEK_MS)

/** Записва снимка, която сайтът няма (и маха отметката „налична“ — следващата проверка я пита пак). */
internal fun recordMissingPhoto(url: String?) {
    PhotoMisses.record(url)
    PhotoChecks.forget(url)
}

/**
 * Албумите без липсващите на сайта снимки ([missing] — адреси на миниатюри); албум, в който
 * не остава нищо, отпада. Без пропуски — същият списък (без копиране).
 */
internal fun List<GalleryAlbum>.withoutMissing(missing: Set<String>): List<GalleryAlbum> {
    if (missing.isEmpty()) return this
    return mapNotNull { album ->
        val photos = album.photos.filterNot { it.thumbUrl in missing }
        when {
            photos.isEmpty() -> null
            photos.size == album.photos.size -> album
            else -> album.copy(photos = photos)
        }
    }
}

/** Липсващите снимки за композицията — прекомпозира, щом плочка или проверката открие нова. */
@Composable
internal fun rememberMissingPhotos(): Set<String> {
    val misses by PhotoMisses.marks.collectAsStateWithLifecycle()
    return remember(misses) { PhotoMisses.activeIn(misses) }
}
