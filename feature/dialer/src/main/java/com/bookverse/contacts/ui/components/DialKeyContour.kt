package com.bookverse.contacts.ui.components

import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.lerp

private const val Samples = 192

private fun silhouette(key: String) = when (key) {
    "1", "8" -> MaterialSilhouette.Gem
    "2", "9" -> MaterialSilhouette.Cookie6
    "3", "0" -> MaterialSilhouette.Clover8
    "4", "#" -> MaterialSilhouette.Cookie7
    "5", "*" -> MaterialSilhouette.Sunny
    "6" -> MaterialSilhouette.Cookie9
    else -> MaterialSilhouette.Cookie12
}

internal fun Modifier.dialKeyContour(key: String, idle: Color, held: Color, progress: () -> Float): Modifier = drawWithCache {
    val radius = CornerRadius(size.minDimension / 2f)
    val target by lazy(LazyThreadSafetyMode.NONE) {
        (silhouette(key).createOutline(size, layoutDirection, this) as Outline.Generic).path
    }
    val morph by lazy(LazyThreadSafetyMode.NONE) { DialKeyContour(size, target) }
    onDrawBehind {
        if (size.minDimension <= 0f) return@onDrawBehind
        val t = progress()
        when {
            t <= 0f -> drawRoundRect(idle, cornerRadius = radius)
            t >= 1f -> drawPath(target, held)
            else -> drawPath(morph.at(t), lerp(idle, held, t))
        }
    }
}

private class DialKeyContour(size: Size, target: Path) {
    private val outline = Path()
    private val points: DialKeyGeometry

    init {
        val measure = PathMeasure().apply { setPath(target, true) }
        val length = measure.length
        val xy = FloatArray(Samples * 2)
        for (i in 0 until Samples) {
            val point = measure.getPosition(length * i / Samples)
            xy[i * 2] = point.x
            xy[i * 2 + 1] = point.y
        }
        points = DialKeyGeometry(size.width, size.height, xy)
    }

    fun at(t: Float): Path {
        outline.rewind()
        for (i in 0 until Samples * 2 step 2) {
            val x = points.at(i, t)
            val y = points.at(i + 1, t)
            if (i == 0) outline.moveTo(x, y) else outline.lineTo(x, y)
        }
        outline.close()
        return outline
    }
}
