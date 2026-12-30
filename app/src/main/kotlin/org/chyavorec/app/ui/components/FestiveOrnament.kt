package org.chyavorec.app.ui.components

import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import org.chyavorec.app.remote.LocalRemoteLook
import org.chyavorec.domain.occasion.FestiveDay
import org.chyavorec.domain.occasion.OccasionOrnament
import java.time.LocalDate

/** Lottie рисунката за празника. */
fun festiveSpec(day: FestiveDay): LottieSpec = when (day) {
    FestiveDay.SURVACHKA -> LottieSpec.HOLIDAY_SURVACHKA
    FestiveDay.MARTENITSA -> LottieSpec.HOLIDAY_MARTENITSA
    FestiveDay.EASTER_EGG -> LottieSpec.HOLIDAY_EASTER_EGG
    FestiveDay.LETTERS -> LottieSpec.HOLIDAY_LETTERS
    FestiveDay.CHRISTMAS_STAR -> LottieSpec.HOLIDAY_CHRISTMAS_STAR
    FestiveDay.LIBERATION -> LottieSpec.HOLIDAY_TRICOLOR
    FestiveDay.GERGYOVDEN -> LottieSpec.HOLIDAY_GERGYOVDEN
    FestiveDay.ENYOVDEN -> LottieSpec.HOLIDAY_ENYOVDEN
    FestiveDay.ENLIGHTENERS -> LottieSpec.HOLIDAY_ENLIGHTENERS
    FestiveDay.NIKULDEN -> LottieSpec.HOLIDAY_NIKULDEN
}

/** Празникът вече е изигран в този процес — при връщане към „Начало“ стои спокоен (не се повтаря). */
private object FestiveSession {
    @Volatile var played: String? = null
}

/** Страната на празничната анимация в заглавката (орнаментът в покой е 28 dp висок). */
val FestiveOrnamentSize = 44.dp

/**
 * Празничната анимация в заглавката на „Начало“, до поздрава — само в самия ден ([FestiveDay]):
 * на мястото на неподвижния орнамент, не до него. Изиграва се веднъж на процес и спира в
 * спокойния кадър; при намалено движение — само той. Докато файлът се чете (или ако не се
 * прочете) — досегашният орнамент [ornament]. Декоративна: поздравът казва празника.
 */
@Composable
fun FestiveOrnament(
    day: FestiveDay,
    today: LocalDate,
    ornament: OccasionOrnament,
    modifier: Modifier = Modifier,
    stillProgress: Float? = null,
) {
    val key = "$today|$day"
    AppLottie(
        festiveSpec(day),
        modifier.size(FestiveOrnamentSize),
        play = if (FestiveSession.played == key || !LocalRemoteLook.current.seasonalAnimations) null else key,
        colors = LottieColors.theme(),
        onComplete = { FestiveSession.played = key },
        stillProgress = stillProgress,
        fallback = { if (ornament != OccasionOrnament.NONE) HolidayOrnament(ornament) },
    )
}
