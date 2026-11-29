package com.bookverse.contacts.ui.screens.dialer

import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.lerp
import com.bookverse.contacts.ui.theme.ExpressiveMotion

internal val GripWidth = 32.dp
internal val GripHeight = 4.dp
internal val ActionGroupPadding = 8.dp
internal val LocalDialerSheetMotion = staticCompositionLocalOf<DialerSheetMotion?> { null }

internal class DialerSheetMotion(
    peekHeight: Dp,
    private val expansion: () -> Float,
    private val animate: Boolean,
) {
    val gripCenterY = (peekHeight / 2 - 12.dp).coerceAtLeast(GripHeight / 2)
    val labelAlpha get() = 1f - phase(0f, 0.28f)
    val buttons get() = phase(0f, 0.68f)
    val keys get() = phase(0.16f, 0.90f)

    private fun phase(start: Float, end: Float): Float {
        val progress = expansion()
        if (!animate) return if (progress < 0.5f) 0f else 1f
        return ExpressiveMotion.emphasized.transform(((progress - start) / (end - start)).coerceIn(0f, 1f))
    }
}

internal fun Modifier.revealDialerActions(motion: DialerSheetMotion?, gripColor: Color): Modifier {
    if (motion == null) return this
    return graphicsLayer {
        translationY = ((motion.gripCenterY - ActionGroupPadding).toPx() - size.height / 2f) * (1f - motion.buttons)
    }.drawWithCache {
        val mask = Path()
        onDrawWithContent {
            val amount = motion.buttons
            if (amount >= 1f) {
                drawContent()
            } else {
                val halfWidth = lerp(GripWidth.toPx(), size.width, amount) / 2f
                val halfHeight = lerp(GripHeight.toPx(), size.height, amount) / 2f
                mask.reset()
                mask.addRoundRect(
                    RoundRect(
                        left = center.x - halfWidth,
                        top = center.y - halfHeight,
                        right = center.x + halfWidth,
                        bottom = center.y + halfHeight,
                        cornerRadius = CornerRadius(halfHeight),
                    ),
                )
                clipPath(mask) {
                    this@onDrawWithContent.drawContent()
                    drawRect(gripColor, alpha = 1f - amount)
                }
            }
        }
    }
}

internal fun Modifier.revealDialerKeys(motion: DialerSheetMotion?): Modifier {
    if (motion == null) return this
    return graphicsLayer {
        val amount = motion.keys
        alpha = amount
        translationY = (1f - amount) * 20.dp.toPx()
    }
}
