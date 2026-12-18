package org.chyavorec.app.ui

import android.app.Application
import android.graphics.Bitmap
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.unit.dp
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.chyavorec.app.ui.components.AppLottie
import org.chyavorec.app.ui.components.LocalReducedMotion
import org.chyavorec.app.ui.components.LottieSpec
import org.chyavorec.app.ui.components.loadSync
import org.chyavorec.app.ui.screens.my.LoanCard
import org.chyavorec.app.ui.screens.my.LoanDueCard
import org.chyavorec.app.ui.screens.my.ReturnStampCard
import org.chyavorec.app.ui.screens.my.SampleCardPreview
import org.chyavorec.app.ui.screens.my.StampAnim
import org.chyavorec.app.ui.screens.my.StampGeometry
import org.chyavorec.app.ui.theme.ChitalishteTheme
import org.chyavorec.app.ui.theme.ThemeMode
import org.chyavorec.app.ui.theme.ThemePalette
import org.chyavorec.app.ui.theme.ThemeStyle
import org.chyavorec.domain.model.HistoryItem
import org.chyavorec.domain.model.Loan
import org.chyavorec.domain.model.LoanDueCalculator
import org.chyavorec.domain.model.LoanSummary
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File
import java.time.LocalDate

/**
 * Вълна 33 „loans“: печатът „Върната“ (Lottie RETURN_STAMP), пясъчният часовник до срока
 * (HOURGLASS_RUNNING / HOURGLASS_OVERDUE) и „картата се издава“ при първия вход (CARD_ISSUE) —
 * ключовите кадри във „Яворец“ светла и тъмна, „Шевица“ светла и „Нощ“ тъмна
 * (`w33-loans-<име>-frames`), и местата, където се показват (`w33-loans-int-*`): средата и краят.
 * За визуален преглед (клонът „screenshots“) — не сравнява пиксели.
 */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(application = Application::class, qualifiers = "bg-w411dp-h891dp-xhdpi")
class W33LoansScreenshotTest {
    @get:Rule val compose = createComposeRule()
    private val app get() = ApplicationProvider.getApplicationContext<Application>()
    private val outDir = File("build/reports/screenshots").apply { mkdirs() }

    private val mine = listOf(LottieSpec.RETURN_STAMP, LottieSpec.HOURGLASS_RUNNING, LottieSpec.HOURGLASS_OVERDUE, LottieSpec.CARD_ISSUE)

    @Before fun preload() {
        // Композициите в кеша — както при второ показване (иначе се четат в друга нишка).
        mine.forEach { checkNotNull(it.loadSync(app)) { "$it" } }
    }

    private fun shot(name: String) {
        compose.waitForIdle()
        val bmp = compose.onRoot().captureToImage().asAndroidBitmap()
        File(outDir, "$name.png").outputStream().use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    /** [n] кадъра по виртуалния часовник, с празен ход между тях (за да тръгне анимацията). */
    private fun frames(n: Int) = repeat(n) {
        compose.mainClock.advanceTimeByFrame()
        compose.waitForIdle()
    }

    private data class Look(val label: String, val slug: String, val mode: ThemeMode, val palette: ThemePalette)

    private val looks = listOf(
        Look("Яворец · светла", "light", ThemeMode.LIGHT, ThemePalette.YAVORETS),
        Look("Яворец · тъмна", "dark", ThemeMode.DARK, ThemePalette.YAVORETS),
        Look("Шевица · светла", "shevitsa", ThemeMode.LIGHT, ThemePalette.SHEVITSA),
        Look("Нощ · тъмна", "night", ThemeMode.DARK, ThemePalette.NIGHT),
    )

    /** Началото, средата и спокойният край. */
    private val keyFrames = listOf(0.15f, 0.5f, 1f)

    @Config(qualifiers = "bg-w600dp-h560dp-xhdpi")
    @Test fun keyFrames() {
        var current by mutableStateOf(mine.first())
        compose.setContent {
            val spec = current
            Column {
                for (look in looks) {
                    ChitalishteTheme(mode = look.mode, style = ThemeStyle(look.palette)) {
                        Row(
                            Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.background).padding(horizontal = 8.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(look.label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onBackground, modifier = Modifier.width(96.dp))
                            for (p in keyFrames) AppLottie(spec, Modifier.padding(4.dp).size(156.dp, 117.dp), stillProgress = p)
                        }
                    }
                }
            }
        }
        for (spec in mine) {
            current = spec
            shot("w33-loans-${spec.name.lowercase()}-frames")
        }
    }

    private var look by mutableStateOf(looks.first())

    /** [content] във вида [look]; всяка смяна на вида — нова композиция (анимациите тръгват отначало). */
    private fun show(content: @Composable () -> Unit) {
        compose.mainClock.autoAdvance = false
        compose.setContent {
            val l = look
            key(l) {
                CompositionLocalProvider(LocalReducedMotion provides false) {
                    ChitalishteTheme(mode = l.mode, style = ThemeStyle(l.palette)) {
                        Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) { content() }
                    }
                }
            }
        }
    }

