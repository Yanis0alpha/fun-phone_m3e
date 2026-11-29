package com.bookverse.contacts.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.DockedSearchBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SearchBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.bookverse.contacts.ui.theme.AppChrome
import com.composables.icons.lucide.Lucide
import com.composables.icons.lucide.Search

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun HeaderSearchBar(modifier: Modifier = Modifier, focused: Boolean = false, inputField: @Composable () -> Unit) {
    val scheme = MaterialTheme.colorScheme
    val container = if (hasLiveBackdrop()) {
        scheme.surfaceContainerHighest.copy(alpha = if (focused) AppChrome.focusedSearchTint else AppChrome.searchTint)
    } else scheme.surfaceContainerHigh
    DockedSearchBar(
        inputField = inputField,
        expanded = false,
        onExpandedChange = {},
        modifier = modifier.fillMaxWidth(),
        shape = CircleShape,
        colors = SearchBarDefaults.colors(containerColor = container),
        tonalElevation = 0.dp,
        shadowElevation = 0.dp,
        content = {},
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun HeaderSearchRow(
    modifier: Modifier = Modifier,
    icon: ImageVector = Lucide.Search,
    trailing: (@Composable () -> Unit)? = null,
    content: @Composable () -> Unit,
) {
    Row(
        modifier.fillMaxWidth().heightIn(min = SearchBarDefaults.InputFieldHeight)
            .padding(start = 10.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier.size(40.dp).background(MaterialTheme.colorScheme.primaryContainer, CookiePlate),
            contentAlignment = Alignment.Center,
        ) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(20.dp), tint = MaterialTheme.colorScheme.onPrimaryContainer)
        }
        Box(Modifier.weight(1f).padding(vertical = 6.dp)) { content() }
        trailing?.invoke()
    }
}
