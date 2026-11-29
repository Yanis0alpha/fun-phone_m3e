package com.bookverse.contacts.ui.screens.dialer

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Dialpad
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.MotionDurationScale
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.collapse
import androidx.compose.ui.semantics.expand
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.bookverse.contacts.feature.dialer.R
import com.bookverse.contacts.settings.AnimationSpeed.Companion.LocalAnimationSpeed

@Composable
fun DialerSheetPresentation(
    peekHeight: Dp,
    expansion: () -> Float,
    onExpand: () -> Unit,
    onCollapse: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val holder = rememberSaveableStateHolder()
    val title = stringResource(R.string.dialer_keypad_title)
    val systemScale = rememberCoroutineScope().coroutineContext[MotionDurationScale]
    val animate = LocalAnimationSpeed.current.durationMs > 0 && (systemScale?.scaleFactor ?: 1f) > 0f
    val motion = remember(peekHeight, expansion, animate) { DialerSheetMotion(peekHeight, expansion, animate) }
    val atPeek by remember(expansion) { derivedStateOf { expansion() == 0f } }
    val atFullHeight by remember(expansion) { derivedStateOf { expansion() == 1f } }
    val showLabel by remember(motion) { derivedStateOf { motion.labelAlpha > 0f } }

    Box(modifier.fillMaxWidth()) {
        if (!atPeek) {
            BackHandler(onBack = onCollapse)
            val accessibility = if (atFullHeight) {
                Modifier.semantics {
                    paneTitle = title
                    collapse {
                        onCollapse()
                        true
                    }
                }
            } else {
                Modifier.focusProperties { canFocus = false }.clearAndSetSemantics {}
            }
            Box(Modifier.fillMaxSize().then(accessibility)) {
                CompositionLocalProvider(LocalDialerSheetMotion provides motion) {
                    holder.SaveableStateProvider("keypad", content)
                }
                if (!atFullHeight) Spacer(Modifier.matchParentSize().pointerInput(Unit) {})
            }
        }
        if (showLabel) {
            val gripAction = if (atPeek) {
                Modifier.clickable(role = Role.Button, onClick = onExpand).semantics {
                    expand {
                        onExpand()
                        true
                    }
                }
            } else Modifier.clearAndSetSemantics {}
            Box(Modifier.fillMaxWidth().height(peekHeight).then(gripAction)) {
                if (atPeek) {
                    Spacer(
                        Modifier.align(Alignment.TopCenter)
                            .offset(y = motion.gripCenterY - GripHeight / 2)
                            .size(GripWidth, GripHeight)
                            .background(MaterialTheme.colorScheme.outline, CircleShape),
                    )
                }
                Row(
                    modifier = Modifier.align(Alignment.Center).padding(top = 8.dp).graphicsLayer {
                        alpha = motion.labelAlpha
                        translationY = (1f - alpha) * 6.dp.toPx()
                    },
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(Icons.Rounded.Dialpad, contentDescription = null, modifier = Modifier.size(20.dp))
                    Text(title, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
        }
    }
}
