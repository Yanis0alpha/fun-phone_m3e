package com.bookverse.contacts.ui.components

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.bookverse.contacts.ui.theme.AppChrome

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
