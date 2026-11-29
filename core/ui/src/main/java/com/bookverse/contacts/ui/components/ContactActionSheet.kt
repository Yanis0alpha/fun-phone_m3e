package com.bookverse.contacts.ui.components

import android.graphics.Bitmap
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.BoxWithConstraintsScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Message
import androidx.compose.material.icons.filled.Whatsapp
import androidx.compose.material.icons.outlined.Call
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.bookverse.contacts.core.ui.R
import com.bookverse.contacts.data.model.Contact
import com.bookverse.contacts.data.model.RecentOperation
import com.bookverse.contacts.data.model.historyKey
import com.bookverse.contacts.ui.theme.AppChrome
import com.bookverse.contacts.ui.theme.LocalAppChromeStyle
import com.bookverse.contacts.ui.theme.chromePolicy
import com.bookverse.contacts.utils.contactPhoneOptions

private enum class PhoneAction { CALL, SMS, WHATSAPP }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ContactActionSheet(
    contact: Contact,
    operations: List<RecentOperation>,
    loadPhoto: suspend (Uri) -> Bitmap?,
    onDismiss: () -> Unit,
    onCall: (String) -> Unit,
    onWhatsApp: (String) -> Unit,
    onSms: ((String) -> Unit)? = null,
    preferredNumber: String? = null,
    onOpenDetails: (() -> Unit)? = null,
    onEditBeforeDial: ((String) -> Unit)? = null,
    extraActions: (@Composable ActionPillScope.() -> Unit)? = null,
) {
    val numbers = remember(contact.phones, preferredNumber) {
        contactPhoneOptions(contact.phones.map { it.number }, preferredNumber)
    }
    val number = numbers.firstOrNull()
    val title = contact.name.takeIf { contact.id.isNotBlank() && it.isNotBlank() } ?: number ?: stringResource(R.string.unknown)
    var choosing by rememberSaveable(contact.appearanceKey, numbers) { mutableStateOf<PhoneAction?>(null) }
    fun dispatch(action: PhoneAction, selected: String) {
        onDismiss()
        when (action) {
            PhoneAction.CALL -> onCall(selected)
            PhoneAction.SMS -> onSms?.invoke(selected)
            PhoneAction.WHATSAPP -> onWhatsApp(selected)
        }
    }
    fun request(action: PhoneAction) {
        if (numbers.size > 1) choosing = action else if (number != null) dispatch(action, number)
    }
    val openDetails = onOpenDetails?.let { navigate ->
        {
            onDismiss()
            navigate()
        }
    }
    val scheme = MaterialTheme.colorScheme
    ExpressiveModalSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        sheetMaxWidth = 840.dp,
        shape = RoundedCornerShape(topStart = AppChrome.sheetCorner, topEnd = AppChrome.sheetCorner),
        containerColor = scheme.surfaceContainerLow,
    ) {
        IdentitySheetBody(contact.appearanceKey) {
            val columns = groupColumnCount(maxWidth - 32.dp, LocalDensity.current.fontScale)
            val pending = choosing
            val state = key(pending) { rememberLazyGridState() }
            LazyVerticalGrid(
                columns = GridCells.Fixed(columns), state = state,
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 2.dp, bottom = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(GroupColumnGap),
                verticalArrangement = Arrangement.spacedBy(GroupRowGap),
            ) {
                item(key = "identity", span = { GridItemSpan(maxLineSpan) }) {
                    IdentityPill(contact, title, number?.takeUnless { it == title }, loadPhoto, openDetails) {
                        IconAction(
                            Icons.Outlined.Call, stringResource(R.string.call), { request(PhoneAction.CALL) },
                            enabled = number != null,
                        )
                        if (onSms != null) IconAction(
                            Icons.AutoMirrored.Outlined.Message, stringResource(R.string.send_sms), { request(PhoneAction.SMS) },
                            enabled = number != null,
                        )
                        IconAction(
                            Icons.Default.Whatsapp, stringResource(R.string.whatsapp_action), { request(PhoneAction.WHATSAPP) },
                            enabled = number != null,
                        )
                        if (openDetails != null) IconAction(Icons.Outlined.Person, stringResource(R.string.open_contact_card), openDetails)
                        extraActions?.invoke(this)
                    }
                }
                if (pending != null) {
                    item(key = "choose", span = { GridItemSpan(maxLineSpan) }) {
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            SheetSectionTitle(stringResource(R.string.select_phone_number), Modifier.weight(1f))
                            TextButton(onClick = { choosing = null }) { Text(stringResource(R.string.cancel)) }
                        }
                    }
                    itemsIndexed(numbers, key = { i, _ -> "phone:$i" }) { i, option ->
                        Surface(
                            onClick = { dispatch(pending, option) }, shape = connectedRowShape(i, numbers.lastIndex, columns),
                            color = expressiveListColor(),
                        ) {
                            Box(
                                Modifier.heightIn(min = AppChrome.touchTarget).padding(horizontal = 16.dp, vertical = 8.dp),
                                contentAlignment = Alignment.CenterStart,
                            ) {
                                Text(option, style = MaterialTheme.typography.titleMedium)
                            }
                        }
                    }
                } else if (operations.isNotEmpty()) {
                    item(key = "history", span = { GridItemSpan(maxLineSpan) }) {
                        SheetSectionTitle(stringResource(R.string.tab_history))
                    }
                    itemsIndexed(operations, key = { _, op -> op.historyKey }) { i, op ->
                        Surface(shape = connectedRowShape(i, operations.lastIndex, columns), color = expressiveListColor()) {
                            Box(Modifier.padding(horizontal = 12.dp)) {
                                HistoryItem(
                                    op, scheme.onSurface, scheme.onSurfaceVariant,
                                    onEditBeforeDial = onEditBeforeDial?.let { edit ->
                                        { target ->
                                            onDismiss()
                                            edit(target)
                                        }
                                    },
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun IdentitySheetBody(key: String, content: @Composable BoxWithConstraintsScope.() -> Unit) {
    val parent = LocalAppBackdrop.current
    val paper = if (parent == null && LocalBackdropAllowed.current && LocalAppChromeStyle.current.chromePolicy.backdrop) rememberAppBackdrop() else null
    CompositionLocalProvider(LocalAppBackdrop provides (paper ?: parent)) {
        BoxWithConstraints(Modifier.fillMaxWidth()) {
            val source = if (paper == null) Modifier else Modifier.appBackdropSource().background(MaterialTheme.colorScheme.surfaceContainerLow)
            Box(Modifier.matchParentSize().then(source).materialShapePattern(key))
            content()
        }
    }
}

@Composable
private fun SheetSectionTitle(text: String, modifier: Modifier = Modifier) {
    Text(
        text, modifier.padding(start = 12.dp, top = 12.dp, bottom = 6.dp).semantics { heading() },
        style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}

@Composable
private fun IdentityPill(
    contact: Contact,
    title: String,
    number: String?,
    loadPhoto: suspend (Uri) -> Bitmap?,
    onOpenDetails: (() -> Unit)?,
    actions: @Composable ActionPillScope.() -> Unit,
) {
    val detailsLabel = stringResource(R.string.open_contact_card)
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        val wide = maxWidth >= 600.dp * LocalDensity.current.fontScale.coerceAtLeast(1f)
        val centered = !wide && with(LocalDensity.current) { LocalWindowInfo.current.containerSize.height.toDp() >= 560.dp }
        val link = if (onOpenDetails != null) {
            Modifier.clickable(role = Role.Button, onClickLabel = detailsLabel, onClick = onOpenDetails)
        } else Modifier
        val labels: @Composable (Modifier) -> Unit = { modifier ->
            Column(modifier, horizontalAlignment = if (centered) Alignment.CenterHorizontally else Alignment.Start) {
                Text(
                    title, Modifier.semantics { heading() }, style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.SemiBold, maxLines = 2, overflow = TextOverflow.Ellipsis,
                    textAlign = if (centered) TextAlign.Center else TextAlign.Start,
                )
                if (number != null) Text(
                    number, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2, overflow = TextOverflow.Ellipsis,
                )
            }
        }
        val identity: @Composable (Modifier) -> Unit = { modifier ->
            if (centered) {
                Column(
                    modifier.then(link), horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    ExpressiveContactAvatar(contact, loadPhoto, Modifier.size(64.dp), MaterialTheme.typography.headlineSmall)
                    labels(Modifier.fillMaxWidth())
                }
            } else {
                Row(
                    modifier.then(link).heightIn(min = AppChrome.touchTarget),
                    horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically,
                ) {
                    ExpressiveContactAvatar(contact, loadPhoto, Modifier.size(56.dp))
                    labels(Modifier.weight(1f))
                }
            }
        }
        Surface(
            modifier = Modifier.clip(CircleShape).expressiveDockGlass(MaterialTheme.colorScheme.surfaceContainer),
            shape = CircleShape, color = Color.Transparent, contentColor = MaterialTheme.colorScheme.onSurface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        ) {
            if (wide) {
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    identity(Modifier.weight(1f))
                    HeaderButtonGroup(actions = actions)
                }
            } else {
                Column(
                    Modifier.fillMaxWidth().padding(horizontal = if (centered) 36.dp else 28.dp, vertical = 18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    identity(Modifier.fillMaxWidth())
                    HeaderButtonGroup(Modifier.align(Alignment.CenterHorizontally), actions)
                }
            }
        }
    }
}
