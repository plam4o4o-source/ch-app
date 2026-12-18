package org.chyavorec.app.ui

import android.graphics.Bitmap
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.unit.dp
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.chyavorec.app.WorkerTestApp
import org.chyavorec.app.ui.components.AppLottie
import org.chyavorec.app.ui.components.BackTopBar
import org.chyavorec.app.ui.components.LocalReducedMotion
import org.chyavorec.app.ui.components.LottieSpec
import org.chyavorec.app.ui.components.loadSync
import org.chyavorec.app.ui.screens.newspaper.LoadingSheet
import org.chyavorec.app.ui.screens.quiz.QuizContent
import org.chyavorec.app.ui.screens.quiz.QuizUi
import org.chyavorec.app.ui.screens.quiz.QuizWreath
import org.chyavorec.app.ui.screens.quiz.QuizWreathFrames
import org.chyavorec.app.ui.screens.timeline.Timeline
import org.chyavorec.app.ui.theme.ChitalishteTheme
import org.chyavorec.app.ui.theme.ThemeMode
import org.chyavorec.app.ui.theme.ThemePalette
import org.chyavorec.app.ui.theme.ThemeStyle
import org.chyavorec.domain.quiz.Quiz
import org.chyavorec.domain.quiz.QuizDefaults
import org.chyavorec.domain.quiz.QuizKind
import org.chyavorec.domain.quiz.QuizQuestion
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File

/**
 * Вълна 34 „screens“, снимки `w34-screens-*.png` (за визуален преглед в клона „screenshots“ — не
 * сравнява пиксели):
 * 1. ключовите кадри на кавала, стомната, венеца, пресата и перото в пет вида;
 * 2. венецът според резултата (0–5 от 5) — листата и златото;
 * 3. викторината: бележката след верен и грешен отговор — средата и краят;
 * 4. резултатът 5/5, 3/5 и 1/5 с венеца (светла, тъмна, „Нощ“);
 * 5. вестникът: пресата, докато статията се сваля (готовата — от кеша — се показва веднага, без пресата);
 * 6. лентата на времето: перото изписва годините в медалиите (средата, краят).
 */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(application = WorkerTestApp::class, qualifiers = "bg-w411dp-h891dp-xhdpi")
class W34ScreensScreenshotTest {
    @get:Rule val compose = createComposeRule()
    private val outDir = File("build/reports/screenshots").apply { mkdirs() }

    @Before fun preload() {
        // Композициите в кеша — както при второ показване (иначе се четат в друга нишка).
        val app = ApplicationProvider.getApplicationContext<WorkerTestApp>()
        LottieSpec.entries.forEach { checkNotNull(it.loadSync(app)) { "$it" } }
    }

    private fun shot(name: String) {
        compose.waitForIdle()
        val bmp = compose.captureScreen()
        File(outDir, "$name.png").outputStream().use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    private fun frames(ms: Long) {
        repeat((ms / 16).toInt()) {
            compose.mainClock.advanceTimeByFrame()
            compose.waitForIdle()
        }
    }

    private data class Look(val label: String, val mode: ThemeMode, val palette: ThemePalette)

    private val looks = listOf(
        Look("Яворец · светла", ThemeMode.LIGHT, ThemePalette.YAVORETS),
        Look("Яворец · тъмна", ThemeMode.DARK, ThemePalette.YAVORETS),
        Look("Нощ · тъмна", ThemeMode.DARK, ThemePalette.NIGHT),
    )

    private val allLooks = looks + listOf(
        Look("Шевица · светла", ThemeMode.LIGHT, ThemePalette.SHEVITSA),
        Look("Левски · тъмна", ThemeMode.DARK, ThemePalette.LEVSKI),
    )

    private fun slug(look: Look) = when (look.palette) {
        ThemePalette.NIGHT -> "night"
        else -> look.palette.name.lowercase()
    } + "-" + look.mode.name.lowercase()

    @Composable
    private fun Themed(look: Look, modifier: Modifier = Modifier, content: @Composable () -> Unit) {
        ChitalishteTheme(mode = look.mode, style = ThemeStyle(look.palette)) {
            Surface(modifier, color = MaterialTheme.colorScheme.background) { content() }
        }
    }

    private val keyFrames = listOf(0.15f, 0.35f, 0.6f, 1f)

    @Config(qualifiers = "bg-w760dp-h720dp-xhdpi")
    @Test fun keyFrames() {
        var current by mutableStateOf(LottieSpec.QUIZ_KAVAL)
        compose.setContent {
            val spec = current
            Column {
                for (look in allLooks) {
                    Themed(look) {
                        Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text(look.label, style = MaterialTheme.typography.labelMedium, modifier = Modifier.width(96.dp))
                            for (p in keyFrames) AppLottie(spec, Modifier.padding(4.dp).size(152.dp, 114.dp), stillProgress = p)
                        }
                    }
                }
            }
        }
        for (spec in listOf(LottieSpec.QUIZ_KAVAL, LottieSpec.QUIZ_JUG, LottieSpec.QUIZ_WREATH, LottieSpec.NEWSPAPER_PRESS, LottieSpec.TIMELINE_QUILL)) {
            current = spec
            shot("w34-screens-${spec.name.lowercase()}-frames")
        }
    }

