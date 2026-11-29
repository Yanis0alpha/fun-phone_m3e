package com.bookverse.contacts.ui.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.FloatState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.bookverse.contacts.App
import com.bookverse.contacts.BuildConfig
import com.bookverse.contacts.data.backup.AppBackupManager
import com.bookverse.contacts.data.model.Contact
import com.bookverse.contacts.settings.Country
import com.bookverse.contacts.ui.components.LocalAppBackdrop
import com.bookverse.contacts.ui.components.LocalAppBarRoute
import com.bookverse.contacts.ui.components.LocalBackdropAllowed
import com.bookverse.contacts.ui.components.LocalMainContentBottomPadding
import com.bookverse.contacts.ui.components.MainTabHeaderHost
import com.bookverse.contacts.ui.components.materialShapePattern
import com.bookverse.contacts.ui.components.ScreenBackdropHost
import com.bookverse.contacts.ui.screens.contacts.ContactListScreen
import com.bookverse.contacts.ui.screens.contacts.FavoritesScreen
import com.bookverse.contacts.ui.screens.contacts.SavedContactActionSheet
import com.bookverse.contacts.ui.screens.dialer.DialerScreen
import com.bookverse.contacts.ui.screens.history.HistoryScreen
import com.bookverse.contacts.ui.screens.settings.SettingsScreen
import com.bookverse.contacts.ui.screens.tools.ToolsScreen
import com.bookverse.contacts.ui.theme.LocalAppChromeStyle
import com.bookverse.contacts.ui.theme.chromePolicy
import com.bookverse.contacts.ui.viewmodel.AppSettingsViewModel
import com.bookverse.contacts.ui.viewmodel.ContactTagViewModel
import com.bookverse.contacts.ui.viewmodel.ContactsViewModel
import com.bookverse.contacts.ui.viewmodel.NavigationViewModel
import com.bookverse.contacts.ui.viewmodel.NotesViewModel
import com.bookverse.contacts.utils.PhoneActions
import com.bookverse.contacts.utils.SecondaryScreen

