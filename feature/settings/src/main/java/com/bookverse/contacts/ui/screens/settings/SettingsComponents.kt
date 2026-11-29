package com.bookverse.contacts.ui.screens.settings

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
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
import androidx.compose.runtime.remember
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
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.bookverse.contacts.feature.settings.R
import com.bookverse.contacts.ui.components.CookiePlate
import com.bookverse.contacts.ui.components.GroupRowGap
import com.bookverse.contacts.ui.components.connectedRowShape
import com.bookverse.contacts.ui.components.ScreenCardSurface
import com.bookverse.contacts.ui.theme.LocalAppChromeStyle
import com.bookverse.contacts.ui.theme.chromePolicy
import com.bookverse.contacts.ui.theme.ExpressiveMotion
import com.bookverse.contacts.ui.theme.expressiveDuration
import com.bookverse.contacts.ui.theme.expressiveSpring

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

@Composable
internal fun SettingsSectionCard(
    section: SettingsSectionModel,
    modifier: Modifier = Modifier,
    onSearchResultSelected: (() -> Unit)? = null,
) {
    var userExpanded by rememberSaveable(section.key) { mutableStateOf(true) }
    val searching = onSearchResultSelected != null
    val expanded = searching || userExpanded
    val duration = expressiveDuration(ExpressiveMotion.ShortTravel)
    val resize = if (duration > 0 && LocalAppChromeStyle.current.chromePolicy.backdrop) {
        Modifier.animateContentSize(remember(duration) { expressiveSpring<IntSize>(duration, ExpressiveMotion.ShortTravel) })
    } else Modifier
    val arrowRotation by animateFloatAsState(if (expanded) 180f else 0f, tween(duration, easing = ExpressiveMotion.emphasized), label = "settings section arrow")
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
                Text(section.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.primary)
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
            enter = expandVertically(tween(duration, easing = ExpressiveMotion.enter)) + fadeIn(tween(duration)),
            exit = shrinkVertically(tween(duration, easing = ExpressiveMotion.exit)) + fadeOut(tween(duration)),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(GroupRowGap)) {
                section.items.forEachIndexed { index, item ->
                    key(item.key) {
                        SettingsPreferenceRow(item, connectedRowShape(index, section.items.lastIndex), onSearchResultSelected, resize)
                    }
                }
            }
        }
    }
}

@Composable
internal fun SettingsPreferenceRow(
    item: SettingsItemModel,
    shape: RoundedCornerShape = connectedRowShape(0, 0),
    afterAction: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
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
    ScreenCardSurface(shape) {
        SettingsItemContent(item = item, modifier = modifier.then(action).heightIn(min = 48.dp), toggle = toggle)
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
            SettingsIconContainer(item.icon, active = toggle?.checked == true || item.currentValue != null)
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp),
            ) {
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = item.description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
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
private fun SettingsIconContainer(icon: ImageVector, active: Boolean) {
    val scheme = MaterialTheme.colorScheme
    Surface(
        shape = CookiePlate, modifier = Modifier.size(44.dp),
        color = if (active) scheme.primaryContainer else scheme.surfaceContainerHighest,
        contentColor = if (active) scheme.onPrimaryContainer else scheme.onSurfaceVariant,
    ) {
        Box(contentAlignment = Alignment.Center) { Icon(icon, null, Modifier.size(22.dp)) }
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
