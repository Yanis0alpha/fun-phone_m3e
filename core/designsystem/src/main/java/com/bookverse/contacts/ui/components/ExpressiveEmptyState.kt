package com.bookverse.contacts.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.MotionDurationScale
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.bookverse.contacts.settings.AnimationSpeed.Companion.LocalAnimationSpeed
import com.bookverse.contacts.ui.theme.AccentBarStyle
import com.bookverse.contacts.ui.theme.LocalAppChromeStyle

@Composable
fun Modifier.emptyTabViewport(top: Dp): Modifier = fillMaxSize()
    .padding(top = top, bottom = LocalMainContentBottomPadding.current).verticalScroll(rememberScrollState())

@Composable
fun ExpressiveEmptyState(
    icon: ImageVector,
    title: String,
    modifier: Modifier = Modifier,
    description: String? = null,
    actions: (@Composable () -> Unit)? = null,
) {
    val scheme = MaterialTheme.colorScheme
    val speed = LocalAnimationSpeed.current.durationMs
    val systemScale = rememberCoroutineScope().coroutineContext[MotionDurationScale]?.scaleFactor ?: 1f
    val animate = speed > 0 && systemScale > 0f && LocalAppChromeStyle.current == AccentBarStyle.MODERN
    val entry = remember(icon) { Animatable(if (animate) 0f else 1f) }
    LaunchedEffect(entry, animate, speed) {
        if (animate) entry.animateTo(1f, tween(speed.coerceAtMost(360))) else entry.snapTo(1f)
    }
    Column(
        modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically),
    ) {
        Box(
            Modifier.size(96.dp).graphicsLayer {
                val progress = entry.value
                scaleX = 0.8f + 0.2f * progress
                scaleY = scaleX
                rotationZ = -12f * (1f - progress)
            }.background(scheme.primaryContainer, expressiveShape(icon.name)),
            contentAlignment = Alignment.Center,
        ) { Icon(icon, null, Modifier.size(40.dp), tint = scheme.onPrimaryContainer) }
        Text(
            title, Modifier.widthIn(max = 480.dp).semantics { heading() }, style = MaterialTheme.typography.headlineSmall,
            color = scheme.onSurface, textAlign = TextAlign.Center,
        )
        if (description != null) Text(
            description, Modifier.widthIn(max = 440.dp), style = MaterialTheme.typography.bodyMedium,
            color = scheme.onSurfaceVariant, textAlign = TextAlign.Center,
        )
        actions?.invoke()
    }
}