@Composable
fun MainTabsScaffold(
    pagerState: PagerState,
    navigationViewModel: NavigationViewModel,
    mainTabs: List<NavigationItem>,
    favoritesGridState: LazyGridState,
    contactsListState: LazyListState,
    historyGridState: LazyGridState,
    extrasListState: LazyListState,
    onFontChange: (() -> Unit)?,
    notesViewModel: NotesViewModel,
    contactsViewModel: ContactsViewModel,
    contactTagViewModel: ContactTagViewModel,
    appSettingsViewModel: AppSettingsViewModel,
    profileContact: Contact?,
    isLimitedMode: Boolean,
    onSelectContact: (Contact) -> Unit,
    onOpenFavoritesOrder: () -> Unit,
    onNavigateToProfile: () -> Unit,
    onCreateContact: () -> Unit,
    onDialerPhoneNumberChange: (String) -> Unit,
    dialerNumber: String,
    onAddDialedContact: (String, Country?) -> Unit,
) {
    val nav by navigationViewModel.uiState.collectAsStateWithLifecycle()
    val routes = remember(mainTabs) { mainTabs.map { it.route } }
    val pageScale = MainTabPagerSync(nav.currentScreen, pagerState, routes, navigationViewModel)
    val tabStateHolder = rememberSaveableStateHolder()
    var quickContactId by rememberSaveable(mainTabs.getOrNull(pagerState.settledPage)?.route) { mutableStateOf<String?>(null) }

    val focus = LocalFocusManager.current
    val previewContact: (Contact) -> Unit = {
        focus.clearFocus()
        quickContactId = it.id
    }

    val overlayDock = LocalAppChromeStyle.current.chromePolicy.backdrop
    ScreenBackdropHost {
        val dockBackdrop = LocalAppBackdrop.current
        MainNavigationScaffold(
            bottomBar = {
                MainTabNavigationBar(
                    tabs = mainTabs,
                    selectedPage = pagerState.currentPage,
                    onTabSelected = { navigationViewModel.navigateTo(it.route) },
                )
            },
            dialerContent = {
                DialerScreen(
                    onBack = null,
                    appSettingsViewModel = appSettingsViewModel,
                    directory = contactsViewModel,
                    phoneNumber = dialerNumber,
                    onPhoneNumberChange = onDialerPhoneNumberChange,
                    onAddContactClick = onAddDialedContact,
                    phoneActions = PhoneActions,
                )
            },
        ) { innerPadding ->
            val dockClearance = if (overlayDock) innerPadding.calculateBottomPadding() else 0.dp
            MainTabPages(
                pagerState = pagerState, tabs = mainTabs, scale = pageScale,
                modifier = Modifier.fillMaxSize()
                    .then(if (overlayDock) Modifier else Modifier.padding(innerPadding))
                    .consumeWindowInsets(innerPadding),
            ) { page ->
                val tab = mainTabs[page]
                tabStateHolder.SaveableStateProvider(tab.route) {
                    val selected = pagerState.currentPage == page
                    val sampled = dockBackdrop != null && selected
                    CompositionLocalProvider(
                        LocalAppBackdrop provides if (sampled) dockBackdrop else null,
                        LocalBackdropAllowed provides sampled,
                        LocalMainContentBottomPadding provides dockClearance,
                    ) {
                        when (tab) {
                            NavigationItem.Favorites -> FavoritesScreen(
                                contactsViewModel = contactsViewModel,
                                onContactClick = previewContact,
                                onOpenFavoritesOrder = onOpenFavoritesOrder,
                                onNavigateToProfile = onNavigateToProfile,
                                appSettingsViewModel = appSettingsViewModel,
                                profileContact = profileContact,
                                gridState = favoritesGridState,
                                isLimitedMode = isLimitedMode,
                                onReviewPhoneStatus = { navigationViewModel.openSecondary(SecondaryScreen.PHONE_STATUS) },
                                onChooseTools = { navigationViewModel.openSecondary(SecondaryScreen.TOOLS_ORDER) },
                            )

                            NavigationItem.Contacts -> ContactListScreen(
                                contactsViewModel = contactsViewModel,
                                contactTagViewModel = contactTagViewModel,
                                isCurrentPage = selected,
                                onContactClick = previewContact,
                                appSettingsViewModel = appSettingsViewModel,
                                listState = contactsListState,
                                isLimitedMode = isLimitedMode,
                                onCreateContact = { onCreateContact() },
                                onNavigateToSettings = { navigationViewModel.navigateTo(NavigationItem.Settings.route) },
                                onReviewPhoneStatus = { navigationViewModel.openSecondary(SecondaryScreen.PHONE_STATUS) },
                                onChooseTools = { navigationViewModel.openSecondary(SecondaryScreen.TOOLS_ORDER) },
                            )

                            NavigationItem.Recents -> HistoryScreen(
                                callHistory = contactsViewModel,
                                isCurrentPage = selected,
                                onOpenSecondary = { navigationViewModel.openSecondary(it) },
                                phoneActions = PhoneActions,
                                onDialerPhoneNumberChange = onDialerPhoneNumberChange,
                                onContactClick = {
                                    if (it.id == profileContact?.id) onNavigateToProfile() else onSelectContact(
                                        it
                                    )
                                },
                                isLimitedMode = isLimitedMode,
                                gridState = historyGridState
                            )

                            NavigationItem.Extras -> ToolsScreen(
                                isCurrentPage = selected,
                                onBackClick = { navigationViewModel.navigateTo(NavigationItem.Favorites.route) },
                                onNavigateToSettings = { navigationViewModel.navigateTo(NavigationItem.Settings.route) },
                                onNavigateToGames = { navigationViewModel.openSecondary(SecondaryScreen.GAMES) },
                                onNavigateToNotes = { navigationViewModel.openSecondary(SecondaryScreen.NOTES) },
                                onNavigateToQRScanner = { navigationViewModel.openSecondary(SecondaryScreen.QR_SCANNER) },
                                onNavigateToQRGenerator = { navigationViewModel.openSecondary(SecondaryScreen.QR_GENERATOR) },
                                onNavigateToPublicHolidays = { navigationViewModel.openSecondary(SecondaryScreen.HOLIDAYS) },
                                onNavigateToMenstrualCalendar = {
                                    navigationViewModel.openSecondary(
                                        SecondaryScreen.MENSTRUAL_CALENDAR
                                    )
                                },
                                onNavigateToVoiceRecognition = {
                                    navigationViewModel.openSecondary(
                                        SecondaryScreen.VOICE_RECOGNITION
                                    )
                                },
                                appSettingsViewModel = appSettingsViewModel,
                                onNavigateToPaint = { navigationViewModel.openSecondary(SecondaryScreen.PAINT) },
                                onNavigateToPasswords = { navigationViewModel.openSecondary(SecondaryScreen.PASSWORD_LIST) },
                                onNavigateToExpenseManager = { navigationViewModel.openSecondary(SecondaryScreen.EXPENSES) },
                                onNavigateToToolsReorder = { navigationViewModel.openSecondary(SecondaryScreen.TOOLS_ORDER) },
                                onNavigateToPomodoro = { navigationViewModel.openSecondary(SecondaryScreen.POMODORO) },
                                listState = extrasListState
                            )

                            NavigationItem.Settings -> SettingsTab(
                                appSettingsViewModel = appSettingsViewModel,
                                contactsViewModel = contactsViewModel,
                                notesViewModel = notesViewModel,
                                onFontChange = onFontChange,
                                onOpen = navigationViewModel::openSecondary,
                                isCurrentPage = pagerState.settledPage == page,
                            )
                        }
                    }
                }
            }
        }
        quickContactId?.let { id ->
            SavedContactActionSheet(
                contactId = id, directory = contactsViewModel, phoneActions = PhoneActions,
                onDismiss = { quickContactId = null }, onOpenDetails = onSelectContact,
                onEditBeforeDial = { number ->
                    onDialerPhoneNumberChange(number)
                    navigationViewModel.openSecondary(SecondaryScreen.DIALER)
                },
            )
        }
    }
}

