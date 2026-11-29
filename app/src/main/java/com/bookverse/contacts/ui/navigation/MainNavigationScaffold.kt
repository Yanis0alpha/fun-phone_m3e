package com.bookverse.contacts.ui.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.BottomSheetScaffold
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SheetValue
import androidx.compose.material3.rememberBottomSheetScaffoldState
import androidx.compose.material3.rememberStandardBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.dp
import com.bookverse.contacts.ui.components.expressiveDockGlass
import com.bookverse.contacts.ui.screens.dialer.DialerSheetPresentation
import com.bookverse.contacts.ui.theme.AppChrome
import com.bookverse.contacts.ui.theme.LocalAppChromeStyle
import com.bookverse.contacts.ui.theme.chromePolicy
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun MainNavigationScaffold(
    bottomBar: @Composable () -> Unit,
    dialerContent: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable (PaddingValues) -> Unit,
) {
    val modern = LocalAppChromeStyle.current.chromePolicy.backdrop
    val scheme = MaterialTheme.colorScheme
    val sheetColor = if (modern) scheme.surface else scheme.surfaceContainerLow
    val sheet = rememberStandardBottomSheetState(initialValue = SheetValue.PartiallyExpanded, skipHiddenState = true)
    val scaffold = rememberBottomSheetScaffoldState(bottomSheetState = sheet)
    val scope = rememberCoroutineScope()
    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal + WindowInsetsSides.Bottom)),
    ) {
        val peek = (maxHeight * 0.10f).coerceAtLeast(48.dp).coerceAtMost(maxHeight)
        val expanded = (maxHeight * 0.70f).coerceAtLeast(peek)
        val heightPx = constraints.maxHeight
        val density = LocalDensity.current
        val closedTop = heightPx - with(density) { peek.toPx() }
        val openTop = heightPx - with(density) { expanded.roundToPx() }
        val expansion: () -> Float = remember(sheet, closedTop, openTop) {
            {
                if (!sheet.hasPartiallyExpandedState || closedTop - openTop <= 1f) {
                    if (sheet.currentValue == SheetValue.Expanded) 1f else 0f
                } else {
                    val top = sheet.requireOffset()
                    when {
                        top >= closedTop - 0.5f -> 0f
                        top <= openTop + 0.5f -> 1f
                        else -> (closedTop - top) / (closedTop - openTop)
                    }
                }
            }
        }
        BottomSheetScaffold(
            modifier = Modifier.fillMaxSize().clipToBounds(),
            scaffoldState = scaffold,
            containerColor = Color.Transparent,
            sheetContainerColor = Color.Transparent,
            sheetContentColor = scheme.onSurface,
            sheetShape = if (modern) RoundedCornerShape(topStart = AppChrome.sheetCorner, topEnd = AppChrome.sheetCorner) else BottomSheetDefaults.ExpandedShape,
            sheetPeekHeight = peek,
            sheetDragHandle = null,
            sheetContent = {
                Box(Modifier.height(expanded)) {
                    Box(Modifier.matchParentSize().expressiveDockGlass(sheetColor))
                    DialerSheetPresentation(
                        modifier = Modifier.fillMaxSize(),
                        peekHeight = peek,
                        expansion = expansion,
                        onExpand = { scope.launch { sheet.expand() } },
                        onCollapse = { scope.launch { sheet.partialExpand() } },
                        content = dialerContent,
                    )
                }
            },
        ) { sheetPadding ->
            val abovePeek = Modifier.padding(sheetPadding).consumeWindowInsets(sheetPadding)
            Scaffold(
                modifier = Modifier.fillMaxSize().then(if (modern) Modifier else abovePeek),
                containerColor = Color.Transparent,
                bottomBar = {
                    Box(if (modern) abovePeek else Modifier) { DockBehindDialer(expansion, bottomBar) }
                },
                contentWindowInsets = WindowInsets(0, 0, 0, 0),
                content = content,
            )
        }
    }
}

@Composable
private fun DockBehindDialer(expansion: () -> Float, content: @Composable () -> Unit) {
    val atPeek by remember(expansion) { derivedStateOf { expansion() == 0f } }
    val covered by remember(expansion) { derivedStateOf { expansion() == 1f } }
    val access = if (atPeek) Modifier else Modifier.focusProperties { canFocus = false }.clearAndSetSemantics {}
    Box(
        modifier = Modifier
            .layout { measurable, constraints ->
                val dock = measurable.measure(constraints)
                layout(dock.width, dock.height) {
                    if (!covered) dock.placeRelative(0, 0)
                }
            }
            .then(access),
    ) {
        content()
        if (!atPeek) Spacer(Modifier.matchParentSize().pointerInput(Unit) {})
    }
}
