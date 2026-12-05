package org.chyavorec.app.ui.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/*
 * Широки прозорци (таблет, Chromebook): общите прагове. Същите като на „Начало“ (homeLayout) и на
 * панелите „списък и детайл“ ([isTwoPaneWindow]): таблет — по-късата страна поне 600 dp (телефонът
 * хоризонтално остава телефон); широк — поне 840 × 480 dp.
 */

/** По-късата страна на таблетния прозорец (и най-малката ширина на списък в мрежа). */
val TabletMinSide = 600.dp

/** Ширина на широкия прозорец — списък и детайл един до друг. */
val WideMinWidth = 840.dp

/** Височина, под която прозорецът е нисък (телефон хоризонтално) — без панели и мрежи. */
val LowWindowHeight = 480.dp

/** От тази ширина на списъка новините са в три колони (таблет хоризонтално, без статия отдясно). */
private val ThreeColumnsMinWidth = 1000.dp

/** Най-широкият текст за четене (статия): около 70 знака на ред, в средата на широкия екран. */
val ReadingMaxWidth = 680.dp

/** Таблетен прозорец: по-късата страна поне [TabletMinSide] (както HomeLayout.TABLET на „Начало“). */
fun isTabletWindow(width: Dp, height: Dp): Boolean = minOf(width, height) >= TabletMinSide

/** Таблетен ли е текущият прозорец ([isTabletWindow]). */
@Composable
fun isTabletWindow(): Boolean = isTabletWindow(windowWidth(), windowHeight())

/**
 * Колко колони карти за списък с ширина [listWidth] в прозорец [window] × [windowHeight]: на телефон
 * (и хоризонтално) — 1 (списъкът както досега); на таблет — 2, а от [ThreeColumnsMinWidth] — 3. Броят
 * следва самия списък, не прозореца: до отворена отдясно статия той е тесен и пак е в една колона.
 */
fun listColumns(listWidth: Dp, window: Dp, windowHeight: Dp): Int = when {
    !isTabletWindow(window, windowHeight) || listWidth < TabletMinSide -> 1
    listWidth >= ThreeColumnsMinWidth -> 3
    else -> 2
}

/** Най-тясното място за мрежа от корици (около 4 корици на ред). */
private val CoverGridMinWidth = 480.dp

/**
 * Мрежа от корици (не карти): на таблет и в по-тесен панел — напр. „Искам да прочета“ отдясно на
 * хоризонтален таблет (около 580 dp) остава мрежа, а не списък.
 */
fun coverGridFits(listWidth: Dp, window: Dp, windowHeight: Dp): Boolean =
    isTabletWindow(window, windowHeight) && listWidth >= CoverGridMinWidth

/**
 * Колона с най-много [max] ширина в средата на по-широко място; в по-тясно — цялата ширина
 * (на телефон — същото като `fillMaxWidth()`).
 */
fun Modifier.centredColumn(max: Dp): Modifier =
    fillMaxWidth().wrapContentWidth(Alignment.CenterHorizontally).widthIn(max = max).fillMaxWidth()
