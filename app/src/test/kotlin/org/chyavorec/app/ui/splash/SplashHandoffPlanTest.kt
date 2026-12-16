package org.chyavorec.app.ui.splash

import org.chyavorec.app.ui.theme.AppMotion
import org.junit.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * Решенията и геометрията на прехода от splash екрана ([SplashHandoffPlan]): кога лети логото
 * и кога само избледнява, къде е кръгът на иконата и как стига до логото в заглавката.
 */
class SplashHandoffPlanTest {
    // Телефон 1080×2400 (xxhdpi, 2,625): иконата на Android 12+ е 160 dp в средата, логото в заглавката — 50 dp.
    private val density = 2.625f
    private val icon = PxRect(330f, 990f, 420f, 420f)
    private val header = PxRect(42f, 147f, 131f, 131f)

    private fun exit(
        restored: Boolean = false,
        reduced: Boolean = false,
        powerSave: Boolean = false,
        home: Boolean = true,
        icon: PxRect? = this.icon,
        target: PxRect? = header,
        waited: Long = 0L,
    ) = SplashHandoffPlan.exit(restored, reduced, powerSave, home, icon, target, waited, 1080f, 2400f)

    @Test fun logoFliesToTheHomeHeaderOnANormalLaunch() {
        assertEquals(SplashExit.FLIGHT, exit())
    }

    @Test fun recreatedActivityRemovesTheSplashAtOnce() {
        assertEquals(SplashExit.REMOVE, exit(restored = true))
        assertEquals(SplashExit.REMOVE, exit(restored = true, reduced = true, target = null))
    }

    @Test fun reducedMotionAndBatterySaverOnlyFade() {
        assertEquals(SplashExit.FADE, exit(reduced = true))
        assertEquals(SplashExit.FADE, exit(powerSave = true))
        // И без да чакат заглавката.
        assertEquals(SplashExit.FADE, exit(reduced = true, target = null))
    }

    @Test fun launchToAnotherScreenFades() {
        // Известие, уиджет, пряк път, връзка, първо пускане или въведението с логото.
        assertEquals(SplashExit.FADE, exit(home = false))
        assertEquals(SplashExit.FADE, exit(home = false, target = null))
    }

    @Test fun missingIconFades() {
        assertEquals(SplashExit.FADE, exit(icon = null))
        assertEquals(SplashExit.FADE, exit(icon = PxRect(0f, 0f, 0f, 0f)))
    }

    @Test fun headerNotLaidOutYetWaitsBrieflyThenFades() {
        assertEquals(SplashExit.WAIT, exit(target = null, waited = 0L))
        assertEquals(SplashExit.WAIT, exit(target = null, waited = SplashHandoffPlan.TARGET_WAIT_MS - 1))
        assertEquals(SplashExit.FADE, exit(target = null, waited = SplashHandoffPlan.TARGET_WAIT_MS))
        // Появи ли се навреме — лети.
        assertEquals(SplashExit.FLIGHT, exit(waited = SplashHandoffPlan.TARGET_WAIT_MS - 1))
    }

    @Test fun unusableHeaderBoundsFade() {
        // Под горния ръб (превъртян списък), извън прозореца, без размер или не кръгло.
        assertEquals(SplashExit.FADE, exit(target = header.copy(top = -60f)))
        assertEquals(SplashExit.FADE, exit(target = header.copy(left = 1000f)))
        assertEquals(SplashExit.FADE, exit(target = header.copy(width = 0f, height = 0f)))
        assertEquals(SplashExit.FADE, exit(target = header.copy(width = 131f, height = 90f)))
    }

    @Test fun usableTargetToleratesSubPixelEdges() {
        assertTrue(SplashHandoffPlan.isUsableTarget(PxRect(-0.4f, 0f, 131f, 131.5f), 1080f, 2400f))
        assertTrue(SplashHandoffPlan.isUsableTarget(PxRect(949f, 0f, 131f, 131f), 1080f, 2400f))
        assertFalse(SplashHandoffPlan.isUsableTarget(PxRect(950f, 0f, 131f, 131f), 1080f, 2400f))
        assertFalse(SplashHandoffPlan.isUsableTarget(header, 0f, 0f))
    }

