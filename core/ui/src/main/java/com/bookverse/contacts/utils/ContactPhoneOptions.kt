package com.bookverse.contacts.utils

fun String.isActionablePhoneNumber(): Boolean =
    trim() !in withheldNumbers && any { it.isDigit() || it == '*' || it == '#' }

private val withheldNumbers = setOf("-1", "-2", "-3")

fun String.phoneOptionKey(): String = filterNot { it.isWhitespace() || it in "()-." }

fun contactPhoneOptions(numbers: List<String>, preferredNumber: String? = null): List<String> =
    (listOfNotNull(preferredNumber) + numbers).map(String::trim)
        .filter(String::isActionablePhoneNumber)
        .distinctBy(String::phoneOptionKey)
