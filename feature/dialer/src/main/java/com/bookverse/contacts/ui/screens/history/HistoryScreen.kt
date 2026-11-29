package com.bookverse.contacts.ui.screens.history

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.CallMade
import androidx.compose.material.icons.automirrored.filled.CallMissed
import androidx.compose.material.icons.automirrored.filled.CallMissedOutgoing
import androidx.compose.material.icons.automirrored.filled.CallReceived
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.DeviceUnknown
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.HideSource
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Whatsapp
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.bookverse.contacts.data.model.Contact
import com.bookverse.contacts.data.model.RecentType
import com.bookverse.contacts.data.model.historyKey
import com.bookverse.contacts.feature.dialer.R
import com.bookverse.contacts.settings.LocaleController
import com.bookverse.contacts.ui.components.AppSnackbarHost
import com.bookverse.contacts.ui.components.ConfirmDialog
import com.bookverse.contacts.ui.components.MainTopBar
import com.bookverse.contacts.ui.components.PermissionBanner
import com.bookverse.contacts.ui.components.SelectionTopBar
import com.bookverse.contacts.ui.components.SnackbarType
import com.bookverse.contacts.ui.components.TopBarSearchField
import com.bookverse.contacts.ui.components.rememberAppSnackbarState
import com.bookverse.contacts.ui.theme.SecondaryTextAlpha
import com.bookverse.contacts.utils.PhoneActionLauncher
import com.bookverse.contacts.utils.SecondaryScreen
import java.text.SimpleDateFormat
import java.util.Date
import kotlinx.coroutines.flow.distinctUntilChanged
import com.bookverse.contacts.core.ui.R as CoreUiR
import com.bookverse.contacts.ui.components.AppScreenScaffold as Scaffold

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistoryScreen(
    callHistory: CallHistoryDirectory,
    onOpenSecondary: (SecondaryScreen) -> Unit,
    phoneActions: PhoneActionLauncher,
    onDialerPhoneNumberChange: (String) -> Unit,
    onContactClick: ((Contact) -> Unit)? = null,
    isLimitedMode: Boolean = false,
    gridState: LazyGridState
) {
    val context = LocalContext.current
    val resources = LocalResources.current
    val colorScheme = MaterialTheme.colorScheme
    val backgroundColor = colorScheme.background
    val textColor = colorScheme.onBackground
    val secondaryTextColor = textColor.copy(alpha = SecondaryTextAlpha)
    val localOperations by callHistory.localOperations.collectAsStateWithLifecycle()
    val callLogs by callHistory.callLogs.collectAsStateWithLifecycle()
    val hasMoreCallLogs by callHistory.hasMoreCallLogs.collectAsStateWithLifecycle()
    val isLoadingMoreCallLogs by callHistory.isLoadingMoreCallLogs.collectAsStateWithLifecycle()
    val blockedNumbers by callHistory.blockedNumbers.collectAsStateWithLifecycle()
    val contacts by callHistory.contacts.collectAsStateWithLifecycle()
    val selectedOperations by callHistory.selectedRecentOperations.collectAsStateWithLifecycle()
    val accentColor = MaterialTheme.colorScheme.primary
    val locale = LocaleController.effectiveLocale(context)
    val dateFormat = remember(locale) { SimpleDateFormat("EEE dd/MM/yyyy", locale) }
    val callLogPermissions =
        arrayOf(Manifest.permission.READ_CALL_LOG, Manifest.permission.WRITE_CALL_LOG)

    var hasCallLogPermissions by remember {
        mutableStateOf(callLogPermissions.all { permission ->
            ContextCompat.checkSelfPermission(
                context,
                permission
            ) == PackageManager.PERMISSION_GRANTED
        })
    }

    val permissionLauncher =
        rememberLauncherForActivityResult(contract = ActivityResultContracts.RequestMultiplePermissions()) { permissions ->
            hasCallLogPermissions = permissions.all { it.value }
            if (hasCallLogPermissions) {
                callHistory.fetchAllRecentOperations()
            }
        }

    LaunchedEffect(hasCallLogPermissions) {
        if (!hasCallLogPermissions) {
            if (!isLimitedMode) {
                permissionLauncher.launch(callLogPermissions)
            }
        } else {
            callHistory.fetchAllRecentOperations()
        }
    }

    LaunchedEffect(gridState, hasMoreCallLogs, isLoadingMoreCallLogs, hasCallLogPermissions) {
        if (!hasCallLogPermissions) return@LaunchedEffect
        snapshotFlow {
            val layoutInfo = gridState.layoutInfo
            val totalItems = layoutInfo.totalItemsCount
            val lastVisible = layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: -1
            totalItems to lastVisible
        }
            .distinctUntilChanged()
            .collect { (totalItems, lastVisible) ->
                val shouldLoadMore = totalItems > 0 && lastVisible >= totalItems - 3
                if (shouldLoadMore && hasMoreCallLogs && !isLoadingMoreCallLogs) {
                    callHistory.loadMoreRecentOperations()
                }
            }
    }

    val filterOptions = listOf(
        Triple(
            RecentType.CALL_RECEIVED,
            Icons.AutoMirrored.Filled.CallReceived,
            stringResource(CoreUiR.string.recent_type_call_received)
        ),
        Triple(
            RecentType.CALL_SENT,
            Icons.AutoMirrored.Filled.CallMade,
            stringResource(CoreUiR.string.recent_type_call_sent)
        ),
        Triple(
            RecentType.CALL_MISSED,
            Icons.AutoMirrored.Filled.CallMissed,
            stringResource(CoreUiR.string.recent_type_call_missed)
        ),
        Triple(
            RecentType.CALL_REJECTED,
            Icons.AutoMirrored.Filled.CallMissedOutgoing,
            stringResource(CoreUiR.string.recent_type_call_rejected)
        ),
        Triple(
            RecentType.CALL_BLOCKED,
            Icons.Filled.HideSource,
            stringResource(CoreUiR.string.recent_type_call_blocked)
        ),
        Triple(
            RecentType.WHATSAPP_OPEN,
            Icons.Default.Whatsapp,
            stringResource(CoreUiR.string.recent_type_whatsapp)
        ),
        Triple(
            RecentType.CALL_UNKNOWN,
            Icons.Default.DeviceUnknown,
            stringResource(CoreUiR.string.recent_type_call_unknown)
        )
    )
    var selectedFilter by remember { mutableStateOf<RecentType?>(null) }
    var showFilters by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }
    var isSearchActive by remember { mutableStateOf(false) }
    val scrollBehavior = com.bookverse.contacts.ui.components.rememberAppBarScrollBehavior { !isSearchActive && selectedOperations.isEmpty() }

    val focusManager = LocalFocusManager.current
    val focusRequester = remember { FocusRequester() }

    LaunchedEffect(isSearchActive) {
        if (isSearchActive) {
            focusRequester.requestFocus()
        }
    }

    val historyProjection = remember(localOperations, callLogs, selectedFilter, searchQuery, dateFormat) {
        buildHistoryProjection(
            localOperations = localOperations,
            callLogs = callLogs,
            selectedFilter = selectedFilter,
            searchQuery = searchQuery,
            formatDate = { timestamp -> dateFormat.format(Date(timestamp)) },
        )
    }
    val allRecents = historyProjection.allRecents
    val filteredRecents = historyProjection.filteredRecents
    val groupedOperations = historyProjection.groupedOperations

    var showDeleteConfirm by remember { mutableStateOf(false) }
    var deleteResultCount by remember { mutableStateOf<Int?>(null) }
    var pendingDeleteCount by remember { mutableIntStateOf(0) }
    var selectedEntryKey by rememberSaveable { mutableStateOf<String?>(null) }
    val selectedEntry = remember(allRecents, selectedEntryKey) {
        selectedEntryKey?.let { key -> allRecents.firstOrNull { it.historyKey == key } }
    }

    val snackbar = rememberAppSnackbarState()
    val optimisticBlockStates = remember { mutableStateMapOf<String, Boolean>() }

    LaunchedEffect(Unit) {
        callHistory.snackbarEvents.collect { event ->
            snackbar.show(
                message = event.message,
                type = event.kind,
                actionLabel = event.actionLabel
            )
        }
    }

    LaunchedEffect(contacts, blockedNumbers) {
        val actualStates = mutableMapOf<String, Boolean>()
        contacts.forEach { actualStates[it.id] = it.isBlocked }
        blockedNumbers.forEach { info ->
            val raw = info.normalizedNumber ?: info.displayNumber
            val norm = normalizeRecentPhoneNumber(raw)
            val digits = recentDigitsOnly(norm) ?: recentDigitsOnly(raw)
            val keys = buildSet {
                info.contact?.id?.takeIf { it.isNotBlank() }?.let { add(it) }
                norm?.let { add(it) }
                digits?.let { add(it) }
                if (digits != null) {
                    if (digits.length > 10) add(digits.takeLast(10))
                    if (digits.length > 7) add(digits.takeLast(7))
                }
            }
            keys.forEach { key -> actualStates[key] = true }
        }

        val keysSnapshot = optimisticBlockStates.keys.toList()
        keysSnapshot.forEach { key ->
            val optimisticValue = optimisticBlockStates[key]
            val actual = actualStates[key] ?: false
            if (optimisticValue == actual) {
                optimisticBlockStates.remove(key)
            } else {
                optimisticBlockStates[key] = actual
            }
        }
    }

    if (showDeleteConfirm) {
        ConfirmDialog(
            onDismiss = { showDeleteConfirm = false },
            onConfirm = {
                pendingDeleteCount = selectedOperations.size
                showDeleteConfirm = false
                callHistory.deleteSelectedRecentOperations()
            },
            title = stringResource(R.string.delete_recents_title),
            message = stringResource(R.string.delete_recents_message),
            toastMessage = null,
        )
    }

    if (pendingDeleteCount > 0 && deleteResultCount == null) {
        deleteResultCount = pendingDeleteCount
    }

    LaunchedEffect(deleteResultCount) {
        val count = deleteResultCount
        if (count != null) {
            snackbar.show(
                message = resources.getString(R.string.delete_recents_success),
                type = SnackbarType.Success
            )
            deleteResultCount = null
            pendingDeleteCount = 0
        }
    }

    BackHandler(enabled = isSearchActive) {
        isSearchActive = false
        searchQuery = ""
        focusManager.clearFocus(force = true)
    }

    BackHandler(enabled = selectedOperations.isNotEmpty()) {
        callHistory.clearRecentOperationSelection()
    }

    var showTypeCountsSheet by remember { mutableStateOf(false) }

    Scaffold(
        backgroundPatternKey = "history",
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            Column {
                if (selectedOperations.isNotEmpty()) {
                    SelectionTopBar(
                        count = selectedOperations.size,
                        allSelected = selectedOperations.size == allRecents.size && allRecents.isNotEmpty(),
                        onCancel = callHistory::clearRecentOperationSelection,
                        onSelectAll = { callHistory.selectAllRecentOperations(allRecents) },
                        onDelete = { showDeleteConfirm = true },
                    )
                } else {
                    MainTopBar(
                        title = stringResource(R.string.recents_title),
                        count = if (selectedFilter != null || searchQuery.isNotBlank()) filteredRecents.size else allRecents.size,
                        scrollBehavior = scrollBehavior,
                        searchAction = if (allRecents.isNotEmpty()) com.bookverse.contacts.ui.components.AppBarSearchAction(
                            stringResource(R.string.search_history), { isSearchActive = true },
                        ) else null,
                        titleContent = if (isSearchActive) {
                            {
                                TopBarSearchField(
                                    value = searchQuery,
                                    onValueChange = { searchQuery = it },
                                    placeholder = stringResource(R.string.search_history),
                                    focusRequester = focusRequester,
                                    onClose = {
                                        searchQuery = ""
                                        focusManager.clearFocus(force = true)
                                        isSearchActive = false
                                    },
                                    leadingContentDescription = stringResource(R.string.search_history),
                                    clearContentDescription = stringResource(CoreUiR.string.clear),
                                )
                            }
                        } else {
                            null
                        },
                        actions = {
                            if (allRecents.isNotEmpty()) {
                                IconAction(
                                    imageVector = if (showFilters) Icons.Default.Cancel else Icons.Default.FilterList,
                                    contentDescription = stringResource(R.string.filter_history),
                                    onClick = {
                                        showFilters = !showFilters
                                        if (!showFilters) {
                                            selectedFilter = null
                                        }
                                    }
                                )
                            }
                        },
                        onCountClick = { showTypeCountsSheet = true },
                    )
                }
                if (isLimitedMode && !isSearchActive) {
                    PermissionBanner(
                        onReviewPhoneStatus = { onOpenSecondary(SecondaryScreen.PHONE_STATUS) },
                        onChooseTools = { onOpenSecondary(SecondaryScreen.TOOLS_ORDER) },
                    )
                }
                AnimatedVisibility(
                    visible = allRecents.isNotEmpty() && showFilters,
                    enter = fadeIn(),
                    exit = fadeOut()
                ) {
                    Column(Modifier.background(backgroundColor)) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            filterOptions.forEach { (type, icon, label) ->
                                val isSelected = selectedFilter == type
                                IconButton(
                                    onClick = { selectedFilter = if (isSelected) null else type },
                                    modifier = Modifier
                                        .background(
                                            if (isSelected) accentColor.copy(
                                                alpha = 0.2f
                                            ) else Color.Transparent,
                                            shape = RoundedCornerShape(20.dp)
                                        )
                                        .size(48.dp)
                                ) {
                                    Icon(
                                        imageVector = icon,
                                        contentDescription = label,
                                        tint = if (isSelected) accentColor else textColor,
                                        modifier = Modifier.size(24.dp)
                                    )
                                }
                            }
                        }
                        HorizontalDivider(
                            color = secondaryTextColor.copy(alpha = 0.2f),
                            thickness = 1.dp
                        )
                    }
                }
            }
        },
        snackbarHost = { AppSnackbarHost(snackbar.hostState) }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = paddingValues.calculateBottomPadding())
        ) {
            if (allRecents.isEmpty() && !isLimitedMode) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 40.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.History,
                        contentDescription = null,
                        modifier = Modifier.size(120.dp),
                        tint = accentColor.copy(alpha = 0.6f)
                    )
                    Spacer(modifier = Modifier.height(24.dp))
                    Text(
                        text = stringResource(R.string.history_empty_title),
                        color = textColor.copy(alpha = 0.8f),
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Medium,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = stringResource(R.string.history_empty_description),
                        color = textColor.copy(alpha = 0.6f),
                        fontSize = 16.sp,
                        textAlign = TextAlign.Center,
                        lineHeight = 20.sp
                    )
                }
            } else if (
                filteredRecents.isEmpty() &&
                (selectedFilter != null || searchQuery.isNotBlank())
            ) {
                HistoryNoResults(
                    isSearch = searchQuery.isNotBlank(),
                    accentColor = accentColor,
                    textColor = textColor,
                )
            } else {
                HistoryDayGrid(
                    groups = groupedOperations, state = gridState, contentPadding = paddingValues,
                    footer = if (isLoadingMoreCallLogs || hasMoreCallLogs && !isLimitedMode) ({
                        Row(
                            Modifier.fillMaxWidth().padding(vertical = 16.dp),
                            horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically,
                        ) {
                            if (isLoadingMoreCallLogs) {
                                CircularProgressIndicator(Modifier.size(20.dp), color = accentColor, strokeWidth = 2.dp)
                                Spacer(Modifier.width(12.dp))
                            }
                            Text(
                                stringResource(if (isLoadingMoreCallLogs) R.string.history_loading_more else R.string.history_load_more_hint),
                                style = MaterialTheme.typography.labelMedium, color = secondaryTextColor,
                            )
                        }
                    }) else null,
                ) { op ->
                    RecentOperationItem(
                        operation = op, callHistory = callHistory, phoneActions = phoneActions,
                        textColor = MaterialTheme.colorScheme.onSurface, secondaryTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        accentColor = accentColor, isSelected = op.historyKey in selectedOperations, selectionActive = selectedOperations.isNotEmpty(),
                        onOperationClick = {
                            if (selectedOperations.isNotEmpty()) {
                                callHistory.toggleRecentOperationSelection(op)
                            } else {
                                focusManager.clearFocus()
                                selectedEntryKey = op.historyKey
                            }
                        },
                        onLongPress = { callHistory.toggleRecentOperationSelection(op) },
                    )
                }
            }
        }
    }
    if (selectedEntry != null) {
        val operations = remember(selectedEntry, allRecents, dateFormat) {
            operationsForHistoryEntry(allRecents, selectedEntry) { dateFormat.format(Date(it)) }
        }
        HistoryEntrySheet(
            entry = selectedEntry, operations = operations, contacts = contacts, blockedNumbers = blockedNumbers,
            optimisticBlockStates = optimisticBlockStates, directory = callHistory, phoneActions = phoneActions,
            onDismiss = { selectedEntryKey = null }, onOpenDetails = onContactClick,
            onEditBeforeDial = { number ->
                onDialerPhoneNumberChange(number)
                onOpenSecondary(SecondaryScreen.DIALER)
            },
            onDelete = {
                pendingDeleteCount = operations.size
                selectedEntryKey = null
                callHistory.deleteRecentOperations(operations)
            },
        )
    }
    if (showTypeCountsSheet) {
        val recentsToCount = if (selectedFilter != null) filteredRecents else allRecents
        val typeCounts = filterOptions.map { (type, icon, label) ->
            HistoryTypeCount(
                icon = icon,
                label = label,
                count = recentsToCount.count { it.type == type },
            )
        }
        HistoryTypeCountsSheet(
            typeCounts = typeCounts,
            accentColor = accentColor,
            onDismiss = { showTypeCountsSheet = false },
        )
    }
}
