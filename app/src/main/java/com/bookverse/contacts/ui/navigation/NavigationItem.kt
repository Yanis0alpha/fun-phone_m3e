package com.bookverse.contacts.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.Contacts
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.Apps
import androidx.compose.material.icons.outlined.Contacts
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.ui.graphics.vector.ImageVector
import com.bookverse.contacts.core.ui.R
import com.bookverse.contacts.feature.contacts.R as ContactsR
import com.bookverse.contacts.feature.dialer.R as DialerR

sealed class NavigationItem(
    val route: String,
    val titleResId: Int,
    val icon: ImageVector,
    val outlineIcon: ImageVector,
    val headerTitleResId: Int = titleResId,
) {
    data object Favorites : NavigationItem(
        route = "favorites",
        titleResId = R.string.tab_favorites,
        headerTitleResId = ContactsR.string.favorites_title,
        icon = Icons.Filled.Favorite,
        outlineIcon = Icons.Outlined.FavoriteBorder,
    )

    data object Contacts : NavigationItem(
        route = "contacts",
        titleResId = R.string.tab_contacts,
        headerTitleResId = ContactsR.string.contacts_title,
        icon = Icons.Filled.Contacts,
        outlineIcon = Icons.Outlined.Contacts,
    )

    data object Recents : NavigationItem(
        route = "history",
        titleResId = R.string.tab_history,
        headerTitleResId = DialerR.string.recents_title,
        icon = Icons.Filled.History,
        outlineIcon = Icons.Outlined.History,
    )

    data object Extras : NavigationItem(
        route = "extras",
        titleResId = R.string.tab_extras,
        icon = Icons.Filled.Apps,
        outlineIcon = Icons.Outlined.Apps,
    )

    data object Settings : NavigationItem(
        route = "settings",
        titleResId = R.string.settings,
        icon = Icons.Filled.Settings,
        outlineIcon = Icons.Outlined.Settings,
    )
}

internal fun mainNavigationTabs(toolsHidden: Boolean = false): List<NavigationItem> = buildList {
    add(NavigationItem.Favorites)
    add(NavigationItem.Contacts)
    add(NavigationItem.Recents)
    if (!toolsHidden) add(NavigationItem.Extras)
    add(NavigationItem.Settings)
}
