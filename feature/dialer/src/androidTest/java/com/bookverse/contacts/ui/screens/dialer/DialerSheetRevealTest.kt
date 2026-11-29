package com.bookverse.contacts.ui.screens.dialer

import androidx.activity.ComponentActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.unit.dp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class DialerSheetRevealTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun actualButtonsRevealFromTheGripAndRetraceTheSameWidth() {
        val progress = mutableFloatStateOf(0f)
        val motion = DialerSheetMotion(64.dp, { progress.floatValue }, animate = true)
        compose.setContent {
            MaterialTheme {
                CompositionLocalProvider(LocalDialerSheetMotion provides motion) {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Box(Modifier.size(320.dp, 80.dp).background(Color.Magenta).testTag("header")) {
                            DialerSheetActionGroup(true, {}, {}, {}, {}, {})
                        }
                    }
                }
            }
        }
        fun visibleColumns(at: Float): Int {
            compose.runOnIdle { progress.floatValue = at }
            val pixels = compose.onNodeWithTag("header").captureToImage().toPixelMap()
            val background = pixels[0, 0].toArgb()
            return (0 until pixels.width).count { x ->
                (0 until pixels.height).any { y -> pixels[x, y].toArgb() != background }
            }
        }

        val grip = visibleColumns(0f)
        val partial = visibleColumns(0.25f)
        val group = visibleColumns(1f)
        assertEquals(with(compose.density) { 32.dp.toPx() }, grip.toFloat(), 2f)
        assertTrue("Expected a widening grip: $grip → $partial → $group", grip < partial && partial < group)
        assertEquals(partial, visibleColumns(0.25f))
        assertEquals(grip, visibleColumns(0f))
    }
}
