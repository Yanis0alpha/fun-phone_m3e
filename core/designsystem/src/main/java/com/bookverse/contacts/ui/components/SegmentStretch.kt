package com.bookverse.contacts.ui.components

import kotlin.math.abs

internal data class SegmentStretch(val scale: Float = 1f, val pivot: Float = 0.5f)

private val rest = SegmentStretch()

internal fun segmentStretch(
    center: Float,
    width: Float,
    pressedCenter: Float?,
    pressedWidth: Float,
    gap: Float,
    pressed: Boolean,
): SegmentStretch {
    if (pressedCenter == null || width <= 0f || pressedWidth <= 0f) return rest
    if (pressed) return SegmentStretch(1.08f)
    if (abs(center - pressedCenter) > (width + pressedWidth) / 2 + gap + 1f) return rest
    val inset = (pressedWidth * 0.04f / width).coerceAtMost(0.1f)
    return SegmentStretch(1f - inset, if (center < pressedCenter) 0f else 1f)
}
