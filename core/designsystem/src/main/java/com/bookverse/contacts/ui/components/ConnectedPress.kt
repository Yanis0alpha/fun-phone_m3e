package com.bookverse.contacts.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.MotionDurationScale
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.zIndex
import com.bookverse.contacts.settings.AnimationSpeed.Companion.LocalAnimationSpeed
import com.bookverse.contacts.ui.theme.AccentBarStyle
import com.bookverse.contacts.ui.theme.LocalAppChromeStyle

internal class SegmentBounds(var center: Float = 0f, var width: Float = 0f)

class ConnectedPressState internal constructor(internal val duration: Int) {
    internal var active by mutableStateOf<SegmentBounds?>(null)
}

@Composable
fun rememberConnectedPressState(): ConnectedPressState? {
    val duration = LocalAnimationSpeed.current.durationMs
    val systemScale = rememberCoroutineScope().coroutineContext[MotionDurationScale]?.scaleFactor ?: 1f
    if (LocalAppChromeStyle.current != AccentBarStyle.MODERN || duration == 0 || systemScale == 0f) return null
    return remember(duration) { ConnectedPressState((duration / 3).coerceAtMost(200)) }
}

@Composable
fun Modifier.connectedPress(state: ConnectedPressState?, interaction: MutableInteractionSource): Modifier {
    if (state == null) return this
    val bounds = remember { SegmentBounds() }
    val down by interaction.collectIsPressedAsState()
    DisposableEffect(state, down) {
        if (down) state.active = bounds
        onDispose { if (state.active === bounds) state.active = null }
    }
    val active = state.active
    val gap = with(LocalDensity.current) { GroupRowGap.toPx() }
    val stretch = segmentStretch(bounds.center, bounds.width, active?.center, active?.width ?: 0f, gap, active === bounds)
    val widthScale by animateFloatAsState(stretch.scale, tween(state.duration), label = "Connected press")
    return onGloballyPositioned {
        bounds.width = it.size.width.toFloat()
        bounds.center = it.positionInRoot().x + bounds.width / 2
    }.zIndex(if (down) 1f else 0f).drawWithContent {
        scale(widthScale, 1f, Offset(size.width * stretch.pivot, center.y)) { this@drawWithContent.drawContent() }
    }
}
