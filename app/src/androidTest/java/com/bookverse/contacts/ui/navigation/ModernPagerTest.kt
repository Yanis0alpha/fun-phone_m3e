package com.bookverse.contacts.ui.navigation

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.Text
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.FloatState
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.MotionDurationScale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeLeft
import androidx.compose.ui.unit.dp
import androidx.lifecycle.SavedStateHandle
import androidx.test.platform.app.InstrumentationRegistry
import com.bookverse.contacts.core.ui.R
import com.bookverse.contacts.settings.AnimationSpeed
import com.bookverse.contacts.settings.AnimationSpeed.Companion.LocalAnimationSpeed
import com.bookverse.contacts.ui.theme.AccentBarStyle
import com.bookverse.contacts.ui.theme.ContactsAppTheme
import com.bookverse.contacts.ui.theme.DarkModeStyle
import com.bookverse.contacts.ui.theme.ExpressiveMotion
import com.bookverse.contacts.ui.theme.ThemeMode
import com.bookverse.contacts.ui.viewmodel.NavigationViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class ModernPagerTest {
    @get:Rule val compose = createComposeRule(effectContext = object : MotionDurationScale {
        override val scaleFactor = 1f
    })
    private lateinit var pagerState: PagerState
    private lateinit var pageScale: FloatState

    @Test
    fun materialIndicatorUsesTheAccentOnlyOnTheSelectedTab() {
        var accent by mutableStateOf(Color(0xFF2196F3))
        compose.setContent {
            ContactsAppTheme(themeMode = ThemeMode.LIGHT, accentSeed = accent, accentBarStyle = AccentBarStyle.MODERN) {
                Column(Modifier.width(360.dp).testTag("material-bar")) {
                    MainTabNavigationBar(
                        mainNavigationTabs(),
                        1, {},
                    )
                }
            }
        }
        val barBounds = compose.onNodeWithTag("material-bar").fetchSemanticsNode().boundsInRoot
        val selectedBounds = compose.onNodeWithText(text(R.string.tab_contacts)).fetchSemanticsNode().boundsInRoot
        val before = compose.onNodeWithTag("material-bar").captureToImage().toPixelMap()
        compose.runOnIdle { accent = Color(0xFFB76E56) }
        val after = compose.onNodeWithTag("material-bar").captureToImage().toPixelMap()
        var changedPixels = 0
        for (y in 0 until before.height step 2) {
            for (x in 0 until before.width step 2) {
                if (before[x, y] != after[x, y]) {
                    assertTrue("Only selected content should use the accent", selectedBounds.contains(androidx.compose.ui.geometry.Offset(x + barBounds.left, y + barBounds.top)))
                    changedPixels++
                }
            }
        }
        assertTrue("The selected indicator should respond to the accent", changedPixels > 10)
        compose.onNodeWithText(text(R.string.tab_contacts)).assertIsSelected()
    }

    @Test
    fun allStylesAndThemesKeepTheSelectedTabAccessible() {
        var style by mutableStateOf(AccentBarStyle.MODERN)
        var theme by mutableStateOf(ThemeMode.LIGHT)
        var dark by mutableStateOf(DarkModeStyle.AMOLED)
        val tabs = mainNavigationTabs()
        compose.setContent {
            ContactsAppTheme(themeMode = theme, darkModeStyle = dark, accentBarStyle = style) {
                MainTabNavigationBar(tabs, 1, {})
            }
        }
        for (variant in AccentBarStyle.entries) {
            for ((mode, surface) in listOf(ThemeMode.LIGHT to DarkModeStyle.AMOLED) + DarkModeStyle.entries.map { ThemeMode.DARK to it }) {
                compose.runOnIdle { style = variant; theme = mode; dark = surface }
                compose.onNodeWithText(text(R.string.tab_contacts)).assertIsSelected()
                for (label in tabs.map { it.titleResId }) {
                    val node = compose.onNodeWithText(text(label)).fetchSemanticsNode()
                    org.junit.Assert.assertTrue(node.boundsInRoot.width > 0)
                }
            }
        }
    }

    @Test
    fun tapThenSwipeKeepsRouteAndIndicatorTogether() {
        val navigation = NavigationViewModel(SavedStateHandle())
        showPager(navigation)
        compose.onNodeWithText(text(R.string.settings)).performClick()
        compose.onNodeWithText(text(R.string.settings)).assertIsSelected()
        compose.runOnIdle { assertEquals(NavigationItem.Settings.route, navigation.uiState.value.mainTabRoute) }
        compose.onNodeWithText(text(R.string.tab_contacts)).performClick()
        compose.onNodeWithTag("pages").performTouchInput { swipeLeft() }
        compose.onNodeWithText(text(R.string.tab_history)).assertIsSelected()
        compose.runOnIdle { assertEquals(NavigationItem.Recents.route, navigation.uiState.value.currentScreen) }
    }

    @Test
    fun tappingOriginalTabDuringAnimationSettlesWithoutAnOffset() {
        val navigation = NavigationViewModel(SavedStateHandle())
        showPager(navigation)
        compose.mainClock.autoAdvance = false
        compose.onNodeWithText(text(R.string.tab_extras)).performClick()
        compose.mainClock.advanceTimeBy(80)
        compose.onNodeWithText(text(R.string.tab_contacts)).performClick()
        compose.mainClock.advanceTimeBy(800)
        compose.mainClock.autoAdvance = true
        compose.runOnIdle {
            assertEquals(1, pagerState.currentPage)
            assertEquals(0f, pagerState.currentPageOffsetFraction, 0.001f)
            assertEquals(NavigationItem.Contacts.route, navigation.uiState.value.currentScreen)
        }
    }

    @Test
    fun settingsStaysSelectedWhenToolsIsHiddenAndRestored() {
        var hidden by mutableStateOf(false)
        val navigation = NavigationViewModel(SavedStateHandle())
        showPager(navigation) { hidden }
        val settings = compose.onNodeWithText(text(R.string.settings))
        settings.performClick().assertIsSelected()
        compose.runOnIdle { hidden = true }
        compose.onNodeWithText(text(R.string.tab_extras)).assertDoesNotExist()
        settings.assertIsSelected()
        compose.runOnIdle { assertEquals(3, pagerState.settledPage); hidden = false }
        settings.assertIsSelected()
        compose.runOnIdle {
            assertEquals(4, pagerState.settledPage)
            assertEquals(NavigationItem.Settings.route, navigation.uiState.value.mainTabRoute)
        }
    }

    @Test
    fun modernTapShrinksSwapsAndGrowsWithoutScrollingPastIntermediateTabs() {
        val navigation = NavigationViewModel(SavedStateHandle())
        showPager(navigation)
        compose.mainClock.autoAdvance = false
        compose.onNodeWithText(text(R.string.settings)).performClick()
        compose.mainClock.advanceTimeBy(110)
        compose.runOnIdle {
            assertEquals(1, pagerState.currentPage)
            assertTrue(pageScale.floatValue < 1f && pageScale.floatValue >= ExpressiveMotion.TabMinScale)
            assertEquals(0f, pagerState.currentPageOffsetFraction, 0.001f)
        }
        compose.mainClock.advanceTimeBy(160)
        compose.runOnIdle {
            assertEquals(4, pagerState.currentPage)
            assertTrue(pageScale.floatValue < 1f)
        }
        compose.mainClock.advanceTimeBy(400)
        compose.mainClock.autoAdvance = true
        compose.runOnIdle { assertEquals(1f, pageScale.floatValue, 0f) }
    }

    @Test
    fun motionOffSelectsWithoutShrinkingOrSettlingThroughOtherPages() {
        val navigation = NavigationViewModel(SavedStateHandle())
        showPager(navigation, speed = AnimationSpeed.OFF)
        compose.onNodeWithText(text(R.string.settings)).performClick().assertIsSelected()
        compose.runOnIdle {
            assertEquals(4, pagerState.settledPage)
            assertEquals(1f, pageScale.floatValue, 0f)
        }
    }

    private fun showPager(navigation: NavigationViewModel, speed: AnimationSpeed = AnimationSpeed.NORMAL, toolsHidden: () -> Boolean = { false }) {
        compose.setContent {
            CompositionLocalProvider(LocalAnimationSpeed provides speed) {
                ContactsAppTheme(themeMode = ThemeMode.LIGHT, accentBarStyle = AccentBarStyle.MODERN) {
                    val tabs = mainNavigationTabs(toolsHidden())
                    val route by navigation.uiState.collectAsState()
                    val pager = rememberPagerState(initialPage = 1) { tabs.size }
                    pagerState = pager
                    pageScale = MainTabPagerSync(route.currentScreen, pager, tabs.map { it.route }, navigation)
                    Column(Modifier.fillMaxSize()) {
                        HorizontalPager(pager, Modifier.weight(1f).testTag("pages"), key = { tabs[it].route }) { Text("Page $it") }
                        MainTabNavigationBar(tabs, pager.currentPage, { navigation.navigateTo(it.route) })
                    }
                }
            }
        }
    }

    @Test
    fun barSupportsLargeTextAndHiddenTools() {
        compose.setContent {
            ContactsAppTheme(themeMode = ThemeMode.LIGHT, accentBarStyle = AccentBarStyle.MODERN, fontScale = 2f) {
                Column(Modifier.width(320.dp)) {
                    MainTabNavigationBar(
                        mainNavigationTabs(toolsHidden = true),
                        1, {},
                    )
                }
            }
        }
        compose.onNodeWithText(text(R.string.tab_contacts)).assertIsSelected()
        compose.onNodeWithText(text(R.string.tab_extras)).assertDoesNotExist()
        for (label in listOf(R.string.tab_favorites, R.string.tab_contacts, R.string.tab_history, R.string.settings)) {
            val bounds = compose.onNodeWithText(text(label)).fetchSemanticsNode().boundsInRoot
            val density = InstrumentationRegistry.getInstrumentation().targetContext.resources.displayMetrics.density
            org.junit.Assert.assertTrue(bounds.height / density >= 48f)
            org.junit.Assert.assertTrue(bounds.width / density >= 48f)
        }
    }

    private fun text(resource: Int) = InstrumentationRegistry.getInstrumentation().targetContext.getString(resource)
}
