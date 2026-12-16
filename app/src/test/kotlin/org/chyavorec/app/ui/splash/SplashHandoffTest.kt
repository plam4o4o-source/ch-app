package org.chyavorec.app.ui.splash

import android.app.Application
import android.graphics.Bitmap
import android.os.Looper
import android.provider.Settings
import android.view.View
import android.view.ViewGroup
import androidx.activity.ComponentActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.chyavorec.app.ui.components.Emblem
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.time.Duration
import kotlin.math.roundToInt
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * Преходът от splash екрана ([SplashHandoff], [SplashLogoTarget]) с изгледи вместо системния
 * splash: логото съобщава мястото си и се крие само докато летящото е над него; при пресъздаване
 * splash екранът се маха веднага, при намалено движение/друг екран/липсваща заглавка — избледнява,
 * а иначе логото лети и в края истинското го заменя. Всеки път splash изгледът се маха точно веднъж.
 */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(application = Application::class, qualifiers = "bg-w411dp-h891dp-xxhdpi")
class SplashHandoffTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()
    private val target = SplashLogoTarget()
    private var showLogo by mutableStateOf(true)
    private val background = Color(0xFF6B1F2A)

    @Before fun motionOn() {
        // Анимациите — включени (виж reducedMotionFades).
        Settings.Global.putFloat(compose.activity.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f)
    }

    private fun setHeader() {
        compose.setContent {
            CompositionLocalProvider(LocalSplashLogoTarget provides target) {
                Box(Modifier.fillMaxSize().background(background)) {
                    if (showLogo) Emblem(50.dp, Modifier.offset(16.dp, 40.dp).testTag("logo").then(splashLogoTarget()))
                }
            }
        }
        compose.waitForIdle()
    }

    private fun idle(ms: Long) {
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(ms))
        compose.waitForIdle()
    }

    private val density get() = compose.activity.resources.displayMetrics.density

    /** Splash изглед с икона от 160 dp в средата — като системния на Android 12+. */
    private fun splash(): Pair<View, View> {
        val activity = compose.activity
        val decor = activity.window.decorView as ViewGroup
        val splash = android.widget.FrameLayout(activity).apply { setBackgroundColor(android.graphics.Color.rgb(250, 247, 242)) }
        val size = (160 * density).roundToInt()
        val icon = View(activity).apply { setBackgroundColor(android.graphics.Color.rgb(107, 31, 42)) }
        splash.addView(icon, android.widget.FrameLayout.LayoutParams(size, size, android.view.Gravity.CENTER))
        decor.addView(splash, ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT))
        idle(50)
        return splash to icon
    }

    private var barsReset = 0

    private fun handoff(restored: Boolean = false, home: Boolean = true) =
        SplashHandoff(compose.activity, target, restored = restored, launchedToHome = { home }, onBarsReset = { barsReset++ })

    private fun decorChildren() = (compose.activity.window.decorView as ViewGroup).childCount

    @Test fun headerLogoReportsItsBoundsAndHidesOnlyWhileCovered() {
        setHeader()
        val node = compose.onNodeWithTag("logo").fetchSemanticsNode().boundsInWindow
        val b = assertNotNull(target.bounds)
        assertEquals(node.left, b.left, 0.5f)
        assertEquals(node.top, b.top, 0.5f)
        assertEquals((50 * density).roundToInt().toFloat(), b.width)
        assertEquals(b.width, b.height)

        // Точка в белия кръг (отстъпа около логото): видима — бяла; покрита — фонът.
        val inRoot = compose.onNodeWithTag("logo").fetchSemanticsNode().boundsInRoot
        fun ring(): Int {
            val bmp: Bitmap = compose.onRoot().captureToImage().asAndroidBitmap()
            return bmp.getPixel((inRoot.left + inRoot.width * 0.03f).roundToInt(), inRoot.center.y.roundToInt())
        }
        assertEquals(android.graphics.Color.WHITE, ring())
        target.covering = true
        compose.waitForIdle()
        assertEquals(background.toArgb(), ring())
        target.covering = false
        compose.waitForIdle()
        assertEquals(android.graphics.Color.WHITE, ring())

        // Логото излиза от екрана — вече не е цел.
        showLogo = false
        compose.waitForIdle()
        assertNull(target.bounds)
    }

    @Test fun recreatedActivityRemovesTheSplashAtOnce() {
        setHeader()
        val (view, icon) = splash()
        var removed = 0
        handoff(restored = true).start(view, icon) { removed++ }
        assertEquals(1, removed)
        assertFalse(target.covering)
        // Иконите в лентите — наново при показването и при махането на splash изгледа.
        assertEquals(2, barsReset)
    }

    @Test fun launchToAnotherScreenFadesWithoutAFlyingLogo() {
        setHeader()
        val (view, icon) = splash()
        val children = decorChildren()
        var removed = 0
        handoff(home = false).start(view, icon) { removed++ }
        assertEquals(children, decorChildren())
        assertFalse(target.covering)
        idle(SplashHandoffPlan.FADE_MS + 100L)
        assertEquals(1, removed)
        assertEquals(0f, view.alpha)
        assertEquals(1f, icon.scaleX)
    }

    @Test fun reducedMotionFades() {
        Settings.Global.putFloat(compose.activity.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 0f)
        try {
            setHeader()
            val (view, icon) = splash()
            val children = decorChildren()
            var removed = 0
            handoff().start(view, icon) { removed++ }
            assertEquals(children, decorChildren())
            idle(SplashHandoffPlan.FADE_MS + 100L)
            assertEquals(1, removed)
            assertFalse(target.covering)
        } finally {
            Settings.Global.putFloat(compose.activity.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f)
        }
    }

    @Test fun missingIconFades() {
        setHeader()
        val (view, _) = splash()
        var removed = 0
        handoff().start(view, null) { removed++ }
        idle(SplashHandoffPlan.FADE_MS + 100L)
        assertEquals(1, removed)
        assertFalse(target.covering)
    }

    @Test fun missingHeaderWaitsBrieflyThenFades() {
        showLogo = false
        setHeader()
        val (view, icon) = splash()
        val children = decorChildren()
        var removed = 0
        val h = handoff()
        h.start(view, icon) { removed++ }
        assertEquals(SplashExit.WAIT, h.lastExit)
        assertEquals(0, removed)
        assertEquals(1f, view.alpha)
        idle(SplashHandoffPlan.TARGET_WAIT_MS + SplashHandoffPlan.FADE_MS + 200L)
        assertEquals(SplashExit.FADE, h.lastExit)
        assertEquals(1, removed)
        assertEquals(children, decorChildren())
        assertFalse(target.covering)
    }

    @Test fun logoFliesToTheHeaderAndTheRealOneTakesOver() {
        setHeader()
        val (view, icon) = splash()
        val children = decorChildren()
        var removed = 0
        val h = handoff()
        h.start(view, icon) { removed++ }
        assertEquals(SplashExit.FLIGHT, h.lastExit)
        assertNull(h.flightFailure, h.flightFailure?.stackTraceToString())
        val emblem = h.flight!!.emblem
        val state = "removed=$removed covering=${target.covering} scale=${android.animation.ValueAnimator.getDurationScale()} " +
            "parent=${emblem.parent?.javaClass?.simpleName} decor=${decorChildren()} attached=${emblem.isAttachedToWindow} " +
            "ids parent=${System.identityHashCode(emblem.parent)} root=${System.identityHashCode(view.rootView)} " +
            "splashParent=${System.identityHashCode(view.parent)} decorView=${System.identityHashCode(compose.activity.window.decorView)} " +
            "splashAttached=${view.isAttachedToWindow} emblemInParent=${(emblem.parent as? ViewGroup)?.indexOfChild(emblem)} " +
            "parentChildren=${(emblem.parent as? ViewGroup)?.childCount}"
        // Летящата емблема е над всичко, истинското лого не се рисува.
        assertTrue(emblem.parent === view.rootView, state)
        assertTrue(target.covering, state)
        assertEquals(0, removed, state)
        idle(SplashHandoffPlan.FLIGHT_MS + 200L)
        assertEquals(1, removed)
        assertFalse(target.covering)
        assertEquals(0f, view.alpha)
        // Бордото е смалено точно до логото в заглавката (еднакъв мащаб по двете оси).
        val b = target.bounds!!
        assertEquals(b.width / (160 * density).roundToInt(), icon.scaleX, 0.001f)
        assertEquals(icon.scaleX, icon.scaleY)
        // Летящата емблема се маха след кадъра, в който истинското се е нарисувало.
        idle(100L)
        assertNull(emblem.parent)
        assertEquals(children, decorChildren())
    }
}
