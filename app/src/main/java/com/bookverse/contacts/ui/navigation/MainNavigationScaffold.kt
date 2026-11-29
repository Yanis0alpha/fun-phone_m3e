package com.bookverse.contacts.ui.navigation

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Dialpad
import androidx.compose.material3.BottomSheetScaffold
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberBottomSheetScaffoldState
import androidx.compose.material3.rememberStandardBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.collapse
import androidx.compose.ui.semantics.expand
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.bookverse.contacts.feature.dialer.R
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun MainNavigationScaffold(
    bottomBar: @Composable () -> Unit,
    dialerContent: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable (PaddingValues) -> Unit,
) {
    val sheet = rememberStandardBottomSheetState(initialValue = SheetValue.PartiallyExpanded, skipHiddenState = true)
    val scaffold = rememberBottomSheetScaffoldState(bottomSheetState = sheet)
    val dialerState = rememberSaveableStateHolder()
    val scope = rememberCoroutineScope()
    val title = stringResource(R.string.dialer_keypad_title)

    BoxWithConstraints(modifier.fillMaxSize().imePadding()) {
        val windowHeight = maxHeight
        Scaffold(bottomBar = bottomBar, contentWindowInsets = WindowInsets(0, 0, 0, 0)) { padding ->
            val dockHeight = padding.calculateBottomPadding()
            val available = (windowHeight - dockHeight).coerceAtLeast(0.dp)
            val peek = (windowHeight * 0.10f).coerceAtLeast(48.dp).coerceAtMost(available)
            val expanded = (windowHeight * 0.70f).coerceIn(peek, available)
            val peekWithDock = peek + dockHeight
            val peekWithDockPx = with(LocalDensity.current) { peekWithDock.roundToPx() }
            BottomSheetScaffold(
                modifier = Modifier
                    .fillMaxSize()
                    .clipToBounds()
                    .consumeWindowInsets(WindowInsets.navigationBars.only(WindowInsetsSides.Bottom))
                    .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal)),
                scaffoldState = scaffold,
                containerColor = MaterialTheme.colorScheme.background,
                sheetPeekHeight = peekWithDock,
                sheetContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                sheetDragHandle = null,
                sheetContent = {
                    var beyondPeek by remember { mutableStateOf(false) }
                    val open = beyondPeek || sheet.currentValue == SheetValue.Expanded ||
                        sheet.targetValue == SheetValue.Expanded
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(expanded + dockHeight)
                            .onGloballyPositioned { beyondPeek = it.boundsInRoot().height > peekWithDockPx + 1f },
                    ) {
                        if (open) {
                            val onCollapse: () -> Unit = { scope.launch { sheet.partialExpand() } }
                            BackHandler(onBack = onCollapse)
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(bottom = dockHeight)
                                    .semantics {
                                        paneTitle = title
                                        collapse {
                                            onCollapse()
                                            true
                                        }
                                    },
                            ) {
                                dialerState.SaveableStateProvider("keypad") { dialerContent() }
                            }
                        } else {
                            DialerSheetHandle(peek, title) { scope.launch { sheet.expand() } }
                        }
                    }
                },
                content = content,
            )
        }
    }
}

@Composable
private fun DialerSheetHandle(height: Dp, label: String, onExpand: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .height(height)
            .clickable(role = Role.Button, onClick = onExpand)
            .semantics {
                expand {
                    onExpand()
                    true
                }
            },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterVertically),
    ) {
        Spacer(Modifier.size(32.dp, 4.dp).background(MaterialTheme.colorScheme.outline, CircleShape))
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Icon(Icons.Rounded.Dialpad, contentDescription = null, modifier = Modifier.size(20.dp))
            Text(label, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}
