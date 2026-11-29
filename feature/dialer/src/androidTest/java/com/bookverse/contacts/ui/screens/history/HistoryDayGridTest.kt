package com.bookverse.contacts.ui.screens.history

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import com.bookverse.contacts.data.model.Contact
import com.bookverse.contacts.data.model.RecentOperation
import com.bookverse.contacts.data.model.RecentOperationSource
import com.bookverse.contacts.data.model.RecentType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class HistoryDayGridTest {
    @get:Rule val compose = createComposeRule()

    @Test
    fun dateSpansTheGridAndCallsReflowWithWidthAndTextScale() {
        val wide = mutableStateOf(false)
        val font = mutableFloatStateOf(1f)
        fun entry(id: Long) = RecentOperation(id, Contact("$id", "Caller $id", emptyList()), 100, RecentType.CALL_RECEIVED, "555010$id", null, RecentOperationSource.CALL_LOG)
        val groups = mapOf("Test day" to listOf(entry(1), entry(2), entry(3)))
        compose.setContent {
            MaterialTheme {
                BoxWithConstraints(Modifier.fillMaxSize()) {
                    val density = Density(minOf(LocalDensity.current.density, constraints.maxWidth / 760f), font.floatValue)
                    CompositionLocalProvider(LocalDensity provides density) {
                        Box(Modifier.width(if (wide.value) 760.dp else 340.dp)) {
                            HistoryDayGrid(groups, rememberLazyGridState(), PaddingValues(0.dp)) { entry, _ ->
                                Text(entry.contact.name, Modifier.fillMaxWidth().heightIn(min = 48.dp))
                            }
                        }
                    }
                }
            }
        }
        fun bounds(text: String) = compose.onNodeWithText(text).fetchSemanticsNode().boundsInRoot
        assertTrue(bounds("Caller 2").top >= bounds("Caller 1").bottom)
        compose.runOnIdle { wide.value = true }
        val first = bounds("Caller 1")
        val second = bounds("Caller 2")
        assertEquals(first.top, second.top, 1f)
        assertTrue(first.right < second.left || second.right < first.left)
        val heading = bounds("Test day")
        assertTrue(heading.width > maxOf(first.width, second.width) * 1.6f && heading.bottom <= first.top)
        compose.runOnIdle { font.floatValue = 1.5f }
        assertTrue(bounds("Caller 2").top >= bounds("Caller 1").bottom)
    }
}