@Composable
private fun SettingsTab(
    appSettingsViewModel: AppSettingsViewModel,
    contactsViewModel: ContactsViewModel,
    notesViewModel: NotesViewModel,
    onFontChange: (() -> Unit)?,
    onOpen: (SecondaryScreen) -> Unit,
    isCurrentPage: Boolean,
) {
    val context = LocalContext.current
    val backupManager = remember(context) {
        val container = (context.applicationContext as App).container
        AppBackupManager(context, container.gameStatsRepository, BuildConfig.VERSION_NAME)
    }
    SettingsScreen(
        appSettingsViewModel = appSettingsViewModel,
        appBackupManager = backupManager,
        onFontChange = onFontChange,
        contactsViewModel = contactsViewModel,
        notesViewModel = notesViewModel,
        onNavigateToPhoneStatus = { onOpen(SecondaryScreen.PHONE_STATUS) },
        onNavigateToProfile = { onOpen(SecondaryScreen.PROFILE) },
        onNavigateToAbout = { onOpen(SecondaryScreen.ABOUT) },
        onNavigateToTagManager = { onOpen(SecondaryScreen.TAG_MANAGER) },
        onNavigateToDuplicateContacts = { onOpen(SecondaryScreen.DUPLICATE_CONTACTS) },
        onNavigateToContactRecycleBin = { onOpen(SecondaryScreen.CONTACT_RECYCLE_BIN) },
        onNavigateToToolsReorder = { onOpen(SecondaryScreen.TOOLS_ORDER) },
        isCurrentPage = isCurrentPage,
    )
}

@Composable
internal fun MainTabPages(
    pagerState: PagerState,
    tabs: List<NavigationItem>,
    scale: FloatState,
    modifier: Modifier,
    page: @Composable (Int) -> Unit,
) {
    val active = tabs[pagerState.currentPage.coerceIn(tabs.indices)]
    MainTabHeaderHost(active.route, stringResource(active.headerTitleResId), modifier) {
        Box(Modifier.fillMaxSize()) {
            val turning by remember(scale) { derivedStateOf { scale.floatValue < 1f } }
            if (turning) Box(Modifier.matchParentSize().background(MaterialTheme.colorScheme.background).materialShapePattern("tab-switch"))
            HorizontalPager(
                state = pagerState, key = { tabs[it].route },
                modifier = Modifier.fillMaxSize().graphicsLayer { scaleX = scale.floatValue; scaleY = scaleX },
            ) { index ->
                CompositionLocalProvider(LocalAppBarRoute provides tabs[index].route) { page(index) }
            }
        }
    }
}
