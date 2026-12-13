package org.chyavorec.baselineprofile

import androidx.benchmark.macro.BaselineProfileMode
import androidx.benchmark.macro.CompilationMode
import androidx.benchmark.macro.FrameTimingMetric
import androidx.benchmark.macro.StartupMode
import androidx.benchmark.macro.StartupTimingMetric
import androidx.benchmark.macro.junit4.MacrobenchmarkRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Измерване (Macrobenchmark) на build-а `benchmarkRelease` на :app (минифициран като release,
 * създаден от Baseline Profile плъгина): студен старт без и с Baseline профила и плавността на
 * превъртането в каталога. Без проверки на числата — само отчет (в CI: macrobenchmark.yml, ръчно).
 *
 * Не върви в обикновения CI (няма устройство; android.yml само го компилира). Ръчно, на свързано
 * устройство или емулатор с API 33+:
 *     ./gradlew :baselineprofile:connectedProdBenchmarkReleaseAndroidTest \
 *         -Pandroid.testInstrumentationRunnerArguments.androidx.benchmark.enabledRules=Macrobenchmark
 * (на емулатор и `…androidx.benchmark.suppressErrors=EMULATOR` — числата там са само ориентир).
 * Резултатите (файловете …-benchmarkData.json): baselineprofile/build/outputs/connected_android_test_additional_output/.
 * При генерирането на профила (`:app:generateBaselineProfile`) плъгинът пуска само BaselineProfileRule —
 * тези тестове се пропускат.
 */
@RunWith(AndroidJUnit4::class)
class AppBenchmarks {

    @get:Rule
    val rule = MacrobenchmarkRule()

    /** Студен старт без AOT компилация — както след инсталиране без профил. */
    @Test
    fun startupWithoutBaselineProfile() = startup(CompilationMode.None())

    /** Студен старт с Baseline профила (както след инсталиране от Google Play или с ProfileInstaller). */
    @Test
    fun startupWithBaselineProfile() = startup(CompilationMode.Partial(baselineProfileMode = BaselineProfileMode.Require))

    /** Плавността (времето на кадрите) при превъртане на каталога, с Baseline профила. */
    @Test
    fun catalogScroll() {
        var loaded = false
        rule.measureRepeated(
            packageName = targetPackage(),
            metrics = listOf(FrameTimingMetric()),
            compilationMode = CompilationMode.Partial(baselineProfileMode = BaselineProfileMode.Require),
            iterations = SCROLL_ITERATIONS,
            setupBlock = {
                // Въведението и обяснението за известията — само първия път (пазят се в приложението).
                coldStartToHome()
                loaded = openCatalogForBenchmark()
            },
        ) {
            // Без зареден каталог (няма мрежа) — нищо за превъртане; измерването остава празно.
            if (loaded) scrollCatalogForBenchmark()
        }
    }

    private fun startup(mode: CompilationMode) {
        var prepared = false
        rule.measureRepeated(
            packageName = targetPackage(),
            metrics = listOf(StartupTimingMetric()),
            compilationMode = mode,
            iterations = STARTUP_ITERATIONS,
            startupMode = StartupMode.COLD,
            setupBlock = {
                // Веднъж: въведението да не влиза в измерването (след това процесът се спира и
                // всяко измерване е истински студен старт към „Начало“).
                if (!prepared) {
                    coldStartToHome()
                    prepared = true
                }
                pressHome()
            },
        ) {
            startActivityAndWait()
        }
    }

    /** applicationId на целевото приложение (както в [BaselineProfileGenerator]). */
    private fun targetPackage(): String =
        InstrumentationRegistry.getArguments().getString("androidx.benchmark.targetPackageName")
            ?.takeIf { it.isNotBlank() }
            ?: "org.chyavorec.app"

    private companion object {
        const val STARTUP_ITERATIONS = 10
        const val SCROLL_ITERATIONS = 5
    }
}
