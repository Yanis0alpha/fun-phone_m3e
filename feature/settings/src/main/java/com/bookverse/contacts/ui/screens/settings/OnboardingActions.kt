package com.bookverse.contacts.ui.screens.settings

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.bookverse.contacts.ui.components.ConnectedPressState
import com.bookverse.contacts.ui.components.GroupRowGap
import com.bookverse.contacts.ui.components.connectedPress
import com.bookverse.contacts.ui.components.connectedRowShape
import com.bookverse.contacts.ui.components.rememberConnectedPressState
import com.bookverse.contacts.ui.components.setupActionContainerColor
import com.bookverse.contacts.ui.components.setupActionContentColor

@Composable
internal fun SetupActions(
    primary: String,
    onPrimary: () -> Unit,
    secondary: String?,
    onSecondary: () -> Unit,
    stacked: Boolean,
    enabled: Boolean,
    accentColor: Color,
    modifier: Modifier = Modifier,
) {
    val group = if (!stacked && secondary != null) rememberConnectedPressState() else null
    val frame = modifier.fillMaxWidth().verticalScroll(rememberScrollState()).testTag("onboarding_actions")
        .padding(horizontal = 16.dp, vertical = 8.dp)
    if (stacked || secondary == null) {
        Column(frame, verticalArrangement = Arrangement.spacedBy(GroupRowGap)) {
            val last = if (secondary == null) 0 else 1
            SetupAction(primary, onPrimary, true, enabled, accentColor, connectedRowShape(0, last), null, Modifier.fillMaxWidth())
            if (secondary != null) SetupAction(secondary, onSecondary, false, enabled, accentColor, connectedRowShape(1, 1), null, Modifier.fillMaxWidth())
        }
    } else {
        Row(frame.height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(GroupRowGap)) {
            SetupAction(primary, onPrimary, true, enabled, accentColor, RoundedCornerShape(28.dp, 8.dp, 8.dp, 28.dp),
                group, Modifier.weight(1.35f).fillMaxHeight())
            SetupAction(secondary, onSecondary, false, enabled, accentColor, RoundedCornerShape(8.dp, 28.dp, 28.dp, 8.dp),
                group, Modifier.weight(1f).fillMaxHeight())
        }
    }
}

@Composable
private fun SetupAction(
    label: String, onClick: () -> Unit, primary: Boolean, enabled: Boolean, accent: Color,
    shape: Shape, group: ConnectedPressState?, modifier: Modifier,
) {
    val scheme = MaterialTheme.colorScheme
    val interaction = remember { MutableInteractionSource() }
    Button(
        onClick = onClick, enabled = enabled, shape = shape, interactionSource = interaction,
        modifier = modifier.heightIn(min = 52.dp).connectedPress(group, interaction),
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
        border = if (primary) null else BorderStroke(1.dp, scheme.outlineVariant),
        colors = ButtonDefaults.buttonColors(
            containerColor = if (primary) setupActionContainerColor(accent) else scheme.surfaceContainerHigh,
            contentColor = if (primary) setupActionContentColor(accent) else scheme.onSurface,
        ),
    ) { Text(label, style = MaterialTheme.typography.titleSmall, textAlign = TextAlign.Center) }
}
