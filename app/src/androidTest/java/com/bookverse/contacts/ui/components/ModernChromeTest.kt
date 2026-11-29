package com.bookverse.contacts.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.key
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.MotionDurationScale
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PixelMap
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.hapticfeedback.HapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToIndex
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipe
import androidx.compose.ui.test.swipeUp
import androidx.compose.ui.unit.dp
import com.bookverse.contacts.ui.theme.AccentBarStyle
import com.bookverse.contacts.ui.theme.ContactsAppTheme
import com.bookverse.contacts.ui.theme.ThemeMode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalMaterial3Api::class)
class ModernChromeTest {
    @get:Rule val compose = createComposeRule(effectContext = object : MotionDurationScale { override val scaleFactor = 1f })

    @Test
    fun pullingAtTheStartAndScrollingEitherWayLeaveTheHeaderAndItsControlsStill() {
        compose.setContent {
            ContactsAppTheme(themeMode = ThemeMode.LIGHT, accentBarStyle = AccentBarStyle.MODERN) {
                AppScreenScaffold(topBar = {
                    Box(Modifier.testTag("frame")) {
                        SecondaryTopBar(
                            "Contacts", onBackClick = {}, searchAction = AppBarSearchAction("Search contacts", {}),
                            actions = { IconAction(Icons.Default.FilterList, "Filter", {}) },
                        )
                    }
                }) { padding ->
                    LazyColumn(Modifier.fillMaxSize().testTag("list"), contentPadding = padding) {
                        items(100) { Text("Row $it", Modifier.heightIn(min = 64.dp)) }
                    }
                }
            }
        }
        fun bounds() = listOf(compose.onNodeWithTag("frame"), compose.onNodeWithText("Contacts"),
            compose.onNodeWithText("Search contacts"), compose.onNodeWithContentDescription("Filter")).map { it.fetchSemanticsNode().boundsInRoot }
        val initial = bounds()
        val list = compose.onNodeWithTag("list")
        val bottom = initial.first().bottom - list.fetchSemanticsNode().boundsInRoot.top
        fun pull() = list.performTouchInput {
            swipe(Offset(center.x, bottom + (height - bottom) * 0.1f), Offset(center.x, height * 0.94f), durationMillis = 500)
        }
        pull()
        assertEquals(initial, bounds())
        list.performScrollToIndex(40)
        compose.onNodeWithText("Row 40").assertExists()
        pull()
        assertEquals(initial, bounds())
        list.performTouchInput { swipeUp() }
        assertEquals(initial, bounds())
    }

    @Test
    fun compactEditorBarDoesNotConsumeTheFormsScroll() {
        var firstVisible = { 0 }
        compose.setContent {
            ContactsAppTheme(themeMode = ThemeMode.LIGHT, accentBarStyle = AccentBarStyle.MODERN) {
                val state = rememberLazyListState()
                firstVisible = { state.firstVisibleItemIndex }
                AppScreenScaffold(
                    topBar = { SecondaryTopBar("Editor", onBackClick = {}) },
                ) { padding ->
                    LazyColumn(Modifier.testTag("form").fillMaxSize(), state = state, contentPadding = padding) {
                        items(100) { Text("Field $it", Modifier.heightIn(min = 64.dp).padding(16.dp)) }
                    }
                }
            }
        }
        compose.onNodeWithTag("form").performTouchInput { swipeUp() }
        compose.runOnIdle { assertTrue(firstVisible() > 0) }
    }

