package org.chyavorec.app.ui.screens.quiz

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import org.chyavorec.app.ui.components.AppLottie
import org.chyavorec.app.ui.components.LottieSpec
import org.chyavorec.app.ui.components.LottieView
import org.chyavorec.app.ui.components.StitchedMotif
import org.chyavorec.app.ui.components.StitchCharts
import kotlin.math.roundToInt

/*
 * Вълна 34 „screens“ · викторината: кавалът (верен отговор), стомната (грешен) и венецът на
 * резултата. Всички са декоративни — „Вярно!“/„Не точно“ и резултатът се четат от текста до тях —
 * и кратки (1,0–1,2 s), без да спират отговарянето: „Напред“ е достъпен веднага.
 */

/** Знакът на бележката под отговора: кавалът засвирва (верен) или стомната се олюлява (грешен). */
@Composable
internal fun AnswerSign(correct: Boolean, modifier: Modifier = Modifier, stillProgress: Float? = null) {
    AppLottie(
        if (correct) LottieSpec.QUIZ_KAVAL else LottieSpec.QUIZ_JUG, modifier, stillProgress = stillProgress,
        // Докато се чете (или ако не се прочете) — досегашната готова шевица.
        fallback = { StitchedMotif(if (correct) RightSignChart else WrongSignChart, progress = { 1f }, modifier = Modifier.fillMaxSize()) },
    )
}

private val RightSignChart = StitchCharts.rosette(6)
private val WrongSignChart = StitchCharts.rhombus(6)

/**
 * Кадрите на венеца (същите като в tools/lottie/generate_lottie.py и маркерите `branch`/`full` в
 * JSON-а): клонките до [BRANCH], после по двойка листа на [PAIR] кадъра ([PAIRS] двойки до [FULL]),
 * златото — до [END]. Венецът спира на кадъра на резултата — чисти функции, тестват се отделно.
 */
internal object QuizWreathFrames {
    const val BRANCH = 18
    const val PAIR = 6
    const val PAIRS = 5
    const val FULL = BRANCH + PAIR * PAIRS
    const val END = 72

    /**
     * Пълен резултат — златната розетка и звездичката. Златото е след всички листа (един и същ
     * JSON върви напред), затова е само за всички верни: иначе 4 от 5 биха показали пълен венец.
     */
    fun gold(score: Int, total: Int): Boolean = total > 0 && score >= total

    /** Колко двойки листа: пропорционално на верните (от 5 въпроса — по двойка за всеки). */
    fun pairs(score: Int, total: Int): Int =
        if (total <= 0) 0 else (score.coerceIn(0, total) * PAIRS / total.toFloat()).roundToInt().coerceIn(0, PAIRS)

    /** Кадърът, на който венецът спира (и който се показва при намалено движение). */
    fun endFrame(score: Int, total: Int): Int = if (gold(score, total)) END else BRANCH + PAIR * pairs(score, total)

    fun endProgress(score: Int, total: Int): Float = endFrame(score, total) / END.toFloat()
}

/**
 * Венецът над резултата: клонките, по двойка листа за всеки верен отговор и — при пълен резултат —
 * златна розетка, която ги връзва, и звездичка. Изиграва се веднъж до кадъра на резултата и остава там.
 * Декоративен (резултатът е в текста под него). [stillProgress] — точно този кадър (снимките).
 */
@Composable
internal fun QuizWreath(score: Int, total: Int, modifier: Modifier = Modifier, stillProgress: Float? = null) {
    val spec = LottieSpec.QUIZ_WREATH
    LottieView(spec.res, spec.cacheKey, QuizWreathFrames.endProgress(score, total), modifier, stillProgress = stillProgress)
}
