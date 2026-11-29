package com.bookverse.contacts.ui.components

import org.junit.Assert.assertEquals
import org.junit.Test

class SegmentStretchTest {
    @Test
    fun pressedSegmentBorrowsEqualPixelsFromUnequalNeighbors() {
        val middle = segmentStretch(100f, 50f, 100f, 50f, 2f, true)
        val left = segmentStretch(49f, 48f, 100f, 50f, 2f, false)
        val right = segmentStretch(167f, 80f, 100f, 50f, 2f, false)
        assertEquals(0.5f, middle.pivot, 0f)
        assertEquals(0f, left.pivot, 0f)
        assertEquals(1f, right.pivot, 0f)
        val expansion = 50 * (middle.scale - 1f)
        assertEquals(expansion / 2, 48 * (1f - left.scale), 0.0001f)
        assertEquals(expansion / 2, 80 * (1f - right.scale), 0.0001f)
    }

    @Test
    fun physicalPositionsMirrorTheTransformInRtl() {
        val rightNeighbor = segmentStretch(50f, 48f, 0f, 48f, 2f, false)
        val leftNeighbor = segmentStretch(-50f, 48f, 0f, 48f, 2f, false)
        assertEquals(rightNeighbor.scale, leftNeighbor.scale, 0f)
        assertEquals(1f - rightNeighbor.pivot, leftNeighbor.pivot, 0f)
    }

    @Test
    fun distantUnmeasuredAndReleasedSegmentsKeepTheirOriginalSize() {
        val idle = SegmentStretch()
        assertEquals(idle, segmentStretch(150f, 48f, 50f, 48f, 2f, false))
        assertEquals(idle, segmentStretch(0f, 0f, 0f, 48f, 2f, true))
        assertEquals(idle, segmentStretch(50f, 48f, null, 48f, 2f, false))
    }
}
