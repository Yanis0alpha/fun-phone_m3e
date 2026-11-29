package com.bookverse.contacts.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.unit.dp
import androidx.test.filters.SdkSuppress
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
    fun cardsSoftenOnlyThePatternAndGoSolidWhenCaptureIsDenied() {
        var appearance by mutableStateOf(GlassAppearance(cardPercent = 30, blurCards = false))
        var allowed by mutableStateOf(true)
        compose.setContent {
            MaterialTheme(colorScheme = lightColorScheme(
                primary = Color.Black, primaryContainer = Color.White, surfaceContainerLow = Color.White,
                surfaceContainerHigh = Color.White, outlineVariant = Color.Black,
            )) {
                CompositionLocalProvider(
                    LocalAppChromeStyle provides AccentBarStyle.MODERN, LocalGlassAppearance provides appearance,
                    LocalAppBackdrop provides remember { HazeState(initialBlurEnabled = true) }, LocalBackdropAllowed provides allowed,
                ) {
                    AppScreenScaffold(
                        modifier = Modifier.size(260.dp, 200.dp), backgroundPatternKey = "settings",
                        containerColor = Color.White, cachePatternForCards = true,
                    ) {
                        SettingsCardSurface(RectangleShape) { Box(Modifier.fillMaxSize().testTag("card-paper")) }
                    }
                }
            }
        }
        fun contrast(): Pair<Float, Float> {
            val image = compose.onNodeWithTag("card-paper").captureToImage().toPixelMap()
            var min = 1f
            var max = 0f
            var edge = 0f
            for (y in 3 until image.height - 3 step 2) for (x in 3 until image.width - 3 step 2) {
                val v = image[x, y].red
                min = minOf(min, v)
                max = maxOf(max, v)
                edge = maxOf(edge, abs(v - image[x + 2, y].red), abs(v - image[x, y + 2].red))
            }
            return max - min to edge
        }
        val (sharpRange, sharpEdge) = contrast()
        compose.runOnIdle { appearance = appearance.copy(blurCards = true) }
        val (softRange, softEdge) = contrast()
        assertTrue(sharpRange > 0.1f && softRange > 0.01f && softEdge < sharpEdge / 2f)
        compose.runOnIdle { appearance = appearance.copy(cardPercent = 95) }
        assertTrue(contrast().first < softRange / 2f)
        compose.runOnIdle { allowed = false; appearance = GlassAppearance(cardPercent = 30) }
        assertEquals(0f, contrast().first, 0f)
    }
}
