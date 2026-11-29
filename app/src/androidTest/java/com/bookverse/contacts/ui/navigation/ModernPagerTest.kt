package com.bookverse.contacts.ui.navigation

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material3.Text
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.FloatState
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.MotionDurationScale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.performImeAction
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.swipe
import androidx.compose.ui.unit.dp
import androidx.lifecycle.SavedStateHandle
import androidx.test.platform.app.InstrumentationRegistry
import com.bookverse.contacts.core.ui.R
import com.bookverse.contacts.settings.AnimationSpeed
import com.bookverse.contacts.settings.AnimationSpeed.Companion.LocalAnimationSpeed
import com.bookverse.contacts.ui.components.AppBarSearchAction
import com.bookverse.contacts.ui.components.LocalBackdropAllowed
import com.bookverse.contacts.ui.components.MainTabHeader
import com.bookverse.contacts.ui.components.SharedScreenPaper
import com.bookverse.contacts.ui.components.MainTabPageScaffold
import com.bookverse.contacts.ui.components.TopBarSearchField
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
    private lateinit var contactRows: LazyListState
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
    fun swipingTheBodyDoesNotChangeTheSelectedTab() {
        val navigation = NavigationViewModel(SavedStateHandle())
        showPager(navigation)
        compose.onNodeWithText(text(R.string.settings)).performClick()
        compose.onNodeWithText(text(R.string.settings)).assertIsSelected()
        compose.runOnIdle { assertEquals(NavigationItem.Settings.route, navigation.uiState.value.mainTabRoute) }
        compose.onNodeWithText(text(R.string.tab_contacts)).performClick()
        compose.onNodeWithTag("pages").performTouchInput {
            swipe(Offset(width * 0.85f, height * 0.85f), Offset(width * 0.12f, height * 0.85f), durationMillis = 300)
        }
        val list = compose.onNodeWithTag("contacts-rows")
        val top = compose.onNodeWithTag("main-tab-header").fetchSemanticsNode().boundsInRoot.bottom - list.fetchSemanticsNode().boundsInRoot.top
        list.performTouchInput { swipe(Offset(center.x, height * 0.94f), Offset(center.x, top + 2f), 300) }
        compose.runOnIdle { assertTrue(contactRows.firstVisibleItemIndex > 0 || contactRows.firstVisibleItemScrollOffset > 0) }
        compose.onNodeWithText(text(R.string.tab_contacts)).assertIsSelected()
        compose.runOnIdle { assertEquals(NavigationItem.Contacts.route, navigation.uiState.value.currentScreen) }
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
    fun headerAndPaperStayPinnedDuringAPullTapAndHorizontalDrag() {
        showPager(NavigationViewModel(SavedStateHandle()))
        val header = compose.onNodeWithTag("main-tab-header")
        val first = header.fetchSemanticsNode()
        val frame = first.boundsInRoot
        val paper = compose.onNodeWithTag("shared-screen-paper", useUnmergedTree = true)
        val firstPaper = paper.fetchSemanticsNode()
        fun assertPinned() {
            assertEquals(firstPaper.id, paper.fetchSemanticsNode().id)
            assertEquals(firstPaper.boundsInRoot, paper.fetchSemanticsNode().boundsInRoot)
            val node = header.fetchSemanticsNode()
            assertEquals(first.id, node.id)
            assertEquals(frame, node.boundsInRoot)
        }
        val pages = compose.onNodeWithTag("pages")
        val pageBounds = pages.fetchSemanticsNode().boundsInRoot
        fun motifStrip() = pages.captureToImage().toPixelMap().let { pixels ->
            buildList {
                for (y in (pixels.height * 0.56f).toInt() until (pixels.height * 0.84f).toInt() step 2)
                    for (x in pixels.width * 9 / 10 until pixels.width step 2) add(pixels[x, y])
            }
        }
        val originalPaper = motifStrip()
        val safeTop = frame.bottom - pageBounds.top
        pages.performTouchInput {
            swipe(Offset(center.x, safeTop + (height - safeTop) * 0.1f), Offset(center.x, height * 0.93f), 450)
        }
        assertPinned()
        compose.onNodeWithText(text(R.string.tab_favorites)).performClick().assertIsSelected()
        compose.onNodeWithText("Heading favorites").assertExists()
        assertPinned()
        compose.mainClock.autoAdvance = false
        compose.onNodeWithText(text(R.string.settings)).performClick()
        compose.mainClock.advanceTimeBy(112)
        compose.runOnIdle { assertTrue(pageScale.floatValue < 1f) }
        assertPinned()
        assertEquals(originalPaper, motifStrip())
        compose.mainClock.advanceTimeBy(176)
        compose.onNodeWithText("Heading settings").assertExists()
        assertPinned()
        compose.mainClock.advanceTimeBy(480)
        pages.performTouchInput {
            down(Offset(width * 0.1f, height * 0.85f))
            moveTo(Offset(width * 0.24f, height * 0.85f), delayMillis = 64)
            moveTo(Offset(width * 0.45f, height * 0.85f), delayMillis = 120)
        }
        compose.mainClock.advanceTimeByFrame()
        compose.runOnIdle { assertEquals(0f, pagerState.currentPageOffsetFraction, 0f) }
        assertPinned()
        pages.performTouchInput { up() }
        compose.mainClock.autoAdvance = true
        compose.waitForIdle()
        compose.onNodeWithText(text(R.string.settings)).assertIsSelected()
        assertEquals(originalPaper, motifStrip())
        assertPinned()
    }

    @Test
    fun headerEditsAndActionsBelongOnlyToTheVisiblePage() {
        showPager(NavigationViewModel(SavedStateHandle()))
        val header = compose.onNodeWithTag("main-tab-header")
        val bounds = header.fetchSemanticsNode().boundsInRoot
        compose.onNodeWithText("Find contacts").performClick()
        compose.onNode(hasSetTextAction()).assertIsFocused().performTextInput("Ada")
        compose.onNode(hasSetTextAction()).performImeAction()
        compose.onNodeWithText("contacts: Ada").assertExists()
        compose.onNodeWithText(text(R.string.settings)).performClick().assertIsSelected()
        compose.onNode(hasSetTextAction()).assertDoesNotExist()
        compose.onNodeWithContentDescription("Action contacts").assertDoesNotExist()
        compose.onNodeWithContentDescription("Action settings").performClick()
        compose.onNodeWithText("settings: action").assertExists()
        compose.onNodeWithText("Find settings").performClick()
        compose.onNode(hasSetTextAction()).assertIsFocused().performTextInput("glass")
        compose.onNode(hasSetTextAction()).performImeAction()
        compose.onNodeWithText("settings: glass").assertExists()
        assertEquals(bounds, header.fetchSemanticsNode().boundsInRoot)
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
            CompositionLocalProvider(LocalAnimationSpeed provides speed, LocalBackdropAllowed provides false) {
                ContactsAppTheme(themeMode = ThemeMode.LIGHT, accentBarStyle = AccentBarStyle.MODERN) {
                    val tabs = mainNavigationTabs(toolsHidden())
                    val route by navigation.uiState.collectAsState()
                    val pager = rememberPagerState(initialPage = 1) { tabs.size }
                    pagerState = pager
                    pageScale = MainTabPagerSync(route.currentScreen, pager, tabs.map { it.route })
                    SharedScreenPaper {
                        Column(Modifier.fillMaxSize()) {
                            MainTabPages(pager, tabs, pageScale, Modifier.weight(1f).testTag("pages")) { index ->
                                val name = tabs[index].route
                                var editing by remember { mutableStateOf(false) }
                                var query by remember { mutableStateOf("") }
                                var acted by remember { mutableStateOf(false) }
                                MainTabPageScaffold(
                                    header = MainTabHeader(
                                        title = "Heading $name",
                                        searchAction = if (tabs[index] == NavigationItem.Favorites) null else AppBarSearchAction("Find $name", { editing = true }),
                                        searchField = if (editing) ({
                                            TopBarSearchField(query, { query = it }, "Find $name", onClose = { editing = false },
                                                clearContentDescription = "Clear $name", requestFocusOnShow = true)
                                        }) else null,
                                        actions = { IconAction(Icons.Default.FilterList, "Action $name", { acted = true }) },
                                    ),
                                ) { padding ->
                                    val rows = rememberLazyListState()
                                    if (tabs[index] == NavigationItem.Contacts) contactRows = rows
                                    LazyColumn(state = rows, contentPadding = padding, modifier = Modifier.fillMaxSize().testTag("$name-rows")) {
                                        item { Text("$name: ${if (acted && query.isEmpty()) "action" else query}", Modifier.heightIn(min = 48.dp)) }
                                        items(40) { Text("$name row $it", Modifier.heightIn(min = 48.dp)) }
                                    }
                                }
                            }
                            MainTabNavigationBar(tabs, pager.currentPage, { navigation.navigateTo(it.route) })
                        }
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
