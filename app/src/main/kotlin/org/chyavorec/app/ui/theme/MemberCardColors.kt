package org.chyavorec.app.ui.theme

import androidx.compose.ui.graphics.Color

/**
 * Цветовете на членската карта на читалището: горско зелено и злато — нарочно различни от
 * мастилено-бордовата читателска карта на библиотеката. Картата е „предмет“ (като истинска) и
 * не следва палитрата; в тъмна тема фонът е малко по-тъмен (не свети върху тъмния екран), а
 * златната рамка — по-ярка, за да се отделя от него. Текстът е пергамент и светло злато (над
 * 4.5:1 и върху най-светлото зелено).
 */
object MemberCardColors {
    val Forest = listOf(Color(0xFF0C2619), Color(0xFF17432D), Color(0xFF2A6146))
    val ForestDark = listOf(Color(0xFF081C12), Color(0xFF123623), Color(0xFF214F38))
    val Gold = Brand.Gold
    val GoldLight = Brand.GoldLight
    val Parchment = Brand.Parchment
}
