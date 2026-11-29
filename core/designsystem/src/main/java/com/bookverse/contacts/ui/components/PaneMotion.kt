package com.bookverse.contacts.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.EnterExitState
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.ExperimentalAnimationApi
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.lazy.LazyItemScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import com.bookverse.contacts.ui.theme.ExpressiveMotion
import com.bookverse.contacts.ui.theme.LocalAppChromeStyle
import com.bookverse.contacts.ui.theme.chromePolicy
import com.bookverse.contacts.ui.theme.expressiveDuration

@Composable
fun Modifier.foregroundEntrance(identity: Any): Modifier {
    val duration = expressiveDuration(ExpressiveMotion.TabEnter)
    if (!LocalAppChromeStyle.current.chromePolicy.backdrop || duration == 0) return this
    val progress = remember(identity) { Animatable(0f) }
    LaunchedEffect(progress, duration) { progress.animateTo(1f, tween(duration, easing = ExpressiveMotion.enter)) }
    return graphicsLayer {
        val t = progress.value
        alpha = t
        scaleX = 0.94f + 0.06f * t
        scaleY = scaleX
    }
}

@Composable
fun LazyItemScope.expressiveItem(): Modifier {
    val duration = expressiveDuration(ExpressiveMotion.ShortTravel)
    if (duration == 0) return Modifier
    return Modifier.animateItem(fadeInSpec = tween(duration), placementSpec = tween(duration, easing = ExpressiveMotion.emphasized),
        fadeOutSpec = tween(duration / 2))
}

@OptIn(ExperimentalAnimationApi::class)
@Composable
fun <T> ExpressivePane(target: T, modifier: Modifier = Modifier, content: @Composable (T) -> Unit) {
    val duration = expressiveDuration(ExpressiveMotion.ShortTravel)
    val modern = LocalAppChromeStyle.current.chromePolicy.backdrop
    AnimatedContent(targetState = target, modifier = modifier, label = "pane", transitionSpec = {
        when {
            duration == 0 -> EnterTransition.None togetherWith ExitTransition.None
            modern -> (scaleIn(tween(duration, easing = ExpressiveMotion.enter), initialScale = 0.94f) + fadeIn(tween(duration))) togetherWith fadeOut(tween(duration / 2))
            else -> fadeIn(tween(duration)) togetherWith fadeOut(tween(duration))
        }.using(null)
    }) { pane ->
        val moving = transition.currentState != EnterExitState.Visible || transition.targetState != EnterExitState.Visible
        CompositionLocalProvider(LocalPaperInMotion provides (LocalPaperInMotion.current || moving)) { content(pane) }
    }
}
