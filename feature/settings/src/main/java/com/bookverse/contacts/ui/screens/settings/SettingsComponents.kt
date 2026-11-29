package com.bookverse.contacts.ui.screens.settings

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.collapse
import androidx.compose.ui.semantics.expand
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.bookverse.contacts.feature.settings.R
import com.bookverse.contacts.ui.theme.AppChrome

@Immutable
internal data class SettingsToggleModel(
    val checked: Boolean,
    val onCheckedChange: (Boolean) -> Unit,
)

@Immutable
internal data class SettingsItemModel(
    val key: String,
    val icon: ImageVector,
    val title: String,
    val description: String,
    val onClick: () -> Unit,
    val currentValue: String? = null,
    val toggle: SettingsToggleModel? = null,
)

@Immutable
internal data class SettingsSectionModel(
    val key: String,
    val title: String,
    val description: String,
    val items: List<SettingsItemModel>,
)

internal fun settingsRowShape(index: Int, lastIndex: Int): RoundedCornerShape {
    val top = if (index == 0) AppChrome.groupCorner else 4.dp
    val bottom = if (index == lastIndex) AppChrome.groupCorner else 4.dp
    return RoundedCornerShape(topStart = top, topEnd = top, bottomStart = bottom, bottomEnd = bottom)
}

@Composable
internal fun SettingsSectionCard(
    section: SettingsSectionModel,
    modifier: Modifier = Modifier,
    onSearchResultSelected: (() -> Unit)? = null,
) {
    var userExpanded by rememberSaveable(section.key) { mutableStateOf(true) }
    val searching = onSearchResultSelected != null
    val expanded = searching || userExpanded
    val arrowRotation by animateFloatAsState(if (expanded) 180f else 0f, label = "settings section arrow")
    val actionLabel = stringResource(if (expanded) R.string.collapse else R.string.expand)
    Column(modifier.fillMaxWidth()) {
        val header = if (searching) Modifier else Modifier.clickable(role = Role.Button, onClickLabel = actionLabel) {
            userExpanded = !userExpanded
        }
        Row(
            modifier = Modifier.fillMaxWidth().then(header).heightIn(min = 48.dp)
                .semantics(mergeDescendants = true) {
                    heading()
                    if (!searching) {
                        if (expanded) {
                            collapse { userExpanded = false; true }
                        } else {
                            expand { userExpanded = true; true }
                        }
                    }
                }
                .padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                Text(section.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                if (!searching) Text(
                    section.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            if (!searching) Icon(Icons.Default.ExpandMore, contentDescription = null, modifier = Modifier.rotate(arrowRotation))
        }
        AnimatedVisibility(
            visible = expanded,
            enter = expandVertically() + fadeIn(),
            exit = shrinkVertically() + fadeOut(),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                section.items.forEachIndexed { index, item ->
                    key(item.key) {
                        SettingsPreferenceRow(item, settingsRowShape(index, section.items.lastIndex), onSearchResultSelected)
                    }
                }
            }
        }
    }
}

@Composable
internal fun SettingsPreferenceRow(
    item: SettingsItemModel,
    shape: RoundedCornerShape = settingsRowShape(0, 0),
    afterAction: (() -> Unit)? = null,
) {
    val toggle = item.toggle
    val action = if (toggle == null) {
        Modifier.clickable(role = Role.Button) {
            item.onClick()
            afterAction?.invoke()
        }
    } else {
        Modifier.toggleable(value = toggle.checked, role = Role.Switch) { checked ->
            toggle.onCheckedChange(checked)
            afterAction?.invoke()
        }
    }
    Surface(shape = shape, color = MaterialTheme.colorScheme.surfaceContainer, contentColor = MaterialTheme.colorScheme.onSurface) {
        SettingsItemContent(item = item, modifier = action.heightIn(min = 48.dp), toggle = toggle)
    }
}

@Composable
private fun SettingsItemContent(
    item: SettingsItemModel,
    modifier: Modifier,
    toggle: SettingsToggleModel?,
) {

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
    ) {
        val fontScale = LocalDensity.current.fontScale
        val valueBelowText = item.currentValue != null && (maxWidth < 340.dp || fontScale >= 1.3f)

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            SettingsIconContainer(
                icon = item.icon,
                compact = true,
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp),
            ) {
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = item.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = if (valueBelowText) 3 else 2,
                    overflow = TextOverflow.Ellipsis,
                )
                if (valueBelowText && item.currentValue != null) SettingsValueBadge(item.currentValue)
            }

            when {
                toggle != null -> SettingsSwitch(
                    checked = toggle.checked,
                )

                else -> {
                    if (!valueBelowText && item.currentValue != null) {
                        SettingsValueBadge(
                            value = item.currentValue,
                        )
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun SettingsIconContainer(
    icon: ImageVector,
    compact: Boolean = false,
) {
    val containerColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f)
    val contentColor = MaterialTheme.colorScheme.onSurface
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = containerColor,
        contentColor = contentColor,
        modifier = Modifier.size(if (compact) 40.dp else 44.dp),
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(if (compact) 21.dp else 23.dp),
            )
        }
    }
}

@Composable
private fun SettingsValueBadge(
    value: String,
) {
    Surface(
        shape = RoundedCornerShape(999.dp),
        color = MaterialTheme.colorScheme.primaryContainer,
        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
        border = BorderStroke(
            width = 1.dp,
            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.24f),
        ),
    ) {
        Text(
            text = value,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            style = MaterialTheme.typography.labelMedium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun SettingsSwitch(
    checked: Boolean,
) {
    Spacer(modifier = Modifier.width(4.dp))
    Switch(
        checked = checked,
        onCheckedChange = null,
        colors = SwitchDefaults.colors(
            checkedThumbColor = MaterialTheme.colorScheme.onPrimary,
            checkedTrackColor = MaterialTheme.colorScheme.primary,
            uncheckedThumbColor = MaterialTheme.colorScheme.outline,
            uncheckedTrackColor = MaterialTheme.colorScheme.surface,
            uncheckedBorderColor = MaterialTheme.colorScheme.outline,
        ),
    )
}
