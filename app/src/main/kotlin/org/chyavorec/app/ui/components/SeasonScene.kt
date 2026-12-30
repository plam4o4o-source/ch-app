package org.chyavorec.app.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import org.chyavorec.app.remote.LocalRemoteLook
import org.chyavorec.domain.occasion.YearSeason
import java.time.LocalDate

/*
 * Вълна 34 „seasons“: сезонната сцена до името в заглавката на „Начало“ (кокичета, слънчогледи,
 * яворови листа, снежинки) и анимацията на рождения ден на читалището в поздрава. И двете са
 * декоративни (поздравът и името казват всичко), изиграват се веднъж на процес и спират в
 * спокойния кадър; при намалено движение — само той. Коя сцена и кога — SeasonScenes в shared.
 */

/** Lottie рисунката за сезона. */
fun seasonSpec(season: YearSeason): LottieSpec = when (season) {
    YearSeason.SPRING -> LottieSpec.SEASON_SPRING
    YearSeason.SUMMER -> LottieSpec.SEASON_SUMMER
    YearSeason.AUTUMN -> LottieSpec.SEASON_AUTUMN
    YearSeason.WINTER -> LottieSpec.SEASON_WINTER
}

/**
 * Колко след първия нарисуван кадър на „Начало“ чака сезонната сцена — без Lottie при студения
 * старт и по време на прехода от splash екрана (мястото ѝ е запазено от първия кадър).
 */
const val SEASON_SCENE_DELAY_MS = 900L

/** Страната на сезонната сцена — като празничната анимация на същото място ([FestiveOrnamentSize]). */
val SeasonSceneSize = 44.dp

/** Височината на анимацията „1922“ в поздрава за рождения ден (рисунката е 2 : 1). */
val BirthdayBannerHeight = 64.dp

/** Изиграното в този процес — при връщане към „Начало“ рисунките стоят спокойни (не се повтарят). */
private object SeasonSession {
    @Volatile var played: String? = null
    @Volatile var birthday: String? = null

    /** Вече се е показвала (композицията е в кеша) — следващия път без чакане. */
    @Volatile var ready = false
}

/** Дали рисунката вече може да се чете: след първия кадър + [SEASON_SCENE_DELAY_MS] (веднъж на процес). */
@Composable
private fun rememberSceneReady(still: Boolean): Boolean {
    var ready by remember { mutableStateOf(still || SeasonSession.ready) }
    if (!ready) {
        LaunchedEffect(Unit) {
            withFrameNanos { }
            delay(SEASON_SCENE_DELAY_MS)
            SeasonSession.ready = true
            ready = true
        }
    }
    return ready
}

/**
 * Сезонната сцена в заглавката на „Начало“ (в обикновен ден — на мястото на празничния орнамент,
 * никога до него): изиграва се веднъж на процес, после стои в спокойния кадър. Мястото
 * ([SeasonSceneSize]) е запазено от първия кадър, а Lottie се чете чак след него. Декоративна.
 */
@Composable
fun SeasonScene(season: YearSeason, today: LocalDate, modifier: Modifier = Modifier, stillProgress: Float? = null) {
    val key = "$today|$season"
    val ready = rememberSceneReady(stillProgress != null)
    Box(modifier.size(SeasonSceneSize)) {
        if (ready) {
            AppLottie(
                seasonSpec(season), Modifier.fillMaxSize(),
                play = if (SeasonSession.played == key || !LocalRemoteLook.current.seasonalAnimations) null else key,
                onComplete = { SeasonSession.played = key },
                stillProgress = stillProgress,
            )
        }
    }
}

/**
 * Рожденият ден на читалището, в поздрава: перо изписва „1922“ и свещта се запалва — веднъж на
 * процес, после спокойният кадър. Декоративна: поздравът казва колко години навършва.
 */
@Composable
fun ChitalishteBirthdayBanner(today: LocalDate, modifier: Modifier = Modifier, stillProgress: Float? = null) {
    val key = today.toString()
    val ready = rememberSceneReady(stillProgress != null)
    Box(modifier.fillMaxWidth().height(BirthdayBannerHeight)) {
        if (ready) {
            AppLottie(
                LottieSpec.CHITALISHTE_BIRTHDAY, Modifier.fillMaxSize(),
                play = if (SeasonSession.birthday == key) null else key,
                onComplete = { SeasonSession.birthday = key },
                stillProgress = stillProgress,
            )
        }
    }
}
