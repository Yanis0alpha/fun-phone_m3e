package com.bookverse.contacts.ui.components

import androidx.activity.ComponentActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.MotionDurationScale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PixelMap
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.click
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.longClick
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.unit.dp
import com.bookverse.contacts.settings.AnimationSpeed
import com.bookverse.contacts.settings.AnimationSpeed.Companion.LocalAnimationSpeed
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class NumberKeypadMorphTest {
    private var systemScale = 1f
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>(effectContext = object : MotionDurationScale {
        override val scaleFactor get() = systemScale
    })
    private val digits = mutableListOf<String>()
    private val tones = mutableListOf<String>()
    private val longPresses = mutableListOf<Int>()
    private var showPad by mutableStateOf(true)

    @Test
    fun heldKeyGrowsLobesAndReturnsWithoutMovingItsTargetOrNeighbour() {
        show()
        compose.mainClock.autoAdvance = false
        val key = key("3")
        val bounds = key.fetchSemanticsNode().boundsInRoot
        val rest = area("3")
        val neighbour = area("2")
        key.performTouchInput { down(center) }
        compose.mainClock.advanceTimeBy(48)
        val entering = area("3")
        compose.mainClock.advanceTimeBy(260)
        val held = area("3")
        assertTrue("Expected distinct resting, intermediate and held contours: $rest / $entering / $held", rest > entering && entering > held)
        assertMatchesClover(key.captureToImage().toPixelMap())
        compose.mainClock.advanceTimeBy(64)
        assertEquals(held, area("3"))
        assertEquals(neighbour, area("2"))
        assertEquals(bounds, key.fetchSemanticsNode().boundsInRoot)
        compose.runOnIdle { assertEquals(listOf("+3"), tones); assertTrue(digits.isEmpty()) }
        key.performTouchInput { up() }
        compose.runOnIdle { assertEquals(listOf("+3", "-3"), tones); assertEquals(listOf("3"), digits) }
        compose.mainClock.advanceTimeBy(80)
        val leaving = area("3")
        assertTrue(held < leaving && leaving < rest)
        compose.mainClock.advanceTimeBy(320)
        assertEquals(rest, area("3"))
    }

    @Test
    fun fastTapsDispatchBeforeThePulseAndCancellationNeverInsertsADigit() {
        show()
        compose.mainClock.autoAdvance = false
        val rest = area("3")
        key("3").performTouchInput { click() }
        key("2").performTouchInput { click() }
        compose.runOnIdle { assertEquals(listOf("3", "2"), digits); assertEquals(listOf("+3", "-3", "+2", "-2"), tones) }
        compose.mainClock.advanceTimeBy(48)
        assertTrue(area("3") < rest)
        key("3").performTouchInput { down(center) }
        compose.mainClock.advanceTimeBy(80)
        key("3").performTouchInput { cancel() }
        compose.mainClock.advanceTimeBy(320)
        assertEquals(rest, area("3"))
        compose.runOnIdle { assertEquals(listOf("3", "2"), digits); assertEquals("-3", tones.last()) }
    }

    @Test
    fun longPressesStayExclusiveAndRemovingAHeldKeyStopsItsTone() {
        show()
        key("1").performTouchInput { longClick() }
        key("5").performTouchInput { longClick() }
        key("#").performClick()
        key("*").performTouchInput { down(center) }
        compose.runOnIdle { showPad = false }
        compose.runOnIdle {
            assertEquals(listOf(1, 5), longPresses)
            assertEquals(listOf("#"), digits)
            assertEquals(listOf("+1", "-1", "+5", "-5", "+#", "-#", "+*", "-*"), tones)
        }
    }

    @Test fun motionOffChangesTheOutlineWithoutIntermediateFrames() = checkSnap(AnimationSpeed.OFF)

    @Test fun zeroSystemScaleAlsoSkipsThePulse() {
        systemScale = 0f
        checkSnap(AnimationSpeed.NORMAL)
    }

    private fun checkSnap(speed: AnimationSpeed) {
        show(speed)
        compose.mainClock.autoAdvance = false
        val rest = area("3")
        key("3").performTouchInput { down(center) }
        compose.mainClock.advanceTimeByFrame()
        val held = area("3")
        assertTrue(held < rest)
        assertMatchesClover(key("3").captureToImage().toPixelMap())
        compose.mainClock.advanceTimeByFrame()
        assertEquals(held, area("3"))
        key("3").performTouchInput { up() }
        compose.mainClock.advanceTimeByFrame()
        assertEquals(rest, area("3"))
        assertEquals(listOf("3"), digits)
    }

    private fun show(speed: AnimationSpeed = AnimationSpeed.NORMAL) {
        compose.setContent {
            CompositionLocalProvider(LocalAnimationSpeed provides speed) {
                MaterialTheme(colorScheme = lightColorScheme(primaryContainer = Color.Blue, onSurface = Color.White)) {
                    Column(Modifier.width(320.dp).background(Color.Magenta)) {
                        Box(Modifier.size(56.dp).background(Color.Blue, MaterialSilhouette.Clover8).testTag("expected-clover"))
                        if (showPad) NumberKeypad(
                            onKeyPressed = { digits += it }, onKeyDown = { tones += "+$it" }, onKeyUp = { tones += "-$it" },
                            onOneLongPress = { longPresses += 1 }, onNumberLongPress = { longPresses += it },
                            buttonSize = 56.dp, keyContainerColor = Color.Blue, accentColor = Color.Blue, vibrationPattern = "off",
                        )
                    }
                }
            }
        }
    }

    private fun key(label: String) = compose.onNode(hasClickAction() and hasText(label))

    private fun area(label: String): Int {
        val image = key(label).captureToImage().toPixelMap()
        return (0 until image.width).sumOf { x -> (0 until image.height).count { y -> image[x, y].red < 0.5f } }
    }

    private fun assertMatchesClover(actual: PixelMap) {
        val expected = compose.onNodeWithTag("expected-clover").captureToImage().toPixelMap()
        val side = minOf(actual.width, actual.height)
        var compared = 0
        var wrong = 0
        for (y in 0 until side) for (x in 0 until side) {
            val ex = x * expected.width / side
            val ey = y * expected.height / side
            if (ex in expected.width / 4..3 * expected.width / 4 && ey in expected.height / 6..5 * expected.height / 6) continue
            val a = actual[(actual.width - side) / 2 + x, (actual.height - side) / 2 + y]
            if ((expected[ex, ey].red < 0.5f) != (a.red < 0.5f)) wrong++
            compared++
        }
        assertTrue("Held perimeter differs from the Material clover: $wrong / $compared", wrong < compared * 0.06f)
    }
}
