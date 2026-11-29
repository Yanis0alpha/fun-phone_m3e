package com.bookverse.contacts.ui.components

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import com.bookverse.contacts.ui.theme.AccentBarStyle
import com.bookverse.contacts.ui.theme.LocalAppChromeStyle

private class TabHeaderOutlet(val pages: MutableMap<String, State<MainTabHeader>>, val clearance: PaddingValues)

private val LocalTabHeaderOutlet = staticCompositionLocalOf<TabHeaderOutlet?> { null }

@Composable
fun MainTabHeaderHost(route: String, defaultTitle: String, modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    val headers = remember { mutableStateMapOf<String, State<MainTabHeader>>() }
    val glyphs = if (LocalAppChromeStyle.current == AccentBarStyle.MODERN) remember { DockTextState() } else null
    Scaffold(
        modifier = modifier,
        topBar = {
            CompositionLocalProvider(LocalDockTextState provides glyphs) {
                MainTopBar(
                    header = headers[route]?.value ?: MainTabHeader(defaultTitle),
                    controlsKey = route, modifier = Modifier.testTag("main-tab-header"),
                )
            }
        },
        containerColor = Color.Transparent,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
    ) { clearance ->
        val outlet = remember(headers, clearance) { TabHeaderOutlet(headers, clearance) }
        CompositionLocalProvider(LocalTabHeaderOutlet provides outlet, content = content)
    }
}

@Composable
fun MainTabPageScaffold(
    header: MainTabHeader,
    backgroundPatternKey: String,
    cachePatternForCards: Boolean = false,
    pageControls: @Composable () -> Unit = {},
    snackbarHost: @Composable () -> Unit = {},
    contentWindowInsets: WindowInsets = WindowInsets(0, 0, 0, 0),
    content: @Composable (PaddingValues) -> Unit,
) {
    val outlet = LocalTabHeaderOutlet.current
    if (outlet != null) {
        val route = LocalAppBarRoute.current
        val current = rememberUpdatedState(header)
        val pages = outlet.pages
        DisposableEffect(pages, route) {
            pages[route] = current
            onDispose { if (pages[route] === current) pages.remove(route) }
        }
    }
    AppScreenScaffold(
        backgroundPatternKey = backgroundPatternKey, cachePatternForCards = cachePatternForCards,
        contentWindowInsets = contentWindowInsets, snackbarHost = snackbarHost,
        topBar = {
            if (outlet == null) MainTopBar(header)
            else Spacer(Modifier.fillMaxWidth().height(outlet.clearance.calculateTopPadding()))
            pageControls()
        },
        content = content,
    )
}
