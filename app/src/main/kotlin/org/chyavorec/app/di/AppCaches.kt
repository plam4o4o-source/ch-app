package org.chyavorec.app.di

import android.content.Context
import coil3.SingletonImageLoader
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.async
import kotlinx.coroutines.withContext
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import org.chyavorec.app.ui.navigation.AppShortcuts
import org.chyavorec.app.ui.share.ShareFiles
import org.chyavorec.core.logFailure

/**
 * Кешовете на диска и в паметта, които не са само на един екран: личното от тях се маха при изход на читателя
 * ([ReaderSessionWatcher]), публичното — от „Изчисти временните данни“ ([clearPublic]).
 */
internal class AppCaches(private val context: Context, private val c: AppContainer) {
    /**
     * „Изчисти временните данни“ — само публичните данни: новините, събитията, страниците, каталогът
     * (katalog.json с хеша/ETag-а, обобщението и „За теб“, индексът в базата), HTTP кешът,
     * изображенията (и кориците), свалените PDF документи, картинките за споделяне и прекият път „последната книга“. Сесията, картата, запазените новини, „Искам да прочета“,
     * напомнянията, историята и настройките остават.
     *
     * Върви на ниво приложение и без отмяна: излизането от „Настройки“ по средата не оставя
     * наполовина изчистен кеш (напр. празен индекс с търсачка към него до рестарт) —
     * екранът само чака края, за да покаже резултата. Второ натискане, докато тече, чака същото.
     */
    suspend fun clearPublic() {
        val job = synchronized(this) {
            clearing?.takeIf { it.isActive } ?: c.appScope.async(Dispatchers.IO) {
                withContext(NonCancellable) {
                    // Първо каталогът: спира попълването на индекса и забравя състоянието в паметта.
                    runCatching { c.catalogRepository.clear() }.logFailure("cache.catalog")
                    runCatching { c.publicCache.clear() }.logFailure("cache.public")
                    runCatching { c.okHttp.cache?.evictAll() }
                    runCatching { c.documents.clear() }.logFailure("cache.documents")
                    runCatching { c.newspaper.clear() }.logFailure("cache.newspaper")
                    runCatching { ShareFiles.clear(context) }.logFailure("cache.share")
                    runCatching { org.chyavorec.app.ui.screens.donate.DonationPhotos.clear(context) }.logFailure("cache.donate")
                    runCatching { AppShortcuts.removeLastBook(context) }.logFailure("cache.shortcut")
                    clearImageCaches()
                }
            }.also { clearing = it }
        }
        job.await()
    }

    @Volatile private var clearing: Deferred<Unit>? = null

    /**
     * Еднократно: отговорите на моста, кеширани от по-стари версии (преди собствения клиент без
     * кеш и `no-store`), се изтриват от HTTP кеша.
     */
    suspend fun evictLegacyReaderHttp() {
        if (c.settings.readerHttpCacheEvicted()) return
        evictReaderHttp()
        c.settings.setReaderHttpCacheEvicted()
    }

    /** Изтрива от HTTP кеша всички записи за адреса на моста (InvLib API). */
    suspend fun evictReaderHttp() = withContext(Dispatchers.IO) {
        val host = c.config.inflibApiUrl.toHttpUrlOrNull()?.host ?: return@withContext
        val cache = c.okHttp.cache ?: return@withContext
        val urls = cache.urls()
        while (urls.hasNext()) {
            if (urls.next().toHttpUrlOrNull()?.host == host) urls.remove()
        }
    }

    /** Кешът на изображенията (Coil) — паметта и дискът. През Coil, а не с изтриване на папката: дисковият кеш е отворен. */
    private suspend fun clearImageCaches() = withContext(Dispatchers.IO) {
        runCatching {
            val images = SingletonImageLoader.get(context)
            images.memoryCache?.clear()
            images.diskCache?.clear()
        }
        Unit
    }

    /**
     * Само личните изображения ([urls]) — от паметта и от диска на Coil. Ключът и в двата е
     * самият адрес (Coil 3: UriKeyer / NetworkFetcher без собствен ключ); в паметта има по
     * запис за всеки размер, затова се махат всички ключове с този адрес.
     */
    suspend fun evictPersonalImages(urls: Set<String>) = withContext(Dispatchers.IO) {
        val images = SingletonImageLoader.get(context)
        images.memoryCache?.let { memory -> memory.keys.filter { it.key in urls }.forEach { memory.remove(it) } }
        images.diskCache?.let { disk -> urls.forEach { disk.remove(it) } }
        Unit
    }
}
