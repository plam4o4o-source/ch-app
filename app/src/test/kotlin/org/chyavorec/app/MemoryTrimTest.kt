package org.chyavorec.app

import android.app.Application
import android.content.ComponentCallbacks2
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Density
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import coil3.Image
import coil3.memory.MemoryCache
import java.time.Instant
import okhttp3.OkHttpClient
import org.chyavorec.app.di.AppContainer
import org.chyavorec.app.ui.components.FolkMotif
import org.chyavorec.app.ui.components.FolkPlateBitmaps
import org.chyavorec.app.ui.components.ShevitsaPalettes
import org.chyavorec.app.ui.components.ShevitsaStill
import org.chyavorec.app.ui.components.WeaveSpec
import org.chyavorec.core.FixedClock
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

/**
 * Паметта при скрит интерфейс (изискването на Google Play за паметта): кешът на картинките на
 * Coil се смалява до четвърт при TRIM_MEMORY_UI_HIDDEN и се изпразва при TRIM_MEMORY_BACKGROUND;
 * плочките (фолклорните и шевицата) и индексът на каталога се освобождават; по-ниските нива
 * (приложението се вижда) не пипат нищо.
 */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(application = Application::class)
class MemoryTrimTest {
    /** Картинка с даден размер в паметта (Coil брои байтовете по [Image.size]). */
    private class FakeImage(override val size: Long) : Image {
        override val width = 1
        override val height = 1
        override val shareable = true
        override fun draw(canvas: coil3.Canvas) = Unit
    }

    /** Само силните препратки: изхвърленото наистина го няма (не остава в слабия кеш на теста). */
    private fun cache(): MemoryCache = MemoryCache.Builder().maxSizeBytes(1_000).weakReferencesEnabled(false).build().apply {
        repeat(10) { set(MemoryCache.Key("img$it"), MemoryCache.Value(FakeImage(100))) }
    }

    private fun fillPlates() {
        FolkPlateBitmaps.get(FolkMotif.entries.first(), Size(40f, 40f), Color.Red, Color.Unspecified, solid = true, density = Density(2f))
        ShevitsaStill.tile(WeaveSpec(100f, 20f, 2f, 10f, true, 1f, 0f, ShevitsaPalettes.ribbon(false)))
        assertTrue(FolkPlateBitmaps.count > 0)
        assertTrue(ShevitsaStill.count > 0)
    }

    @Test fun uiHiddenShrinksTheImageCacheToAQuarterAndReleasesTheTiles() {
        val images = cache()
        assertEquals(1_000L, images.size)
        fillPlates()
        var other = 0
        assertTrue(MemoryTrim.onTrimMemory(ComponentCallbacks2.TRIM_MEMORY_UI_HIDDEN, images) { other++ })
        assertTrue(images.size <= 250, "остават ${images.size} B")
        // Последно ползваните остават (LRU) — при връщане видимото е още в паметта.
        assertNotNull(images[MemoryCache.Key("img9")])
        assertEquals(0, FolkPlateBitmaps.count)
        assertEquals(0, ShevitsaStill.count)
        assertEquals(1, other)
        // Максимумът не се сменя (Coil го връща сам при следващото отваряне на екран).
        assertEquals(1_000L, images.maxSize)
    }

    @Test fun backgroundClearsTheImageCache() {
        val images = cache()
        assertTrue(MemoryTrim.onTrimMemory(ComponentCallbacks2.TRIM_MEMORY_BACKGROUND, images))
        assertEquals(0L, images.size)
        val again = cache()
        @Suppress("DEPRECATION")
        assertTrue(MemoryTrim.onTrimMemory(ComponentCallbacks2.TRIM_MEMORY_COMPLETE, again))
        assertEquals(0L, again.size)
    }

    @Test fun visibleUiKeepsEverything() {
        val images = cache()
        fillPlates()
        var other = 0
        @Suppress("DEPRECATION")
        assertFalse(MemoryTrim.onTrimMemory(ComponentCallbacks2.TRIM_MEMORY_RUNNING_LOW, images) { other++ })
        assertEquals(1_000L, images.size)
        assertTrue(FolkPlateBitmaps.count > 0)
        assertEquals(0, other)
    }

    @Test fun withoutAnImageLoaderTheRestIsStillReleased() {
        var other = 0
        assertTrue(MemoryTrim.onTrimMemory(ComponentCallbacks2.TRIM_MEMORY_UI_HIDDEN, null) { other++ })
        assertEquals(1, other)
    }

    /** Процес само за уиджет или известие: каталогът не се създава на главната нишка, за да бъде „освободен“. */
    @Test fun trimmingDoesNotCreateTheCatalogue() {
        val config = AppConfig(
            siteBaseUrl = "https://chyavorec.org", catalogUrls = emptyList(), inflibApiUrl = "",
            environment = "test", useMockData = true, versionName = "test", versionCode = 1,
        )
        val container = AppContainer(ApplicationProvider.getApplicationContext(), config, FixedClock(Instant.parse("2026-11-14T10:00:00Z")), XorTestCipher(), OkHttpClient())
        container.trimCatalogMemory()
        assertFalse(container.catalogCreated)
        container.catalogRepository
        container.trimCatalogMemory()
        assertTrue(container.catalogCreated)
    }
}
