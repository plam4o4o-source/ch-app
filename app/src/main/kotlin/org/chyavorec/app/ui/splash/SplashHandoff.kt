package org.chyavorec.app.ui.splash

import android.animation.Animator
import android.animation.AnimatorListenerAdapter
import android.animation.ValueAnimator
import android.app.Activity
import android.graphics.Color
import android.graphics.Matrix
import android.graphics.drawable.GradientDrawable
import android.os.PowerManager
import android.os.SystemClock
import android.view.Choreographer
import android.view.View
import android.view.ViewGroup
import android.view.ViewOutlineProvider
import android.view.animation.LinearInterpolator
import android.widget.ImageView
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.core.splashscreen.SplashScreen
import androidx.core.view.WindowCompat
import org.chyavorec.app.ui.components.readReducedMotion
import org.chyavorec.app.ui.components.smallLogoBitmap
import org.chyavorec.app.ui.theme.AppMotion
import org.chyavorec.core.logFailure
import kotlin.math.roundToInt

/**
 * Преходът от splash екрана към „Начало“: иконата от splash екрана „полита“ към логото в
 * заглавката (мястото и размерът му — от [SplashLogoTarget]), над нея изплува същата емблема
 * като в заглавката (бял кръг с логото), а фонът избледнява. В края емблемата е точно върху
 * истинското лого и то я заменя незабележимо. Решенията и геометрията — [SplashHandoffPlan].
 *
 * Започва едва когато първият кадър е готов (тогава core-splashscreen вика слушателя) и не
 * задържа splash екрана по-дълго. Намалено движение, пестене на батерията, отваряне на друг
 * екран (известие, уиджет, пряк път, връзка), липсваща икона или заглавка — кратко избледняване.
 * Пресъздадена активност — без анимация.
 *
 * Android 12+ подава системния splash изглед, по-старите — изгледа на core-splashscreen;
 * иконата може да липсва (тогава core-splashscreen хвърля) — и това води до избледняване.
 */
