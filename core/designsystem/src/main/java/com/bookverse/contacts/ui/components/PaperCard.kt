package com.bookverse.contacts.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.material3.Card
import androidx.compose.material3.CardColors
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CardElevation
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import com.bookverse.contacts.ui.theme.LocalAppChromeStyle
import com.bookverse.contacts.ui.theme.chromePolicy

@Composable
fun PaperCard(
    modifier: Modifier = Modifier,
    shape: Shape = CardDefaults.shape,
    colors: CardColors = CardDefaults.cardColors(),
    elevation: CardElevation = CardDefaults.cardElevation(),
    border: BorderStroke? = null,
    onClick: (() -> Unit)? = null,
    enabled: Boolean = true,
    content: @Composable ColumnScope.() -> Unit,
) {
    val paper = LocalAppChromeStyle.current.chromePolicy.backdrop
    val ink = if (paper) colors.copy(containerColor = Color.Transparent, disabledContainerColor = Color.Transparent) else colors
    Box(modifier, propagateMinConstraints = true) {
        if (paper) CardPlate(if (enabled) colors.containerColor else colors.disabledContainerColor, Modifier.matchParentSize().clip(shape))
        if (onClick == null) {
            Card(shape = shape, colors = ink, elevation = elevation, border = border, content = content)
        } else {
            Card(onClick = onClick, enabled = enabled, shape = shape, colors = ink, elevation = elevation, border = border, content = content)
        }
    }
}

@Composable
fun ElevatedPaperCard(
    modifier: Modifier = Modifier,
    shape: Shape = CardDefaults.elevatedShape,
    colors: CardColors = CardDefaults.elevatedCardColors(),
    elevation: CardElevation = CardDefaults.elevatedCardElevation(),
    onClick: (() -> Unit)? = null,
    enabled: Boolean = true,
    content: @Composable ColumnScope.() -> Unit,
) = PaperCard(modifier, shape, colors, elevation, onClick = onClick, enabled = enabled, content = content)
