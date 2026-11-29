package com.bookverse.contacts.ui.screens.contacts

import android.annotation.SuppressLint
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContactEmergency
import androidx.compose.material.icons.filled.ContactMail
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Whatsapp
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.graphics.toColorInt
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.bookverse.contacts.data.model.Contact
import com.bookverse.contacts.data.model.ContactAccount
import com.bookverse.contacts.data.model.ContactTag
import com.bookverse.contacts.domain.contacts.ContactRecycleBinPolicy
import com.bookverse.contacts.domain.contacts.ContactSearchPolicy
import com.bookverse.contacts.domain.contacts.ContactSortPolicy
import com.bookverse.contacts.feature.contacts.R
import com.bookverse.contacts.settings.ListDensity
import com.bookverse.contacts.settings.LocaleController
import com.bookverse.contacts.ui.components.AppSnackbarHost
import com.bookverse.contacts.ui.components.ConfirmDialog
import com.bookverse.contacts.ui.components.CountBreakdownSheet
import com.bookverse.contacts.ui.components.CountInfoRow
import com.bookverse.contacts.ui.components.ExpressiveContactAvatar
import com.bookverse.contacts.ui.components.ExpressiveEmptyState
import com.bookverse.contacts.ui.components.FastScroller
import com.bookverse.contacts.ui.components.GroupRowGap
import com.bookverse.contacts.ui.components.LoaderDialog
import com.bookverse.contacts.ui.components.LocalMainContentBottomPadding
import com.bookverse.contacts.ui.components.MainTopBar
import com.bookverse.contacts.ui.components.MessageDialog
import com.bookverse.contacts.ui.components.PermissionBanner
import com.bookverse.contacts.ui.components.SelectionTopBar
import com.bookverse.contacts.ui.components.SnackbarType
import com.bookverse.contacts.ui.components.TagFilterBar
import com.bookverse.contacts.ui.components.TopBarSearchField
import com.bookverse.contacts.ui.components.connectedRowShape
import com.bookverse.contacts.ui.components.emptyTabViewport
import com.bookverse.contacts.ui.components.expressiveListColor
import com.bookverse.contacts.ui.components.rememberAppSnackbarState
import com.bookverse.contacts.ui.viewmodel.AppSettingsViewModel
import com.bookverse.contacts.ui.viewmodel.ContactTagViewModel
import com.bookverse.contacts.ui.viewmodel.ContactsViewModel
import com.bookverse.contacts.utils.ContactDisplay
import com.composables.icons.lucide.ArrowDownAZ
import com.composables.icons.lucide.Lucide
import com.composables.icons.lucide.SearchX
import com.composables.icons.lucide.Settings
import com.bookverse.contacts.core.ui.R as CoreUiR
import com.bookverse.contacts.ui.components.AppScreenScaffold as Scaffold

