package com.bookverse.contacts.ui.components

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.center
import androidx.compose.ui.graphics.Matrix
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import kotlin.random.Random

/** Official static Material silhouettes without requiring the newer Compose MaterialShapes API. */
enum class MaterialSilhouette(private val data: String) : Shape {
    Gem(MaterialShapePaths.GEM),
    Cookie6(MaterialShapePaths.COOKIE_6),
    Cookie7(MaterialShapePaths.COOKIE_7),
    Cookie9(MaterialShapePaths.COOKIE_9),
    Cookie12(MaterialShapePaths.COOKIE_12),
    Clover8(MaterialShapePaths.CLOVER_8),
    Sunny(MaterialShapePaths.SUNNY);

    // Strip the drawable's export margins, but preserve the geometry and aspect ratio.
    private val centered by lazy {
        PathParser().parsePathString(data).toPath().apply {
            val bounds = getBounds()
            translate(-bounds.center)
            val factor = 1f / maxOf(bounds.width, bounds.height)
            transform(Matrix().apply { scale(factor, factor) })
        }
    }

    override fun createOutline(size: Size, layoutDirection: LayoutDirection, density: Density): Outline =
        Outline.Generic(Path().apply {
            addPath(centered)
            transform(Matrix().apply { scale(size.minDimension, size.minDimension) })
            translate(size.center)
        })
}

val CookiePlate: Shape = MaterialSilhouette.Cookie6

fun expressiveShape(key: String): Shape {
    val mixedHash = key.hashCode() * -1640531527
    return MaterialSilhouette.entries[(mixedHash ushr 16) % MaterialSilhouette.entries.size]
}

private data class Motif(val outline: Outline, val offset: Offset, val center: Offset, val angle: Float)

@Composable
fun Modifier.materialShapePattern(key: String): Modifier {
    val scheme = MaterialTheme.colorScheme
    val petal = lerp(scheme.surfaceContainerHigh, scheme.primary, 0.36f)
    val stone = scheme.outlineVariant
    return drawWithCache {
        val random = Random(key.hashCode())
        val shapes = MaterialSilhouette.entries.shuffled(random)
        val motifs = List(4) { i ->
            val side = (size.minDimension * (0.38f + random.nextFloat() * 0.16f)).coerceAtMost(216.dp.toPx())
            val right = (i % 2 == 0) == (layoutDirection == LayoutDirection.Ltr)
            val x = if (right) size.width - side * 0.65f else -side * 0.34f
            val y = (size.height - side * 0.60f) * i / 3f - side * (0.12f + 0.12f * random.nextFloat())
            val outline = shapes[i].createOutline(Size(side, side), layoutDirection, this)
            Motif(outline, Offset(x, y), Offset(side / 2, side / 2), random.nextFloat() * 48f - 24f)
        }
        onDrawBehind {
            clipRect {
                motifs.forEachIndexed { i, motif ->
                    translate(motif.offset.x, motif.offset.y) {
                        rotate(motif.angle, motif.center) {
                            drawOutline(motif.outline, if (i % 3 == 1) stone else petal, alpha = if (i % 3 == 1) 0.34f else 0.56f)
                        }
                    }
                }
            }
        }
    }
}
