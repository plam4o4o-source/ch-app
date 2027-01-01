package org.chyavorec.app.ui.screens.my

import android.app.Application
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.google.zxing.BinaryBitmap
import com.google.zxing.DecodeHintType
import com.google.zxing.RGBLuminanceSource
import com.google.zxing.ReaderException
import com.google.zxing.common.HybridBinarizer
import com.google.zxing.oned.Code39Reader
import okhttp3.OkHttpClient
import org.chyavorec.app.AppConfig
import org.chyavorec.app.XorTestCipher
import org.chyavorec.app.di.AppContainer
import org.chyavorec.app.ui.LocalAppContainer
import org.chyavorec.app.ui.components.LocalAgslEnabled
import org.chyavorec.app.ui.components.LocalReducedMotion
import org.chyavorec.app.ui.theme.ChitalishteTheme
import org.chyavorec.core.FixedClock
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.time.Instant
import kotlin.test.assertEquals

/**
 * Баркодът на читателската карта се чете от екрана — и при къси номера. Картата е тъмна: без достатъчно бяло поле
 * (10 тънки черти) първата черта се слива с нея и четецът не намира началото на кода.
 */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(application = Application::class, qualifiers = "bg-w560dp-h400dp-xxhdpi")
class CardBarcodeScanTest {
    @get:Rule val compose = createComposeRule()

    private val container = AppContainer(
        ApplicationProvider.getApplicationContext(),
        AppConfig(
            siteBaseUrl = "https://localhost", catalogUrls = listOf("https://localhost/katalog.json"), inflibApiUrl = "",
            environment = "test", useMockData = false, versionName = "test", versionCode = 1,
        ),
        FixedClock(Instant.parse("2027-01-04T09:00:00Z")), XorTestCipher(), OkHttpClient(),
    )

    private fun card(number: String) = CardData(holder = "Мария Петрова", number = number, barcode = number, status = null, verified = true)

    private fun scan(): String? {
        val bmp = compose.onNodeWithTag("card").captureToImage().asAndroidBitmap()
        val pixels = IntArray(bmp.width * bmp.height).also { bmp.getPixels(it, 0, bmp.width, 0, 0, bmp.width, bmp.height) }
        val source = BinaryBitmap(HybridBinarizer(RGBLuminanceSource(bmp.width, bmp.height, pixels)))
        return try { Code39Reader().decode(source, mapOf(DecodeHintType.TRY_HARDER to true)).text } catch (_: ReaderException) { null }
    }

    private data class Case(val number: String, val width: Int, val large: Boolean, val density: Float)

    @Test fun barcodeIsReadableAtEveryWidthAndLength() {
        // Ширината на картата на цял екран: телефон 360 dp (полета 24 dp) и таблет (най-много 520 dp); малката карта — 328 dp.
        val cards = listOf(312 to true, 520 to true, 328 to false)
        val cases = listOf("0042", "R-0042", "R-00000042", "R-0000000000042").flatMap { n ->
            cards.flatMap { (w, large) -> listOf(2f, 2.625f, 3f).map { d -> Case(n, w, large, d) } }
        }
        var case by mutableStateOf(cases.first())
        compose.setContent {
            ChitalishteTheme {
                CompositionLocalProvider(
                    LocalReducedMotion provides true, LocalAgslEnabled provides false, LocalAppContainer provides container,
                    LocalDensity provides Density(case.density),
                ) {
                    Box(Modifier.testTag("card").background(Color.White).padding(8.dp)) {
                        LibraryCard(card(case.number), Modifier.width(case.width.dp), large = case.large)
                    }
                }
            }
        }
        val unread = cases.filter { c ->
            case = c
            compose.waitForIdle()
            scan() != c.number
        }
        assertEquals(emptyList(), unread, "не се четат")
    }
}
