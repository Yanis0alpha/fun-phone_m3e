package com.bookverse.contacts.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.Contacts
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Settings
import androidx.compose.ui.graphics.vector.ImageVector
import com.bookverse.contacts.core.ui.R

sealed class NavigationItem(
    val route: String,
    val titleResId: Int,
    val icon: ImageVector
) {
    data object Favorites : NavigationItem(
        route = "favorites",
        titleResId = R.string.tab_favorites,
        icon = Icons.Filled.Favorite
    )

    data object Contacts : NavigationItem(
        route = "contacts",
        titleResId = R.string.tab_contacts,
        icon = Icons.Filled.Contacts
    )

    data object Recents : NavigationItem(
        route = "history",
        titleResId = R.string.tab_history,
        icon = Icons.Filled.History
    )

    data object Extras : NavigationItem(
        route = "extras",
        titleResId = R.string.tab_extras,
        icon = Icons.Filled.Apps
    )

    data object Settings : NavigationItem(
        route = "settings",
        titleResId = R.string.settings,
        icon = Icons.Filled.Settings,
    )
}

internal fun mainNavigationTabs(toolsHidden: Boolean = false): List<NavigationItem> = buildList {
    add(NavigationItem.Favorites)
    add(NavigationItem.Contacts)
    add(NavigationItem.Recents)
    if (!toolsHidden) add(NavigationItem.Extras)
    add(NavigationItem.Settings)
}
