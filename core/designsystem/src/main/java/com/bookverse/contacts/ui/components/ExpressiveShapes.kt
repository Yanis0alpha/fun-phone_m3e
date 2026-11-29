package com.bookverse.contacts.ui.components

import androidx.compose.foundation.shape.GenericShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

private fun scallopedShape(lobes: Int, depth: Double): Shape {
    val steps = lobes * 4
    val step = 2 * PI / steps
    val knots = List(steps) { i ->
        val t = i * step
        val r = 1.0 - depth * (1.0 - cos(lobes * t))
        val dr = -depth * lobes * sin(lobes * t)
        val point = Offset(((1 + r * cos(t)) / 2).toFloat(), ((1 + r * sin(t)) / 2).toFloat())
        val tangent = Offset(((dr * cos(t) - r * sin(t)) * step / 6).toFloat(), ((dr * sin(t) + r * cos(t)) * step / 6).toFloat())
        point to tangent
    }
    return GenericShape { size, _ ->
        val start = knots.first().first
        moveTo(start.x * size.width, start.y * size.height)
        knots.forEachIndexed { i, (p, tangent) ->
            val (next, nextTangent) = knots[(i + 1) % steps]
            val a = p + tangent
            val b = next - nextTangent
            cubicTo(a.x * size.width, a.y * size.height, b.x * size.width, b.y * size.height, next.x * size.width, next.y * size.height)
        }
        close()
    }
}

val CookiePlate: Shape = scallopedShape(6, 0.082)
private val gem = GenericShape { size, _ ->
    val w = size.width
    val h = size.height
    moveTo(w * 0.50f, h)
    cubicTo(w * 0.40f, h, w * 0.02f, h * 0.87f, 0f, h * 0.77f)
    cubicTo(0f, h * 0.61f, w * 0.035f, h * 0.31f, w * 0.12f, h * 0.21f)
    cubicTo(w * 0.19f, h * 0.12f, w * 0.37f, 0f, w * 0.50f, 0f)
    cubicTo(w * 0.63f, 0f, w * 0.81f, h * 0.12f, w * 0.88f, h * 0.21f)
    cubicTo(w * 0.965f, h * 0.31f, w, h * 0.61f, w, h * 0.77f)
    cubicTo(w * 0.98f, h * 0.87f, w * 0.60f, h, w * 0.50f, h)
    close()
}

private val silhouettes = listOf(
    gem, CookiePlate, scallopedShape(7, 0.078), scallopedShape(9, 0.056),
    scallopedShape(12, 0.046), scallopedShape(8, 0.12), scallopedShape(4, 0.145),
)

fun expressiveShape(key: String): Shape {
    val mixedHash = key.hashCode() * -1640531527
    return silhouettes[(mixedHash ushr 16) % silhouettes.size]
}

private data class Motif(val outline: Outline, val offset: Offset, val center: Offset, val angle: Float)

@Composable
fun Modifier.materialShapePattern(key: String): Modifier {
    val scheme = MaterialTheme.colorScheme
    val petal = lerp(scheme.surfaceContainerHigh, scheme.primary, 0.36f)
    val stone = scheme.outlineVariant
    return drawWithCache {
        val random = Random(key.hashCode())
        val shapes = silhouettes.shuffled(random)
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
