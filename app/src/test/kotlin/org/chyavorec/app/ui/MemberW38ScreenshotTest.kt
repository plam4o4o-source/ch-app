package org.chyavorec.app.ui

import android.app.Application
import android.content.Context
import android.graphics.Bitmap
import android.hardware.Sensor
import android.hardware.SensorManager
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.Snapshot
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.runBlocking
import org.chyavorec.app.FakeMemberBridge
import org.chyavorec.app.TestBackend
import org.chyavorec.app.di.AppContainer
import org.chyavorec.app.ui.components.LocalAgslEnabled
import org.chyavorec.app.ui.components.LocalNavAnimatedScope
import org.chyavorec.app.ui.components.LocalReducedMotion
import org.chyavorec.app.ui.components.LocalSharedScope
import org.chyavorec.app.ui.components.sharedBoundsKey
import org.chyavorec.app.ui.screens.member.DuesStampsGrid
import org.chyavorec.app.ui.screens.member.DuesStampsStrip
import org.chyavorec.app.ui.screens.member.MEMBER_CARD_KEY
import org.chyavorec.app.ui.screens.member.MemberCardFace
import org.chyavorec.app.ui.screens.member.MemberCardFlip
import org.chyavorec.app.ui.screens.member.MemberPhase
import org.chyavorec.app.ui.screens.member.MemberUi
import org.chyavorec.app.ui.screens.my.LocalFixedCardTilt
import org.chyavorec.app.ui.screens.my.MemberHubUi
import org.chyavorec.app.ui.screens.my.MemberWalletCard
import org.chyavorec.app.ui.screens.my.Tilt
import org.chyavorec.app.ui.theme.ChitalishteTheme
import org.chyavorec.app.ui.theme.ThemeMode
import org.chyavorec.app.ui.theme.ThemePalette
import org.chyavorec.app.ui.theme.ThemeStyle
import org.chyavorec.core.FixedClock
import org.chyavorec.data.members.DuesYear
import org.chyavorec.data.members.MemberCard
import org.chyavorec.data.members.MemberDues
import org.chyavorec.data.members.MemberQr
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import org.robolectric.shadows.ShadowSensor
import java.io.File
import java.time.Instant
import kotlin.math.abs
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * Вълна 38 „card“, снимки `w38-card-*.png`: розетките за годините членство (първа година, 1, 7, 25 и
 * 50; тясно и с шрифт 2.0), златният отблясък по наклона, ударът на новоплатения печат, прелитането на
 * картата от „Моето“ и че сензорът работи само за предната карта. Фалшиви данни, без мрежа.
 */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(application = Application::class, qualifiers = "bg-w411dp-h1400dp-xhdpi")
class MemberW38ScreenshotTest {
    @get:Rule val compose = createComposeRule()
    private val app get() = ApplicationProvider.getApplicationContext<Application>()
    private val backend = TestBackend()
    private val clock = FixedClock(Instant.parse("2026-12-18T10:00:00Z"))
    private val outDir = File("build/reports/screenshots").apply { mkdirs() }
    private lateinit var container: AppContainer

    private val card = MemberCard(
        organization = "НЧ „Васил Левски – 1922“", memberNumber = "7", fullName = "Мария Иванова",
        kind = "regular", kindText = "Действителен член", since = "2019-02-01", status = "active", statusText = "Активно членство",
        duesYear = 2026, duesStatus = "paid",
    )
    private val ui = MemberUi(
        phase = MemberPhase.SIGNED_IN, card = card, qr = MemberQr(FakeMemberBridge.LIVE_QR, "2026-12-18T10:05:00Z"),
        qrReceivedAtMillis = clock.now().toEpochMilli(), qrLifetimeMillis = 300_000,
    )
    private val dues = MemberDues(
        year = 2026, amount = 10.0, deadline = "2026-12-31", status = "paid",
        years = listOf(DuesYear(2026, "paid", 10.0, "2026-12-17"), DuesYear(2025, "paid", 10.0, "2025-02-14"), DuesYear(2024, "paid", 8.0, "2024-05-20")),
    )