    /** Венецът за 0…5 верни от 5 — кадърът, на който спира (листата растат, при 5 от 5 — златото). */
    @Config(qualifiers = "bg-w760dp-h560dp-xhdpi")
    @Test fun wreathByScore() {
        compose.setContent {
            Column {
                for (look in looks) {
                    Themed(look) {
                        Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text(look.label, style = MaterialTheme.typography.labelMedium, modifier = Modifier.width(80.dp))
                            for (score in 0..5) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    QuizWreath(score, 5, Modifier.size(104.dp), stillProgress = QuizWreathFrames.endProgress(score, 5))
                                    Text("$score/5", style = MaterialTheme.typography.labelMedium)
                                }
                            }
                        }
                    }
                }
            }
        }
        shot("w34-screens-wreath-by-score")
    }

    private val quiz = Quiz(
        "2026-12-18",
        listOf(
            QuizQuestion("1", QuizKind.TIMELINE_YEAR, "Открита читалищната сграда", listOf("1955", "1958", "1961", "1967"), 2, note = "Нова сграда с библиотека, голям салон и два малки салона."),
            QuizQuestion("2", QuizKind.CUSTOM, "Кога е съборът на Яворец?", listOf("6 май", "28 август", "1 юни"), 1),
            QuizQuestion("3", QuizKind.CUSTOM, "Въпрос 3?", listOf("А", "Б"), 0),
            QuizQuestion("4", QuizKind.CUSTOM, "Въпрос 4?", listOf("А", "Б"), 0),
            QuizQuestion("5", QuizKind.CUSTOM, "Въпрос 5?", listOf("А", "Б"), 0),
        ),
    )

    @Composable
    private fun QuizPage(look: Look, state: QuizUi) {
        Themed(look, Modifier.fillMaxSize()) {
            Scaffold(topBar = { BackTopBar("Познай Яворец", {}) }) { p -> Box(Modifier.padding(p)) { QuizContent(state, {}, {}, {}, {}, {}) } }
        }
    }

    /** Бележката след верен (кавалът) и грешен (стомната) отговор: средата и краят. */
    @Test fun quizFeedback() {
        var state by mutableStateOf<QuizUi>(QuizUi.Playing(quiz, 0, 2, listOf(true)))
        var look by mutableStateOf(looks.first())
        compose.mainClock.autoAdvance = false
        compose.setContent {
            CompositionLocalProvider(LocalReducedMotion provides false) { key(look, state) { QuizPage(look, state) } }
        }
        for ((name, s) in listOf("right" to QuizUi.Playing(quiz, 0, 2, listOf(true)), "wrong" to QuizUi.Playing(quiz, 1, 0, listOf(true, false)))) {
            for (l in looks) {
                look = l
                state = s
                frames(420)
                if (l == looks.first()) shot("w34-screens-quiz-$name-${slug(l)}-mid")
                frames(1_000)
                shot("w34-screens-quiz-$name-${slug(l)}-end")
            }
        }
    }

    /** Резултатът с венеца (кадърът в покой): 5/5 със златото, 3/5 и 1/5. */
    @Test fun quizResult() {
        var state by mutableStateOf<QuizUi>(QuizUi.Finished(quiz, List(5) { true }, streak = 3, best = 3))
        var look by mutableStateOf(looks.first())
        compose.setContent {
            CompositionLocalProvider(LocalReducedMotion provides true) { QuizPage(look, state) }
        }
        val results = listOf(5 to List(5) { true }, 3 to listOf(true, false, true, true, false), 1 to listOf(false, false, true, false, false))
        for (l in looks) {
            for ((score, r) in results) {
                if (l != looks.first() && score == 3) continue
                look = l
                state = QuizUi.Finished(quiz, r, streak = 3, best = 3)
                shot("w34-screens-quiz-result-$score-${slug(l)}")
            }
        }
    }

    /** Статията от вестника се сваля: пресата в началото, по средата и в края (три вида). */
    @Test fun newspaperPress() {
        var look by mutableStateOf(looks.first())
        var p by mutableStateOf(0.25f)
        compose.setContent {
            Themed(look, Modifier.fillMaxSize()) {
                Scaffold(topBar = { BackTopBar("Баба Дамяна разказва", {}) }) { pad -> Box(Modifier.padding(pad)) { LoadingSheet(0.4f, stillProgress = p) } }
            }
        }
        for (l in looks) {
            look = l
            for (f in listOf(0.2f, 0.45f, 1f)) {
                if (l != looks.first() && f != 0.45f && f != 1f) continue
                p = f
                shot("w34-screens-newspaper-press-${slug(l)}-${(f * 100).toInt()}")
            }
        }
    }

    /** Лентата на времето: перото изписва годините на показаните медалии — средата и краят. */
    @Test fun timelineQuill() {
        var look by mutableStateOf(looks.first())
        compose.mainClock.autoAdvance = false
        compose.setContent {
            CompositionLocalProvider(LocalReducedMotion provides false) {
                key(look) {
                    Themed(look, Modifier.fillMaxSize()) {
                        Scaffold(topBar = { BackTopBar("Лента на времето", {}, titleShown = false) }) { pad ->
                            Box(Modifier.padding(pad)) { Timeline(QuizDefaults.timeline, listState = rememberLazyListState(2), thisYear = 2026) }
                        }
                    }
                }
            }
        }
        for (l in looks) {
            look = l
            frames(260)
            shot("w34-screens-timeline-quill-${slug(l)}-early")
            frames(300)
            shot("w34-screens-timeline-quill-${slug(l)}-mid")
            frames(1_200)
            shot("w34-screens-timeline-quill-${slug(l)}-end")
        }
    }
}
