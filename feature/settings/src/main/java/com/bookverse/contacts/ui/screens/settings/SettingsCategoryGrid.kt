package com.bookverse.contacts.ui.screens.settings

import com.bookverse.contacts.ui.components.GroupColumnMinWidth
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.staggeredgrid.LazyVerticalStaggeredGrid
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridCells
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridItemSpan
import androidx.compose.foundation.lazy.staggeredgrid.items
import androidx.compose.foundation.lazy.staggeredgrid.rememberLazyStaggeredGridState
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.bookverse.contacts.core.ui.R as CoreUiR
import com.bookverse.contacts.feature.settings.R
import com.composables.icons.lucide.Lucide
import com.composables.icons.lucide.SearchX

@Composable
internal fun SettingsCategoryGrid(
    sections: List<SettingsSectionModel>,
    query: String?,
    contentPadding: PaddingValues,
    onResultSelected: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val visible = if (query == null) sections else filterSettingsSections(sections, query)
    val browseState = rememberLazyStaggeredGridState()
    val state = if (query == null) browseState else key(query) { rememberLazyStaggeredGridState() }
    LazyVerticalStaggeredGrid(
        columns = StaggeredGridCells.Adaptive(GroupColumnMinWidth * LocalDensity.current.fontScale.coerceAtLeast(1f)),
        modifier = modifier.fillMaxSize(),
        state = state,
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalItemSpacing = 16.dp,
        contentPadding = PaddingValues(
            start = 16.dp, end = 16.dp,
            top = contentPadding.calculateTopPadding() + 8.dp,
            bottom = contentPadding.calculateBottomPadding() + 16.dp,
        ),
    ) {
        if (query != null) {
            item(key = "search-summary", span = StaggeredGridItemSpan.FullLine) {
                if (visible.isEmpty()) {
                    Column(
                        Modifier.fillMaxWidth().padding(vertical = 48.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Icon(Lucide.SearchX, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(stringResource(CoreUiR.string.no_results), style = MaterialTheme.typography.bodyLarge)
                    }
                } else {
                    Text(
                        stringResource(if (query.isBlank()) R.string.all_settings else R.string.settings_results),
                        style = MaterialTheme.typography.titleLarge,
                    )
                }
            }
        }
        items(visible, key = SettingsSectionModel::key) { section ->
            SettingsSectionCard(section, onSearchResultSelected = if (query == null) null else onResultSelected)
        }
    }
}
