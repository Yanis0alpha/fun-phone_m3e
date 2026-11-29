package com.bookverse.contacts.ui.screens.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.dp
import com.bookverse.contacts.feature.settings.R
import com.bookverse.contacts.settings.GlassEngine
import com.bookverse.contacts.settings.GlassAppearance
import com.bookverse.contacts.settings.GlassEffects
import com.bookverse.contacts.ui.components.GroupRowGap
import com.bookverse.contacts.ui.components.connectedRowShape
import java.text.NumberFormat
import kotlin.math.roundToInt

@Composable
internal fun GlassPreferenceSheet(
    mode: GlassEffects,
    appearance: GlassAppearance,
    onMode: (GlassEffects) -> Unit,
    onAppearance: (GlassAppearance) -> Unit,
    onDismiss: () -> Unit,
) {
    SettingsSheetScaffold(title = stringResource(R.string.glass_effects), onDismiss = onDismiss) {
        Column(Modifier.fillMaxWidth().weight(1f, fill = false).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Column(Modifier.selectableGroup(), verticalArrangement = Arrangement.spacedBy(GroupRowGap)) {
                GlassEffects.entries.forEachIndexed { index, option ->
                    SettingsChoiceRow(
                        label = stringResource(glassEffectsLabelRes(option)), selected = mode == option,
                        shape = connectedRowShape(index, GlassEffects.entries.lastIndex), onClick = { onMode(option) },
                    )
                }
            }
            if (mode != GlassEffects.OFF) {
                Text(stringResource(R.string.glass_engine), style = MaterialTheme.typography.titleMedium)
                Column(Modifier.selectableGroup(), verticalArrangement = Arrangement.spacedBy(GroupRowGap)) {
                    GlassEngine.entries.forEachIndexed { index, engine ->
                        val name = when (engine) {
                            GlassEngine.TEXTURE -> R.string.glass_texture
                            GlassEngine.PLATFORM -> R.string.glass_platform
                            GlassEngine.HAZE -> R.string.glass_haze
                            GlassEngine.LIQUID -> R.string.glass_liquid
                        }
                        SettingsChoiceRow(label = stringResource(name), selected = appearance.engine == engine,
                            shape = connectedRowShape(index, GlassEngine.entries.lastIndex),
                            onClick = { onAppearance(appearance.copy(engine = engine)) })
                    }
                }
                Text(stringResource(R.string.glass_engine_hint), style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
                OpacitySlider(stringResource(R.string.glass_surface_opacity), appearance.surfacePercent) {
                    onAppearance(appearance.copy(surfacePercent = it))
                }
                Row(
                    Modifier.fillMaxWidth().toggleable(appearance.blurCards, role = Role.Switch) { onAppearance(appearance.copy(blurCards = it)) }
                        .heightIn(min = 48.dp).padding(horizontal = 8.dp), verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(stringResource(R.string.glass_card_blur), Modifier.weight(1f))
                    Switch(checked = appearance.blurCards, onCheckedChange = null)
                }
            }
            OpacitySlider(stringResource(R.string.glass_card_opacity), appearance.cardPercent) {
                onAppearance(appearance.copy(cardPercent = it))
            }
        }
    }
}

@Composable
private fun OpacitySlider(label: String, value: Int, onChange: (Int) -> Unit) {
    val locale = LocalConfiguration.current.locales[0]
    val formatter = remember(locale) { NumberFormat.getPercentInstance(locale) }
    val percent = formatter.format(value / 100.0)
    Column(Modifier.fillMaxWidth().padding(horizontal = 8.dp)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text(label, Modifier.weight(1f), style = MaterialTheme.typography.titleMedium)
            Text(percent, style = MaterialTheme.typography.labelLarge)
        }
        Slider(
            value = value.toFloat(), onValueChange = {
                val next = GlassAppearance.normalize(it.roundToInt())
                if (next != value) onChange(next)
            },
            valueRange = GlassAppearance.MinPercent.toFloat()..GlassAppearance.MaxPercent.toFloat(), steps = GlassAppearance.SliderSteps,
            modifier = Modifier.fillMaxWidth().semantics { contentDescription = label; stateDescription = percent },
        )
    }
}
