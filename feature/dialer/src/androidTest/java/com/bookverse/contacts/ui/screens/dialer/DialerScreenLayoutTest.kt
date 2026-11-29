package com.bookverse.contacts.ui.screens.dialer

import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.longClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.performClick
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import com.bookverse.contacts.data.model.Contact
import com.bookverse.contacts.data.model.ContactPhone
import com.bookverse.contacts.feature.dialer.R
import com.bookverse.contacts.ui.theme.AccentBarStyle
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicReference
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import com.bookverse.contacts.core.ui.R as CoreUiR

class DialerScreenLayoutTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()
    private val testContent = SwappableComposeContent { composeRule.setContent(it) }

    @Test
    fun primaryActionsAreDisplayedAndMeetMinimumTouchTarget() {
        showLayout()

        composeRule.onNodeWithText(composeRule.activity.getString(CoreUiR.string.call))
            .assertIsDisplayed()
        composeRule.onNodeWithText(composeRule.activity.getString(CoreUiR.string.recent_type_whatsapp))
            .assertIsDisplayed()

        val minimumPixels = with(composeRule.density) { 48.dp.toPx() }
        composeRule.onAllNodes(hasClickAction()).fetchSemanticsNodes().forEach { node ->
            assertTrue(
                "Dialer action is narrower than 48dp: ${node.boundsInRoot}",
                node.boundsInRoot.width >= minimumPixels,
            )
            assertTrue(
                "Dialer action is shorter than 48dp: ${node.boundsInRoot}",
                node.boundsInRoot.height >= minimumPixels,
            )
        }
    }

    @Test
    fun contactResultDispatchesExactPhoneNumber() {
        val calledNumber = AtomicReference<String>()
        val contact = Contact(
            id = "dialer-test-contact",
            name = "Ada Lovelace",
            phones = listOf(ContactPhone(number = "5550100", type = null)),
        )

        showLayout(
            dialedNumber = "5550100",
            filteredContacts = listOf(
                DialerContactSearchIndex(
                    contact = contact,
                    normalizedPhones = listOf("5550100"),
                    primaryPhone = "5550100",
                ),
            ),
            onContactCall = calledNumber::set,
        )

        composeRule.onNodeWithText("Ada Lovelace").assertIsDisplayed()
        composeRule
            .onAllNodes(
                hasContentDescription(composeRule.activity.getString(CoreUiR.string.call)),
            )[0]
            .performClick()

        assertEquals("5550100", calledNumber.get())
    }

    @Test
    fun addContactCardDispatchesCallbackForUnknownNumber() {
        val addContactClicked = AtomicBoolean(false)

        showLayout(
            dialedNumber = "5550199",
            onAddContact = { addContactClicked.set(true) },
        )

        composeRule
            .onNodeWithText(composeRule.activity.getString(R.string.add_contact))
            .assertIsDisplayed()
            .performClick()

        assertTrue(addContactClicked.get())
    }

    @Test
    fun addContactButtonIsAlwaysVisibleButOnlyEnabledWithNumber() {
        val addContactLabel = composeRule.activity.getString(R.string.add_contact)

        showLayout()
        composeRule
            .onNodeWithContentDescription(addContactLabel)
            .assertIsDisplayed()
            .assertIsNotEnabled()

        showLayout(dialedNumber = "5550199")
        composeRule
            .onNodeWithContentDescription(addContactLabel)
            .assertIsDisplayed()
            .assertIsEnabled()
    }

    @Test
    fun deleteButtonUsesDisabledStateWithoutNumber() {
        val deleteLabel = composeRule.activity.getString(CoreUiR.string.delete)

        showLayout()
        composeRule
            .onNodeWithContentDescription(deleteLabel)
            .assertIsDisplayed()
            .assertIsNotEnabled()

        showLayout(dialedNumber = "5550199")
        composeRule
            .onNodeWithContentDescription(deleteLabel)
            .assertIsDisplayed()
            .assertIsEnabled()
    }

    @Test
    fun numberContextShowsOnlyTheContactInMinimalAndRetro() {
        val context = DialerNumberContext(
            contactName = "Maria Fernanda",
        )
        val deleteLabel = composeRule.activity.getString(CoreUiR.string.delete)

        listOf(AccentBarStyle.MINIMAL, AccentBarStyle.RETRO).forEach { style ->
            showLayout(dialedNumber = "3105550101", numberContext = context, accentBarStyle = style)

            composeRule.onNodeWithContentDescription(composeRule.activity.getString(CoreUiR.string.country_selector)).assertDoesNotExist()
            composeRule.onNodeWithTag(DIALER_MATCHED_CONTACT_TAG).assertIsDisplayed()
            val contextRow = composeRule.onNodeWithTag(DIALER_NUMBER_CONTEXT_TAG)
                .fetchSemanticsNode().boundsInRoot
            val delete = composeRule.onNodeWithContentDescription(deleteLabel)
                .fetchSemanticsNode().boundsInRoot
            assertTrue("Context row overlaps the number row in $style", contextRow.bottom <= delete.top + 1f)
        }
    }

    @Test
    fun numberContextDoesNotMoveTheKeypadActions() {
        val callLabel = composeRule.activity.getString(CoreUiR.string.call)

        showLayout(dialedNumber = "3105550101")
        composeRule.onNodeWithTag(DIALER_NUMBER_CONTEXT_TAG).assertDoesNotExist()
        val plainCall = composeRule.onNodeWithText(callLabel).fetchSemanticsNode().boundsInRoot

        showLayout(
            dialedNumber = "3105550101",
            numberContext = DialerNumberContext(contactName = "Maria Fernanda"),
        )
        composeRule.onNodeWithContentDescription(composeRule.activity.getString(CoreUiR.string.country_selector)).assertDoesNotExist()
        composeRule.onNodeWithTag(DIALER_MATCHED_CONTACT_TAG).assertIsDisplayed()
        val contextCall = composeRule.onNodeWithText(callLabel).fetchSemanticsNode().boundsInRoot

        assertEquals(plainCall, contextCall)
    }

    @Test
    fun compactSheetScrollsToEveryKeyAndRequiresAnExplicitCall() {
        val digits = StringBuilder()
        val called = AtomicBoolean(false)
        showLayout(inSheet = true, onDigit = { digits.append(it) }, onCall = { called.set(true) })
        val call = action(CoreUiR.string.call)
        val headerBounds = call.fetchSemanticsNode().boundsInRoot
        for (key in "123456789*0#") {
            composeRule.onNodeWithText(key.toString()).performScrollTo().assertIsDisplayed().performClick()
        }
        assertEquals("123456789*0#", digits.toString())
        assertTrue(!called.get())
        assertEquals(headerBounds, call.fetchSemanticsNode().boundsInRoot)
        call.assertIsDisplayed().performClick()
        assertTrue(called.get())
    }

    @Test
    fun emptySheetHasActionsButNoRecentOrSuggestedContacts() {
        val contact = Contact("Test Contact", listOf(ContactPhone("5550100", null)))
        showLayout(
            inSheet = true,
            suggestionEntries = listOf(DialerSuggestionEntry("recent", contact, "5550100")),
        )
        action(CoreUiR.string.call).assertIsEnabled()
        action(CoreUiR.string.recent_type_whatsapp).assertIsEnabled()
        action(CoreUiR.string.clear).assertIsNotEnabled()
        action(R.string.add_contact).assertIsNotEnabled()
        action(R.string.dialer_suggestions_title).assertDoesNotExist()
        action(R.string.no_recent_operations).assertDoesNotExist()
        composeRule.onNodeWithText(contact.name).assertDoesNotExist()
    }

    @Test
    fun typedSheetShowsNoMatchesAndDispatchesEachHeaderActionIndependently() {
        val contact = Contact("Test Contact", listOf(ContactPhone("5550100", null)))
        val events = mutableListOf<String>()
        showLayout(
            inSheet = true,
            dialedNumber = "5550100",
            filteredContacts = listOf(DialerContactSearchIndex(contact, listOf("5550100"), "5550100")),
            numberContext = DialerNumberContext(contactName = contact.name),
            onCall = { events += "call" },
            onWhatsApp = { events += "whatsapp" },
            onDelete = { events += "delete" },
            onLongDelete = { events += "clear-all" },
            onAddContact = { events += "add" },
        )
        composeRule.onNodeWithContentDescription(composeRule.activity.getString(CoreUiR.string.country_selector)).assertDoesNotExist()
        composeRule.onNodeWithTag(DIALER_MATCHED_CONTACT_TAG).assertDoesNotExist()
        action(R.string.dialer_contacts_title).assertDoesNotExist()
        composeRule.onNodeWithText(contact.name).assertDoesNotExist()
        composeRule.onNodeWithContentDescription(composeRule.activity.getString(R.string.add_contact)).assertDoesNotExist()
        composeRule.onNodeWithContentDescription(composeRule.activity.getString(CoreUiR.string.delete)).assertDoesNotExist()

        val minimumPx = with(composeRule.density) { 48.dp.toPx() } - 1f
        val actions = listOf(CoreUiR.string.call, CoreUiR.string.recent_type_whatsapp, CoreUiR.string.clear, R.string.add_contact)
        for (id in actions) {
            val button = action(id).performScrollTo().assertIsDisplayed().assertIsEnabled()
            val bounds = button.fetchSemanticsNode().boundsInRoot
            assertTrue("Action is smaller than 48dp: $bounds", bounds.width >= minimumPx && bounds.height >= minimumPx)
            button.performClick()
            if (id == CoreUiR.string.clear) button.performTouchInput { longClick() }
        }
        composeRule.runOnIdle { assertEquals(listOf("call", "whatsapp", "delete", "clear-all", "add"), events) }
    }

    private fun action(id: Int) = composeRule.onNodeWithText(composeRule.activity.getString(id))

    private fun showLayout(
        dialedNumber: String = "",
        suggestionEntries: List<DialerSuggestionEntry> = emptyList(),
        filteredContacts: List<DialerContactSearchIndex> = emptyList(),
        onContactCall: (String) -> Unit = {},
        onAddContact: () -> Unit = {},
        numberContext: DialerNumberContext = DialerNumberContext(),
        accentBarStyle: AccentBarStyle = AccentBarStyle.MINIMAL,
        inSheet: Boolean = false,
        onDigit: (String) -> Unit = {},
        onCall: () -> Unit = {},
        onWhatsApp: () -> Unit = {},
        onDelete: () -> Unit = {},
        onLongDelete: () -> Unit = {},
    ) {
        testContent.show {
            MaterialTheme {
                Box {
                    DialerScreenLayout(
                        modifier = if (inSheet) Modifier.size(240.dp, 210.dp) else Modifier.fillMaxSize(),
                        inSheet = inSheet,
                        accentColor = Color(0xFF2196F3),
                        textColor = MaterialTheme.colorScheme.onBackground,
                        accentBarStyle = accentBarStyle,
                        fontType = "default",
                        dtmfTonesEnabled = "disabled",
                        vibrationDuration = 0,
                        vibrationPattern = "default",
                        phoneFieldValue = TextFieldValue(
                            text = dialedNumber,
                            selection = TextRange(dialedNumber.length),
                        ),
                        dialedNumber = dialedNumber,
                        suggestionEntries = suggestionEntries,
                        filteredContacts = filteredContacts,
                        unknownTitle = "Unknown",
                        onValueChange = {},
                        registerEditText = {},
                        onContactCall = onContactCall,
                        onAddContact = onAddContact,
                        onCall = onCall,
                        onWhatsApp = onWhatsApp,
                        onDelete = onDelete,
                        onLongDelete = onLongDelete,
                        onDigit = onDigit,
                        onOneLongPress = {},
                        onNumberLongPress = {},
                        loadContactPhoto = { null },
                        numberContext = numberContext,
                    )
                }
            }
        }
        composeRule.waitForIdle()
    }
}