    private fun years(n: Int) = card.copy(since = "${2026 - n}-02-01")

    @Before fun setUp() {
        backend.start()
        container = backend.container(app, clock)
        // DataStore е общ за процеса: розетките вече са избродирани, печатите — още не са виждани.
        moments(stamps = null, rosettes = 100)
    }

    @After fun tearDown() {
        runCatching { backend.shutdown() }
    }

    private fun moments(stamps: List<Int>?, rosettes: Int) = runBlocking {
        container.memberMoments.clear()
        if (stamps != null) container.memberMoments.addStamps(stamps)
        container.memberMoments.setRosettes(rosettes)
    }

    private fun show(
        mode: ThemeMode = ThemeMode.LIGHT,
        palette: ThemePalette = ThemePalette.YAVORETS,
        reduced: Boolean? = false,
        agsl: Boolean = true,
        content: @Composable () -> Unit,
    ) {
        compose.setContent {
            CompositionLocalProvider(LocalAppContainer provides container, LocalReducedMotion provides reduced, LocalAgslEnabled provides agsl) {
                ChitalishteTheme(mode = mode, style = ThemeStyle(palette)) {
                    Column(
                        Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                    ) { content() }
                }
            }
        }
    }

    private fun save(name: String) {
        val bmp = compose.onRoot().captureToImage().asAndroidBitmap()
        File(outDir, "$name.png").outputStream().use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    private fun shot(name: String) {
        compose.waitForIdle()
        save(name)
    }

    private fun cards() = compose.onAllNodes(hasContentDescription("Членска карта", substring = true, ignoreCase = true)).fetchSemanticsNodes()

    // ── Розетките ─────────────────────────────────────────────────────────

    private fun yearsColumn(mode: ThemeMode, palette: ThemePalette, name: String) {
        val tilt = Tilt()
        show(mode, palette) { for (n in listOf(0, 1, 7, 25, 50)) MemberCardFace(years(n), tilt = tilt) }
        shot(name)
        // Розетките не правят картата по-висока: на телефон тя е точно с пропорциите на карта.
        val sizes = cards().map { it.size }
        assertEquals(5, sizes.size)
        for (s in sizes) assertTrue(abs(s.width / 1.586f - s.height) <= 2f, "$s не е с пропорциите на карта")
    }

    @Test fun yearsLight() = yearsColumn(ThemeMode.LIGHT, ThemePalette.YAVORETS, "w38-card-01-years-light")

    @Test fun yearsNightDark() = yearsColumn(ThemeMode.DARK, ThemePalette.NIGHT, "w38-card-02-years-night-dark")

    /** Без дата няма розетки и няма дупка; с шрифт 2.0 и в тясно картата расте — розетките са в наличния въздух. */
    @Test fun yearsLargeFontAndNarrow() {
        show {
            MemberCardFace(card.copy(since = ""))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                MemberCardFace(years(7), Modifier.width(230.dp))
            }
            val density = LocalDensity.current
            CompositionLocalProvider(LocalDensity provides Density(density.density, fontScale = 2f)) {
                MemberCardFace(years(25).copy(fullName = "Мария-Магдалена Петрова Константинова"))
                MemberCardFace(years(57))
            }
        }
        shot("w38-card-03-years-font2-narrow")
    }

    @Config(qualifiers = "bg-w840dp-h900dp-mdpi")
    @Test fun yearsTablet() {
        show { for (n in listOf(7, 50)) MemberCardFace(years(n), Modifier.width(480.dp), tilt = Tilt()) }
        shot("w38-card-04-years-tablet")
    }

    /** Първото отваряне на картата: розетките се бродират една по една — и само веднъж. */
    @Test fun rosettesAreSewnOnce() {
        moments(stamps = null, rosettes = 0)
        compose.mainClock.autoAdvance = false
        show { MemberCardFlip(card, ui, qrShown = true, passShown = false, showBack = false, onToggle = {}, onFullscreen = {}) }
        advanceUntil { runBlocking { container.memberMoments.rosettes() } == 7 }
        advance(1_100)
        save("w38-card-05-sewing")
        advance(4_000)
        save("w38-card-06-sewn")
        assertEquals(7, runBlocking { container.memberMoments.rosettes() })
    }

