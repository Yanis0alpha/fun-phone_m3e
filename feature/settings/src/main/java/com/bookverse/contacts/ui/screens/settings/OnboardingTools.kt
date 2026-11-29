package com.bookverse.contacts.ui.screens.settings

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import com.bookverse.contacts.ui.components.FramedSurface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.collapse
import androidx.compose.ui.semantics.expand
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.bookverse.contacts.data.model.ToolsOrderConfig
import com.bookverse.contacts.data.model.ToolsPreset
import com.bookverse.contacts.feature.settings.R
import com.bookverse.contacts.ui.components.CookiePlate
import com.bookverse.contacts.ui.components.SettingSwitch
import com.bookverse.contacts.ui.components.expressiveListColor
import com.bookverse.contacts.ui.screens.tools.ToolsPresetSelector
import com.bookverse.contacts.utils.ToolsRegistry
import com.composables.icons.lucide.ChevronDown
import com.composables.icons.lucide.ChevronUp
import com.composables.icons.lucide.Lucide
import com.composables.icons.lucide.Palette
import com.bookverse.contacts.core.ui.R as CoreUiR

@Composable
internal fun OptionalToolsSection(
    toolsOrder: ToolsOrderConfig,
    passwordManagerEnabled: Boolean,
    accentColor: Color,
    onPresetSelected: (ToolsPreset) -> Unit,
    onToolHiddenChanged: (String, Boolean) -> Unit,
    onToolsMenuHiddenChanged: (Boolean) -> Unit,
) {
    var showPresets by rememberSaveable { mutableStateOf(false) }
    var customizeTools by rememberSaveable { mutableStateOf(false) }
    val showCustomTools = customizeTools || toolsOrder.matchingPreset() == null
    val colors = MaterialTheme.colorScheme

    FramedSurface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = expressiveListColor(),
        contentColor = colors.onSurface,
        border = BorderStroke(1.dp, colors.outlineVariant.copy(alpha = 0.6f)),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                Modifier.fillMaxWidth().heightIn(min = 48.dp).clickable(role = Role.Button) { showPresets = !showPresets }
                    .semantics {
                        if (showPresets) collapse { showPresets = false; true } else expand { showPresets = true; true }
                    },
                horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(Modifier.size(40.dp).background(colors.secondaryContainer, CookiePlate), contentAlignment = Alignment.Center) {
                    Icon(Lucide.Palette, null, tint = colors.onSecondaryContainer, modifier = Modifier.size(20.dp))
                }
                Text(
                    stringResource(R.string.onboarding_optional_tools_title), Modifier.weight(1f).semantics { heading() },
                    style = MaterialTheme.typography.titleMedium, color = colors.onSurface,
                )
                Icon(if (showPresets) Lucide.ChevronUp else Lucide.ChevronDown, null, tint = colors.onSurfaceVariant)
            }
            if (!showPresets) return@Column
            Text(
                text = stringResource(R.string.onboarding_optional_tools_description),
                style = MaterialTheme.typography.bodyMedium,
                color = colors.onSurfaceVariant,
            )
            ToolsPresetSelector(
                toolsOrder = toolsOrder,
                onPresetSelected = onPresetSelected,
                modifier = Modifier.fillMaxWidth(),
            )
            TextButton(
                onClick = { customizeTools = !customizeTools },
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                colors = ButtonDefaults.textButtonColors(contentColor = accentColor),
            ) {
                Text(stringResource(R.string.onboarding_customize_tools))
            }
            if (showCustomTools) {
                val toolItems = remember(toolsOrder, passwordManagerEnabled) {
                    ToolsRegistry.getToolItems(orderConfig = toolsOrder, passwordManagerEnabled = passwordManagerEnabled, includeHidden = true)
                }
                FramedSurface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = colors.background,
                    tonalElevation = 1.dp,
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().heightIn(min = 72.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Text(
                                    text = stringResource(CoreUiR.string.tools_menu_visible_title),
                                    style = MaterialTheme.typography.titleSmall,
                                )
                                Text(
                                    text = stringResource(CoreUiR.string.tools_menu_visible_description),
                                    style = MaterialTheme.typography.bodySmall,
                                )
                            }
                            SettingSwitch(
                                checked = !toolsOrder.toolsMenuHidden,
                                onCheckedChange = { checked -> onToolsMenuHiddenChanged(!checked) },
                            )
                        }
                        toolItems.forEach { toolItem ->
                            val isHidden = toolItem.id in toolsOrder.hiddenItems
                            Row(
                                modifier = Modifier.fillMaxWidth().heightIn(min = 72.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                Icon(
                                    imageVector = toolItem.icon,
                                    contentDescription = null,
                                    tint = if (isHidden) colors.onSurface.copy(alpha = 0.45f) else accentColor,
                                    modifier = Modifier.size(28.dp),
                                )
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    Text(
                                        text = stringResource(toolItem.titleRes),
                                        style = MaterialTheme.typography.titleSmall,
                                        color = if (isHidden) colors.onSurface.copy(alpha = 0.6f) else colors.onSurface,
                                    )
                                    Text(
                                        text = stringResource(toolItem.descriptionRes),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = colors.onSurface.copy(alpha = 0.75f),
                                    )
                                }
                                SettingSwitch(
                                    checked = !isHidden,
                                    onCheckedChange = { checked -> onToolHiddenChanged(toolItem.id, !checked) },
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
