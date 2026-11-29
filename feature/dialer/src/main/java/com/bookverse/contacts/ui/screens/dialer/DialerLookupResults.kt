package com.bookverse.contacts.ui.screens.dialer

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.bookverse.contacts.data.model.historyKey

internal class DialerLookupResults(
    val suggestions: List<DialerSuggestionEntry>,
    val filteredContacts: List<DialerContactSearchIndex>,
    exactName: String?,
) {
    val singleSuggestedContact = filteredContacts.singleOrNull()?.takeIf { exactName == null }
    val chipContactName = exactName ?: singleSuggestedContact?.contact?.name

    companion object {
        val Empty = DialerLookupResults(emptyList(), emptyList(), null)
    }
}

@Composable
internal fun rememberStandaloneDialerResults(
    directory: DialerDirectory,
    dialedNumber: String,
    fullNumber: String,
    countryCodes: Set<String>,
): DialerLookupResults {
    val localRecents by directory.localOperations.collectAsStateWithLifecycle()
    val callLogRecents by directory.callLogs.collectAsStateWithLifecycle()
    val topUsedContacts by directory.topUsedContacts.collectAsStateWithLifecycle(initialValue = emptyList())
    LaunchedEffect(directory) { directory.fetchAllRecentOperations() }
    val suggestions = remember(localRecents, callLogRecents, topUsedContacts) {
        buildSmartSuggestions(localRecents, callLogRecents, topUsedContacts).mapNotNull { operation ->
            val number = operation.target.ifBlank { operation.contact.phones.firstOrNull()?.number.orEmpty() }
            number.takeIf { it.isNotBlank() }?.let { DialerSuggestionEntry(operation.historyKey, operation.contact, it) }
        }
    }
    val contacts by directory.contacts.collectAsStateWithLifecycle()
    val index = remember(contacts) { buildDialerContactSearchIndex(contacts) }
    val filtered = remember(index, dialedNumber) { filterDialerContacts(index, dialedNumber) }
    val exactName = remember(fullNumber, contacts, countryCodes) {
        findExactDialerContact(fullNumber, contacts, countryCodes)?.name
    }
    return remember(suggestions, filtered, exactName) { DialerLookupResults(suggestions, filtered, exactName) }
}