    // ── Отблясъкът ────────────────────────────────────────────────────────

    private fun sheen(name: String, mode: ThemeMode, agsl: Boolean) {
        show(mode, agsl = agsl) {
            for (at in listOf(Offset(-0.7f, 0.2f), Offset.Zero, Offset(0.6f, -0.4f))) {
                MemberCardFace(card, tilt = Tilt().apply { x = at.x; y = at.y })
            }
            // Без наклон (задната карта, намалено движение) — без отблясък.
            MemberCardFace(card)
        }
        shot(name)
    }

    @Test fun sheenLight() = sheen("w38-card-07-sheen-light", ThemeMode.LIGHT, agsl = true)

    @Test fun sheenDark() = sheen("w38-card-08-sheen-dark", ThemeMode.DARK, agsl = true)

    @Test fun sheenFallback() = sheen("w38-card-09-sheen-fallback", ThemeMode.LIGHT, agsl = false)

    /** Сензорът: само за предната карта; не и за задната в портфейла, под QR кода и при намалено движение. */
    @Test fun onlyTheFrontCardListensToTheSensor() {
        val sensors = shadowOf(app.getSystemService(Context.SENSOR_SERVICE) as SensorManager)
        sensors.addSensor(ShadowSensor.newInstance(Sensor.TYPE_GAME_ROTATION_VECTOR))
        val hub = MemberHubUi(ready = true, signedIn = true, card = card, dues = dues)
        var front by mutableStateOf(false)
        var flip by mutableStateOf(false)
        var back by mutableStateOf(false)
        var reduced by mutableStateOf(false)
        compose.setContent {
            CompositionLocalProvider(LocalAppContainer provides container, LocalReducedMotion provides reduced) {
                ChitalishteTheme(mode = ThemeMode.LIGHT) {
                    if (flip) MemberCardFlip(card, ui, qrShown = true, passShown = false, showBack = back, onToggle = {}, onFullscreen = {})
                    else MemberWalletCard(hub, front, onOpen = {}, onSwap = {})
                }
            }
        }
        fun listening(): Int {
            compose.waitForIdle()
            return sensors.listeners.size
        }
        assertEquals(0, listening(), "задната карта")
        front = true
        assertEquals(1, listening(), "предната карта")
        reduced = true
        assertEquals(0, listening(), "намалено движение")
        reduced = false
        flip = true
        assertEquals(1, listening(), "екранът на картата")
        back = true
        assertEquals(0, listening(), "QR кодът")
        back = false
        front = false
        flip = false
        assertEquals(0, listening(), "пак отзад")
    }

    // ── Печатът се удря ───────────────────────────────────────────────────

    private fun advance(ms: Long) = compose.mainClock.advanceTimeBy(ms)

    /** Смяна на състояние при спрян часовник: видима за композицията веднага. */
    private fun set(change: () -> Unit) = compose.runOnUiThread {
        change()
        Snapshot.sendApplyNotifications()
    }

    /** Кадър по кадър, докато [done] (записът в DataStore е във фонова нишка). */
    private fun advanceUntil(done: () -> Boolean) {
        val until = System.currentTimeMillis() + 10_000
        while (!done()) {
            check(System.currentTimeMillis() < until) { "не се случи навреме" }
            compose.mainClock.advanceTimeByFrame()
            Thread.sleep(5)
        }
        Thread.sleep(50)
    }

    private fun seen() = runBlocking { container.memberMoments.stamps() }

    @Composable private fun Stamps() {
        DuesStampsGrid(dues, onPay = {})
        DuesStampsStrip(dues)
    }

    /** Платено след последното виждане: печатът за 2026 пада, после стои; следващия път — направо. */
    @Test fun newlyPaidYearIsStampedOnce() {
        moments(stamps = listOf(2024, 2025), rosettes = 7)
        compose.mainClock.autoAdvance = false
        show { DuesStampsGrid(dues, onPay = {}) }
        advanceUntil { seen() == setOf(2024, 2025, 2026) }
        // Записът е преди удара: печатът още е във въздуха.
        advance(96)
        save("w38-card-10-stamp-falling")
        advance(160)
        save("w38-card-11-stamp-ink")
        advance(2_000)
        save("w38-card-12-stamp-landed")
    }

