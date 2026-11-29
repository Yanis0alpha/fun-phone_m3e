package com.bookverse.contacts.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.unit.dp
import com.bookverse.contacts.ui.theme.AppChrome
import com.bookverse.contacts.ui.theme.LocalAppChromeStyle
import com.bookverse.contacts.ui.theme.LocalGlassAppearance
import com.bookverse.contacts.ui.theme.chromePolicy
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.hazeSource

private val LocalCardPaper = staticCompositionLocalOf<HazeState?> { null }

@Composable
internal fun ScreenPaper(
    base: Color,
    patternKey: String?,
    cacheForCards: Boolean,
    content: @Composable () -> Unit,
) {
    val blurPaper = cacheForCards && patternKey != null && hasLiveBackdrop() && LocalGlassAppearance.current.blurCards
    val cache = if (blurPaper) remember { HazeState(initialBlurEnabled = true) } else null
    val pattern = if (patternKey != null) Modifier.materialShapePattern(patternKey) else Modifier
    Box(Modifier.fillMaxSize().appBackdropSource()) {
        if (cache != null) {
            Box(Modifier.matchParentSize().hazeSource(cache).background(base).blur(AppChrome.blurRadius).then(pattern))
        }
        Box(Modifier.matchParentSize().background(base).then(pattern))
        CompositionLocalProvider(LocalCardPaper provides cache, content = content)
    }
}

@Composable
fun ScreenCardSurface(
    shape: Shape,
    modifier: Modifier = Modifier,
    selected: Boolean = false,
    content: @Composable () -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    val modern = LocalAppChromeStyle.current.chromePolicy.backdrop
    val tint = when {
        selected -> scheme.primaryContainer
        modern -> lerp(scheme.primaryContainer, scheme.surfaceContainerLow, 0.18f)
        else -> scheme.surfaceContainer
    }
    val live = !selected && hasLiveBackdrop()
    val alpha = if (live) LocalGlassAppearance.current.cardAlpha else 1f
    val paper = LocalCardPaper.current.takeIf { live }
    Surface(
        modifier = modifier, shape = shape, color = if (paper != null) Color.Transparent else tint.copy(alpha = alpha),
        contentColor = if (selected) scheme.onPrimaryContainer else scheme.onSurface,
    ) {
        Box(propagateMinConstraints = true) {
            if (paper != null) Box(Modifier.matchParentSize().appBackdropSurface(tint, alpha, blurRadius = 0.dp, state = paper))
            content()
        }
    }
}
