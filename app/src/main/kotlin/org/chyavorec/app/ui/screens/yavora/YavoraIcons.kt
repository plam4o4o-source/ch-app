package org.chyavorec.app.ui.screens.yavora

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathNode
import androidx.compose.ui.graphics.vector.addPathNodes
import androidx.compose.ui.graphics.vector.group
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** Цветовете на знака „лист-балон“ — същите като на сайта, еднакви във всички теми. */
internal object YavoraColors {
    val Gold = Color(0xFFD4B45C)
    val Ink = Color(0xFF1A1208)
    val Burgundy = Color(0xFF6B1F2A)
}

/**
 * „Лист-балон“ — знакът на ЯВОРА от сайта: яворово листо като балонче за разговор, а трите ромба
 * от шевица са точките „пише…“.
 */
internal object YavoraIcons {
    private const val LEAF = "M50 4 Q56 13 60 19 Q63 23 64 27 Q73 20 84 21 Q80 31 74 39 Q84 43 92 52 Q80 57 68 57 Q59 59 55 66 " +
        "Q53 70 53 73 Q51 75 50 75 Q49 75 47 73 Q47 70 45 66 Q41 59 32 57 Q20 57 8 52 Q16 43 26 39 Q20 31 16 21 Q27 20 36 27 Q37 23 40 19 Q44 13 50 4 Z"
    private const val STEM = "M50 72 C50 82 44 90 33 93"
    private const val LEFT = "M33 39.4 L38.6 45 L33 50.6 L27.4 45 Z"
    private const val MIDDLE = "M50 39.4 L55.6 45 L50 50.6 L44.4 45 Z"
    private const val RIGHT = "M67 39.4 L72.6 45 L67 50.6 L61.4 45 Z"

    /** Цветният знак: златно листо, среден ромб — бордо. Стои върху тъмен кръг ([YavoraAvatar]). */
    val Leaf: ImageVector by lazy {
        build("YavoraLeaf") {
            val gold = SolidColor(YavoraColors.Gold)
            addPath(nodes(LEAF), fill = gold, stroke = gold, strokeLineWidth = 5f, strokeLineJoin = StrokeJoin.Round)
            addPath(nodes(STEM), stroke = gold, strokeLineWidth = 6f, strokeLineCap = StrokeCap.Round)
            addPath(nodes(LEFT), fill = SolidColor(YavoraColors.Ink))
            addPath(nodes(MIDDLE), fill = SolidColor(YavoraColors.Burgundy))
            addPath(nodes(RIGHT), fill = SolidColor(YavoraColors.Ink))
        }
    }

    /** Едноцветният знак — оцветява се като всяка икона (`tint`); ромбовете са изрязани в листото. */
    val Mono: ImageVector by lazy {
        build("YavoraMono") {
            val ink = SolidColor(Color.Black)
            addPath(nodes("$LEAF $LEFT $MIDDLE $RIGHT"), pathFillType = PathFillType.EvenOdd, fill = ink)
            addPath(nodes(LEAF), stroke = ink, strokeLineWidth = 5f, strokeLineJoin = StrokeJoin.Round)
            addPath(nodes(STEM), stroke = ink, strokeLineWidth = 6f, strokeLineCap = StrokeCap.Round)
        }
    }

    private fun nodes(path: String): List<PathNode> = addPathNodes(path)

    private fun build(name: String, block: ImageVector.Builder.() -> Unit): ImageVector =
        ImageVector.Builder(name, defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 100f, viewportHeight = 100f)
            .group(translationY = 3f, block = block)
            .build()
}

/** Знакът върху тъмния кръг — „лицето“ на ЯВОРА в разговора. Декоративен: името е в текста. */
@Composable
internal fun YavoraAvatar(size: Dp, modifier: Modifier = Modifier) {
    Box(modifier.size(size).background(YavoraColors.Ink, CircleShape).clearAndSetSemantics { }, contentAlignment = Alignment.Center) {
        Image(YavoraIcons.Leaf, contentDescription = null, modifier = Modifier.fillMaxSize().padding(size * 0.16f))
    }
}