    /** Първо отваряне (или първи вход): цялата история се записва тихо — нищо не се удря. */
    @Test fun firstVisitRecordsTheHistorySilently() {
        moments(stamps = null, rosettes = 7)
        show(ThemeMode.DARK, ThemePalette.NIGHT) { Stamps() }
        compose.waitUntil(10_000) { seen() == setOf(2024, 2025, 2026) }
        shot("w38-card-13-stamps-night-dark")
    }

    @Test fun reducedMotionStampsAreSimplyThere() {
        moments(stamps = listOf(2024, 2025), rosettes = 0)
        show(reduced = true) {
            Stamps()
            MemberCardFlip(card, ui, qrShown = true, passShown = false, showBack = false, onToggle = {}, onFullscreen = {})
        }
        compose.waitUntil(10_000) { seen() == setOf(2024, 2025, 2026) }
        compose.waitUntil(10_000) { runBlocking { container.memberMoments.rosettes() } == 7 }
        shot("w38-card-14-reduced")
    }

    /** Android 8: без шейдъри и споделени елементи — същата карта с градиенти, ударът с прозрачност. */
    @Config(sdk = [26])
    @Test fun android8() {
        moments(stamps = listOf(2024, 2025), rosettes = 0)
        show {
            MemberCardFlip(card, ui, qrShown = true, passShown = false, showBack = false, onToggle = {}, onFullscreen = {})
            Stamps()
        }
        compose.waitUntil(10_000) { seen() == setOf(2024, 2025, 2026) }
        compose.waitUntil(10_000) { runBlocking { container.memberMoments.rosettes() } == 7 }
        shot("w38-card-15-android8")
    }

    // ── Картата прелита в екрана си ───────────────────────────────────────

    /** Общите граници с „Моето“: по средата на прехода картата е между двете си места, в края — на своето. */
    @OptIn(ExperimentalSharedTransitionApi::class)
    @Test fun cardFliesFromTheHub() {
        val hub = MemberHubUi(ready = true, signedIn = true, card = card, dues = dues)
        var open by mutableStateOf(false)
        compose.mainClock.autoAdvance = false
        show {
            SharedTransitionLayout(Modifier.fillMaxSize()) {
                CompositionLocalProvider(LocalSharedScope provides this) {
                    AnimatedContent(open, transitionSpec = { fadeIn(tween(400)) togetherWith fadeOut(tween(400)) }, label = "nav") { screen ->
                        CompositionLocalProvider(LocalNavAnimatedScope provides this, LocalFixedCardTilt provides Offset.Zero) {
                            if (screen) {
                                Box(Modifier.fillMaxSize().padding(top = 700.dp)) {
                                    MemberCardFlip(
                                        card, ui, qrShown = true, passShown = false, showBack = false, onToggle = {}, onFullscreen = {},
                                        modifier = Modifier.fillMaxWidth().sharedBoundsKey(MEMBER_CARD_KEY),
                                    )
                                }
                            } else {
                                Box(Modifier.fillMaxSize()) { MemberWalletCard(hub, front = true, onOpen = {}) }
                            }
                        }
                    }
                }
            }
        }
        advance(500)
        set { open = true }
        advance(160)
        save("w38-card-16-flight")
        // Споделените граници се движат: никоя карта не е вече на крайното си място.
        val density = 2f
        val mid = cards().map { it.boundsInRoot.top }
        assertTrue(mid.any { it > 40f * density && it < 690f * density }, "картата е по пътя: $mid")
        advance(3_000)
        val end = cards()
        assertEquals(1, end.size)
        assertEquals((700 + 16) * density, end.single().boundsInRoot.top, 2f)
        // И обратно.
        set { open = false }
        advance(3_000)
        assertTrue(cards().single().boundsInRoot.top < 40f * density)
    }
}