    @Test fun iconDiscIsTheCentredSplashCircle() {
        // Android 12+: изгледът е самият кръг (160 dp).
        assertEquals(PxRect(330f, 990f, 420f, 420f), SplashHandoffPlan.iconDisc(330f, 990f, 420f, 420f, density))
        // Под Android 12 (core-splashscreen): изгледът е 288 dp, кръгът от 160 dp е в средата му.
        val big = 288f * density
        val disc = SplashHandoffPlan.iconDisc(540f - big / 2f, 1200f - big / 2f, big, big, density)!!
        assertEquals(160f * density, disc.width, 0.01f)
        assertEquals(disc.width, disc.height)
        assertEquals(540f, disc.centerX, 0.01f)
        assertEquals(1200f, disc.centerY, 0.01f)
        // По-малък изглед — кръгът не е по-голям от него (и е кръг, не елипса).
        val small = SplashHandoffPlan.iconDisc(0f, 0f, 200f, 100f, density)!!
        assertEquals(PxRect(50f, 0f, 100f, 100f), small)
        assertNull(SplashHandoffPlan.iconDisc(0f, 0f, 0f, 100f, density))
    }

    @Test fun flightStartsOnTheIconAndLandsExactlyOnTheHeaderLogo() {
        val start = SplashHandoffPlan.frame(icon, header, 0f)
        assertEquals(icon.centerX, start.centerX)
        assertEquals(icon.centerY, start.centerY)
        assertEquals(icon.width, start.diameter)
        assertEquals(0f, start.emblemAlpha)
        assertEquals(1f, start.splashAlpha)

        val end = SplashHandoffPlan.frame(icon, header, 1f)
        assertEquals(header.centerX, end.centerX, 0.001f)
        assertEquals(header.centerY, end.centerY, 0.001f)
        assertEquals(header.width, end.diameter, 0.001f)
        assertEquals(1f, end.emblemAlpha)
        assertEquals(0f, end.splashAlpha)
    }

    @Test fun flightIsMonotonicAndEased() {
        var last = SplashHandoffPlan.frame(icon, header, 0f)
        for (i in 1..20) {
            val f = SplashHandoffPlan.frame(icon, header, i / 20f)
            assertTrue(f.diameter <= last.diameter, "диаметърът расте при $i")
            assertTrue(f.centerY <= last.centerY, "логото се връща надолу при $i")
            assertTrue(f.emblemAlpha >= last.emblemAlpha)
            assertTrue(f.splashAlpha <= last.splashAlpha)
            last = f
        }
        // Стандартното ускорение: по средата на времето е изминато повече от половината път.
        val mid = SplashHandoffPlan.frame(icon, header, 0.5f)
        val travelled = (icon.centerY - mid.centerY) / (icon.centerY - header.centerY)
        assertEquals(AppMotion.StandardEasing.transform(0.5f), travelled, 0.001f)
        assertTrue(travelled > 0.5f)
        // Емблемата е изцяло видима преди фонът да изчезне — бордото не „прозира“.
        val covered = SplashHandoffPlan.frame(icon, header, SplashHandoffPlan.EMBLEM_FADE_PART)
        assertEquals(1f, covered.emblemAlpha)
        assertTrue(covered.splashAlpha > 0f)
    }

    @Test fun fractionOutsideTheRangeIsClamped() {
        assertEquals(SplashHandoffPlan.frame(icon, header, 0f), SplashHandoffPlan.frame(icon, header, -0.3f))
        assertEquals(SplashHandoffPlan.frame(icon, header, 1f), SplashHandoffPlan.frame(icon, header, 1.7f))
    }

    @Test fun emblemPaddingMatchesTheComposeEmblem() {
        // Emblem(50.dp): отстъп 3 dp, закръглен до px като в Compose.
        assertEquals(6, SplashHandoffPlan.emblemPadding(100, 2f))
        assertEquals(8, SplashHandoffPlan.emblemPadding(131, 2.625f))
        assertEquals(9, SplashHandoffPlan.emblemPadding(150, 3f))
        assertEquals(5, SplashHandoffPlan.emblemPadding(75, 1.5f))
        assertEquals(8, SplashHandoffPlan.emblemPadding(138, 2.75f))
    }

    @Test fun fitRectKeepsTheAspectRatioAndRoundsLikeCompose() {
        // Портретно лого в квадратно поле: пълна височина, центрирано по ширина.
        val r = SplashHandoffPlan.fitRect(88, 88, 241, 256)
        assertEquals(IntBox(3, 0, 83, 88), r)
        // Пропорциите — до закръглянето на пиксел.
        assertEquals(241f / 256f, r.width.toFloat() / r.height, 1f / r.height)
        // Пейзажно — пълна ширина, центрирано по височина.
        assertEquals(IntBox(0, 25, 100, 50), SplashHandoffPlan.fitRect(100, 100, 200, 100))
        // Без размер — празно.
        assertEquals(IntBox(0, 0, 0, 0), SplashHandoffPlan.fitRect(0, 88, 241, 256))
    }

    @Test fun durationsComeFromTheMotionScale() {
        assertTrue(SplashHandoffPlan.FLIGHT_MS in 300..400)
        assertTrue(SplashHandoffPlan.FADE_MS < SplashHandoffPlan.FLIGHT_MS)
    }
}
