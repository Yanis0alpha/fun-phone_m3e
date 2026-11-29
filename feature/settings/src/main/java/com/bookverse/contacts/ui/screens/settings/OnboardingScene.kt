package com.bookverse.contacts.ui.screens.settings

import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.AnchoredDraggableDefaults
import androidx.compose.foundation.gestures.AnchoredDraggableState
import androidx.compose.foundation.gestures.DraggableAnchors
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.anchoredDraggable
import androidx.compose.foundation.gestures.animateTo
import androidx.compose.foundation.gestures.snapTo
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.collapse
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.bookverse.contacts.ui.components.LocalAppBackdrop
import com.bookverse.contacts.ui.components.LocalBackdropAllowed
import com.bookverse.contacts.ui.components.MaterialSilhouette
import com.bookverse.contacts.ui.components.appBackdropSource
import com.bookverse.contacts.ui.components.expressiveDockGlass
import com.bookverse.contacts.ui.components.rememberAppBackdrop
import com.bookverse.contacts.ui.theme.AppChrome
import com.bookverse.contacts.ui.theme.ExpressiveMotion
import com.bookverse.contacts.ui.theme.LocalAppChromeStyle
import com.bookverse.contacts.ui.theme.chromePolicy
import com.bookverse.contacts.ui.theme.expressiveDuration
import kotlin.math.roundToInt
import kotlinx.coroutines.flow.first
import com.bookverse.contacts.core.ui.R as CoreUiR

