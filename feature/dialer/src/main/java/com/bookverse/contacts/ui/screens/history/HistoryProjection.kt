package com.bookverse.contacts.ui.screens.history

import com.bookverse.contacts.data.model.Contact
import com.bookverse.contacts.data.model.ContactPhone
import com.bookverse.contacts.data.model.RecentOperation
import com.bookverse.contacts.data.model.RecentType
import com.bookverse.contacts.data.model.historyKey
import com.bookverse.contacts.utils.isActionablePhoneNumber
import com.bookverse.contacts.utils.phoneOptionKey

internal data class HistoryProjection(
    val allRecents: List<RecentOperation>,
    val filteredRecents: List<RecentOperation>,
    val groupedOperations: Map<String, List<RecentOperation>>,
)

internal fun buildHistoryProjection(
    localOperations: List<RecentOperation>,
    callLogs: List<RecentOperation>,
    selectedFilter: RecentType?,
    searchQuery: String = "",
    formatDate: (Long) -> String,
): HistoryProjection {
    val allRecents = (localOperations + callLogs).sortedByDescending { it.date }
    val typeFiltered = selectedFilter?.let { filter ->
        allRecents.filter { it.type == filter }
    } ?: allRecents
    val query = searchQuery.trim()
    val filteredRecents = if (query.isEmpty()) {
        typeFiltered
    } else {
        typeFiltered.filter { it.matchesHistoryQuery(query) }
    }
    val groupedOperations = filteredRecents
        .groupBy { operation -> formatDate(operation.date) }
        .toList()
        .sortedByDescending { (_, operations) ->
            operations.maxOfOrNull(RecentOperation::date) ?: 0L
        }
        .associateTo(LinkedHashMap()) { (date, operations) ->
            val latestByContact = operations
                .groupBy(::recentContactIdentity)
                .mapNotNull { (_, contactOperations) ->
                    contactOperations.maxByOrNull(RecentOperation::date)
                }
                .sortedByDescending(RecentOperation::date)
            date to latestByContact
        }
    return HistoryProjection(allRecents, filteredRecents, groupedOperations)
}

private fun RecentOperation.matchesHistoryQuery(query: String): Boolean {
    if (contact.name.contains(query, ignoreCase = true)) return true
    if (target.contains(query, ignoreCase = true)) return true
    if (contact.phones.any { it.number.contains(query, ignoreCase = true) }) return true

    val digits = query.filter(Char::isDigit)
    return digits.isNotEmpty() && (
        target.filter(Char::isDigit).contains(digits) ||
            contact.phones.any { it.number.filter(Char::isDigit).contains(digits) }
        )
}

internal fun RecentOperation.displayContact(): Contact {
    if (contact.id.isNotBlank() || !target.isActionablePhoneNumber()) return contact
    if (contact.phones.singleOrNull()?.number == target) return contact
    return contact.copy(phones = listOf(ContactPhone(target, null)))
}

internal fun operationsForHistoryEntry(
    allRecents: List<RecentOperation>,
    entry: RecentOperation,
    formatDate: (Long) -> String,
): List<RecentOperation> {
    val identity = recentContactIdentity(entry)
    val day = formatDate(entry.date)
    return allRecents.filter { recentContactIdentity(it) == identity && formatDate(it.date) == day }
}

private fun recentContactIdentity(operation: RecentOperation): String {
    if (operation.contact.id.isNotBlank()) return "contact:${operation.contact.id}"
    val number = operation.target.takeIf(String::isActionablePhoneNumber)
        ?: operation.contact.phones.firstOrNull { it.number.isActionablePhoneNumber() }?.number
    return if (number != null) "number:${number.phoneOptionKey()}" else operation.historyKey
}
