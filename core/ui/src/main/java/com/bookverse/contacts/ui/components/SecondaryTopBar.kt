package com.bookverse.contacts.ui.components

import androidx.activity.compose.LocalOnBackPressedDispatcherOwner
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.ime
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.stringResource
import com.bookverse.contacts.core.ui.R
import com.composables.icons.lucide.ArrowLeft
import com.composables.icons.lucide.Lucide

@Composable
fun SecondaryTopBar(
    title: String,
    onBackClick: () -> Unit,
    actions: @Composable (ActionPillScope.() -> Unit)? = null,
    titleContent: (@Composable () -> Unit)? = null,
    count: Int? = null,
    onCountClick: (() -> Unit)? = null,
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
        title = title, leadingAction = HeaderAction(Lucide.ArrowLeft, stringResource(R.string.back), navigateBack),
        count = count, onCountClick = onCountClick,
        searchContent = titleContent, searchAction = searchAction, actions = actions,
    )
}
