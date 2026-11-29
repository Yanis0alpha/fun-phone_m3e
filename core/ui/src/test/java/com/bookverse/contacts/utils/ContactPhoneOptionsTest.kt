package com.bookverse.contacts.utils

import org.junit.Assert.assertEquals
import org.junit.Test

class ContactPhoneOptionsTest {
    @Test
    fun hidesPhoneActionsForEmptyOrWithheldNumbers() {
        assertEquals(emptyList<String>(), contactPhoneOptions(listOf("", "  ", "Private", " -1", "-2", "-3")))
    }

    @Test
    fun keepsEveryNumberAndPutsTheTappedNumberFirstWithoutDuplicatingIt() {
        val numbers = listOf("555 0100", "555-0200", "555.0300", "*123#")
        assertEquals(listOf("5550200", "555 0100", "555.0300", "*123#"), contactPhoneOptions(numbers, " 5550200 "))
        assertEquals(listOf("+2135550100", "555 0100", "555-0200", "555.0300", "*123#"), contactPhoneOptions(numbers, "+2135550100"))
        assertEquals(listOf("5550101"), contactPhoneOptions(emptyList(), "5550101"))
    }
}
