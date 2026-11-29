package com.bookverse.contacts.ui.components

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.TopAppBarColors
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.bookverse.contacts.ui.theme.AccentBarStyle
import com.bookverse.contacts.ui.theme.accentPalette

data class MainTabHeader(
    val title: String,
    val count: Int? = null,
    val onCountClick: (() -> Unit)? = null,
    val searchAction: AppBarSearchAction? = null,
    val searchField: (@Composable () -> Unit)? = null,
    val actions: (@Composable ActionPillScope.() -> Unit)? = null,
    val leadingAction: HeaderAction? = null,
)

data class HeaderAction(val icon: ImageVector, val label: String, val onClick: () -> Unit)

@Composable
fun MainTopBar(header: MainTabHeader, modifier: Modifier = Modifier, controlsKey: String = "") {
    FloatingTopBar(
        title = header.title, count = header.count, onCountClick = header.onCountClick, modifier = modifier,
        topLevel = true, controlsKey = controlsKey, leadingAction = header.leadingAction,
        searchContent = header.searchField, searchAction = header.searchAction, actions = header.actions,
    )
}

@Composable
internal fun floatingBarColor(style: AccentBarStyle) =
    if (style == AccentBarStyle.RETRO) MaterialTheme.accentPalette.seed else MaterialTheme.colorScheme.surfaceContainer

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun topBarColors(accentBarStyle: AccentBarStyle): TopAppBarColors {
    val contentColor = if (accentBarStyle == AccentBarStyle.RETRO) {
        MaterialTheme.accentPalette.onSeed
    } else {
        MaterialTheme.colorScheme.onSurface
    }
    return TopAppBarDefaults.topAppBarColors(
        containerColor = Color.Transparent,
        scrolledContainerColor = Color.Transparent,
        navigationIconContentColor = contentColor,
        titleContentColor = contentColor,
        actionIconContentColor = contentColor,
    )
}
