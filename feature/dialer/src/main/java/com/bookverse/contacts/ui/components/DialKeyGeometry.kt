package com.bookverse.contacts.ui.components

import kotlin.math.abs
import kotlin.math.sqrt

internal class DialKeyGeometry(width: Float, height: Float, private val held: FloatArray) {
    private val rest = FloatArray(held.size)

    init {
        val cx = width / 2f
        val cy = height / 2f
        for (i in held.indices step 2) {
            val dx = held[i] - cx
            val dy = held[i + 1] - cy
            val scale = capsuleRayScale(width, height, dx, dy)
            rest[i] = cx + dx * scale
            rest[i + 1] = cy + dy * scale
        }
    }

    fun at(coordinate: Int, progress: Float): Float = rest[coordinate] + (held[coordinate] - rest[coordinate]) * progress
}

private fun capsuleRayScale(width: Float, height: Float, dx: Float, dy: Float): Float {
    val radius = minOf(width, height) / 2f
    val segment = abs(width - height) / 2f
    val along = abs(if (width >= height) dx else dy)
    val across = abs(if (width >= height) dy else dx)
    val lengthSquared = along * along + across * across
    if (lengthSquared == 0f || radius <= 0f) return 0f
    if (across * segment >= along * radius && across > 0f) return radius / across
    val discriminant = radius * radius * lengthSquared - segment * segment * across * across
    return (segment * along + sqrt(discriminant.coerceAtLeast(0f))) / lengthSquared
}