internal class SplashHandoff(
    private val activity: Activity,
    private val target: SplashLogoTarget,
    private val restored: Boolean,
    private val launchedToHome: () -> Boolean,
    private val onBarsReset: () -> Unit = {},
) {
    /** Последното решение и неуспехът на полета, ако е имало (за тестовете). */
    internal var lastExit: SplashExit? = null
        private set
    internal var flightFailure: Throwable? = null
        private set
    internal var flight: SplashFlight? = null
        private set

    fun install(splash: SplashScreen) {
        splash.setOnExitAnimationListener { provider ->
            val icon = runCatching { provider.iconView }.getOrNull()
            start(provider.view, icon) { runCatching { provider.remove() }.logFailure("splash.remove") }
        }
    }

    /** Започва прехода; [remove] маха splash изгледа (вика се точно веднъж — и при грешка). */
    fun start(splashView: View, iconView: View?, remove: () -> Unit) {
        // core-splashscreen (Android 12+) току-що е задал иконите в лентите по темата на активността.
        onBarsReset()
        val startedAt = SystemClock.uptimeMillis()
        var removed = false
        val removeOnce = {
            if (!removed) {
                removed = true
                removeKeepingBars(remove)
            }
        }
        fun attempt() {
            val decision = runCatching { decide(splashView, iconView, SystemClock.uptimeMillis() - startedAt) }
                .logFailure("splash.decide").getOrDefault(SplashExit.FADE)
            lastExit = decision
            when (decision) {
                SplashExit.REMOVE -> removeOnce()
                SplashExit.WAIT -> Choreographer.getInstance().postFrameCallback { attempt() }
                SplashExit.FADE -> fade(splashView, removeOnce)
                SplashExit.FLIGHT -> {
                    val result = runCatching { fly(splashView, iconView!!, removeOnce) }.logFailure("splash.flight")
                    flightFailure = result.exceptionOrNull()
                    if (result.isFailure) {
                        target.covering = false
                        fade(splashView, removeOnce)
                    }
                }
            }
        }
        attempt()
    }

    /** Коренът на прозореца, в който е splash изгледът (DecorView) — там лети и емблемата. */
    private fun rootOf(splashView: View): ViewGroup =
        (splashView.rootView as? ViewGroup)?.takeIf { splashView.parent != null } ?: activity.window.decorView as ViewGroup

    private fun decide(splashView: View, iconView: View?, waitedMs: Long): SplashExit {
        val decor = rootOf(splashView)
        return SplashHandoffPlan.exit(
            restored = restored,
            reducedMotion = readReducedMotion(activity),
            powerSave = activity.getSystemService(PowerManager::class.java)?.isPowerSaveMode == true,
            launchedToHome = launchedToHome(),
            icon = iconView?.let(::iconDisc),
            target = target.bounds,
            waitedMs = waitedMs,
            windowWidth = decor.width.toFloat(),
            windowHeight = decor.height.toFloat(),
        )
    }

    private fun iconDisc(icon: View): PxRect? {
        val loc = IntArray(2).also(icon::getLocationInWindow)
        return SplashHandoffPlan.iconDisc(
            loc[0].toFloat(), loc[1].toFloat(), icon.width.toFloat(), icon.height.toFloat(), icon.resources.displayMetrics.density,
        )
    }

    private fun fade(splashView: View, remove: () -> Unit) {
        animateFraction(SplashHandoffPlan.FADE_MS, onFrame = { f -> splashView.alpha = 1f - AppMotion.StandardEasing.transform(f) }, onEnd = remove)
    }

    private fun fly(splashView: View, iconView: View, remove: () -> Unit) {
        val decor = rootOf(splashView)
        val from = iconDisc(iconView)!!
        val to = target.bounds!!
        val flight = SplashFlight.create(decor, splashView, iconView, from, to)
        this.flight = flight
        try {
            flight.show(0f)
            // Истинското лого не се рисува, докато летящото е над него — без двойно лого.
            target.covering = true
            animateFraction(SplashHandoffPlan.FLIGHT_MS, onFrame = flight::show, onEnd = { flight.land(target, remove) })
        } catch (e: RuntimeException) {
            // Изгледите — както преди полета; избледняването поема (виж start).
            decor.removeView(flight.emblem)
            iconView.scaleX = 1f
            iconView.scaleY = 1f
            iconView.translationX = 0f
            iconView.translationY = 0f
            throw e
        }
    }

    /**
     * Android 12+: при показването и махането на splash изгледа core-splashscreen задава иконите в
     * лентите по темата на активността, а те трябва да са по темата на приложението (и „Тъмна“
     * тема в светла система, и екран с тъмен фон). Запазват се и се връщат веднага, а Compose ги
     * задава наново в следващия кадър ([onBarsReset] → SystemBarsAppearance).
     */
    private fun removeKeepingBars(remove: () -> Unit) {
        val window = activity.window
        val bars = runCatching { WindowCompat.getInsetsController(window, window.decorView) }.getOrNull()
        val lightStatus = bars?.isAppearanceLightStatusBars
        val lightNavigation = bars?.isAppearanceLightNavigationBars
        remove()
        if (bars != null && lightStatus != null && lightNavigation != null) {
            bars.isAppearanceLightStatusBars = lightStatus
            bars.isAppearanceLightNavigationBars = lightNavigation
        }
        onBarsReset()
    }

    private fun animateFraction(durationMs: Int, onFrame: (Float) -> Unit, onEnd: () -> Unit) {
        val animator = ValueAnimator.ofFloat(0f, 1f).apply {
            duration = durationMs.toLong()
            // Линейна част — ускорението (AppMotion.StandardEasing) е в кадъра, прозрачностите са линейни.
            interpolator = LinearInterpolator()
            addUpdateListener { onFrame(it.animatedValue as Float) }
            addListener(object : AnimatorListenerAdapter() {
                private var done = false

                // И при прекъсване (onAnimationCancel е последван от onAnimationEnd).
                override fun onAnimationEnd(animation: Animator) {
                    if (done) return
                    done = true
                    onFrame(1f)
                    onEnd()
                }
            })
        }
        animator.start()
    }
}

