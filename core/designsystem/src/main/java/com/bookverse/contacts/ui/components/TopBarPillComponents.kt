package com.bookverse.contacts.ui.components

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.bookverse.contacts.ui.utils.rememberHapticClick

@Composable
fun HeaderButtonGroup(modifier: Modifier = Modifier, actions: @Composable ActionPillScope.() -> Unit) {
    Row(
        modifier.clip(CircleShape).horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(2.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) { ActionPillScope(this).actions() }
}

class ActionPillScope(private val delegate: RowScope) : RowScope by delegate {
    @Composable
    fun IconAction(
        imageVector: ImageVector,
        contentDescription: String?,
        onClick: () -> Unit,
        modifier: Modifier = Modifier,
        enabled: Boolean = true,
        interactionSource: MutableInteractionSource? = null,
        feedback: Boolean = false
    ) {
        IconAction(
            onClick = onClick,
            feedback = feedback,
            modifier = modifier,
            enabled = enabled,
            interactionSource = interactionSource
        ) {
            Icon(
                imageVector = imageVector,
                contentDescription = contentDescription,
                modifier = Modifier.size(22.dp)
            )
        }
    }

    @Composable
    fun IconAction(
        onClick: () -> Unit,
        modifier: Modifier = Modifier,
        feedback: Boolean = false,
        enabled: Boolean = true,
        interactionSource: MutableInteractionSource? = null,
        content: @Composable () -> Unit
    ) {
        val hapticOnClick = if (feedback) rememberHapticClick(onClick) else onClick
        val scheme = MaterialTheme.colorScheme
        Surface(
            onClick = hapticOnClick,
            enabled = enabled,
            modifier = modifier.semantics { role = Role.Button },
            shape = MaterialTheme.shapes.extraSmall,
            color = scheme.surfaceContainerHighest,
            contentColor = if (enabled) scheme.onSurface else scheme.onSurface.copy(alpha = 0.38f),
            interactionSource = interactionSource,
        ) {
            Box(Modifier.size(48.dp), contentAlignment = Alignment.Center) { content() }
        }
    }
}
