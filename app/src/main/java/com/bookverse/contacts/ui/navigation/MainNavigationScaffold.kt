package com.bookverse.contacts.ui.navigation

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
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
import androidx.compose.ui.res.stringResource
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

    BoxWithConstraints(modifier.fillMaxSize().imePadding()) {
        val peek = (maxHeight * 0.10f).coerceAtLeast(48.dp)
        val expanded = (maxHeight * 0.70f).coerceAtLeast(peek)
        Column(Modifier.fillMaxSize()) {
            BottomSheetScaffold(
                modifier = Modifier.weight(1f).fillMaxWidth().clipToBounds()
                    .consumeWindowInsets(WindowInsets.navigationBars.only(WindowInsetsSides.Bottom))
                    .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal)),
                scaffoldState = scaffold,
                containerColor = MaterialTheme.colorScheme.background,
                sheetPeekHeight = peek,
                sheetContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                sheetDragHandle = { DialerSheetHandle(peek) },
                sheetContent = {
                    var bodyVisible by remember { mutableStateOf(false) }
                    val showKeypad = bodyVisible || sheet.currentValue == SheetValue.Expanded ||
                        sheet.targetValue == SheetValue.Expanded
                    Box(
                        Modifier.fillMaxWidth().height(expanded - peek)
                            .onGloballyPositioned { bodyVisible = it.boundsInRoot().height > 1f },
                    ) {
                        if (showKeypad) {
                            BackHandler { scope.launch { sheet.partialExpand() } }
                            dialerState.SaveableStateProvider("keypad") { dialerContent() }
                        }
                    }
                },
                content = content,
            )
            bottomBar()
        }
    }
}

@Composable
private fun DialerSheetHandle(height: Dp) {
    Column(
        modifier = Modifier.fillMaxWidth().height(height),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterVertically),
    ) {
        Spacer(Modifier.size(32.dp, 4.dp).background(MaterialTheme.colorScheme.outline, CircleShape))
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Icon(Icons.Rounded.Dialpad, contentDescription = null, modifier = Modifier.size(20.dp))
            Text(
                text = stringResource(R.string.dialer_keypad_title),
                style = MaterialTheme.typography.titleSmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}
