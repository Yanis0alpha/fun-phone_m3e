package com.bookverse.contacts.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.bookverse.contacts.ui.theme.AccentBarStyle
import com.bookverse.contacts.ui.theme.AppChrome
import com.bookverse.contacts.ui.theme.LocalAppChromeStyle
import com.bookverse.contacts.ui.theme.LocalGlassAppearance

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun FloatingTopBar(
    title: String,
    modifier: Modifier = Modifier,
    topLevel: Boolean = false,
    controlsKey: String = "",
    leadingAction: HeaderAction? = null,
    count: Int? = null,
    onCountClick: (() -> Unit)? = null,
    searchContent: (@Composable () -> Unit)? = null,
    searchAction: AppBarSearchAction? = null,
    actions: @Composable (ActionPillScope.() -> Unit)? = null,
) {
    val style = LocalAppChromeStyle.current
    val modern = style == AccentBarStyle.MODERN
    val scheme = MaterialTheme.colorScheme
    val typography = MaterialTheme.typography
    val titleStyle = when (style) {
        AccentBarStyle.MODERN -> typography.headlineSmall
        AccentBarStyle.MINIMAL -> typography.titleMedium
        AccentBarStyle.RETRO -> typography.titleLarge
    }
    val corner = if (topLevel) AppChrome.sheetCorner else AppChrome.secondaryHeaderCorner
    val dockShape = if (modern) RoundedCornerShape(bottomStart = corner, bottomEnd = corner) else MaterialTheme.shapes.large
    val dockSpace = if (modern) Modifier else Modifier.windowInsetsPadding(TopAppBarDefaults.windowInsets)
        .padding(horizontal = 12.dp, vertical = 6.dp).widthIn(max = 840.dp)
    val intake = if (modern) Modifier.windowInsetsPadding(TopAppBarDefaults.windowInsets) else Modifier
    val fill = if (modern) {
        Modifier.expressiveDockGlass(scheme.surfaceContainerHigh, if (topLevel) AppChrome.headerTint else LocalGlassAppearance.current.surfaceAlpha)
    } else Modifier.background(floatingBarColor(style))
    Box(modifier.fillMaxWidth(), contentAlignment = Alignment.TopCenter) {
        Box(
            dockSpace.fillMaxWidth().shadow(if (modern) 8.dp else 4.dp, dockShape, clip = true)
                .then(if (modern) Modifier else Modifier.border(1.dp, scheme.outlineVariant, dockShape)).pointerInput(Unit) {},
            contentAlignment = Alignment.TopCenter,
        ) {
            Box(Modifier.matchParentSize().then(fill))
            BoxWithConstraints(intake.widthIn(max = 840.dp).fillMaxWidth()) {
                val maxActions = (maxWidth - if (leadingAction == null) 152.dp else 200.dp).coerceAtLeast(48.dp)
                val hasSearch = searchContent != null || searchAction != null
                val back: @Composable () -> Unit = {
                    if (leadingAction != null) FilledTonalIconButton(
                        onClick = leadingAction.onClick,
                        shape = if (modern) CookiePlate else CircleShape,
                        colors = IconButtonDefaults.filledTonalIconButtonColors(
                            containerColor = scheme.surfaceContainerHighest, contentColor = scheme.onSurface,
                        ),
                    ) { Icon(leadingAction.icon, leadingAction.label) }
                }
                val buttons: @Composable RowScope.() -> Unit = {
                    if (actions != null) HeaderButtonGroup(Modifier.widthIn(max = maxActions), actions)
                }
                val controls: @Composable () -> Unit = {
                    val inset = if (modern) Modifier.padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 4.dp)
                    else Modifier.padding(start = 8.dp, end = 8.dp, top = 2.dp, bottom = 8.dp)
                    val search: @Composable () -> Unit = {
                        if (searchContent != null) searchContent() else searchAction?.let { AppBarSearchEntry(it) }
                    }
                    if (topLevel) {
                        val height = maxOf(56.dp, with(LocalDensity.current) { typography.bodyLarge.lineHeight.toDp() } + 20.dp)
                        key(controlsKey) {
                            Row(Modifier.fillMaxWidth().then(inset).height(height), verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                back()
                                Box(Modifier.weight(1f)) { search() }
                                buttons()
                            }
                        }
                    } else if (hasSearch) Box(Modifier.fillMaxWidth().then(inset)) { search() }
                }
                val badge: @Composable () -> Unit = {
                    if (count != null) CountBadge(count, scheme.surfaceContainerHigh, scheme.onSurfaceVariant, onCountClick)
                }
                val headline: @Composable () -> Unit = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (modern && topLevel) {
                            DockText(title, titleStyle, Modifier.weight(1f, fill = false), title = true)
                        } else Text(
                            title, Modifier.weight(1f, fill = false).semantics { heading() }, style = titleStyle,
                            fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis,
                        )
                        if (!topLevel && count != null) {
                            Spacer(Modifier.width(6.dp))
                            badge()
                        }
                    }
                }
                val titleHeight = maxOf(56.dp, with(LocalDensity.current) { titleStyle.lineHeight.toDp() } + 8.dp)
                val titleSlot = if (topLevel) Modifier.height(titleHeight) else Modifier
                Column(Modifier.fillMaxWidth()) {
                    if (modern) {
                        controls()
                        CenterAlignedTopAppBar(
                            title = headline, navigationIcon = { if (!topLevel) back() }, actions = { if (topLevel) key(controlsKey) { badge() } else buttons() },
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp).then(titleSlot),
                            windowInsets = WindowInsets(0, 0, 0, 0), expandedHeight = titleHeight, colors = topBarColors(style),
                        )
                    } else {
                        TopAppBar(
                            title = headline, navigationIcon = { if (!topLevel) back() }, actions = { if (topLevel) key(controlsKey) { badge() } else buttons() },
                            modifier = Modifier.padding(start = if (leadingAction == null || topLevel) 12.dp else 2.dp, end = 4.dp).then(titleSlot),
                            windowInsets = WindowInsets(0, 0, 0, 0), expandedHeight = titleHeight, colors = topBarColors(style),
                        )
                        controls()
                    }
                }
            }
        }
    }
}
