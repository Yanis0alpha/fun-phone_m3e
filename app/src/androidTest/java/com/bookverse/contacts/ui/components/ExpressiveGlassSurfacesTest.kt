package com.bookverse.contacts.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PixelMap
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.unit.dp
import androidx.test.filters.SdkSuppress
import com.bookverse.contacts.settings.GlassEngine
import com.bookverse.contacts.settings.GlassEffects
import com.bookverse.contacts.ui.theme.LocalGlassEffects
import com.bookverse.contacts.settings.GlassAppearance
import com.bookverse.contacts.ui.theme.AccentBarStyle
import com.bookverse.contacts.ui.theme.LocalAppChromeStyle
import com.bookverse.contacts.ui.theme.LocalGlassAppearance
import dev.chrisbanes.haze.HazeState
import kotlin.math.abs
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@SdkSuppress(minSdkVersion = 31)
class ExpressiveGlassSurfacesTest {
    @get:Rule val compose = createComposeRule()

    @OptIn(ExperimentalMaterial3Api::class)
    @Test
    fun modalSamplesTheOwningScreenButNotAnExcludedSource() {
        var paint by mutableStateOf(Color.Red)
        var allowed by mutableStateOf(true)
        compose.setContent {
            MaterialTheme {
                CompositionLocalProvider(
                    LocalAppChromeStyle provides AccentBarStyle.MODERN,
                    LocalAppBackdrop provides remember { HazeState(initialBlurEnabled = true) },
                    LocalBackdropAllowed provides allowed,
                ) {
                    Box(Modifier.fillMaxSize().appBackdropSource().background(paint))
                    ExpressiveModalSheet(onDismissRequest = {}) {
                        Box(Modifier.fillMaxWidth().height(72.dp).testTag("sheet-paper"))
                    }
                }
            }
        }
        fun center() = compose.onNodeWithTag("sheet-paper").captureToImage().toPixelMap().let { it[it.width / 2, it.height / 2] }
        val red = center()
        compose.runOnIdle { paint = Color.Blue }
        val blue = center()
        assertTrue(red.red - blue.red > 0.15f && blue.blue - red.blue > 0.15f)
        compose.runOnIdle { allowed = false }
        val solid = center()
        compose.runOnIdle { paint = Color.Green }
        assertEquals(solid, center())
    }

    @Test
    fun aSeparateDialogNeitherRegistersItsBodyNorReadsTheWindowCardCache() {
        val source = HazeState(initialBlurEnabled = true)
        var base by mutableStateOf(Color.Red)
        compose.setContent {
            MaterialTheme {
                CompositionLocalProvider(LocalAppChromeStyle provides AccentBarStyle.MODERN, LocalAppBackdrop provides source,
                    LocalGlassAppearance provides GlassAppearance(cardPercent = 30), LocalGlassEffects provides GlassEffects.ON) {
                    SharedScreenPaper(base = base) {
                        Dialog(onDismissRequest = {}) {
                            AppScreenScaffold {
                                FramedSurface(Modifier.size(80.dp).testTag("dialog-card"), color = Color.White) {
                                    Box(Modifier.fillMaxSize())
                                }
                            }
                        }
                    }
                }
            }
        }
        fun fill() = compose.onNodeWithTag("dialog-card").captureToImage().toPixelMap().let { it[it.width / 2, it.height / 2] }
        assertEquals(Color.White, fill())
        compose.runOnIdle { assertEquals(1, source.areas.size); base = Color.Blue }
        assertEquals(Color.White, fill())
    }

