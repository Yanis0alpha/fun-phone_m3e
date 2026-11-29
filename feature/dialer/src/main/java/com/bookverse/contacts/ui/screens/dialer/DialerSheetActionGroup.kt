package com.bookverse.contacts.ui.screens.dialer

import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CornerSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Backspace
import androidx.compose.material.icons.outlined.Call
import androidx.compose.material.icons.outlined.PersonAddAlt1
import androidx.compose.material.icons.outlined.Whatsapp
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.isTraversalGroup
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.bookverse.contacts.feature.dialer.R
import com.bookverse.contacts.ui.components.ConnectedPressState
import com.bookverse.contacts.ui.components.connectedPress
import com.bookverse.contacts.ui.components.rememberConnectedPressState
import com.bookverse.contacts.ui.theme.AppChrome
import com.bookverse.contacts.ui.theme.CallAcceptColor
import com.bookverse.contacts.ui.theme.highestContrastContent
import com.bookverse.contacts.core.ui.R as CoreUiR

@Composable
internal fun DialerSheetActionGroup(
    hasNumber: Boolean,
    onCall: () -> Unit,
    onWhatsApp: () -> Unit,
    onDelete: () -> Unit,
    onLongDelete: () -> Unit,
    onAddContact: () -> Unit,
) {
    val pressState = rememberConnectedPressState()
    val inner = MaterialTheme.shapes.small
    val round = CornerSize(percent = 50)
    BoxWithConstraints(
        modifier = Modifier.fillMaxWidth().padding(ActionGroupPadding),
        contentAlignment = Alignment.Center,
    ) {
        val stacked = maxWidth < 440.dp * LocalDensity.current.fontScale
        Row(
            modifier = Modifier
                .revealDialerActions(LocalDialerSheetMotion.current, MaterialTheme.colorScheme.outline)
                .horizontalScroll(rememberScrollState())
                .semantics { isTraversalGroup = true },
            horizontalArrangement = Arrangement.spacedBy(2.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            ConnectedDialerAction(
                pressState = pressState,
                label = stringResource(CoreUiR.string.call),
                icon = Icons.Outlined.Call,
                shape = inner.copy(topStart = round, bottomStart = round),
                stacked = stacked,
                colors = ButtonDefaults.buttonColors(
                    containerColor = CallAcceptColor,
                    contentColor = highestContrastContent(CallAcceptColor),
                ),
                onClick = onCall,
            )
            ConnectedDialerAction(
                pressState = pressState,
                label = stringResource(CoreUiR.string.recent_type_whatsapp),
                icon = Icons.Outlined.Whatsapp,
                shape = inner,
                stacked = stacked,
                onClick = onWhatsApp,
            )
            ConnectedDialerAction(
                pressState = pressState,
                label = stringResource(CoreUiR.string.clear),
                icon = Icons.AutoMirrored.Outlined.Backspace,
                shape = inner,
                stacked = stacked,
                enabled = hasNumber,
                onClick = onDelete,
                onLongClick = onLongDelete,
                longClickLabel = stringResource(R.string.dialer_clear_entire_number),
            )
            ConnectedDialerAction(
                pressState = pressState,
                label = stringResource(R.string.add_contact),
                icon = Icons.Outlined.PersonAddAlt1,
                shape = inner.copy(topEnd = round, bottomEnd = round),
                stacked = stacked,
                enabled = hasNumber,
                onClick = onAddContact,
            )
        }
    }
}

@Composable
private fun ConnectedDialerAction(
    pressState: ConnectedPressState?,
    label: String,
    icon: ImageVector,
    shape: Shape,
    stacked: Boolean,
    onClick: () -> Unit,
    enabled: Boolean = true,
    colors: ButtonColors = ButtonDefaults.buttonColors(
        containerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
        contentColor = MaterialTheme.colorScheme.onSurface,
    ),
    onLongClick: (() -> Unit)? = null,
    longClickLabel: String? = null,
) {
    val interaction = remember { MutableInteractionSource() }
    Surface(
        modifier = Modifier.connectedPress(pressState, interaction),
        shape = shape,
        color = if (enabled) colors.containerColor else colors.disabledContainerColor,
        contentColor = if (enabled) colors.contentColor else colors.disabledContentColor,
    ) {
        val touchTarget = Modifier
            .combinedClickable(
                interactionSource = interaction, indication = LocalIndication.current,
                enabled = enabled,
                role = Role.Button,
                onClick = onClick,
                onLongClick = onLongClick,
                onLongClickLabel = longClickLabel,
                hapticFeedbackEnabled = false,
            )
            .sizeIn(minWidth = AppChrome.touchTarget, minHeight = AppChrome.touchTarget)
            .padding(horizontal = if (stacked) 8.dp else 12.dp, vertical = 4.dp)
        val contents: @Composable () -> Unit = {
            Icon(icon, contentDescription = null, modifier = Modifier.size(18.dp))
            Text(label, style = MaterialTheme.typography.labelLarge, maxLines = 1, softWrap = false)
        }
        if (stacked) {
            Column(
                modifier = touchTarget,
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(2.dp, Alignment.CenterVertically),
            ) { contents() }
        } else {
            Row(
                modifier = touchTarget,
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
            ) { contents() }
        }
    }
}
