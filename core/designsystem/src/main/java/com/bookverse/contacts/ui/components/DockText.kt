package com.bookverse.contacts.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.text
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import com.bookverse.contacts.ui.theme.expressiveDuration
import java.text.BreakIterator
import kotlin.math.roundToInt

class DockTextState {
    internal val title = GlyphRun()
    internal val hint = GlyphRun()
}

val LocalDockTextState = staticCompositionLocalOf<DockTextState?> { null }

internal class GlyphRun {
    var label by mutableStateOf("")
        private set
    val count = Animatable(0f)

    suspend fun show(value: String, length: Int, erase: Int, type: Int) {
        if (type == 0) {
            label = value
            count.snapTo(length.toFloat())
            return
        }
        if (label != value) {
            if (count.value > 0f) count.animateTo(0f, tween((count.value * erase).roundToInt(), easing = LinearEasing))
            label = value
        }
        val remaining = (length - count.value).coerceAtLeast(0f)
        if (remaining > 0f) count.animateTo(length.toFloat(), tween((remaining * type).roundToInt(), easing = LinearEasing))
    }
}

@Composable
fun DockText(value: String, style: TextStyle, modifier: Modifier = Modifier, title: Boolean = false, color: Color = Color.Unspecified) {
    val state = LocalDockTextState.current
    val run = if (title) state?.title else state?.hint
    val target = remember(value) { AnnotatedString(value) }
    val display = if (run == null) target else {
        val erase = expressiveDuration(14)
        val type = expressiveDuration(22)
        val targetEnds = remember(value) { characterEnds(value) }
        LaunchedEffect(run, value, erase, type) { run.show(value, targetEnds.lastIndex, erase, type) }
        if (type == 0) target else {
            val label = run.label
            val ends = if (label == value) targetEnds else remember(label) { characterEnds(label) }
            val visible = ends[run.count.value.roundToInt().coerceIn(ends.indices)]
            remember(label, visible) {
                buildAnnotatedString {
                    append(label)
                    if (visible < label.length) addStyle(SpanStyle(color = Color.Transparent), visible, label.length)
                }
            }
        }
    }
    Text(
        display, modifier.clearAndSetSemantics { if (title) heading(); text = target },
        style = style, color = color, fontWeight = if (title) FontWeight.SemiBold else null,
        maxLines = 1, overflow = TextOverflow.Ellipsis,
    )
}

internal fun characterEnds(value: String): List<Int> {
    val iterator = BreakIterator.getCharacterInstance().apply { setText(value) }
    return buildList {
        add(iterator.first())
        var end = iterator.next()
        while (end != BreakIterator.DONE) {
            add(end)
            end = iterator.next()
        }
    }
}
