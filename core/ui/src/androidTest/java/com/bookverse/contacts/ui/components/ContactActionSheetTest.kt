package com.bookverse.contacts.ui.components

import androidx.activity.ComponentActivity
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasScrollToIndexAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToIndex
import com.bookverse.contacts.core.ui.R
import com.bookverse.contacts.data.model.Contact
import com.bookverse.contacts.data.model.ContactPhone
import com.bookverse.contacts.data.model.RecentOperation
import com.bookverse.contacts.data.model.RecentOperationSource
import com.bookverse.contacts.data.model.RecentType
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class ContactActionSheetTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()

    private fun label(id: Int) = compose.activity.getString(id)

    @Test
    fun choosingAThirdNumberDispatchesOnlyTheRequestedAction() {
        val phones = listOf("5550101", "5550102", "5550103")
        val contact = Contact("test", "Example contact", phones.map { ContactPhone(it, null) })
        val visible = mutableStateOf(true)
        val events = mutableListOf<String>()
        compose.setContent {
            MaterialTheme {
                if (visible.value) ContactActionSheet(
                    contact, emptyList(), loadPhoto = { null },
                    onDismiss = { events += "dismiss"; visible.value = false },
                    onCall = { events += "call:$it" }, onSms = { events += "sms:$it" }, onWhatsApp = { events += "chat:$it" },
                )
            }
        }
        compose.onNodeWithText(contact.name).assertIsDisplayed()
        compose.onNodeWithContentDescription(label(R.string.call)).performClick()
        compose.onNode(hasScrollToIndexAction()).performScrollToIndex(1)
        compose.onNodeWithText(label(R.string.cancel)).performClick()
        compose.onNodeWithContentDescription(label(R.string.whatsapp_action)).performClick()
        compose.runOnIdle { assertEquals(emptyList<String>(), events) }
        compose.onNode(hasScrollToIndexAction()).performScrollToIndex(4)
        compose.onNodeWithText(phones.last()).performClick()
        compose.runOnIdle { assertEquals(listOf("dismiss", "chat:5550103"), events) }
        compose.onNodeWithText(contact.name).assertDoesNotExist()
    }

    @Test
    fun aContactWithoutNumbersCanStillOpenItsFullCard() {
        val events = mutableListOf<String>()
        compose.setContent {
            MaterialTheme {
                ContactActionSheet(
                    Contact("test", "Example contact", emptyList()), emptyList(), loadPhoto = { null },
                    onDismiss = { events += "dismiss" }, onOpenDetails = { events += "details" },
                    onCall = { error("Unexpected call") }, onWhatsApp = { error("Unexpected chat") }, onSms = { error("Unexpected SMS") },
                )
            }
        }
        for (id in listOf(R.string.call, R.string.whatsapp_action, R.string.send_sms)) {
            compose.onNodeWithContentDescription(label(id)).assertIsNotEnabled()
        }
        compose.onNodeWithContentDescription(label(R.string.open_contact_card)).performClick()
        compose.runOnIdle { assertEquals(listOf("dismiss", "details"), events) }
    }

    @Test
    fun unsavedCallerUsesTheNumberAndHistoryOpensTheSelectedDialTarget() {
        val contact = Contact("", "Unknown", emptyList())
        val target = "5550104"
        val op = RecentOperation(
            id = 2, contact = contact, date = 1000, type = RecentType.CALL_MISSED,
            target = target, source = RecentOperationSource.CALL_LOG,
        )
        val events = mutableListOf<String>()
        compose.setContent {
            MaterialTheme {
                ContactActionSheet(
                    contact, listOf(op), loadPhoto = { null }, preferredNumber = target,
                    onDismiss = { events += "dismiss" }, onEditBeforeDial = { events += it },
                    onCall = { error("Unexpected call") }, onWhatsApp = { error("Unexpected chat") },
                )
            }
        }
        compose.onNode(hasText(target) and !hasClickAction()).assertIsDisplayed()
        compose.onNodeWithContentDescription(label(R.string.open_contact_card)).assertDoesNotExist()
        compose.onNode(hasScrollToIndexAction()).performScrollToIndex(2)
        compose.onNode(hasText(target) and hasClickAction()).performClick()
        compose.runOnIdle { assertEquals(listOf("dismiss", target), events) }
    }
}
