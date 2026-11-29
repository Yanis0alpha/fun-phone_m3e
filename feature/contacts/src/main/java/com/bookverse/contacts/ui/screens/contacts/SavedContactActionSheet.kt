package com.bookverse.contacts.ui.screens.contacts

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.bookverse.contacts.data.model.Contact
import com.bookverse.contacts.data.model.RecentType
import com.bookverse.contacts.ui.components.ContactActionSheet
import com.bookverse.contacts.ui.screens.dialer.DialerDirectory
import com.bookverse.contacts.utils.PhoneActionLauncher

@Composable
fun SavedContactActionSheet(
    contactId: String,
    directory: DialerDirectory,
    phoneActions: PhoneActionLauncher,
    onDismiss: () -> Unit,
    onOpenDetails: (Contact) -> Unit,
    onEditBeforeDial: (String) -> Unit,
) {
    val contacts by directory.contacts.collectAsStateWithLifecycle()
    val contact = remember(contactId, contacts) { contacts.firstOrNull { it.id == contactId } } ?: return
    val local by directory.localOperations.collectAsStateWithLifecycle()
    val calls by directory.callLogs.collectAsStateWithLifecycle()
    val operations = remember(local, calls, contactId) {
        (local.asSequence() + calls.asSequence()).filter { it.contact.id == contactId }.sortedByDescending { it.date }.toList()
    }
    val context = LocalContext.current
    ContactActionSheet(
        contact = contact, operations = operations, loadPhoto = directory::loadContactPhoto,
        onDismiss = onDismiss, onOpenDetails = { onOpenDetails(contact) }, onEditBeforeDial = onEditBeforeDial,
        onCall = { phoneActions.callPhoneNumber(context, it) },
        onSms = { phoneActions.openSmsApp(context, it) },
        onWhatsApp = { number ->
            directory.addRecentOperation(contact, RecentType.WHATSAPP_OPEN, number)
            phoneActions.openWhatsApp(context, number)
        },
    )
}
