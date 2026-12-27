package org.chyavorec.app.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import org.chyavorec.app.R

/** Cormorant Garamond — заглавия (както на сайта). */
val Cormorant = FontFamily(
    Font(R.font.cormorant_garamond_regular, FontWeight.Normal),
    Font(R.font.cormorant_garamond_semibold, FontWeight.SemiBold),
    Font(R.font.cormorant_garamond_italic, FontWeight.Normal, FontStyle.Italic),
)

/**
 * Sofia Sans — основен текст и етикети. Буквите ѝ са български по подразбиране (руските форми са в
 * `locl` за руски), затова са верни и при английски интерфейс. По-тясна е от предишния Raleway при
 * същия размер — стиловете с нея са с 1 sp по-едри.
 */
val SofiaSans = FontFamily(
    Font(R.font.sofia_sans_regular, FontWeight.Normal),
    Font(R.font.sofia_sans_semibold, FontWeight.SemiBold),
    Font(R.font.sofia_sans_bold, FontWeight.Bold),
)

/**
 * Йерархия (както на сайта — Cormorant за заглавията): display стиловете не се ползват и са
 * с обикновения Cormorant (без отделен лек шрифт в APK-то); заглавието на въртележката е
 * headlineMedium (28, Regular) над заглавките на разделите (22, Regular) и на лентите
 * (headlineSmall). labelSmall е с разредка за ГЛАВНИ БУКВИ — малките надписи са labelMedium.
 */
val AppTypography = Typography(
    displayLarge = TextStyle(fontFamily = Cormorant, fontWeight = FontWeight.Normal, fontSize = 52.sp, lineHeight = 56.sp),
    displayMedium = TextStyle(fontFamily = Cormorant, fontWeight = FontWeight.Normal, fontSize = 42.sp, lineHeight = 46.sp),
    displaySmall = TextStyle(fontFamily = Cormorant, fontWeight = FontWeight.Normal, fontSize = 34.sp, lineHeight = 38.sp),
    headlineLarge = TextStyle(fontFamily = Cormorant, fontWeight = FontWeight.Normal, fontSize = 31.sp, lineHeight = 36.sp),
    headlineMedium = TextStyle(fontFamily = Cormorant, fontWeight = FontWeight.Normal, fontSize = 28.sp, lineHeight = 33.sp),
    headlineSmall = TextStyle(fontFamily = Cormorant, fontWeight = FontWeight.SemiBold, fontSize = 23.sp, lineHeight = 28.sp),
    titleLarge = TextStyle(fontFamily = Cormorant, fontWeight = FontWeight.SemiBold, fontSize = 22.sp, lineHeight = 26.sp),
    titleMedium = TextStyle(fontFamily = SofiaSans, fontWeight = FontWeight.SemiBold, fontSize = 17.sp, lineHeight = 23.sp),
    titleSmall = TextStyle(fontFamily = SofiaSans, fontWeight = FontWeight.SemiBold, fontSize = 15.sp, lineHeight = 21.sp),
    bodyLarge = TextStyle(fontFamily = SofiaSans, fontWeight = FontWeight.Normal, fontSize = 17.sp, lineHeight = 26.sp),
    bodyMedium = TextStyle(fontFamily = SofiaSans, fontWeight = FontWeight.Normal, fontSize = 15.sp, lineHeight = 22.sp),
    bodySmall = TextStyle(fontFamily = SofiaSans, fontWeight = FontWeight.Normal, fontSize = 13.sp, lineHeight = 18.sp),
    labelLarge = TextStyle(fontFamily = SofiaSans, fontWeight = FontWeight.Bold, fontSize = 15.sp, lineHeight = 20.sp, letterSpacing = 0.02.em),
    labelMedium = TextStyle(fontFamily = SofiaSans, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, lineHeight = 17.sp, letterSpacing = 0.04.em),
    labelSmall = TextStyle(fontFamily = SofiaSans, fontWeight = FontWeight.Bold, fontSize = 11.sp, lineHeight = 16.sp, letterSpacing = 0.14.em),
)

/** Заглавие на раздел (SectionHeader): Cormorant Regular 22 — под заглавието на въртележката. */
val Typography.sectionTitle: TextStyle get() = titleLarge.copy(fontWeight = FontWeight.Normal)
