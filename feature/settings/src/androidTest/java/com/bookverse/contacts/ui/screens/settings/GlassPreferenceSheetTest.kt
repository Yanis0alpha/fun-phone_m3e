package com.bookverse.contacts.ui.screens.settings

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performSemanticsAction
import androidx.test.platform.app.InstrumentationRegistry
import com.bookverse.contacts.feature.settings.R
import com.bookverse.contacts.settings.GlassAppearance
import com.bookverse.contacts.settings.GlassEngine
import com.bookverse.contacts.settings.GlassEffects
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class GlassPreferenceSheetTest {
    @get:Rule val compose = createComposeRule()

    @Test
    fun surfaceAndCardControlsAreIndependentAndOffKeepsTheChoices() {
        var mode by mutableStateOf(GlassEffects.AUTO)
        var appearance by mutableStateOf(GlassAppearance())
        compose.setContent {
            MaterialTheme { GlassPreferenceSheet(mode, appearance, { mode = it }, { appearance = it }, {}) }
        }
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        compose.onNodeWithText(context.getString(R.string.glass_liquid)).performScrollTo().performClick()
        val surface = compose.onNodeWithContentDescription(context.getString(R.string.glass_surface_opacity))
        val card = compose.onNodeWithContentDescription(context.getString(R.string.glass_card_opacity))
        surface.performScrollTo().performSemanticsAction(SemanticsActions.SetProgress) { it(40f) }
        card.performScrollTo().performSemanticsAction(SemanticsActions.SetProgress) { it(85f) }
        compose.onNodeWithText(context.getString(R.string.glass_card_blur)).performScrollTo().performClick()
        compose.runOnIdle { assertEquals(GlassAppearance(40, 85, false, GlassEngine.LIQUID), appearance) }
        compose.onNodeWithText(context.getString(R.string.glass_effects_off)).performScrollTo().performClick()
        surface.assertDoesNotExist()
        card.performScrollTo().performSemanticsAction(SemanticsActions.SetProgress) { it(50f) }
        compose.onNodeWithText(context.getString(R.string.glass_effects_on)).performScrollTo().performClick()
        surface.assertExists()
        card.assertExists()
        compose.runOnIdle { assertEquals(GlassAppearance(40, 50, false, GlassEngine.LIQUID), appearance) }
    }
}