    @Test
    fun eachEngineFiltersOnlyTheCardPlateAndKeepsTheGapsStill() {
        var appearance by mutableStateOf(GlassAppearance(cardPercent = 30, blurCards = false))
        var allowed by mutableStateOf(true)
        compose.setContent {
            MaterialTheme(colorScheme = lightColorScheme(
                primary = Color.Black, primaryContainer = Color.White, surfaceContainerLow = Color.White,
                surfaceContainerHigh = Color.White, outlineVariant = Color.Black,
            )) {
                CompositionLocalProvider(
                    LocalAppChromeStyle provides AccentBarStyle.MODERN, LocalGlassAppearance provides appearance, LocalGlassEffects provides GlassEffects.ON,
                    LocalAppBackdrop provides remember { HazeState(initialBlurEnabled = true) }, LocalBackdropAllowed provides allowed,
                ) {
                    SharedScreenPaper(Modifier.size(260.dp, 200.dp), base = Color.White) {
                        AppScreenScaffold(
                            containerColor = Color.White,
                        ) {
                            Box(Modifier.fillMaxSize()) {
                                ScreenCardSurface(RectangleShape, Modifier.fillMaxSize().padding(bottom = 24.dp)) {
                                    Box(Modifier.fillMaxSize().testTag("card-paper"), contentAlignment = Alignment.Center) {
                                        Box(Modifier.size(20.dp).background(Color.Blue))
                                    }
                                }
                                Box(Modifier.align(Alignment.BottomCenter).fillMaxWidth().height(24.dp).testTag("gap"))
                            }
                        }
                    }
                }
            }
        }
        fun card() = compose.onNodeWithTag("card-paper").captureToImage().toPixelMap()
        fun gap() = compose.onNodeWithTag("gap").captureToImage().toPixelMap().let { image ->
            (0 until image.width).map { image[it, image.height / 2] }
        }
        val firstPaper = compose.onNodeWithTag("shared-screen-paper").fetchSemanticsNode().id
        for (engine in GlassEngine.entries) {
            compose.runOnIdle { allowed = true; appearance = GlassAppearance(cardPercent = 30, blurCards = false, engine = engine) }
            assertEquals(firstPaper, compose.onNodeWithTag("shared-screen-paper").fetchSemanticsNode().id)
            val sharp = card()
            val originalGap = gap()
            val (sharpRange, sharpEdge) = backgroundContrast(sharp)
            compose.runOnIdle { appearance = appearance.copy(blurCards = true) }
            val soft = card()
            val (softRange, softEdge) = backgroundContrast(soft)
            assertTrue("$engine: the motif must still show, without its hard edges", sharpRange > 0.1f && softRange > 0.01f && softEdge < sharpEdge / 2f)
            assertEquals("$engine: keep the gaps sharp", originalGap, gap())
            assertEquals("$engine: do not filter the foreground", foregroundEdges(sharp), foregroundEdges(soft))
            compose.runOnIdle { appearance = appearance.copy(cardPercent = 95) }
            assertTrue(backgroundContrast(card()).first < softRange / 2f)
            compose.runOnIdle { allowed = false; appearance = GlassAppearance(cardPercent = 30) }
            assertEquals(0f, backgroundContrast(card()).first, 0f)
        }
    }

    private fun foregroundEdges(image: PixelMap): IntRange {
        val y = image.height / 2
        val blue = (1 until image.width - 1).filter { image[it, y] == Color.Blue }
        assertTrue(blue.isNotEmpty())
        for (x in listOf(blue.first() - 1, blue.last() + 1)) {
            assertEquals("No blue halo outside the ink", image[x, y].red, image[x, y].blue, 0.01f)
        }
        return blue.first()..blue.last()
    }

    private fun backgroundContrast(image: PixelMap): Pair<Float, Float> {
        var min = 1f
        var max = 0f
        var edge = 0f
        for (y in 3 until image.height - 3 step 2) for (x in 3 until image.width - 3 step 2) {
            if (x in image.width / 3..image.width * 2 / 3) continue
            val v = image[x, y].red
            min = minOf(min, v)
            max = maxOf(max, v)
            edge = maxOf(edge, abs(v - image[x + 2, y].red), abs(v - image[x, y + 2].red))
        }
        return max - min to edge
    }
}
