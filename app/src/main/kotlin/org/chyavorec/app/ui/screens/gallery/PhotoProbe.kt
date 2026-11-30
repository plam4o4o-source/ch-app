package org.chyavorec.app.ui.screens.gallery

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.chyavorec.app.ui.LocalAppContainer
import org.chyavorec.core.TrustedLinks
import org.chyavorec.domain.model.GalleryAlbum
import java.util.concurrent.TimeUnit

/** Какво каза сайтът за една снимка при проверката. */
internal enum class PhotoCheck {
    /** 404/410 — снимката я няма. */
    Missing,
    /** 2xx — има я. */
    Present,
    /** Без връзка, timeout, 5xx, 429… — не се знае; проверката спира до следващото отваряне. */
    Unknown,
}

/**
 * Тиха проверка на снимките в албумите — HEAD заявки (без тялото на снимката), за да са
 * верни броят на корицата и на албума, преди плочките да се заредят. Внимателно към малкия
 * сайт: най-много [parallel] заявки едновременно, всяка снимка — веднъж (липсващите се помнят
 * ден в [PhotoMisses], наличните — седмица в [PhotoChecks]), а при първия неясен отговор (без
 * връзка, претоварване) проверката спира. Започва само докато галерията/албумът е отворен
 * ([request]), но не се прекъсва при отваряне на албум или снимка.
 */
internal class PhotoProbe(
    private val scope: CoroutineScope,
    private val head: suspend (String) -> PhotoCheck,
    private val misses: TimedUrlSet = PhotoMisses,
    private val checks: TimedUrlSet = PhotoChecks,
    private val parallel: Int = 2,
    private val probeable: (String) -> Boolean = { isSiteHttps(it) },
) {
    private val lock = Any()
    private val queue = ArrayDeque<String>()
    private val queued = HashSet<String>()
    private var workers = 0

    /** Колко адреса чакат или се проверяват (тестове). */
    val pending: Int get() = synchronized(lock) { queued.size }

    /**
     * Добавя за проверка непроверените от [urls] — по реда им; с [first] — пред чакащите
     * (отвореният албум преди останалите).
     */
    fun request(urls: List<String>, first: Boolean = false) {
        val fresh = urls.filter { needsCheck(it) }.distinct()
        if (fresh.isEmpty()) return
        synchronized(lock) {
            if (first) {
                for (url in fresh.asReversed()) {
                    if (!queued.add(url)) { if (!queue.remove(url)) continue }
                    queue.addFirst(url)
                }
            } else {
                for (url in fresh) if (queued.add(url)) queue.addLast(url)
            }
            while (workers < parallel && queue.isNotEmpty()) {
                workers++
                scope.launch { work() }
            }
        }
    }

    private fun needsCheck(url: String): Boolean =
        probeable(url) && !misses.isActive(url) && !checks.isActive(url)

    private suspend fun work() {
        while (true) {
            // Работникът свършва в същия блок, в който вижда празната опашка — нова заявка пуска нов.
            val url = synchronized(lock) { queue.removeFirstOrNull().also { if (it == null) workers-- } } ?: return
            val result = try {
                head(url)
            } catch (e: CancellationException) {
                synchronized(lock) { queued.remove(url); workers-- }
                throw e
            } catch (e: Exception) {
                PhotoCheck.Unknown
            }
            when (result) {
                PhotoCheck.Missing -> { misses.record(url); checks.forget(url) }
                PhotoCheck.Present -> checks.record(url)
                // Сайтът не отговаря ясно — без още заявки сега; следващото отваряне опитва пак.
                PhotoCheck.Unknown -> synchronized(lock) { queue.clear(); queued.clear() }
            }
            synchronized(lock) { queued.remove(url) }
        }
    }

    companion object {
        /** Само снимки от сайта, по https. */
        fun isSiteHttps(url: String): Boolean =
            url.startsWith("https://") && TrustedLinks.hostOf(url)?.let { it in TrustedLinks.SITE_HOSTS } == true

        /** Отговорът на сайта → [PhotoCheck]. */
        fun checkOf(code: Int): PhotoCheck = when (code) {
            404, 410 -> PhotoCheck.Missing
            in 200..299 -> PhotoCheck.Present
            else -> PhotoCheck.Unknown
        }

        @Volatile private var shared: PhotoProbe? = null

        /** Общата за процеса проверка (с HTTP клиента на приложението). */
        fun shared(okHttp: OkHttpClient): PhotoProbe = shared ?: synchronized(this) {
            shared ?: run {
                val client = okHttp.newBuilder().cache(null).callTimeout(20, TimeUnit.SECONDS).build()
                val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO + CoroutineExceptionHandler { _, _ -> })
                PhotoProbe(scope, head = { url -> headCheck(client, url) }).also { shared = it }
            }
        }

        private suspend fun headCheck(client: OkHttpClient, url: String): PhotoCheck = withContext(Dispatchers.IO) {
            client.newCall(Request.Builder().url(url).head().build()).execute().use { checkOf(it.code) }
        }
    }
}

/**
 * Проверява снимките в [albums] (отвореният [first] — пред другите), щом записаните пропуски са
 * заредени и има мрежа. Без мрежа — нищо (плочките без връзка не са „липсва“).
 */
@Composable
internal fun ProbeAlbumPhotos(albums: List<GalleryAlbum>?, ready: Boolean, first: Boolean = false) {
    val container = LocalAppContainer.current
    LaunchedEffect(albums, ready) {
        if (!ready || albums.isNullOrEmpty() || !container.connectivity.hasNetwork()) return@LaunchedEffect
        PhotoProbe.shared(container.okHttp).request(albums.flatMap { a -> a.photos.map { it.thumbUrl } }, first)
    }
}
