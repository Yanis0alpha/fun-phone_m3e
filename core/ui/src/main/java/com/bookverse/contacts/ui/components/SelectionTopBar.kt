package com.bookverse.contacts.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Deselect
import androidx.compose.material.icons.filled.SelectAll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.bookverse.contacts.core.ui.R

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SelectionTopBar(
    count: Int,
    allSelected: Boolean,
    onCancel: () -> Unit,
    onSelectAll: () -> Unit,
    onDelete: () -> Unit,
) {
    val label = stringResource(if (count == 1) R.string.selected_single else R.string.selected_plural)
    FloatingTopBar(
        title = "$count $label",
        scrollBehavior = null,
        expandable = false,
        navigationIcon = Icons.Default.Cancel,
        navigationLabel = stringResource(R.string.cancel),
        onBackClick = onCancel,
        actions = {
            IconAction(
                if (allSelected) Icons.Default.Deselect else Icons.Default.SelectAll,
                stringResource(if (allSelected) R.string.deselect_all else R.string.select_all),
                if (allSelected) onCancel else onSelectAll,
            )
            IconAction(Icons.Default.DeleteSweep, stringResource(R.string.delete), onDelete)
        },
    )
}
