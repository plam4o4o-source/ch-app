package org.chyavorec.app.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay

/*
 * Вълна 33 · марката: яворовото листо, гайдата и тъпанът до хорото, совата библиотекар.
 * Всички са декоративни (TalkBack чете заглавията до тях) и минават през [AppLottie]: веднъж при
 * появата (когато поне 60 % се вижда), при намалено движение — направо кадърът в покой.
 */

/** Яворовото листо — малкият знак на марката (селото носи името на явора): пада веднъж и ляга. */
@Composable
fun MapleLeafMark(modifier: Modifier = Modifier) = AppLottie(LottieSpec.MAPLE_LEAF, modifier)

/**
 * Колко след първия нарисуван кадър чака листото на мястото на въртележката в „Начало“ — без
 * Lottie при студения старт и по време на прехода от splash екрана; при новини от кеша (обичайното)
 * мястото изобщо не се показва и листото не се чете.
 */
const val LOADING_LEAF_DELAY_MS = 700L

/**
 * Листото над мястото на въртележката, докато „Начало“ се зарежда за пръв път (без кеш на
 * новините). Нищо не се чете до първия кадър + [LOADING_LEAF_DELAY_MS]: ако новините дойдат
 * дотогава, Lottie изобщо не се зарежда; файлът се чете извън главната нишка.
 */
@Composable
fun LoadingMapleLeaf(modifier: Modifier = Modifier) {
    var show by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        withFrameNanos { }
        delay(LOADING_LEAF_DELAY_MS)
        show = true
    }
    if (show) MapleLeafMark(modifier)
}

/** Най-голямата ширина на една анимация от съставите (като досегашното хоро: 128 × 96 dp). */
private val EnsembleMaxWidth = 128.dp

/**
 * Съставите в „За читалището“: гайдата, хорото и тъпанът в един ред — всяка до 128 × 96 dp, а на
 * тесен екран — по една трета от реда (4 : 3). Всяка тръгва сама, щом поне 60 % от нея се вижда
 * (същото правило като хорото); гайдата и тъпанът са подредени по време така, че да звучат заедно.
 */
@Composable
fun FolkEnsembleRow(modifier: Modifier = Modifier) {
    Row(modifier, horizontalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterHorizontally)) {
        val cell = Modifier.weight(1f, fill = false).widthIn(max = EnsembleMaxWidth).aspectRatio(4f / 3f)
        AppLottie(LottieSpec.BAGPIPE, cell)
        FolkEnsembleAnimation(cell)
        AppLottie(LottieSpec.DRUM, cell)
    }
}
