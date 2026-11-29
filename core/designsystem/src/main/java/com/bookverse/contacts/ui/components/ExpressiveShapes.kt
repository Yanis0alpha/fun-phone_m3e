package com.bookverse.contacts.ui.components

import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.translate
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

private val silhouettes: List<Shape> = listOf(
    CircleShape,
    RoundedCornerShape(28),
    RoundedCornerShape(topStartPercent = 50, topEndPercent = 50, bottomEndPercent = 20, bottomStartPercent = 20),
    RoundedCornerShape(topStartPercent = 50, topEndPercent = 24, bottomEndPercent = 50, bottomStartPercent = 24),
    scallopedShape(4, 0.09),
    scallopedShape(8, 0.045),
)

fun expressiveShape(key: String): Shape {
    val mixedHash = key.hashCode() * -1640531527
    return silhouettes[(mixedHash ushr 16) % silhouettes.size]
}

@Composable
fun Modifier.materialShapePattern(key: String): Modifier {
    val tone = MaterialTheme.colorScheme.onSurfaceVariant
    return drawWithCache {
        val random = Random(key.hashCode())
        val motifs = List(4) { i ->
            val side = size.minDimension * (0.36f + random.nextFloat() * 0.22f)
            val x = if (i % 2 == 0) -side * 0.32f else size.width - side * 0.67f
            val y = size.height * (i + random.nextFloat() * 0.6f) / 4 - side * 0.2f
            val outline = silhouettes.random(random).createOutline(Size(side, side), layoutDirection, this)
            Triple(outline, x, y)
        }
        onDrawBehind {
            clipRect {
                motifs.forEachIndexed { i, (outline, x, y) ->
                    translate(x, y) { drawOutline(outline, tone, alpha = if (i % 2 == 0) 0.075f else 0.055f) }
                }
            }
        }
    }
}
