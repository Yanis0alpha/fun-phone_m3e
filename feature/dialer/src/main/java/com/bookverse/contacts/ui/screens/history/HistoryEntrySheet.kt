package com.bookverse.contacts.ui.screens.history

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import com.bookverse.contacts.data.model.Contact
import com.bookverse.contacts.data.model.RecentOperation
import com.bookverse.contacts.data.model.RecentType
import com.bookverse.contacts.data.model.historyKey
import com.bookverse.contacts.data.repository.BlockedNumberInfo
import com.bookverse.contacts.feature.dialer.R
import com.bookverse.contacts.ui.components.ConfirmDialog
import com.bookverse.contacts.ui.components.ContactActionSheet
import com.bookverse.contacts.utils.ContactDisplay
import com.bookverse.contacts.utils.PhoneActionLauncher
import com.bookverse.contacts.utils.isActionablePhoneNumber
import com.bookverse.contacts.core.ui.R as CoreUiR

@Composable
internal fun HistoryEntrySheet(
    entry: RecentOperation,
    operations: List<RecentOperation>,
    contacts: List<Contact>,
    blockedNumbers: List<BlockedNumberInfo>,
    optimisticBlockStates: MutableMap<String, Boolean>,
    directory: CallHistoryDirectory,
    phoneActions: PhoneActionLauncher,
    onDismiss: () -> Unit,
    onOpenDetails: ((Contact) -> Unit)?,
    onEditBeforeDial: (String) -> Unit,
    onDelete: () -> Unit,
) {
    val context = LocalContext.current
    val contact = remember(entry, contacts) {
        if (entry.contact.id.isNotBlank()) {
            contacts.firstOrNull { it.id == entry.contact.id } ?: entry.contact
        } else entry.displayContact()
    }
    val numbers = remember(contact.phones) {
        contact.phones.filter { it.number.isActionablePhoneNumber() }.mapNotNull { normalizeRecentPhoneNumber(it.number) }
    }
    val blockKey = contact.id.takeIf { it.isNotBlank() } ?: numbers.firstOrNull()?.let { recentDigitsOnly(it) ?: it }
    val blocked = blockKey?.let(optimisticBlockStates::get) ?: (contact.isBlocked || blockedNumbers.any { info ->
        numbers.any { recentNumbersMatch(it, info.normalizedNumber ?: info.displayNumber) }
    })
    var confirmingDelete by rememberSaveable(entry.historyKey) { mutableStateOf(false) }
    if (confirmingDelete) {
        val known = contact.id.isNotBlank() && contact.name.isNotBlank()
        val name = ContactDisplay.getFirstName(contact.name)
        ConfirmDialog(
            title = if (known) stringResource(R.string.delete_contact_recents_title, name) else stringResource(R.string.delete_unknown_recents_title),
            message = if (known) stringResource(R.string.delete_contact_recents_message, name) else stringResource(R.string.delete_unknown_recents_message),
            onDismiss = { confirmingDelete = false }, onConfirm = onDelete, toastMessage = null,
        )
        return
    }
    ContactActionSheet(
        contact = contact, operations = operations, preferredNumber = entry.target, loadPhoto = directory::loadContactPhoto,
        onDismiss = onDismiss, onEditBeforeDial = onEditBeforeDial,
        onOpenDetails = if (onOpenDetails != null && contact.id.isNotBlank()) ({ onOpenDetails(contact) }) else null,
        onCall = { phoneActions.callPhoneNumber(context, it) },
        onWhatsApp = { number ->
            directory.addRecentOperation(contact, RecentType.WHATSAPP_OPEN, number)
            phoneActions.openWhatsApp(context, number)
        },
        extraActions = {
            IconAction(
                enabled = numbers.isNotEmpty(),
                onClick = {
                    blockKey?.let { optimisticBlockStates[it] = !blocked }
                    when {
                        !blocked -> directory.blockContact(contact)
                        contact.id.isNotBlank() -> directory.unblockContact(contact)
                        else -> numbers.firstOrNull()?.let(directory::unblockNumber)
                    }
                    onDismiss()
                },
            ) {
                Icon(Icons.Default.Block, stringResource(if (blocked) CoreUiR.string.contact_unblock_action else CoreUiR.string.contact_block_action))
            }
            IconAction(onClick = { confirmingDelete = true }) {
                Icon(Icons.Default.Delete, stringResource(CoreUiR.string.delete), tint = MaterialTheme.colorScheme.error)
            }
        },
    )
}
