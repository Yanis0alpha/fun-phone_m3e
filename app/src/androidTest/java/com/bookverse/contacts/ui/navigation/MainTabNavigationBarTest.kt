package com.bookverse.contacts.ui.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.bookverse.contacts.core.ui.R
import com.bookverse.contacts.testing.ComposeTestContent
import com.bookverse.contacts.testing.ComposeTestHostActivity
import java.util.concurrent.atomic.AtomicReference
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class MainTabNavigationBarTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<ComposeTestHostActivity>()

    @Test
    fun selectedTabIsAnnouncedAndClickEmitsTheRequestedRoute() {
        val selectedRoute = AtomicReference<String>()
        showTabs(
            tabs = mainNavigationTabs(),
            selectedPage = 1,
            onTabSelected = { selectedRoute.set(it.route) },
        )

        composeRule
            .onNodeWithText(composeRule.activity.getString(R.string.tab_contacts))
            .assertIsSelected()
        composeRule
            .onNodeWithText(composeRule.activity.getString(R.string.settings))
            .performClick()

        assertEquals(NavigationItem.Settings.route, selectedRoute.get())
    }

    @Test
    fun floatingBarLeavesSpaceAroundAllFourEdges() {
        showTabs(mainNavigationTabs(), 0) {}
        val space = composeRule.onNodeWithTag("dock-space").fetchSemanticsNode().boundsInRoot
        val bar = composeRule.onNode(SemanticsMatcher.keyIsDefined(SemanticsProperties.SelectableGroup))
            .fetchSemanticsNode().boundsInRoot
        assertTrue(bar.left > space.left && bar.right < space.right)
        assertTrue(bar.top > space.top && bar.bottom < space.bottom)
    }

    @Test
    fun hiddenToolsConfigurationDoesNotExposeTheToolsTab() {
        showTabs(
            tabs = mainNavigationTabs(toolsHidden = true),
            selectedPage = 0,
            onTabSelected = {},
        )

        composeRule.onNodeWithText(composeRule.activity.getString(R.string.settings)).assertExists()
        assertEquals(
            0,
            composeRule
                .onAllNodesWithText(composeRule.activity.getString(R.string.tab_extras))
                .fetchSemanticsNodes()
                .size,
        )
        composeRule
            .onNodeWithText(composeRule.activity.getString(R.string.tab_favorites))
            .assertIsSelected()
    }

    private fun showTabs(
        tabs: List<NavigationItem>,
        selectedPage: Int,
        onTabSelected: (NavigationItem) -> Unit,
    ) {
        composeRule.runOnUiThread {
            ComposeTestContent.show {
                MaterialTheme {
                    Box(Modifier.testTag("dock-space")) {
                        MainTabNavigationBar(
                            tabs = tabs,
                            selectedPage = selectedPage,
                            onTabSelected = onTabSelected,
                        )
                    }
                }
            }
        }
    }
}
