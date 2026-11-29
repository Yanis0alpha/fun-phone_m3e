package com.bookverse.contacts.ui.screens.settings

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasScrollToIndexAction
import androidx.compose.ui.test.junit4.StateRestorationTester
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToIndex
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import com.bookverse.contacts.ui.components.LocalMainContentBottomPadding
import java.util.concurrent.atomic.AtomicInteger
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class SettingsComponentsTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun sectionShowsItsConnectedRowsAndRestoresItsCollapsedState() {
        val restorationTester = StateRestorationTester(composeRule)
        restorationTester.setContent {
            MaterialTheme {
                SettingsSectionCard(
                    section = testSection(),
                )
            }
        }

        composeRule.onNodeWithText("Theme option").assertIsDisplayed()
        composeRule.onNodeWithText("Appearance section").performClick()
        composeRule.onNodeWithText("Theme option").assertDoesNotExist()

        restorationTester.emulateSavedInstanceStateRestore()

        composeRule.onNodeWithText("Theme option").assertDoesNotExist()
    }

    @Test
    fun itemDisplaysDescriptionAndCurrentValue() {
        composeRule.setContent {
            MaterialTheme {
                SettingsPreferenceRow(
                    item = testSection().items.single(),
                )
            }
        }

        composeRule.onNodeWithText("Theme option").assertIsDisplayed()
        composeRule.onNodeWithText("Controls the visual theme").assertIsDisplayed()
        composeRule.onNodeWithText("System · AMOLED").assertIsDisplayed()
    }

    @Test
    fun toggleRowChangesStateOnlyOncePerClick() {
        val changes = AtomicInteger(0)
        composeRule.setContent {
            MaterialTheme {
                SettingsPreferenceRow(
                    item = SettingsItemModel(
                        key = "toggle",
                        icon = Icons.Default.Settings,
                        title = "Toggle setting",
                        description = "A setting controlled by a switch",
                        onClick = {},
                        toggle = SettingsToggleModel(
                            checked = false,
                            onCheckedChange = { changes.incrementAndGet() },
                        ),
                    ),
                )
            }
        }

        composeRule.onNodeWithText("Toggle setting").performClick()

        assertEquals(1, changes.get())
    }

    @Test
    fun searchingShowsMatchesInTheirCategoryEvenWhenPreviouslyFolded() {
        val query = mutableStateOf<String?>(null)
        val clicks = AtomicInteger(0)
        val section = testSection()
        val theme = section.items.single().copy(onClick = { clicks.incrementAndGet() })
        val sections = listOf(section.copy(items = listOf(theme)))
        composeRule.setContent {
            MaterialTheme {
                SettingsCategoryGrid(sections, query.value, PaddingValues(0.dp), onResultSelected = { query.value = null })
            }
        }
        composeRule.onNodeWithText(section.title).performClick()
        composeRule.onNodeWithText(theme.title).assertDoesNotExist()
        composeRule.runOnIdle { query.value = "amoled" }
        composeRule.onNodeWithText(section.title).assertIsDisplayed()
        composeRule.onNodeWithText(theme.title).performClick()
        composeRule.runOnIdle {
            assertEquals(1, clicks.get())
            assertNull(query.value)
        }
        composeRule.onNodeWithText(theme.title).assertDoesNotExist()
    }

    @Test
    fun wholeCategoriesMoveFromAStackToColumns() {
        val wide = mutableStateOf(false)
        val first = testSection()
        val second = first.copy(key = "motion", title = "Motion section", items = listOf(
            first.items.single().copy(key = "speed", title = "Speed option"),
        ))
        composeRule.setContent {
            MaterialTheme {
                BoxWithConstraints(Modifier.fillMaxSize()) {
                    val density = Density(minOf(LocalDensity.current.density, constraints.maxWidth / 760f), fontScale = 1f)
                    CompositionLocalProvider(LocalDensity provides density) {
                        SettingsCategoryGrid(
                            sections = listOf(first, second), query = null, contentPadding = PaddingValues(0.dp),
                            onResultSelected = {}, modifier = Modifier.width(if (wide.value) 760.dp else 340.dp),
                        )
                    }
                }
            }
        }
        fun bounds(text: String) = composeRule.onNodeWithText(text).fetchSemanticsNode().boundsInRoot
        assertTrue(bounds(second.title).top >= bounds(first.items.single().title).bottom)
        composeRule.runOnIdle { wide.value = true }
        val a = bounds(first.title)
        val b = bounds(second.title)
        assertEquals(a.top, b.top, 1f)
        assertTrue(a.right < b.left || b.right < a.left)
        assertEquals(b.center.x, bounds(second.items.single().title).center.x, 1f)
    }

    @Test
    fun lastPreferenceCanScrollCompletelyAboveTheMeasuredDock() {
        val sample = testSection()
        val sections = List(12) { i ->
            sample.copy(key = "section-$i", items = listOf(sample.items.single().copy(title = "Option $i")))
        }
        val clearance = mutableStateOf(96.dp)
        composeRule.setContent {
            MaterialTheme {
                CompositionLocalProvider(LocalMainContentBottomPadding provides clearance.value) {
                    Box(Modifier.width(340.dp).height(460.dp)) {
                        SettingsCategoryGrid(sections, null, PaddingValues(0.dp), {})
                        Box(Modifier.align(Alignment.BottomCenter).width(300.dp).height(clearance.value).testTag("dock"))
                    }
                }
            }
        }
        for (dockHeight in listOf(96.dp, 128.dp)) {
            composeRule.runOnIdle { clearance.value = dockHeight }
            composeRule.onNode(hasScrollToIndexAction()).performScrollToIndex(sections.lastIndex)
            val row = composeRule.onNodeWithText("Option 11").assertIsDisplayed().fetchSemanticsNode().boundsInRoot
            val dock = composeRule.onNodeWithTag("dock").fetchSemanticsNode().boundsInRoot
            assertTrue(row.bottom <= dock.top + 1f)
        }
    }

    private fun testSection() = SettingsSectionModel(
        key = "appearance",
        title = "Appearance section",
        description = "Visual settings",
        items = listOf(
            SettingsItemModel(
                key = "theme",
                icon = Icons.Default.Settings,
                title = "Theme option",
                description = "Controls the visual theme",
                currentValue = "System · AMOLED",
                onClick = {},
            ),
        ),
    )
}
