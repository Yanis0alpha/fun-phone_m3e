package com.bookverse.contacts.ui.screens.dialer

import androidx.compose.ui.unit.dp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DialerSheetMotionTest {
    @Test
    fun gripGivesWayToButtonsBeforeKeysAndReversesAtTheSamePosition() {
        var progress = 0f
        val motion = DialerSheetMotion(64.dp, { progress }, animate = true)
        fun appearance() = listOf(motion.labelAlpha, motion.buttons, motion.keys)

        assertEquals(listOf(1f, 0f, 0f), appearance())
        progress = 0.12f
        assertTrue(motion.labelAlpha > 0f && motion.labelAlpha < 1f)
        assertTrue(motion.buttons > 0f && motion.buttons < 1f)
        assertEquals(0f, motion.keys, 0f)
        val early = appearance()
        progress = 0.45f
        assertEquals(0f, motion.labelAlpha, 0f)
        assertTrue(motion.keys > 0f && motion.keys < motion.buttons)
        progress = 1f
        assertEquals(listOf(0f, 1f, 1f), appearance())
        progress = 0.12f
        assertEquals(early, appearance())
        progress = 0f
        assertEquals(listOf(1f, 0f, 0f), appearance())
    }

    @Test
    fun reducedMotionSwitchesPresentationsWithoutAnIntermediateTransform() {
        var progress = 0.49f
        val motion = DialerSheetMotion(48.dp, { progress }, animate = false)
        assertEquals(listOf(1f, 0f, 0f), listOf(motion.labelAlpha, motion.buttons, motion.keys))
        progress = 0.50f
        assertEquals(listOf(0f, 1f, 1f), listOf(motion.labelAlpha, motion.buttons, motion.keys))
    }
}