    /** За всеки от [these] видове: снимка в средата на анимацията ([midFrames]) и в покой. */
    private fun midAndEnd(name: String, midFrames: Int, these: List<Look> = looks.filter { it.slug != "shevitsa" }) {
        for (l in these) {
            look = l
            frames(midFrames)
            shot("w33-loans-int-$name-${l.slug}-mid")
            frames(120)
            shot("w33-loans-int-$name-${l.slug}-end")
        }
    }

    private val today = LocalDate.of(2026, 12, 18)
    private val soon = Loan("1", 101, "Под игото", "Иван Вазов", borrowedOn = "2026-11-20", dueOn = "2026-12-20", canRenew = true)
    private val dueToday = Loan("2", 102, "Железният светилник", "Димитър Талев", borrowedOn = "2026-11-18", dueOn = "2026-12-18", canRenew = true)
    private val late = Loan("3", 103, "Тютюн", "Димитър Димов", borrowedOn = "2026-11-01", dueOn = "2026-12-12", renewals = 2, canRenew = false)
    private val calm = Loan("4", 104, "Бай Ганьо", "Алеко Константинов", borrowedOn = "2026-12-10", dueOn = "2027-01-07", canRenew = true)

    /** „Моите книги“ и картата на „Начало“: часовникът до числото — тече (≤ 3 дни), обърнат (просрочена), няма (далеч). */
    @Test fun hourglassNextToTheDays() {
        val calc = LoanDueCalculator()
        show {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                LoanDueCard(LoanSummary.of(listOf(late, soon), today)!!, onClick = {}, closedNote = null)
                LoanDueCard(LoanSummary.of(listOf(soon, calm), today)!!, onClick = {}, closedNote = null)
                for (loan in listOf(soon, dueToday, late, calm)) {
                    LoanCard(loan, calc, today, stale = false, serverRenews = true, renewing = false, onRenew = {}, onOpen = {})
                }
            }
        }
        midAndEnd("hourglass", midFrames = 30)
    }

    private val returned = HistoryItem("L1", 1, "Под игото", "Иван Вазов", "2026-11-20", "2026-12-17")

    /** Печатът „Върната“ в мига след удара (вълничката и капките) и отпечатан. */
    @Test fun returnStampSplash() {
        show {
            val anim = remember { StampAnim() }
            val geo = remember { StampGeometry() }
            LaunchedEffect(Unit) { anim.enter.snapTo(1f); anim.press.snapTo(1f); anim.ink.snapTo(1f) }
            Box(Modifier.padding(vertical = 16.dp)) { ReturnStampCard(returned, anim, geo, 5, 2026, onOpenHistory = {}) }
        }
        midAndEnd("return-stamp", midFrames = 8)
    }

    /** Първият вход: чекмеджето, картата излиза, логото се отпечатва; накрая — истинската карта. */
    @Test fun cardIssuedOnFirstLogin() {
        var intro by mutableStateOf(true)
        show {
            Column(Modifier.padding(24.dp)) {
                SampleCardPreview(sharedKey = null, intro = intro, maxWidth = 320.dp)
            }
        }
        for (l in looks.filter { it.slug != "shevitsa" }) {
            intro = true
            look = l
            frames(22)
            shot("w33-loans-int-card-issue-${l.slug}-drawer")
            frames(22)
            shot("w33-loans-int-card-issue-${l.slug}-out")
            frames(26)
            shot("w33-loans-int-card-issue-${l.slug}-stamp")
            frames(40)
            shot("w33-loans-int-card-issue-${l.slug}-end")
            intro = false
            frames(40)
            shot("w33-loans-int-card-issue-${l.slug}-card")
        }
    }
}
