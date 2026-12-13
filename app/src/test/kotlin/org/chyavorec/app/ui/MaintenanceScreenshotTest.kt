package org.chyavorec.app.ui

import android.app.Application
import android.graphics.Bitmap
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.unit.dp
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.chyavorec.app.R
import org.chyavorec.app.ui.components.ErrorView
import org.chyavorec.app.ui.components.LocalReducedMotion
import org.chyavorec.app.ui.theme.ChitalishteTheme
import org.chyavorec.app.ui.theme.ThemeMode
import org.chyavorec.core.AppError
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File
import kotlin.test.assertEquals

/**
 * „В ремонт“ — страница, спряна от админ панела на сайта (/data/maintenance.json): обичайният
 * изглед на грешка с икона „строеж“ и обяснение вместо старото съдържание. Светла и тъмна тема.
 */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(application = Application::class, qualifiers = "bg-w411dp-h900dp-xhdpi")
class MaintenanceScreenshotTest {
    @get:Rule val compose = createComposeRule()
    private val outDir = File("build/reports/screenshots").apply { mkdirs() }
    private val app get() = ApplicationProvider.getApplicationContext<Application>()

    @Test fun maintenanceErrorView() {
        compose.setContent {
            CompositionLocalProvider(LocalReducedMotion provides true) {
                Row {
                    listOf(ThemeMode.LIGHT, ThemeMode.DARK).forEach { mode ->
                        ChitalishteTheme(mode = mode) {
                            Surface(color = MaterialTheme.colorScheme.background) {
                                Column { Box(Modifier.width(205.dp)) { ErrorView(AppError.Maintenance, onRetry = {}) } }
                            }
                        }
                    }
                }
            }
        }
        // Двата изгледа (светла и тъмна тема) — с надписа „В ремонт“ и обяснението.
        assertEquals(2, compose.onAllNodesWithText(app.getString(R.string.error_maintenance_title), useUnmergedTree = true).fetchSemanticsNodes().size)
        assertEquals(2, compose.onAllNodesWithText(app.getString(R.string.error_maintenance), useUnmergedTree = true).fetchSemanticsNodes().size)
        compose.waitForIdle()
        val bmp = compose.onRoot().captureToImage().asAndroidBitmap()
        File(outDir, "w30-maintenance-error.png").outputStream().use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }
}
