package org.chyavorec.app.ui.screens.my

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import org.chyavorec.app.R
import org.chyavorec.app.ui.components.AnimatedBod
import org.chyavorec.app.ui.components.LottieSpec
import org.chyavorec.app.ui.components.rememberBodPlay
import org.chyavorec.app.ui.components.showAnimated
import org.chyavorec.app.ui.theme.FolkTokens
import org.chyavorec.domain.motion.BodMotions

/**
 * Рамчицата „заявено удължаване“ на мястото на бутона (в „Моите книги“ и на картата „Днес“): календарът със
 * стрелката и думите. [play] — заявката току-що е приета: стрелката минава веднъж през календара и вика
 * [onPlayed]; заварена заявка стои неподвижна.
 */
@Composable
internal fun RenewPendingChip(play: Boolean, onPlayed: () -> Unit, modifier: Modifier = Modifier) {
    val color = MaterialTheme.colorScheme.primary
    Surface(
        shape = RoundedCornerShape(percent = 50),
        color = Color.Transparent,
        border = BorderStroke(FolkTokens.BorderWidth, color),
        modifier = modifier,
    ) {
        Row(Modifier.padding(start = 10.dp, end = 12.dp, top = 4.dp, bottom = 4.dp), verticalAlignment = Alignment.CenterVertically) {
            AnimatedBod(rememberBodPlay(BodMotions.Kind.RENEW, play, onPlayed), contentDescription = null, modifier = Modifier.size(20.dp), tint = color)
            Spacer(Modifier.width(8.dp))
            Text(stringResource(R.string.loan_renew_pending), style = MaterialTheme.typography.labelMedium, color = color)
        }
    }
}

/**
 * Коя анимация стои пред текста в снекбара: удължен срок — часовникът и календарът. Само заявка (датата още е
 * старата) — никоя: стрелката на [RenewPendingChip] вече го показва, две движения за едно и също са излишни.
 */
internal fun renewSnackbarAnimation(pending: Boolean): LottieSpec? = if (pending) null else LottieSpec.RENEW_CLOCK

/** Снекбарът след приета заявка; за [pending] текстът е по-дълъг — и стои по-дълго. */
internal suspend fun SnackbarHostState.showRenewed(message: String, pending: Boolean) {
    val duration = if (pending) SnackbarDuration.Long else SnackbarDuration.Short
    val animation = renewSnackbarAnimation(pending)
    if (animation == null) showSnackbar(message, duration = duration) else showAnimated(message, animation, duration = duration)
}
