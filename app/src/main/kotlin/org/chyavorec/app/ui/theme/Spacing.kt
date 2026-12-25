package org.chyavorec.app.ui.theme

import androidx.compose.ui.unit.dp

/**
 * Една скала за отстоянията: 4 · 8 · 12 · 16 · 24. Полето на екрана е [ScreenEdge] (и като
 * `ScreenGutter`), текстът за четене (статия, страница) — [Reading], листовете отдолу — [Sheet];
 * между картите в списък — [Medium], вътре в карта — [Large], над нова група — [Section].
 */
object AppSpacing {
    /** Между ред и пояснението му, между свързани бутони. */
    val Tiny = 4.dp

    /** Между чипове и бутони, под етикет на група. */
    val Small = 8.dp

    /** Между картите в списък. */
    val Medium = 12.dp

    /** Вътре в карта; между различни блокове на един екран. */
    val Large = 16.dp

    /** Над нова група ([org.chyavorec.app.ui.components.GroupLabel]). */
    val Section = 24.dp

    /** Полето отстрани на всеки екран. */
    val ScreenEdge = 16.dp

    /** Полето отстрани на дългия текст за четене. */
    val Reading = 20.dp

    /** Полето отстрани на листовете отдолу, диалозите и екраните само с форма (вход). */
    val Sheet = 24.dp
}