@SuppressLint("StringFormatInvalid")
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ContactListScreen(
    contactsViewModel: ContactsViewModel,
    contactTagViewModel: ContactTagViewModel,
    onContactClick: (Contact) -> Unit,
    appSettingsViewModel: AppSettingsViewModel,
    listState: LazyListState = rememberLazyListState(),
    isLimitedMode: Boolean = false,
    onCreateContact: () -> Unit,
    onNavigateToSettings: () -> Unit = {},
    onReviewPhoneStatus: () -> Unit = {},
    onChooseTools: () -> Unit = {},
) {
    val accentColor = MaterialTheme.colorScheme.primary
    val toolsOrder by appSettingsViewModel.toolsOrder.collectAsStateWithLifecycle()
    val colorScheme = MaterialTheme.colorScheme
    val backgroundColor = colorScheme.background
    val resources = LocalResources.current
    val snackbar = rememberAppSnackbarState()

    val contacts by contactsViewModel.contacts.collectAsStateWithLifecycle()
    val selectedContacts by contactsViewModel.selectedContacts.collectAsStateWithLifecycle()
    val listDensity by appSettingsViewModel.listDensity.collectAsStateWithLifecycle()
    val isDeleting by contactsViewModel.isDeleting.collectAsStateWithLifecycle()
    val accounts by contactsViewModel.accounts.collectAsStateWithLifecycle()
    val isImporting by contactsViewModel.isImporting.collectAsStateWithLifecycle()
    val importResult by contactsViewModel.importResult.collectAsStateWithLifecycle()
    val vCardResult by contactsViewModel.vCard.result.collectAsStateWithLifecycle()
    val sortOrder by appSettingsViewModel.contactSortOrder.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val sortLocale = LocaleController.effectiveLocale(context)
    var showSortSheet by remember { mutableStateOf(false) }

    val allTags by contactTagViewModel.allTags.collectAsStateWithLifecycle()
    val contactTagsMap by contactTagViewModel.contactTags.collectAsStateWithLifecycle()
    val selectedFilterTags by contactTagViewModel.selectedFilterTags.collectAsStateWithLifecycle()
    val filteredContactIds by contactTagViewModel.filteredContactIds.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        contactsViewModel.snackbarEvents.collect { event ->
            snackbar.show(
                message = event.message,
                type = event.kind,
                actionLabel = event.actionLabel
            )
        }
    }

    LaunchedEffect(contacts) {
        contactTagViewModel.loadTagsForContacts(contacts.map { it.id })
    }
    val defaultAccount by appSettingsViewModel.defaultContactAccount.collectAsStateWithLifecycle()

    var showAccountsDialog by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }
    var isSearchActive by remember { mutableStateOf(false) }
    val focusRequester = remember { FocusRequester() }
    val focusManager = LocalFocusManager.current

    BackHandler(enabled = isSearchActive) {
        isSearchActive = false
        searchQuery = ""
        focusManager.clearFocus(force = true)
    }

    BackHandler(enabled = selectedContacts.isNotEmpty()) {
        contactsViewModel.clearContactSelection()
    }

    val restoreJsonLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
        onResult = { uri ->
            if (uri != null) {
                contactsViewModel.vCard.importFile(uri, defaultAccount) {
                    contactsViewModel.importContacts(uri, contactsViewModel, defaultAccount)
                }
            }
        }
    )

    val scrollBehavior = com.bookverse.contacts.ui.components.rememberAppBarScrollBehavior { !isSearchActive && selectedContacts.isEmpty() }

    val filteredContacts = remember(contacts, searchQuery, filteredContactIds, sortOrder, sortLocale) {
        val matches = ContactSearchPolicy.filterAndSort(contacts, searchQuery, filteredContactIds)
        if (searchQuery.isBlank()) ContactSortPolicy.sort(matches, sortOrder, sortLocale) else matches
    }

    var showDeleteConfirm by remember { mutableStateOf(false) }
    var deleteResultCount by remember { mutableStateOf<Int?>(null) }
    var pendingDeleteCount by remember { mutableIntStateOf(0) }
    var prevIsDeleting by remember { mutableStateOf(false) }

    LaunchedEffect(isDeleting) {
        if (prevIsDeleting && !isDeleting && deleteResultCount == null) {
            deleteResultCount = selectedContacts.size
        }
        prevIsDeleting = isDeleting
    }

    if (showDeleteConfirm) {
        ConfirmDialog(
            onDismiss = { showDeleteConfirm = false },
            onConfirm = {
                pendingDeleteCount = selectedContacts.size
                showDeleteConfirm = false
                contactsViewModel.deleteSelectedContacts()
            },
            title = stringResource(R.string.delete_contacts_title),
            message = pluralStringResource(
                R.plurals.delete_contacts_to_bin_message,
                selectedContacts.size,
                selectedContacts.size,
                ContactRecycleBinPolicy.RETENTION_DAYS,
            ),
            toastMessage = null,
        )
    }

    if (isDeleting) {
        LoaderDialog(
            message = stringResource(R.string.deleting_contacts),
        )
    }

    if (pendingDeleteCount > 0 && deleteResultCount == null && !isDeleting) {
        deleteResultCount = pendingDeleteCount
    }
    LaunchedEffect(deleteResultCount, isDeleting) {
        val count = deleteResultCount
        if (count != null && !isDeleting) {
            val message = resources.getQuantityString(R.plurals.delete_success, count, count)
            snackbar.show(message = message, type = SnackbarType.Success)
            deleteResultCount = null
            pendingDeleteCount = 0
        }
    }

    val groupedContacts = remember(filteredContacts, searchQuery, sortOrder) {
        if (searchQuery.isEmpty()) {
            ContactSortPolicy.sections(filteredContacts, sortOrder)
        } else {
            emptyList()
        }
    }

    val alphabetSections = remember(groupedContacts) {
        if (groupedContacts.isNotEmpty()) {
            val sections = mutableListOf<Pair<String, Int>>()
            var position = 0
            groupedContacts.forEach { group ->
                sections.add(group.label to position)
                position += group.contacts.size + 1
            }
            sections
        } else {
            emptyList()
        }
    }

    LaunchedEffect(isSearchActive) {
        if (isSearchActive) {
            focusRequester.requestFocus()
        }
    }

    Scaffold(
        backgroundPatternKey = "contacts",
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = { AppSnackbarHost(snackbar.hostState) },
        topBar = {
            Column {
                if (selectedContacts.isNotEmpty()) {
                    SelectionTopBar(
                        count = selectedContacts.size,
                        allSelected = selectedContacts.size == filteredContacts.size && filteredContacts.isNotEmpty(),
                        onCancel = contactsViewModel::clearContactSelection,
                        onSelectAll = { contactsViewModel.selectAllContacts(filteredContacts) },
                        onDelete = { showDeleteConfirm = true },
                    )
                } else {
                    MainTopBar(
                        title = stringResource(R.string.contacts_title),
                        count = filteredContacts.size,
                        scrollBehavior = scrollBehavior,
                        searchAction = if (contacts.isNotEmpty()) com.bookverse.contacts.ui.components.AppBarSearchAction(
                            stringResource(R.string.search_contacts), { isSearchActive = true },
                        ) else null,
                        titleContent = if (isSearchActive) {
                            {
                                TopBarSearchField(
                                    value = searchQuery,
                                    onValueChange = { searchQuery = it },
                                    placeholder = stringResource(R.string.search_contacts),
                                    focusRequester = focusRequester,
                                    onClose = {
                                        searchQuery = ""
                                        focusManager.clearFocus(force = true)
                                        isSearchActive = false
                                    },
                                    leadingContentDescription = stringResource(R.string.search_contacts),
                                    clearContentDescription = stringResource(CoreUiR.string.clear),
                                )
                            }
                        } else null,
                        actions = {
                            if (contacts.isNotEmpty()) {
                                IconAction(
                                    imageVector = Lucide.ArrowDownAZ,
                                    contentDescription = stringResource(R.string.contact_sort_title),
                                    onClick = { showSortSheet = true },
                                )
                            }
                            if (toolsOrder.toolsMenuHidden) {
                                IconAction(
                                    imageVector = Lucide.Settings,
                                    contentDescription = stringResource(CoreUiR.string.settings),
                                    onClick = onNavigateToSettings
                                )
                            }
                        },
                        onCountClick = { showAccountsDialog = true },
                    )
                }

                if (isLimitedMode && !isSearchActive) {
                    PermissionBanner(
                        onReviewPhoneStatus = onReviewPhoneStatus,
                        onChooseTools = onChooseTools,
                    )
                }

                if (allTags.isNotEmpty()) {
                    TagFilterBar(
                        tags = allTags,
                        selectedTagIds = selectedFilterTags,
                        onTagToggle = { contactTagViewModel.toggleFilterTag(it) },
                        onClearFilter = { contactTagViewModel.clearFilterTags() }
                    )
                }
            }
        }
    ) { paddingValues ->

        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = paddingValues.calculateBottomPadding())
        ) {
            if (contacts.isEmpty() && !isLimitedMode) {
                ExpressiveEmptyState(
                    icon = Icons.Default.PersonAdd, title = stringResource(CoreUiR.string.contacts_empty),
                    description = stringResource(R.string.contacts_empty_description),
                    modifier = Modifier.emptyTabViewport(paddingValues.calculateTopPadding()),
                ) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Button(onClick = onCreateContact, modifier = Modifier.heightIn(min = 48.dp)) {
                            Text(stringResource(R.string.create_contact_cta))
                        }
                        FilledTonalButton(
                            onClick = { restoreJsonLauncher.launch(arrayOf("application/json", *VCARD_OPEN_MIME_TYPES)) },
                            modifier = Modifier.heightIn(min = 48.dp),
                        ) { Text(stringResource(CoreUiR.string.extras_restore_contacts)) }
                    }
                }
            } else if (filteredContacts.isEmpty() && !isLimitedMode) {
                ExpressiveEmptyState(
                    icon = Lucide.SearchX, title = stringResource(CoreUiR.string.no_contacts_found),
                    modifier = Modifier.emptyTabViewport(paddingValues.calculateTopPadding()),
                )
            } else {
                Box(modifier = Modifier.fillMaxSize()) {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        state = listState,
                        contentPadding = PaddingValues(
                            start = 12.dp, end = 12.dp, top = paddingValues.calculateTopPadding() + 4.dp,
                            bottom = LocalMainContentBottomPadding.current + 12.dp,
                        ),
                        verticalArrangement = Arrangement.spacedBy(GroupRowGap),
                    ) {
                        fun rows(contactsInSection: List<Contact>) {
                            itemsIndexed(contactsInSection, key = { _, c -> c.id }, contentType = { _, _ -> "contact" }) { i, contact ->
                                val selected = contact.id in selectedContacts
                                Surface(
                                    shape = connectedRowShape(i, contactsInSection.lastIndex),
                                    color = if (selected) colorScheme.primaryContainer else expressiveListColor(),
                                ) {
                                    ContactItem(
                                        contact = contact, onContactClick = {
                                            if (selectedContacts.isEmpty()) onContactClick(contact)
                                            else contactsViewModel.toggleContactSelection(contact.id)
                                        },
                                        onLongPress = { contactsViewModel.toggleContactSelection(contact.id) },
                                        isSelected = selected,
                                        accentColor = if (selected) colorScheme.onPrimaryContainer else accentColor,
                                        textColor = if (selected) colorScheme.onPrimaryContainer else colorScheme.onSurface,
                                        searchQuery = searchQuery, contactsViewModel = contactsViewModel,
                                        listDensity = if (searchQuery.isEmpty()) listDensity else ListDensity.NORMAL,
                                        tags = contactTagsMap[contact.id].orEmpty(),
                                    )
                                }
                            }
                        }
                        if (groupedContacts.isEmpty()) rows(filteredContacts) else groupedContacts.forEach { group ->
                            stickyHeader {
                                Text(
                                    group.label,
                                    Modifier.fillMaxWidth().background(backgroundColor).padding(horizontal = 12.dp, vertical = 6.dp)
                                        .semantics { heading() },
                                    style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold,
                                    color = colorScheme.primary,
                                )
                            }
                            rows(group.contacts)
                        }
                    }

                    if (!isSearchActive && searchQuery.isEmpty() && alphabetSections.isNotEmpty() && contacts.size > 10) {
                        FastScroller(
                            listState = listState,
                            sections = alphabetSections,
                            modifier = Modifier
                                .align(Alignment.CenterEnd)
                                .padding(top = paddingValues.calculateTopPadding(), end = 8.dp, bottom = LocalMainContentBottomPadding.current),
                            accentColor = accentColor,
                            isDate = false
                        )
                    }
                }
            }
        }

        if (showAccountsDialog) {
            val accountContactCounts = accounts.associateWith { account ->
                filteredContacts.count { contact ->
                    contact.accounts?.any { it.name == account.name } == true
                }
            }

            val knownAccountIds = accounts.map { it.name }.toSet()
            val unknownContactsCount = filteredContacts.count { contact ->
                contact.accounts.orEmpty().none { it.name in knownAccountIds }
            }
            val accountsSheetTitle = stringResource(R.string.contacts_accounts_sheet_title)
            val localAccountLabel = stringResource(CoreUiR.string.local_account)
            val systemContactsLabel = stringResource(R.string.system_contacts)
            CountBreakdownSheet(
                title = accountsSheetTitle,
                rows = buildList {
                    accountContactCounts.forEach { (account, count) ->
                        add(
                            CountInfoRow(
                                icon = if (account.isLocal) {
                                    Icons.Default.PhoneAndroid
                                } else if (account.type == ContactAccount.WHATSAPP) {
                                    Icons.Default.Whatsapp
                                } else {
                                    Icons.Default.ContactMail
                                },
                                label = if (account.isLocal) {
                                    localAccountLabel
                                } else {
                                    account.displayName
                                },
                                count = count,
                            ),
                        )
                    }
                    add(
                        CountInfoRow(
                            icon = Icons.Default.ContactEmergency,
                            label = systemContactsLabel,
                            count = unknownContactsCount,
                        ),
                    )
                },
                accentColor = accentColor,
                onDismiss = { showAccountsDialog = false },
            )
        }

        if (showSortSheet) {
            ContactSortSheet(
                selected = sortOrder,
                onSelect = { order -> appSettingsViewModel.setContactSortOrder(context, order) },
                onDismiss = { showSortSheet = false },
            )
        }

        ContactVCardResultHost(
            result = vCardResult,
            isImporting = isImporting,
            onConsumed = contactsViewModel.vCard::clearResult,
            onMessage = { message, type -> snackbar.show(message, type) },
        )

        if (isImporting) {
            LoaderDialog(
                message = stringResource(CoreUiR.string.importing_contacts),
            )
        }

        if (importResult != null && !isImporting) {
            MessageDialog(
                title = stringResource(CoreUiR.string.import_success),
                message1 = pluralStringResource(
                    CoreUiR.plurals.imported_count,
                    importResult ?: 0,
                    importResult ?: 0,
                ),
                onDismiss = { contactsViewModel.clearImportResult() },
                onButtonClick = { contactsViewModel.clearImportResult() },
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun ContactItem(
    contact: Contact,
    onContactClick: () -> Unit,
    onLongPress: () -> Unit,
    isSelected: Boolean,
    accentColor: Color,
    textColor: Color,
    searchQuery: String = "",
    contactsViewModel: ContactsViewModel,
    listDensity: ListDensity = ListDensity.NORMAL,
    tags: List<ContactTag> = emptyList(),
) {
    val isNumericSearch = searchQuery.isNotEmpty() && searchQuery.all { it.isDigit() }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .combinedClickable(
                onClick = onContactClick,
                onLongClick = onLongPress
            )
            .heightIn(min = 48.dp).padding(horizontal = 16.dp, vertical = listDensity.itemPadding),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (isSelected) {
            Icon(Icons.Default.CheckCircle, contentDescription = null, tint = accentColor, modifier = Modifier.size(listDensity.avatarSize))
        } else {
            ExpressiveContactAvatar(contact, contactsViewModel::loadContactPhoto, Modifier.size(listDensity.avatarSize))
        }

        Row(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (searchQuery.isEmpty()) {
                Text(
                    text = contact.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Normal,
                    color = textColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
            } else if (isNumericSearch) {
                Text(
                    text = ContactDisplay.highlightText(
                        contact.phones.firstOrNull()?.number ?: contact.name,
                        searchQuery,
                        accentColor
                    ),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Normal,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
            } else {
                Text(
                    text = ContactDisplay.highlightText(contact.name, searchQuery, accentColor),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Normal,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
            }

            if (tags.isNotEmpty()) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    tags.take(3).forEach { tag ->
                        val tagColor = runCatching {
                            Color(tag.colorHex.toColorInt())
                        }.getOrElse { accentColor }
                        Box(
                            modifier = Modifier
                                .size(9.dp)
                                .background(tagColor, CircleShape),
                        )
                    }
                }
            }
        }
    }
}
