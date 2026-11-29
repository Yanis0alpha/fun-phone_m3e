package com.bookverse.contacts.ui.components

import androidx.activity.compose.LocalOnBackPressedDispatcherOwner
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.ime
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalSoftwareKeyboardController

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SecondaryTopBar(
    title: String,
    onBackClick: () -> Unit,
    actions: @Composable (ActionPillScope.() -> Unit)? = null,
    scrollBehavior: TopAppBarScrollBehavior? = null,
    titleContent: (@Composable () -> Unit)? = null,
    count: Int? = null,
    onCountClick: (() -> Unit)? = null,
    expandable: Boolean = false,
    searchAction: AppBarSearchAction? = null,
) {
    val keyboard = LocalSoftwareKeyboardController.current
    val density = LocalDensity.current
    val imeVisible = WindowInsets.ime.getBottom(density) > 0
    val backDispatcher = LocalOnBackPressedDispatcherOwner.current?.onBackPressedDispatcher
    val navigateBack = {
        when {
            imeVisible -> keyboard?.hide()
            titleContent != null && backDispatcher != null -> backDispatcher.onBackPressed()
            else -> onBackClick()
        }
        Unit
    }
    FloatingTopBar(
        title = title, onBackClick = navigateBack, count = count, onCountClick = onCountClick,
        scrollBehavior = scrollBehavior, expandable = expandable,
        searchContent = titleContent, searchAction = searchAction, actions = actions,
    )
}
