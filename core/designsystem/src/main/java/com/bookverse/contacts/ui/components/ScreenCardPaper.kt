package com.bookverse.contacts.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.material3.contentColorFor
import androidx.compose.ui.unit.Dp
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.material3.LocalContentColor
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.rememberGraphicsLayer
import android.view.View
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.bookverse.contacts.settings.GlassLevel
import com.bookverse.contacts.settings.GlassEffects
import com.bookverse.contacts.ui.theme.AppChrome
import com.bookverse.contacts.ui.theme.LocalAppChromeStyle
import com.bookverse.contacts.ui.theme.LocalGlassAppearance
import com.bookverse.contacts.ui.theme.LocalGlassEffects
import com.bookverse.contacts.ui.theme.chromePolicy
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.hazeSource

internal val LocalPaperView = staticCompositionLocalOf<View?> { null }
private val LocalCardPaper = staticCompositionLocalOf<HazeState?> { null }

@Composable
internal fun hasScreenPaper() = LocalPaperView.current === LocalView.current

@Composable
fun SharedScreenPaper(
    modifier: Modifier = Modifier,
    base: Color = MaterialTheme.colorScheme.background,
    captureAllowed: Boolean = LocalBackdropAllowed.current,
    content: @Composable () -> Unit,
) {
    if (hasScreenPaper()) {
        content()
        return
    }
    val modern = LocalAppChromeStyle.current.chromePolicy.backdrop
    val allowed = captureAllowed && LocalBackdropAllowed.current
    val level = if (modern && allowed) rememberGlassLevel() else GlassLevel.NONE
    val inherited = if (LocalPaperView.current == null) LocalAppBackdrop.current else null
    val backdrop = if (modern && allowed && LocalGlassEffects.current != GlassEffects.OFF) inherited ?: rememberAppBackdrop(level) else null
    val cards = if (backdrop != null && LocalGlassAppearance.current.blurCards) remember(backdrop) { HazeState(initialBlurEnabled = true) } else null
    CompositionLocalProvider(
        LocalContentColor provides contentColorFor(base),
        LocalGlassLevel provides level, LocalBackdropAllowed provides allowed,
        LocalAppBackdrop provides backdrop, LocalCardPaper provides cards, LocalPaperView provides LocalView.current,
    ) {
        Box(modifier.fillMaxSize()) {
            ScreenPaperLayer(base, modern, cards)
            content()
        }
    }
}

@Composable
private fun BoxScope.ScreenPaperLayer(base: Color, modern: Boolean, cards: HazeState?) {
    val cache = if (cards != null) {
        val sharp = rememberGraphicsLayer()
        Modifier.drawWithContent { drawContent(); drawLayer(sharp) }
            .hazeSource(cards)
            .backdropFilter(null, base, AppChrome.blurRadius, 0f, preparePaper = true)
            .drawWithContent {
                sharp.record { this@drawWithContent.drawContent() }
                drawLayer(sharp)
            }
    } else Modifier
    Box(
        Modifier.matchParentSize().testTag("shared-screen-paper")
            .appBackdropSource(zIndex = -1f)
            .then(cache).background(base)
            .then(if (modern) Modifier.materialShapePattern("fun-phone") else Modifier),
    )
}

@Composable
internal fun CardPlate(tint: Color, modifier: Modifier = Modifier, selected: Boolean = false) {
    val enabled = !selected && LocalAppChromeStyle.current.chromePolicy.backdrop && LocalBackdropAllowed.current && hasScreenPaper()
    val alpha = if (enabled) LocalGlassAppearance.current.cardAlpha * tint.alpha else tint.alpha
    val paper = LocalCardPaper.current
    val finish = if (enabled && !LocalPaperInMotion.current && paper != null && hasLiveBackdrop(paper)) {
        Modifier.appBackdropSurface(tint.copy(alpha = 1f), alpha, blurRadius = 0.dp, state = paper)
    } else Modifier.background(tint.copy(alpha = alpha))
    Box(modifier.then(finish))
}

@Composable
fun ScreenCardSurface(
    shape: Shape,
    modifier: Modifier = Modifier,
    selected: Boolean = false,
    content: @Composable () -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    val tint = when {
        selected -> scheme.primaryContainer
        LocalAppChromeStyle.current.chromePolicy.backdrop -> lerp(scheme.primaryContainer, scheme.surfaceContainerLow, 0.18f)
        else -> scheme.surfaceContainer
    }
    FramedSurface(modifier = modifier, shape = shape, color = tint, selected = selected,
        contentColor = if (selected) scheme.onPrimaryContainer else scheme.onSurface, content = content)
}

@Composable
fun FramedSurface(
    modifier: Modifier = Modifier,
    shape: Shape = MaterialTheme.shapes.large,
    color: Color = MaterialTheme.colorScheme.surfaceContainer,
    contentColor: Color = contentColorFor(color),
    border: BorderStroke? = null,
    shadowElevation: Dp = 0.dp,
    tonalElevation: Dp = 0.dp,
    selected: Boolean = false,
    content: @Composable () -> Unit,
) {
    val modern = LocalAppChromeStyle.current.chromePolicy.backdrop
    Surface(modifier = modifier, shape = shape, color = if (modern) Color.Transparent else color, contentColor = contentColor,
        border = border, shadowElevation = shadowElevation, tonalElevation = tonalElevation) {
        Box(propagateMinConstraints = true) {
            if (modern) CardPlate(color, Modifier.matchParentSize(), selected)
            content()
        }
    }
}
