package com.bookverse.contacts.ui.components

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.test.filters.SdkSuppress
import com.bookverse.contacts.settings.AnimationSpeed
import com.bookverse.contacts.settings.AnimationSpeed.Companion.LocalAnimationSpeed
import androidx.compose.runtime.CompositionLocalProvider
import com.bookverse.contacts.ui.theme.ContactsAppTheme
import com.bookverse.contacts.ui.theme.ThemeMode
import com.bookverse.contacts.ui.theme.accentPalette
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

@SdkSuppress(minSdkVersion = 31)
class WallpaperPaletteTest {
    @get:Rule val compose = createComposeRule()

    @Test fun systemColorsIncludeSecondaryAndTertiaryAndCanBeTurnedOff() {
        var wallpaper by mutableStateOf(false)
        val chosen = Color(0xFF883366)
        var observed = emptyList<Color>()
        var system = emptyList<Color>()
        compose.setContent {
            CompositionLocalProvider(LocalAnimationSpeed provides AnimationSpeed.OFF) {
                ContactsAppTheme(dynamicColor = wallpaper, themeMode = ThemeMode.LIGHT, accentSeed = chosen) {
                    val actual = MaterialTheme.colorScheme
                    val expected = dynamicLightColorScheme(LocalContext.current)
                    val seed = MaterialTheme.accentPalette.seed
                    SideEffect {
                        observed = listOf(seed, actual.primary, actual.secondary, actual.tertiary, actual.surface)
                        system = listOf(expected.primary, expected.primary, expected.secondary, expected.tertiary, expected.surface)
                    }
                }
            }
        }
        val manual = compose.runOnIdle { observed.also { assertEquals(chosen, it.first()) } }
        compose.runOnIdle { wallpaper = true }
        compose.runOnIdle { assertEquals(system, observed); wallpaper = false }
        compose.runOnIdle { assertEquals(manual, observed) }
    }
}
