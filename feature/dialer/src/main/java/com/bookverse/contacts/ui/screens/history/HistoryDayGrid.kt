package com.bookverse.contacts.ui.screens.history

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.bookverse.contacts.data.model.RecentOperation
import com.bookverse.contacts.data.model.historyKey
import com.bookverse.contacts.settings.LocaleController
import com.bookverse.contacts.ui.components.FastScroller
import com.bookverse.contacts.ui.components.GroupColumnGap
import com.bookverse.contacts.ui.components.GroupRowGap
import com.bookverse.contacts.ui.components.LocalMainContentBottomPadding
import com.bookverse.contacts.ui.components.connectedRowShape
import com.bookverse.contacts.ui.components.ScreenCardSurface
import com.bookverse.contacts.ui.components.groupColumnCount
import com.bookverse.contacts.utils.ContactDisplay
import com.bookverse.contacts.utils.ContactDisplay.toRelativeDate
import java.text.SimpleDateFormat
import java.util.Date

@Composable
internal fun HistoryDayGrid(
    groups: Map<String, List<RecentOperation>>,
    state: LazyGridState,
    contentPadding: PaddingValues,
    selectedKeys: Set<String> = emptySet(),
    banner: (@Composable () -> Unit)? = null,
    footer: (@Composable () -> Unit)? = null,
    row: @Composable (RecentOperation, Boolean) -> Unit,
) {
    val context = LocalContext.current
    val locale = LocaleController.effectiveLocale(context)
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val columns = groupColumnCount(maxWidth - 32.dp, LocalDensity.current.fontScale)
        LazyVerticalGrid(
            columns = GridCells.Fixed(columns), state = state, modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = 16.dp, end = 16.dp, top = contentPadding.calculateTopPadding(),
                bottom = LocalMainContentBottomPadding.current + 12.dp,
            ),
            horizontalArrangement = Arrangement.spacedBy(GroupColumnGap), verticalArrangement = Arrangement.spacedBy(GroupRowGap),
        ) {
            if (banner != null) item(key = "permissions", span = { GridItemSpan(maxLineSpan) }) { banner() }
            groups.forEach { (date, operations) ->
                item(key = "date:$date", span = { GridItemSpan(maxLineSpan) }) {
                    Text(
                        ContactDisplay.capitalizeFirstLetter(date.toRelativeDate(context, locale)),
                        Modifier.fillMaxWidth().padding(start = 12.dp, top = 14.dp, bottom = 6.dp).semantics { heading() },
                        style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                itemsIndexed(operations, key = { _, op -> op.historyKey }) { i, op ->
                    val selected = op.historyKey in selectedKeys
                    ScreenCardSurface(shape = connectedRowShape(i, operations.lastIndex, columns), selected = selected) {
                        row(op, selected)
                    }
                }
            }
            if (footer != null) item(key = "more", span = { GridItemSpan(maxLineSpan) }) { footer() }
        }
        if (groups.size >= 10) {
            val hasBanner = banner != null
            val sections = remember(groups, locale, hasBanner) {
                val shortDate = SimpleDateFormat("dd/MM/yy", locale)
                var index = if (hasBanner) 1 else 0
                groups.values.map { operations ->
                    val section = shortDate.format(Date(operations.first().date)) to index
                    index += 1 + operations.size
                    section
                }
            }
            FastScroller(
                gridState = state, sections = sections,
                modifier = Modifier.align(Alignment.CenterEnd)
                    .padding(top = contentPadding.calculateTopPadding(), end = 8.dp, bottom = LocalMainContentBottomPadding.current),
                accentColor = MaterialTheme.colorScheme.primary, isDate = true,
            )
        }
    }
}