/** A persistent sheet, not a modal over another destination. Only the grip consumes vertical drags. */
@Composable
internal fun OnboardingScene(
    step: OnboardingStep,
    onBack: () -> Unit,
    welcome: @Composable () -> Unit,
    peekActions: @Composable (stacked: Boolean) -> Unit,
    requirements: @Composable (stacked: Boolean, footerLimit: Dp) -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    val backdrop = if (LocalAppChromeStyle.current.chromePolicy.backdrop && LocalBackdropAllowed.current) rememberAppBackdrop() else null
    CompositionLocalProvider(LocalAppBackdrop provides backdrop) {
        Box(Modifier.fillMaxSize()) {
            // No text, tool switches or system permission windows are registered as a blur source.
            SetupWallpaper(Modifier.matchParentSize().appBackdropSource())
            val safeEdges = WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal + WindowInsetsSides.Top)
            BoxWithConstraints(Modifier.fillMaxSize().windowInsetsPadding(safeEdges).clipToBounds()) {
                val density = LocalDensity.current
                val stacked = minOf(maxWidth, 640.dp) < 336.dp * density.fontScale.coerceAtLeast(1f)
                val bottom = WindowInsets.safeDrawing.asPaddingValues().calculateBottomPadding().coerceAtMost(maxHeight)
                val available = maxHeight - bottom
                val minimumPeek = if (stacked) 132.dp * density.fontScale.coerceIn(1f, 1.5f) else 80.dp
                val peek = maxOf(available * 0.10f, minimumPeek).coerceAtMost(available * 0.48f)
                val open = if (available < 480.dp || density.fontScale >= 1.5f) available else available * 0.90f
                val travel = with(density) { (open - peek).toPx() }
                val shape = RoundedCornerShape(topStart = AppChrome.sheetCorner, topEnd = AppChrome.sheetCorner)
                // The saved step owns restoration; a stale in-flight pixel offset never does.
                val sheet = remember(travel) {
                    AnchoredDraggableState(step, DraggableAnchors {
                        OnboardingStep.WELCOME at travel
                        OnboardingStep.PHONE_SETUP at 0f
                    })
                }
                val duration = expressiveDuration(if (step == OnboardingStep.WELCOME) ExpressiveMotion.ShortTravel else ExpressiveMotion.Sheet)
                val latestBack by rememberUpdatedState(onBack)
                LaunchedEffect(sheet, step, duration) {
                    val target = sheet.anchors.positionOf(step)
                    if (sheet.settledValue != step || sheet.requireOffset() != target) {
                        if (duration == 0) sheet.snapTo(step)
                        else sheet.animateTo(step, tween(duration, easing = ExpressiveMotion.emphasized))
                    }
                    if (step == OnboardingStep.PHONE_SETUP) {
                        snapshotFlow { sheet.settledValue }.first { it == OnboardingStep.WELCOME }
                        latestBack()
                    }
                }
                val settle = expressiveDuration(ExpressiveMotion.ShortTravel)
                val fling = AnchoredDraggableDefaults.flingBehavior(
                    state = sheet,
                    animationSpec = if (settle == 0) snap() else tween(settle, easing = ExpressiveMotion.emphasized),
                )
                if (step == OnboardingStep.WELCOME) {
                    Box(Modifier.align(Alignment.TopCenter).widthIn(max = 640.dp).fillMaxSize().padding(bottom = peek + bottom)) { welcome() }
                }
                Box(
                    Modifier.align(Alignment.BottomCenter).widthIn(max = 640.dp).fillMaxWidth().height(open + bottom)
                        .offset { IntOffset(0, sheet.requireOffset().roundToInt()) }
                        .shadow(8.dp, shape, clip = true).border(1.dp, scheme.outlineVariant, shape)
                        .pointerInput(Unit) {}.testTag("onboarding_sheet"),
                ) {
                    Box(Modifier.matchParentSize().expressiveDockGlass(scheme.surface))
                    if (step == OnboardingStep.WELCOME) {
                        Box(Modifier.fillMaxWidth().height(peek), contentAlignment = Alignment.Center) { peekActions(stacked) }
                    } else {
                        Column(Modifier.fillMaxSize().padding(bottom = bottom)) {
                            val closeLabel = stringResource(CoreUiR.string.back)
                            Box(
                                Modifier.fillMaxWidth().height(48.dp).anchoredDraggable(
                                    state = sheet, orientation = Orientation.Vertical,
                                    enabled = sheet.settledValue == OnboardingStep.PHONE_SETUP, flingBehavior = fling,
                                ).semantics { collapse(label = closeLabel) { onBack(); true } }.testTag("onboarding_grip"),
                                contentAlignment = Alignment.Center,
                            ) {
                                Box(Modifier.size(40.dp, 4.dp).background(scheme.outline, CircleShape))
                                IconButton(onClick = onBack, modifier = Modifier.align(Alignment.CenterStart).padding(start = 8.dp).size(48.dp)) {
                                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, closeLabel, tint = scheme.onSurface)
                                }
                            }
                            requirements(stacked, open * 0.44f)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SetupWallpaper(modifier: Modifier) {
    val scheme = MaterialTheme.colorScheme
    val light = scheme.background.luminance() > 0.5f
    Box(modifier.clipToBounds().background(scheme.background)) {
        Motif(MaterialSilhouette.Cookie12, Alignment.TopEnd, 58.dp, (-48).dp, 216.dp, 14f, scheme.primaryContainer.copy(alpha = if (light) 0.48f else 0.24f))
        Motif(MaterialSilhouette.Clover8, Alignment.CenterStart, (-70).dp, (-64).dp, 176.dp, -21f, scheme.tertiaryContainer.copy(alpha = if (light) 0.42f else 0.18f))
        Motif(MaterialSilhouette.Sunny, Alignment.CenterEnd, 52.dp, 96.dp, 156.dp, 10f, scheme.secondaryContainer.copy(alpha = if (light) 0.42f else 0.18f))
        Motif(MaterialSilhouette.Cookie9, Alignment.BottomStart, (-52).dp, (-76).dp, 196.dp, 27f, scheme.primaryContainer.copy(alpha = if (light) 0.38f else 0.16f))
    }
}

@Composable
private fun BoxScope.Motif(shape: MaterialSilhouette, alignment: Alignment, x: Dp, y: Dp, size: Dp, angle: Float, color: Color) {
    Box(Modifier.align(alignment).offset(x, y).size(size).rotate(angle).background(color, shape))
}
