package com.bookverse.contacts.ui.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.dp
import androidx.test.filters.SdkSuppress
import com.bookverse.contacts.core.ui.R
import com.bookverse.contacts.testing.ComposeTestContent
import com.bookverse.contacts.testing.ComposeTestHostActivity
import com.bookverse.contacts.ui.components.LocalAppBackdrop
import com.bookverse.contacts.ui.components.LocalBackdropAllowed
import com.bookverse.contacts.ui.components.appBackdropSource
import com.bookverse.contacts.ui.theme.AccentBarStyle
import com.bookverse.contacts.ui.theme.LocalAppChromeStyle
import dev.chrisbanes.haze.HazeState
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
    @SdkSuppress(minSdkVersion = 31)
    fun modernDockSamplesOnlyWhenGlassIsAllowed() {
        var background by mutableStateOf(Color.Red)
        var allowed by mutableStateOf(true)
        composeRule.runOnUiThread {
            ComposeTestContent.show {
                MaterialTheme {
                    CompositionLocalProvider(
                        LocalAppChromeStyle provides AccentBarStyle.MODERN,
                        LocalAppBackdrop provides remember { HazeState(initialBlurEnabled = true) },
                        LocalBackdropAllowed provides allowed,
                    ) {
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.BottomCenter) {
                            Box(Modifier.fillMaxSize().appBackdropSource().background(background))
                            MainTabNavigationBar(mainNavigationTabs(), 0, {})
                        }
                    }
                }
            }
        }
        val nav = composeRule.onNode(SemanticsMatcher.keyIsDefined(SemanticsProperties.SelectableGroup))
        fun fill(): Color {
            val image = nav.captureToImage().toPixelMap()
            return image[image.width / 2, with(composeRule.density) { 4.dp.roundToPx() }]
        }
        val liveRed = fill()
        composeRule.runOnIdle { background = Color.Blue }
        val liveBlue = fill()
        assertTrue(liveRed.red > liveBlue.red + 0.08f && liveBlue.blue > liveRed.blue + 0.08f)
        composeRule.runOnIdle { allowed = false }
        val solid = fill()
        composeRule.runOnIdle { background = Color.Green }
        assertEquals(solid, fill())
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
