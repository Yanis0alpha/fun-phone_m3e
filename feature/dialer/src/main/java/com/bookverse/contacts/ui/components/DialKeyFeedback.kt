package com.bookverse.contacts.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.bookverse.contacts.ui.theme.ExpressiveMotion
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

internal class DialKeyFeedback(private val scope: CoroutineScope) {
    private val fraction = Animatable(0f)
    private var down by mutableStateOf(false)
    private var animation: Job? = null

    fun progress(animated: Boolean): Float = if (animated) fraction.value else if (down) 1f else 0f

    fun press(duration: Int) {
        down = true
        animation?.cancel()
        animation = scope.launch {
            if (duration == 0) fraction.snapTo(1f)
            else fraction.animateTo(1f, tween(duration, easing = ExpressiveMotion.enter))
        }
    }

    fun release(duration: Int, completed: Boolean) {
        down = false
        animation?.cancel()
        animation = scope.launch {
            if (duration == 0) {
                fraction.snapTo(0f)
            } else {
                if (completed && fraction.value == 0f) {
                    fraction.animateTo(TapPulse, tween((duration / 4).coerceAtLeast(1), easing = ExpressiveMotion.enter))
                }
                fraction.animateTo(0f, tween(duration, easing = ExpressiveMotion.emphasized))
            }
        }
    }

    private companion object {
        const val TapPulse = 0.35f
    }
}
