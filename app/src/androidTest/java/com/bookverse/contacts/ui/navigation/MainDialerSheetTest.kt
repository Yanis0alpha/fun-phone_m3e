package com.bookverse.contacts.ui.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipe
import androidx.compose.ui.unit.dp
import com.bookverse.contacts.feature.dialer.R
import com.bookverse.contacts.testing.ComposeTestContent
import com.bookverse.contacts.testing.ComposeTestHostActivity
import com.bookverse.contacts.ui.components.NumberKeypad
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class MainDialerSheetTest {
    @get:Rule val compose = createAndroidComposeRule<ComposeTestHostActivity>()

    private val handle get() = compose.onNodeWithText(compose.activity.getString(R.string.dialer_keypad_title))

    @Test
    fun swipeBetweenTenAndSeventyPercentWithoutCoveringNavigation() {
        showHome()
        val height = compose.onNodeWithTag("window").fetchSemanticsNode().boundsInRoot.height
        val barTop = compose.onNodeWithTag("bar").fetchSemanticsNode().boundsInRoot.top
        val peek = (height * 0.10f).coerceAtLeast(with(compose.density) { 48.dp.toPx() })
        val travel = height * 0.70f - peek
        compose.onNodeWithTag("draft").assertDoesNotExist()
        assertEquals(peek, barTop - handle.fetchSemanticsNode().boundsInRoot.top, 2f)

        handle.performTouchInput { swipe(center, center - Offset(0f, travel)) }
        compose.onNodeWithText("2").assertIsDisplayed().performClick()
        compose.onNodeWithTag("draft").assertTextEquals("2")
        assertEquals(height * 0.70f, barTop - handle.fetchSemanticsNode().boundsInRoot.top, 2f)
        val tab = compose.onNodeWithText(compose.activity.getString(NavigationItem.Recents.titleResId))
        tab.assertIsDisplayed().performClick()
        tab.assertIsSelected()

        handle.performTouchInput { swipe(center, center + Offset(0f, travel)) }
        compose.onNodeWithTag("draft").assertDoesNotExist()
        assertEquals(peek, barTop - handle.fetchSemanticsNode().boundsInRoot.top, 2f)
    }

    @Test
    fun handleOpensWithoutAGestureAndBackCollapsesWithoutLosingTheDraft() {
        showHome()
        handle.performClick()
        compose.onNodeWithText("1").performClick()
        compose.runOnIdle { compose.activity.onBackPressedDispatcher.onBackPressed() }
        handle.assertIsDisplayed()
        compose.onNodeWithTag("draft").assertDoesNotExist()
        handle.performClick()
        compose.onNodeWithTag("draft").assertTextEquals("1")
    }

    private fun showHome() {
        compose.runOnUiThread {
            ComposeTestContent.show {
                var draft by remember { mutableStateOf("") }
                var selectedPage by remember { mutableIntStateOf(0) }
                val tabs = listOf(NavigationItem.Contacts, NavigationItem.Recents)
                MaterialTheme {
                    MainNavigationScaffold(
                        modifier = Modifier.testTag("window"),
                        bottomBar = {
                            Box(Modifier.testTag("bar")) {
                                MainTabNavigationBar(tabs, selectedPage) { selectedPage = tabs.indexOf(it) }
                            }
                        },
                        dialerContent = {
                            Column {
                                Text(draft, modifier = Modifier.testTag("draft"))
                                NumberKeypad(
                                    onKeyPressed = { draft += it },
                                    accentColor = MaterialTheme.colorScheme.primary,
                                    vibrationDuration = 0,
                                    buttonSize = 48.dp,
                                )
                            }
                        },
                    ) { padding -> Box(Modifier.fillMaxSize().padding(padding)) }
                }
            }
        }
    }
}
