package com.bookverse.contacts.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import com.bookverse.contacts.ui.utils.rememberHapticClick

@Immutable
data class AppBarSearchAction(val label: String, val onClick: () -> Unit, val feedback: Boolean = true)

@Composable
fun AppBarSearchEntry(action: AppBarSearchAction) {
    val onClick = if (action.feedback) rememberHapticClick(action.onClick) else action.onClick
    HeaderSearchBar {
        HeaderSearchRow(Modifier.clickable(role = Role.Button, onClick = onClick)) {
            Text(
                action.label,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodyLarge,
                maxLines = 1, overflow = TextOverflow.Ellipsis,
            )
        }
    }
}
