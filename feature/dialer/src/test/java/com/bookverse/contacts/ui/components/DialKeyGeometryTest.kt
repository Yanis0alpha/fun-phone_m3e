package com.bookverse.contacts.ui.components

import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DialKeyGeometryTest {
    @Test
    fun everyRayStartsOnTheRestingCapsuleAtAnyKeyAspectRatio() {
        for ((width, height) in listOf(56f to 56f, 112f to 48f, 192f to 52f, 48f to 96f)) {
            val held = scallops(width, height)
            val contour = DialKeyGeometry(width, height, held)
            val radius = minOf(width, height) / 2f
            for (i in held.indices step 2) {
                val x = abs(contour.at(i, 0f) - width / 2)
                val y = abs(contour.at(i + 1, 0f) - height / 2)
                val straightX = width / 2 - radius
                val straightY = height / 2 - radius
                assertEquals(radius, hypot((x - straightX).coerceAtLeast(0f), (y - straightY).coerceAtLeast(0f)), 0.0002f)
            }
        }
    }

    @Test
    fun lobesMoveContinuouslyToTheirOwnEndpointsAndRetraceOnRelease() {
        val held = scallops(120f, 60f)
        val contour = DialKeyGeometry(120f, 60f, held)
        for (i in held.indices) {
            val rest = contour.at(i, 0f)
            assertEquals(held[i], contour.at(i, 1f), 0.00002f)
            val inward = (0..20).map { contour.at(i, it / 20f) }
            assertEquals(inward, (20 downTo 0).map { contour.at(i, it / 20f) }.reversed())
            inward.forEachIndexed { step, point ->
                assertEquals(rest * (1f - step / 20f) + held[i] * (step / 20f), point, 0.00002f)
            }
        }
        assertTrue(abs(contour.at(0, 0.5f) - held[0]) > 5f)
    }

    @Test
    fun zeroAreaOrCentralPointDoesNotProduceNaN() {
        for (size in listOf(0f to 0f, 0f to 56f, 56f to 0f, 48f to 48f)) {
            val center = floatArrayOf(size.first / 2, size.second / 2)
            val contour = DialKeyGeometry(size.first, size.second, center)
            center.indices.forEach { assertEquals(center[it], contour.at(it, 0.5f), 0f) }
        }
    }

    private fun scallops(width: Float, height: Float) = FloatArray(360 * 2) { coordinate ->
        val angle = (coordinate / 2) * PI / 180
        val r = minOf(width, height) * (0.42 + 0.06 * cos(8 * angle))
        (if (coordinate % 2 == 0) width / 2 + r * cos(angle) else height / 2 + r * sin(angle)).toFloat()
    }
}
