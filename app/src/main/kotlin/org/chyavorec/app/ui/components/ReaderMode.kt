package org.chyavorec.app.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.launch
import org.chyavorec.app.R
import org.chyavorec.app.data.local.ReaderFontSize
import org.chyavorec.app.ui.LocalAppContainer
import org.chyavorec.app.ui.appFontScale
import org.chyavorec.app.ui.theme.AppSpacing

/**
 * Режим за четене (статии и страници от сайта): размер на шрифта S/M/L/XL и
 * ширина на колоната. Настройките са в DataStore и важат за всички статии.
 */

/** Бутон „Аа“ за лентата на екрана. */
@Composable
fun ReaderModeButton(onClick: () -> Unit) {
    val label = stringResource(R.string.reader_mode)
    AppIconButton(label, onClick = onClick) {
        Text(
            stringResource(R.string.reader_mode_glyph), fontSize = 17.sp, fontWeight = FontWeight.SemiBold, maxLines = 1,
            modifier = Modifier.clearAndSetSemantics { contentDescription = label },
        )
    }
}

/** Обвива съдържание с мащаба на шрифта и максималната ширина от настройките. */
@Composable
fun ReaderContent(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    val settings by LocalAppContainer.current.settings.settings.collectAsStateWithLifecycle(initialValue = null)
    val size = settings?.readerFontSize ?: ReaderFontSize.M
    val maxWidth = if (settings?.readerNarrow == true) 480.dp else 600.dp
    val density = LocalDensity.current
    CompositionLocalProvider(LocalDensity provides Density(density.density, fontScale = readerFontScale(density.fontScale, size))) {
        androidx.compose.foundation.layout.Box(modifier.widthIn(max = maxWidth)) { content() }
    }
}

/** Мащабът в режима за четене: същото правило като „Размер на текста“ — не над 2× ([appFontScale]). */
internal fun readerFontScale(appScale: Float, size: ReaderFontSize): Float = appFontScale(appScale, size.scale)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReaderSettingsSheet(onDismiss: () -> Unit) {
    val store = LocalAppContainer.current.settings
    val settings by store.settings.collectAsStateWithLifecycle(initialValue = null)
    val scope = rememberCoroutineScope()
    val s = settings ?: return
    AppBottomSheet(onDismissRequest = onDismiss) {
        // При едър шрифт листът може да не се събере — превърта се.
        Column(Modifier.verticalScroll(rememberScrollState()).padding(horizontal = AppSpacing.Sheet).padding(bottom = 32.dp)) {
            Text(stringResource(R.string.reader_mode), style = MaterialTheme.typography.titleLarge, modifier = Modifier.semantics { heading() })
            Spacer(Modifier.height(16.dp))
            Text(stringResource(R.string.reader_font_size), style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(8.dp))
            // Свързани бутони (Material 3 Expressive): „Аа“ в съответния размер; името — за екранния четец.
            ConnectedButtonGroup(ReaderFontSize.entries, s.readerFontSize, { size -> scope.launch { store.setReaderFontSize(size) } }, Modifier.fillMaxWidth()) { size, _ ->
                val sizeName = stringResource(
                    when (size) {
                        ReaderFontSize.S -> R.string.reader_size_s
                        ReaderFontSize.M -> R.string.reader_size_m
                        ReaderFontSize.L -> R.string.reader_size_l
                        ReaderFontSize.XL -> R.string.reader_size_xl
                    },
                )
                Text(
                    stringResource(R.string.reader_mode_glyph), fontSize = (15 * size.scale).sp, maxLines = 1,
                    modifier = Modifier.semantics { contentDescription = sizeName },
                )
            }
            Spacer(Modifier.height(20.dp))
            Text(stringResource(R.string.reader_width), style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(8.dp))
            ConnectedButtonGroup(listOf(false, true), s.readerNarrow, { narrow -> scope.launch { store.setReaderNarrow(narrow) } }, Modifier.fillMaxWidth()) { narrow, _ ->
                Text(stringResource(if (narrow) R.string.reader_width_narrow else R.string.reader_width_normal), maxLines = 1)
            }
        }
    }
}