    @Test
    fun searchFocusTypingAndClosePreserveTheHeaderBounds() {
        var active by mutableStateOf(false)
        var query by mutableStateOf("")
        compose.setContent {
            ContactsAppTheme(themeMode = ThemeMode.LIGHT, accentBarStyle = AccentBarStyle.MODERN) {
                MainTabPageScaffold(
                    backgroundPatternKey = "contacts",
                    header = MainTabHeader(
                        title = "Contacts", searchAction = AppBarSearchAction("Search contacts", { active = true }),
                        searchField = if (active) ({
                            TopBarSearchField(
                                value = query, onValueChange = { query = it }, placeholder = "Search contacts",
                                requestFocusOnShow = true, onClose = { active = false }, clearContentDescription = "Clear search",
                            )
                        }) else null,
                    ),
                ) { padding ->
                    LazyColumn(Modifier.testTag("search-results").fillMaxSize(), contentPadding = padding) {
                        items(100) { Text("Result $it", Modifier.heightIn(min = 64.dp).padding(16.dp)) }
                    }
                }
            }
        }
        compose.onNodeWithTag("search-results").performTouchInput {
            swipe(center, Offset(center.x, height * 0.9f), durationMillis = 600)
        }
        val titleBounds = compose.onNodeWithText("Contacts").fetchSemanticsNode().boundsInRoot
        val idleFieldHeight = compose.onNodeWithText("Search contacts").fetchSemanticsNode().boundsInRoot.height
        compose.onNodeWithText("Search contacts").performClick()
        compose.onNode(hasSetTextAction()).assertIsFocused().performTextInput("9")
        assertEquals(titleBounds, compose.onNodeWithText("Contacts").fetchSemanticsNode().boundsInRoot)
        val activeField = compose.onNode(hasSetTextAction()).fetchSemanticsNode().boundsInRoot
        assertEquals("Opening search must preserve the field height", idleFieldHeight, activeField.height, 2f)
        compose.onNodeWithTag("search-results").performTouchInput {
            swipe(Offset(center.x, height * 0.55f), Offset(center.x, height * 0.4f), durationMillis = 300)
        }
        assertEquals(activeField.top, compose.onNode(hasSetTextAction()).fetchSemanticsNode().boundsInRoot.top, 1f)
        compose.onNodeWithContentDescription("Clear search").performClick()
        compose.runOnIdle { assertTrue(active); assertEquals("", query) }
        compose.onNodeWithContentDescription("Clear search").performClick()
        compose.runOnIdle { assertTrue(!active) }
        assertEquals(titleBounds, compose.onNodeWithText("Contacts").fetchSemanticsNode().boundsInRoot)
    }

    @Test
    fun openingSearchPerformsOneHapticInEachBarStyle() {
        var style by mutableStateOf(AccentBarStyle.MODERN)
        val feedbackEvents = mutableListOf<HapticFeedbackType>()
        var openCount = 0
        val haptics = object : HapticFeedback {
            override fun performHapticFeedback(hapticFeedbackType: HapticFeedbackType) {
                feedbackEvents.add(hapticFeedbackType)
            }
        }
        compose.setContent {
            ContactsAppTheme(themeMode = ThemeMode.LIGHT, accentBarStyle = style) {
                CompositionLocalProvider(LocalHapticFeedback provides haptics) {
                    MainTopBar(MainTabHeader("Contacts", searchAction = AppBarSearchAction("Search contacts", { openCount++ })))
                }
            }
        }

        AccentBarStyle.entries.forEach { barStyle ->
            compose.runOnIdle {
                style = barStyle
                feedbackEvents.clear()
                openCount = 0
            }
            compose.onNodeWithText("Search contacts").performClick()
            compose.runOnIdle {
                assertEquals(listOf(HapticFeedbackType.LongPress), feedbackEvents)
                assertEquals(1, openCount)
            }
        }
    }

    @Test
    fun floatingSecondaryHeaderGroupsActionsWithoutMergingTheirTargets() {
        var clicks = 0
        compose.setContent {
            ContactsAppTheme(themeMode = ThemeMode.LIGHT, accentBarStyle = AccentBarStyle.MODERN) {
                Box(Modifier.width(360.dp).testTag("frame")) {
                    SecondaryTopBar(
                        title = "Synthetic page", onBackClick = {},
                        searchAction = AppBarSearchAction("Find items", {}),
                        actions = {
                            IconAction(Icons.Default.FilterList, "First", { clicks++ })
                            IconAction(Icons.Default.FilterList, "Second", {}, enabled = false)
                        },
                    )
                }
            }
        }
        val first = compose.onNodeWithContentDescription("First")
        val second = compose.onNodeWithContentDescription("Second").assertIsNotEnabled()
        val a = first.fetchSemanticsNode().boundsInRoot
        val b = second.fetchSemanticsNode().boundsInRoot
        val frame = compose.onNodeWithTag("frame").fetchSemanticsNode().boundsInRoot
        val field = compose.onNodeWithText("Find items").fetchSemanticsNode().boundsInRoot
        assertTrue(field.left > frame.left && field.right < frame.right && field.bottom < frame.bottom)
        assertTrue(field.bottom < a.top && a.bottom < frame.bottom)
        val target = with(compose.density) { 48.dp.toPx() }
        assertTrue(a.width >= target - 1f && a.height >= target - 1f && b.width >= target - 1f)
        assertEquals(with(compose.density) { 2.dp.toPx() }, b.left - a.right, 1f)
        first.performClick()
        compose.runOnIdle { assertEquals(1, clicks) }
    }

