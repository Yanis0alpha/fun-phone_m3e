package com.bookverse.contacts.ui.navigation

import androidx.compose.animation.core.animate
import androidx.compose.animation.core.tween
import androidx.compose.foundation.pager.PagerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.FloatState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import com.bookverse.contacts.settings.AnimationSpeed
import com.bookverse.contacts.ui.theme.AccentBarStyle
import com.bookverse.contacts.ui.theme.ExpressiveMotion
import com.bookverse.contacts.ui.theme.LocalAppChromeStyle
import com.bookverse.contacts.ui.theme.expressiveDuration
import com.bookverse.contacts.ui.viewmodel.NavigationViewModel
import kotlinx.coroutines.flow.drop

/** A dock tap changes pages at the smallest point; a finger swipe remains a native pager gesture. */
@Composable
internal fun MainTabPagerSync(
    currentScreen: String,
    pagerState: PagerState,
    mainTabRoutes: List<String>,
    navigationViewModel: NavigationViewModel,
): FloatState {
    val zoom = remember(pagerState) { mutableFloatStateOf(1f) }
    val modern = LocalAppChromeStyle.current == AccentBarStyle.MODERN
    val exit = expressiveDuration(ExpressiveMotion.TabExit)
    val enter = expressiveDuration(ExpressiveMotion.TabEnter)
    val slide = expressiveDuration(AnimationSpeed.NORMAL.durationMs)
    var programmaticTarget by remember(pagerState) { mutableStateOf<Int?>(null) }
    LaunchedEffect(currentScreen, mainTabRoutes, pagerState, modern, slide) {
        val target = mainTabRoutes.indexOf(currentScreen)
        if (target < 0 || (target == pagerState.currentPage && pagerState.currentPageOffsetFraction == 0f)) return@LaunchedEffect
        programmaticTarget = target
        try {
            when {
                slide == 0 -> pagerState.scrollToPage(target)
                !modern -> pagerState.animateScrollToPage(target, animationSpec = tween(slide))
                else -> with(pagerState) {
                    // One normal-priority scroll mutation: a real drag or another tap can interrupt it.
                    scroll {
                        updateTargetPage(target)
                        animate(1f, ExpressiveMotion.TabMinScale, animationSpec = tween(exit, easing = ExpressiveMotion.exit)) { value, _ -> zoom.floatValue = value }
                        updateCurrentPage(target)
                        animate(ExpressiveMotion.TabMinScale, 1f, animationSpec = tween(enter, easing = ExpressiveMotion.enter)) { value, _ -> zoom.floatValue = value }
                    }
                }
            }
        } finally {
            zoom.floatValue = 1f
            if (programmaticTarget == target) programmaticTarget = null
        }
    }

    LaunchedEffect(pagerState, mainTabRoutes) {
        snapshotFlow { pagerState.settledPage to pagerState.isScrollInProgress }
            .drop(1)
            .collect { (page, scrolling) ->
                if (!scrolling && programmaticTarget == null && page in mainTabRoutes.indices) {
                    val targetRoute = mainTabRoutes[page]
                    val current = navigationViewModel.uiState.value
                    if (current.secondaryScreen == null && targetRoute != current.currentScreen) navigationViewModel.navigateTo(targetRoute)
                }
            }
    }
    return zoom
}
