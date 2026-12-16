package org.chyavorec.app.ui.theme

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.SpringSpec
import androidx.compose.animation.core.spring

/**
 * Единната схема на движението: пружините са тук, а не настроени поотделно във всеки
 * компонент. Стойностите са тези на изразителната схема на Material 3 (MotionScheme):
 *
 * - „пространствени“ (позиция, размер, мащаб) — с лек отскок;
 * - „ефекти“ (цвят, прозрачност) — без отскок, за да не „мига“ цветът.
 *
 * Бърза — малки елементи (икона, бутон, етикет); обичайна — части от екрана (карта,
 * лист); бавна — голямо движение на цял екран. При намалено движение извикващият
 * избира `snap()` вместо пружина (виж rememberReducedMotion).
 */
object AppMotion {
    fun <T> fastSpatial(): SpringSpec<T> = spring(dampingRatio = 0.6f, stiffness = 800f)
    fun <T> defaultSpatial(): SpringSpec<T> = spring(dampingRatio = 0.8f, stiffness = 380f)
    fun <T> slowSpatial(): SpringSpec<T> = spring(dampingRatio = 0.8f, stiffness = 200f)

    fun <T> fastEffects(): SpringSpec<T> = spring(dampingRatio = 1f, stiffness = 3800f)
    fun <T> defaultEffects(): SpringSpec<T> = spring(dampingRatio = 1f, stiffness = 1600f)
    fun <T> slowEffects(): SpringSpec<T> = spring(dampingRatio = 1f, stiffness = 800f)

    /**
     * Единната скала на времетраенията (ms) за `tween`. Вместо число на място — една от тези:
     * QuickMs — смяна на цвят/прозрачност на малък елемент; ShortMs — етикет, чип, малка карта;
     * MediumMs — част от екрана; LongMs — голям или „церемониален“ момент; StitchMs — бродиране
     * на един бод/мотив. StaggerMs — отместването между поредни елементи (списък, вълна) или
     * кратко изчакване, докато старото съдържание започне да изчезва.
     *
     * Изключение са само циклите (въртенето на индикатора, блясъкът на скелета, люлеенето в
     * празните екрани) и времената, които не са движение (таймаути, debounce, мрежа).
     */
    const val QuickMs = 120
    const val ShortMs = 220
    const val MediumMs = 320
    const val LongMs = 520
    const val StitchMs = 900
    const val StaggerMs = 40

    /**
     * Стандартното ускорение/забавяне на Material 3 (0.2, 0, 0, 1) за `tween` — за движение,
     * което не може да е пружина: с точно време и извън Compose (преходът от splash екрана).
     */
    val StandardEasing: Easing = CubicBezierEasing(0.2f, 0f, 0f, 1f)
}
