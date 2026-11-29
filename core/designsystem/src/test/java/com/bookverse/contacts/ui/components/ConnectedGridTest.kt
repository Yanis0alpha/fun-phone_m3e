package com.bookverse.contacts.ui.components

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.unit.dp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test

class ConnectedGridTest {
    @Test
    fun fontSizeAndUsableWidthDetermineTheColumnCount() {
        assertEquals(1, groupColumnCount(328.dp, 1f))
        assertEquals(2, groupColumnCount(728.dp, 1f))
        assertEquals(1, groupColumnCount(728.dp, 1.5f))
    }

    @Test
    fun incompleteFinalRowClosesEachColumnAtItsOwnLastTile() {
        val single = RoundedCornerShape(24.dp)
        val first = RoundedCornerShape(24.dp, 24.dp, 4.dp, 4.dp)
        val last = RoundedCornerShape(4.dp, 4.dp, 24.dp, 24.dp)
        assertEquals(listOf(first, single, last), (0..2).map { connectedRowShape(it, 2, 2) })
        assertEquals(RoundedCornerShape(4.dp), connectedRowShape(2, 6, 2))
    }

    @Test
    fun identitySelectsAVariedButRepeatableSilhouette() {
        val keys = (1..64).map { "contact-$it" } + "polygenelubricants"
        val shapes = keys.associateWith(::expressiveShape)
        assertTrue(shapes.values.distinct().size >= 4)
        for (key in keys.reversed()) assertSame(shapes.getValue(key), expressiveShape(key))
    }
}
