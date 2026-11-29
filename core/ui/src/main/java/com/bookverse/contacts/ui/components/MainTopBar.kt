package com.bookverse.contacts.ui.components

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.TopAppBarColors
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.bookverse.contacts.ui.theme.AccentBarStyle
import com.bookverse.contacts.ui.theme.accentPalette

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainTopBar(
    title: String = "",
    count: Int? = null,
    scrollBehavior: TopAppBarScrollBehavior = rememberAppBarScrollBehavior(),
    titleContent: (@Composable () -> Unit)? = null,
    actions: @Composable (ActionPillScope.() -> Unit)? = null,
    onCountClick: (() -> Unit)? = null,
    searchAction: AppBarSearchAction? = null,
) {
    FloatingTopBar(
        title = title, count = count, onCountClick = onCountClick,
        scrollBehavior = scrollBehavior, expandable = true,
        topLevel = true, searchContent = titleContent, searchAction = searchAction, actions = actions,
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
