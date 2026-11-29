package com.bookverse.contacts.ui.navigation

import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.click
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipe
import androidx.compose.ui.unit.dp
import com.bookverse.contacts.core.ui.R as CoreUiR
import com.bookverse.contacts.data.model.Contact
import com.bookverse.contacts.data.model.ContactPhone
import com.bookverse.contacts.data.model.ContactUsageStats
import com.bookverse.contacts.data.model.RecentOperation
import com.bookverse.contacts.data.model.RecentType
import com.bookverse.contacts.feature.dialer.R
import com.bookverse.contacts.testing.ComposeTestContent
import com.bookverse.contacts.testing.ComposeTestHostActivity
import com.bookverse.contacts.ui.screens.dialer.DialerDirectory
import com.bookverse.contacts.ui.screens.dialer.DialerScreen
import com.bookverse.contacts.utils.PhoneActionLauncher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class MainDialerSheetTest {
    @get:Rule val compose = createAndroidComposeRule<ComposeTestHostActivity>()

    private fun label(id: Int) = compose.onNodeWithText(compose.activity.getString(id))
    private val handle get() = label(R.string.dialer_keypad_title)
    private val keypad get() = compose.onNode(SemanticsMatcher.expectValue(
        SemanticsProperties.PaneTitle, compose.activity.getString(R.string.dialer_keypad_title),
    ))
    private var addedNumber: String? = null

    @Test
    fun sheetRisesFromBelowTheDockAndCoversItUntilCollapsed() {
        showHome()
        val window = compose.onNodeWithTag("window").fetchSemanticsNode().boundsInRoot
        val dock = compose.onNodeWithTag("bar").fetchSemanticsNode().boundsInRoot
        val grip = handle.fetchSemanticsNode().boundsInRoot
        val available = grip.bottom - window.top
        val peek = (available * 0.10f).coerceAtLeast(with(compose.density) { 48.dp.toPx() })
        val expanded = available * 0.70f
        val travel = expanded - peek
        assertEquals(peek, grip.height, 2f)
        assertEquals(dock.bottom, grip.top, 2f)
        label(CoreUiR.string.call).assertDoesNotExist()
        val contactsCenter = label(NavigationItem.Contacts.titleResId).fetchSemanticsNode().boundsInRoot.center
        val recents = label(NavigationItem.Recents.titleResId)
        recents.performTouchInput { click() }.assertIsSelected()

        handle.performTouchInput { swipe(center, center - Offset(0f, travel)) }
        handle.assertDoesNotExist()
        val bounds = keypad.fetchSemanticsNode().boundsInRoot
        assertEquals(expanded, bounds.height, 2f)
        assertEquals(grip.bottom, bounds.bottom, 2f)
        assertTrue("The expanded sheet must cover the old tab position", bounds.contains(contactsCenter))
        recents.assertDoesNotExist()
        label(NavigationItem.Settings.titleResId).assertDoesNotExist()
        compose.onNodeWithText("2").performScrollTo().assertIsDisplayed().performClick()
        label(R.string.add_contact).performScrollTo().performTouchInput { click() }
        compose.runOnIdle { assertEquals("2", addedNumber) }
        compose.onNodeWithTag("window").performTouchInput { click(contactsCenter - window.topLeft) }

        label(CoreUiR.string.call).performScrollTo().performTouchInput { swipe(center, center + Offset(0f, travel)) }
        keypad.assertDoesNotExist()
        assertEquals(grip, handle.fetchSemanticsNode().boundsInRoot)
        recents.assertIsDisplayed().assertIsSelected()
        label(NavigationItem.Settings.titleResId).assertIsDisplayed()
        label(NavigationItem.Contacts.titleResId).performTouchInput { click() }.assertIsSelected()
    }

    @Test
    fun reversingTheDragRestoresTheGripAndDoesNotActivateCoveredControls() {
        showHome()
        val window = compose.onNodeWithTag("window")
        val bounds = window.fetchSemanticsNode().boundsInRoot
        val grip = handle.fetchSemanticsNode().boundsInRoot
        val start = grip.center - bounds.topLeft
        val lift = Offset(0f, (grip.bottom - bounds.top) * 0.18f)
        window.performTouchInput {
            down(start)
            moveTo(start - lift / 2f, delayMillis = 50)
            moveTo(start - lift, delayMillis = 50)
        }
        label(NavigationItem.Contacts.titleResId).assertDoesNotExist()
        label(CoreUiR.string.call).assertDoesNotExist()
        window.performTouchInput {
            moveTo(start, delayMillis = 150)
            up()
        }
        handle.assertIsDisplayed()
        keypad.assertDoesNotExist()
        label(NavigationItem.Contacts.titleResId).assertIsSelected()
    }

    @Test
    fun handleOpensWithoutAGestureAndBackCollapsesWithoutLosingTheDraft() {
        showHome()
        handle.performClick()
        compose.onNodeWithText("1").performScrollTo().performClick()
        compose.runOnIdle { compose.activity.onBackPressedDispatcher.onBackPressed() }
        handle.assertIsDisplayed()
        label(R.string.add_contact).assertDoesNotExist()
        handle.performClick()
        label(R.string.add_contact).performScrollTo().performClick()
        compose.runOnIdle { assertEquals("1", addedNumber) }
        label(CoreUiR.string.clear).performScrollTo().performClick()
        label(R.string.add_contact).assertIsNotEnabled()
        handle.assertDoesNotExist()
    }

    @Test
    fun duplicateCheckStillWorksWithoutDisplayingOrFetchingSuggestions() {
        showHome(initialNumber = "42")
        handle.performClick()
        compose.onNodeWithText("Test Contact").assertDoesNotExist()
        label(R.string.dialer_contacts_title).assertDoesNotExist()
        label(R.string.add_contact).performScrollTo().performClick()
        label(R.string.number_already_exists).assertIsDisplayed()
        compose.runOnIdle { assertNull(addedNumber) }
    }

    private fun showHome(initialNumber: String = "") {
        compose.runOnUiThread {
            ComposeTestContent.show {
                var draft by remember { mutableStateOf(initialNumber) }
                val tabs = mainNavigationTabs()
                var selectedPage by remember { mutableIntStateOf(tabs.indexOf(NavigationItem.Contacts)) }
                MaterialTheme {
                    MainNavigationScaffold(
                        modifier = Modifier.testTag("window"),
                        bottomBar = {
                            Box(Modifier.testTag("bar")) {
                                MainTabNavigationBar(tabs, selectedPage) { selectedPage = tabs.indexOf(it) }
                            }
                        },
                        dialerContent = {
                            DialerScreen(
                                onBack = null,
                                directory = SheetDirectory,
                                phoneNumber = draft,
                                onPhoneNumberChange = { draft = it },
                                onAddContactClick = { number, _ -> addedNumber = number },
                                phoneActions = NoOutgoingActions,
                            )
                        },
                    ) { padding -> Box(Modifier.fillMaxSize().padding(padding)) }
                }
            }
        }
    }

    private object SheetDirectory : DialerDirectory {
        override val contacts = MutableStateFlow(listOf(Contact("Test Contact", listOf(ContactPhone("42", null)))))
        override val profile = MutableStateFlow<Contact?>(null)
        override val callLogs: StateFlow<List<RecentOperation>> get() = error("Unexpected call log lookup")
        override val localOperations: StateFlow<List<RecentOperation>> get() = error("Unexpected recents lookup")
        override val topUsedContacts: Flow<List<ContactUsageStats>> get() = error("Unexpected suggestions lookup")
        override fun fetchAllRecentOperations(): Unit = error("Unexpected recents fetch")
        override suspend fun loadContactPhoto(uri: Uri): Bitmap? = error("Unexpected suggestion photo")
        override fun addRecentOperation(contact: Contact, type: RecentType, target: String) = Unit
        override fun recordCallUsage(phoneNumber: String, duration: Long) = Unit
        override suspend fun findContactByPhoneNumber(phoneNumber: String): Contact? = null
    }

    private object NoOutgoingActions : PhoneActionLauncher {
        override fun callPhoneNumber(context: Context, phoneNumber: String): Unit = error("Unexpected call")
        override fun openWhatsApp(context: Context, phoneNumber: String): Unit = error("Unexpected WhatsApp launch")
        override fun openSmsApp(context: Context, phoneNumber: String): Unit = error("Unexpected SMS")
        override fun callVoicemail(context: Context): Unit = error("Unexpected voicemail")
    }
}
