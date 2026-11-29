package com.bookverse.contacts.ui.theme

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.MotionDurationScale
import com.bookverse.contacts.settings.AnimationSpeed
import com.bookverse.contacts.settings.AnimationSpeed.Companion.LocalAnimationSpeed

/** Durations at NORMAL speed. Compose applies Android's nonzero animator scale itself. */
object ExpressiveMotion {
    const val Press = 200
    const val ShortTravel = 250
    const val Travel = 300
    const val Sheet = 450
    const val TabExit = 180
    const val TabEnter = 280
    const val TabMinScale = 0.88f

    val emphasized = CubicBezierEasing(0.2f, 0f, 0f, 1f)
    val enter = CubicBezierEasing(0.05f, 0.7f, 0.1f, 1f)
    val exit = CubicBezierEasing(0.3f, 0f, 0.8f, 0.15f)
}

@Composable
fun expressiveDuration(token: Int, speed: AnimationSpeed = LocalAnimationSpeed.current): Int {
    val scale = rememberCoroutineScope().coroutineContext[MotionDurationScale]?.scaleFactor ?: 1f
    return speed.durationFor(token, scale)
}

fun <T> expressiveSpring(
    duration: Int,
    token: Int,
    damping: Float = Spring.DampingRatioNoBouncy,
    stiffness: Float = Spring.StiffnessMediumLow,
    threshold: T? = null,
): FiniteAnimationSpec<T> {
    if (duration == 0) return snap()
    val rate = token.toFloat() / duration
    return spring(dampingRatio = damping, stiffness = stiffness * rate * rate, visibilityThreshold = threshold)
}
