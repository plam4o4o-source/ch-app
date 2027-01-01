package org.chyavorec.app.ui.components

import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.remember

/**
 * Списък, оставен най-горе, остава там и когато отпред дойде нов ред (нова новина, проява в по-ранен месец) или филтърът
 * смени първия ([first] — ключът му). Списъкът пази мястото си по ключ — без това новото е скрито над екрана. Който е
 * превъртял надолу, остава, където е чел. [grid] — същите записи в колони (таблет).
 */
@Composable
internal fun StayAtTop(first: Any?, list: LazyListState, grid: LazyGridState? = null) {
    val shown = remember { arrayOf(first) }
    SideEffect {
        if (shown[0] == first) return@SideEffect
        shown[0] = first
        if (list.firstVisibleItemIndex == 0 && list.firstVisibleItemScrollOffset == 0) list.requestScrollToItem(0)
        if (grid != null && grid.firstVisibleItemIndex == 0 && grid.firstVisibleItemScrollOffset == 0) grid.requestScrollToItem(0)
    }
}
