package org.chyavorec.app.ui.splash

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.drawscope.ContentDrawScope
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.node.CompositionLocalConsumerModifierNode
import androidx.compose.ui.node.DrawModifierNode
import androidx.compose.ui.node.GlobalPositionAwareModifierNode
import androidx.compose.ui.node.ModifierNodeElement
import androidx.compose.ui.node.currentValueOf
import androidx.compose.ui.platform.InspectorInfo

/**
 * Логото в заглавката на „Начало“ за прехода от splash екрана (виж SplashHandoff): къде е на
 * екрана и дали в момента летящото лого е над него. Един за активността (MainActivity) —
 * подава се на екраните с [LocalSplashLogoTarget]. Само от главната нишка.
 */
class SplashLogoTarget {
    /** Последните граници на логото (px, в прозореца); null — логото не е на екрана. */
    internal var bounds: PxRect? = null
        private set

    /**
     * Докато летящото лого е над истинското, истинското не се рисува — без двойно лого. Слага се
     * само за времето на полета и се маха в края му (и при прекъсване).
     */
    internal var covering by mutableStateOf(false)

    internal fun report(bounds: PxRect?) {
        this.bounds = bounds
    }
}

/** Целта на прехода от splash екрана; null — няма преход (тестове, preview, екран извън MainActivity). */
val LocalSplashLogoTarget = staticCompositionLocalOf<SplashLogoTarget?> { null }

/**
 * Отбелязва логото в заглавката на „Начало“ като цел на прехода от splash екрана: съобщава
 * границите му ([SplashLogoTarget]) и не го рисува, докато летящото лого е над него. Извън
 * MainActivity (без [LocalSplashLogoTarget]) — нищо.
 */
fun splashLogoTarget(): Modifier = SplashLogoTargetElement

private data object SplashLogoTargetElement : ModifierNodeElement<SplashLogoTargetNode>() {
    override fun create() = SplashLogoTargetNode()
    override fun update(node: SplashLogoTargetNode) = Unit
    override fun InspectorInfo.inspectableProperties() {
        name = "splashLogoTarget"
    }
}

private class SplashLogoTargetNode :
    Modifier.Node(), CompositionLocalConsumerModifierNode, GlobalPositionAwareModifierNode, DrawModifierNode {
    /** Целта, на която последно е съобщено мястото — за да се изчисти при махане от екрана. */
    private var reported: SplashLogoTarget? = null

    override fun onDetach() {
        // Логото излезе от екрана (друг раздел, превъртане) — вече не е цел.
        reported?.report(null)
        reported = null
    }

    override fun onGloballyPositioned(coordinates: LayoutCoordinates) {
        val t = currentValueOf(LocalSplashLogoTarget)
        if (t !== reported) reported?.report(null)
        reported = t
        if (t == null) return
        if (!coordinates.isAttached) return t.report(null)
        // Без изрязване (boundsInWindow би го смалило под ръба) — частично видимото се отхвърля в плана.
        val p = coordinates.positionInWindow()
        t.report(PxRect(p.x, p.y, coordinates.size.width.toFloat(), coordinates.size.height.toFloat()))
    }

    override fun ContentDrawScope.draw() {
        if (currentValueOf(LocalSplashLogoTarget)?.covering != true) drawContent()
    }
}