/**
 * Полетът: splash иконата и над нея летящата емблема (същото лого и размер като в заглавката),
 * разположена на мястото на логото в заглавката и преместена/смалена с мащаб и отместване
 * (без изкривяване — мащабът е еднакъв по двете оси).
 */
internal class SplashFlight private constructor(
    private val decor: ViewGroup,
    private val splashView: View,
    private val iconView: View?,
    val emblem: View,
    private val from: PxRect,
    private val to: PxRect,
) {
    private val offset = IntArray(2).also(decor::getLocationInWindow)

    /** Кадърът при линейна част [fraction] (0..1) — виж [SplashHandoffPlan.frame]. */
    fun show(fraction: Float) {
        val f = SplashHandoffPlan.frame(from, to, fraction)
        iconView?.apply {
            val s = f.diameter / from.width
            scaleX = s
            scaleY = s
            translationX = f.centerX - from.centerX
            translationY = f.centerY - from.centerY
        }
        val s = f.diameter / to.width
        emblem.scaleX = s
        emblem.scaleY = s
        emblem.translationX = f.centerX - to.width / 2f - offset[0]
        emblem.translationY = f.centerY - to.height / 2f - offset[1]
        emblem.alpha = f.emblemAlpha
        splashView.alpha = f.splashAlpha
    }

    /**
     * Кацане: splash изгледът (вече невидим) се маха, истинското лого се показва, а летящото —
     * същото изображение на същото място — се маха два кадъра по-късно (след като Compose е
     * нарисувал истинското): без проблясък и без празен кадър.
     */
    fun land(target: SplashLogoTarget, remove: () -> Unit) {
        show(1f)
        remove()
        target.covering = false
        decor.postOnAnimation { decor.postOnAnimation { decor.removeView(emblem) } }
    }

    companion object {
        fun create(decor: ViewGroup, splashView: View, iconView: View?, from: PxRect, to: PxRect): SplashFlight {
            val size = to.width.roundToInt()
            val emblem = emblemView(decor, size)
            decor.addView(emblem, ViewGroup.LayoutParams(size, size))
            return SplashFlight(decor, splashView, iconView, emblem, from, to)
        }

        /**
         * Като Emblem(50.dp) в заглавката: бял кръг със сянка 8% и отстъп 6% от размера, малкото лого
         * (същият bitmap) със запазени пропорции, изрязано в кръга и в същия правоъгълник, в който го
         * рисува Compose ([SplashHandoffPlan.fitRect]) — при смяната няма и половин пиксел разлика.
         */
        private fun emblemView(decor: ViewGroup, size: Int): View = ImageView(decor.context).apply {
            val pad = SplashHandoffPlan.emblemPadding(size, resources.displayMetrics.density)
            setPadding(pad, pad, pad, pad)
            background = GradientDrawable().apply {
                shape = GradientDrawable.OVAL
                setColor(Color.WHITE)
            }
            outlineProvider = ViewOutlineProvider.BACKGROUND
            clipToOutline = true
            elevation = size * 0.08f
            val logo = smallLogoBitmap(resources).asAndroidBitmap()
            setImageBitmap(logo)
            val inner = size - 2 * pad
            val fit = SplashHandoffPlan.fitRect(inner, inner, logo.width, logo.height)
            val d = drawable
            if (d != null && d.intrinsicWidth > 0 && d.intrinsicHeight > 0 && fit.width > 0) {
                scaleType = ImageView.ScaleType.MATRIX
                imageMatrix = Matrix().apply {
                    setScale(fit.width.toFloat() / d.intrinsicWidth, fit.height.toFloat() / d.intrinsicHeight)
                    postTranslate(fit.left.toFloat(), fit.top.toFloat())
                }
            } else {
                scaleType = ImageView.ScaleType.FIT_CENTER
            }
            importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
            pivotX = size / 2f
            pivotY = size / 2f
        }
    }
}
