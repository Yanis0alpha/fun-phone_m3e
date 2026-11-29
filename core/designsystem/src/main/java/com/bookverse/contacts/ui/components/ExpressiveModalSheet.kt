package com.bookverse.contacts.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.bookverse.contacts.ui.theme.AppChrome
import com.bookverse.contacts.ui.theme.LocalAppChromeStyle
import com.bookverse.contacts.ui.theme.chromePolicy

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExpressiveModalSheet(
    onDismissRequest: () -> Unit,
    sheetState: SheetState = rememberModalBottomSheetState(),
    sheetMaxWidth: Dp = BottomSheetDefaults.SheetMaxWidth,
    containerColor: Color = MaterialTheme.colorScheme.surface,
    shape: Shape = BottomSheetDefaults.ExpandedShape,
    dragHandle: (@Composable () -> Unit)? = { BottomSheetDefaults.DragHandle() },
    legacyScrimColor: Color = BottomSheetDefaults.ScrimColor,
    bodyModifier: Modifier = Modifier,
    contentWindowInsets: @Composable () -> WindowInsets = { BottomSheetDefaults.windowInsets },
    content: @Composable ColumnScope.() -> Unit,
) {
    val modern = LocalAppChromeStyle.current.chromePolicy.backdrop
    val scheme = MaterialTheme.colorScheme
    val glass = hasLiveBackdrop()
    val finish = if (glass) Modifier.appBackdropSurface(containerColor) else Modifier.background(containerColor)
    ModalBottomSheet(
        onDismissRequest = onDismissRequest,
        sheetState = sheetState,
        sheetMaxWidth = sheetMaxWidth,
        shape = if (modern) RoundedCornerShape(topStart = AppChrome.sheetCorner, topEnd = AppChrome.sheetCorner) else shape,
        containerColor = if (glass) Color.Transparent else containerColor,
        contentColor = scheme.onSurface,
        tonalElevation = 0.dp,
        scrimColor = if (modern) scheme.scrim.copy(alpha = AppChrome.sheetScrim) else legacyScrimColor,
        dragHandle = if (modern && dragHandle != null) ({
            Box(Modifier.fillMaxWidth()) {
                Box(Modifier.matchParentSize().then(finish))
                Box(Modifier.fillMaxWidth().windowInsetsPadding(contentWindowInsets().only(WindowInsetsSides.Horizontal + WindowInsetsSides.Top))
                    .heightIn(min = AppChrome.touchTarget), contentAlignment = Alignment.Center) { dragHandle() }
            }
        }) else dragHandle,
        contentWindowInsets = { if (modern) WindowInsets(0, 0, 0, 0) else contentWindowInsets() },
    ) {
        val bodyInsets = when {
            !modern -> Modifier
            dragHandle == null -> Modifier.windowInsetsPadding(contentWindowInsets())
            else -> Modifier.windowInsetsPadding(contentWindowInsets().only(WindowInsetsSides.Horizontal + WindowInsetsSides.Bottom))
        }
        Box(bodyModifier.fillMaxWidth(), propagateMinConstraints = true) {
            Box(Modifier.matchParentSize().then(finish))
            Column(Modifier.fillMaxWidth().then(bodyInsets), content = content)
        }
    }
}
