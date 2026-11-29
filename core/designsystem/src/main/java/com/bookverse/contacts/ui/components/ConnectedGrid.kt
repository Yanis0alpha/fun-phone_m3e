package com.bookverse.contacts.ui.components

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.bookverse.contacts.ui.theme.AppChrome
import com.bookverse.contacts.ui.theme.LocalAppChromeStyle
import com.bookverse.contacts.ui.theme.chromePolicy

val GroupColumnMinWidth = 336.dp
val GroupColumnGap = 12.dp
val GroupRowGap = 2.dp

fun groupColumnCount(availableWidth: Dp, fontScale: Float): Int =
    ((availableWidth + GroupColumnGap) / (GroupColumnMinWidth * fontScale.coerceAtLeast(1f) + GroupColumnGap))
        .toInt().coerceAtLeast(1)

fun connectedRowShape(index: Int, lastIndex: Int, columns: Int = 1): RoundedCornerShape {
    val top = if (index < columns) AppChrome.groupCorner else 4.dp
    val bottom = if (index + columns > lastIndex) AppChrome.groupCorner else 4.dp
    return RoundedCornerShape(topStart = top, topEnd = top, bottomStart = bottom, bottomEnd = bottom)
}

@Composable
fun expressiveListColor(): Color {
    val scheme = MaterialTheme.colorScheme
    if (!LocalAppChromeStyle.current.chromePolicy.backdrop) return scheme.surfaceContainer
    val paper = lerp(scheme.surfaceContainer, scheme.primaryContainer, 0.24f)
    return if (LocalBackdropAllowed.current && LocalAppBackdrop.current != null) paper.copy(alpha = 0.84f) else paper
}