    @Test
    fun selectedTabErasesTheOldTitleAndAnnouncesTheNewTitleImmediately() {
        var page by mutableStateOf("MMMMMMMM")
        compose.setContent {
            MaterialTheme {
                CompositionLocalProvider(LocalDockTextState provides remember { DockTextState() }) {
                    Box(Modifier.width(240.dp).background(Color.White).testTag("printed-title")) {
                        key(page) { DockText(page, MaterialTheme.typography.headlineMedium, title = true, color = Color.Black) }
                    }
                }
            }
        }
        fun ink(): Int {
            val pixels: PixelMap = compose.onNodeWithTag("printed-title").captureToImage().toPixelMap()
            return (0 until pixels.width).sumOf { x -> (0 until pixels.height).count { y -> pixels[x, y].red < 0.5f } }
        }
        val first = ink()
        assertTrue(first > 0)
        compose.mainClock.autoAdvance = false
        compose.runOnIdle { page = "iiiiiiii" }
        compose.mainClock.advanceTimeByFrame()
        compose.onNodeWithText("iiiiiiii").assertExists()
        val beforeErase = ink()
        compose.mainClock.advanceTimeBy(80)
        val erasing = ink()
        assertTrue(beforeErase > erasing && erasing > 0)
        compose.mainClock.advanceTimeBy(480)
        val last = ink()
        assertTrue(last > 0 && last < first)
    }

    @Test
    fun modernDockFramesSearchAboveACenteredHeadingAllTheWayToTheEdge() {
        compose.setContent {
            MaterialTheme(colorScheme = lightColorScheme(surfaceContainerHigh = Color.Yellow)) {
                CompositionLocalProvider(
                    com.bookverse.contacts.ui.theme.LocalAppChromeStyle provides AccentBarStyle.MODERN,
                    LocalBackdropAllowed provides false,
                ) {
                    Box(Modifier.width(360.dp).background(Color.Blue).testTag("modern-dock")) {
                        MainTopBar(MainTabHeader("Settings", count = 12, searchAction = AppBarSearchAction("Find settings", {})))
                    }
                }
            }
        }
        val dock = compose.onNodeWithTag("modern-dock")
        val frame = dock.fetchSemanticsNode().boundsInRoot
        val search = compose.onNodeWithText("Find settings").fetchSemanticsNode().boundsInRoot
        val heading = compose.onNodeWithText("Settings").fetchSemanticsNode().boundsInRoot
        assertTrue(search.bottom < heading.top)
        assertEquals(frame.center.x, heading.center.x, 2f)
        val pixels = dock.captureToImage().toPixelMap()
        val inset = with(compose.density) { 4.dp.roundToPx() }
        val y = (search.center.y - frame.top).toInt()
        for (x in listOf(inset, pixels.width - 1 - inset)) {
            val glass = pixels[x, y]
            assertTrue(glass.red > 0.9f && glass.green > 0.9f && glass.blue < 0.1f)
        }
        val cutaway = pixels[inset, pixels.height - inset - 1]
        assertTrue("The lower corners expose the page", cutaway.blue > cutaway.red)
    }

    @Test
    fun theRectangularFrameContinuesAlongsideTheIdleAndEditableSearchField() {
        var editing by mutableStateOf(false)
        compose.setContent {
            MaterialTheme(colorScheme = lightColorScheme(surfaceContainer = Color.Yellow, surfaceContainerHigh = Color.DarkGray)) {
                Box(Modifier.width(340.dp).background(Color.Blue).testTag("header-capture")) {
                    MainTopBar(MainTabHeader(
                        title = "Directory",
                        searchAction = AppBarSearchAction("Find a contact", { editing = true }),
                        searchField = if (editing) ({
                            TopBarSearchField("", {}, "Find a contact", remember { FocusRequester() }, { editing = false }, "Close")
                        }) else null,
                    ))
                }
            }
        }
        val root = compose.onNodeWithTag("header-capture")
        val origin = root.fetchSemanticsNode().boundsInRoot.topLeft
        fun assertGutterIsFrame(bounds: androidx.compose.ui.geometry.Rect) {
            val image = root.captureToImage().toPixelMap()
            val x = (bounds.left - origin.x - with(compose.density) { 5.dp.toPx() }).toInt()
            val y = (bounds.center.y - origin.y).toInt()
            val color = image[x, y]
            assertTrue("The search gutter belongs to the header frame", color.red > 0.88f && color.green > 0.88f && color.blue < 0.12f)
        }
        val idle = compose.onNodeWithText("Find a contact")
        assertGutterIsFrame(idle.fetchSemanticsNode().boundsInRoot)
        idle.performClick()
        assertGutterIsFrame(compose.onNode(hasSetTextAction()).fetchSemanticsNode().boundsInRoot)
    }
}
