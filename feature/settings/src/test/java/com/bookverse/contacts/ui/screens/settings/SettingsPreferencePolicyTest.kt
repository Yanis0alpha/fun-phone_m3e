package com.bookverse.contacts.ui.screens.settings

import com.bookverse.contacts.ui.components.connectedRowShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.unit.dp
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import com.bookverse.contacts.feature.settings.R
import com.bookverse.contacts.settings.FONT_SCALE_MAX_PERCENT
import com.bookverse.contacts.settings.FONT_SCALE_MIN_PERCENT
import com.bookverse.contacts.settings.TransitionType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test
import com.bookverse.contacts.core.ui.R as CoreUiR

class SettingsPreferencePolicyTest {
    @Test
    fun shouldResolveEveryTransitionToADistinctLabel() {
        val labels = TransitionType.entries.map(::transitionTypeLabelRes)

        assertEquals(TransitionType.entries.size, labels.toSet().size)
    }

    @Test
    fun shouldPreserveSafeFallbacksForStoredStringValues() {
        assertEquals(CoreUiR.string.tab_contacts, startupScreenLabelRes("unknown"))
        assertEquals(R.string.call_answer_style_swipe, callAnswerStyleLabelRes("unknown"))
        assertEquals(R.string.vibration_pattern_simple, vibrationPatternLabelRes("unknown"))
        assertEquals(CoreUiR.string.settings, startupScreenLabelRes("settings"))
        assertNotEquals(startupScreenLabelRes("favorites"), startupScreenLabelRes("contacts"))
    }

    @Test
    fun shouldConvertSupportedFontScalesToWholePercentages() {
        assertEquals(listOf(80, 90, 100, 110, 120), listOf(0.8f, 0.9f, 1f, 1.1f, 1.2f).map(::fontScalePercent))
    }

    @Test
    fun shouldKeepEveryOnePercentFontScaleStepExact() {
        val percents = (FONT_SCALE_MIN_PERCENT..FONT_SCALE_MAX_PERCENT).toList()

        assertEquals(percents, percents.map { percent -> fontScalePercent(percent / 100f) })
    }

    @Test
    fun shouldSearchTitlesDescriptionsAndCurrentValuesFromTheSameModels() {
        val section = SettingsSectionModel(
            key = "appearance",
            title = "Appearance",
            description = "Visual options",
            items = listOf(
                SettingsItemModel(
                    key = "theme",
                    icon = Icons.Default.Settings,
                    title = "Theme",
                    description = "Choose the interface theme",
                    currentValue = "System · AMOLED",
                    onClick = {},
                ),
            ),
        )

        val general = section.copy(key = "general", title = "General", items = listOf(
            section.items.single().copy(key = "lang", title = "Language", description = "Interface language", currentValue = "French"),
        ))
        val sections = listOf(section, general)
        for (query in listOf("  amoled ", "theme", "APPEARANCE")) {
            val match = filterSettingsSections(sections, query).single()
            assertEquals("appearance", match.key)
            assertEquals("theme", match.items.single().key)
        }
        assertEquals(listOf("appearance", "general"), filterSettingsSections(sections, "Interface").map { it.key })
        assertEquals(emptyList<SettingsSectionModel>(), filterSettingsSections(sections, "unmatched"))
        assertEquals(sections, filterSettingsSections(sections, " "))
    }

    @Test
    fun connectedRowCornersFollowTheActualNumberOfResults() {
        assertEquals(RoundedCornerShape(24.dp), connectedRowShape(0, 0))
        assertEquals(RoundedCornerShape(24.dp, 24.dp, 4.dp, 4.dp), connectedRowShape(0, 2))
        assertEquals(RoundedCornerShape(4.dp), connectedRowShape(1, 2))
        assertEquals(RoundedCornerShape(4.dp, 4.dp, 24.dp, 24.dp), connectedRowShape(2, 2))
    }
}
