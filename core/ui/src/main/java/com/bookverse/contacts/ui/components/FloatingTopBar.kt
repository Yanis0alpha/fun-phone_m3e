package com.bookverse.contacts.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.lerp
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.bookverse.contacts.core.ui.R
import com.bookverse.contacts.ui.theme.ExpressiveMotion
import com.bookverse.contacts.ui.theme.expressiveDuration
import com.bookverse.contacts.ui.theme.AccentBarStyle
import com.bookverse.contacts.ui.theme.AppChrome
import com.bookverse.contacts.ui.theme.LocalGlassAppearance
import com.bookverse.contacts.ui.theme.LocalAppChromeStyle
import com.composables.icons.lucide.ArrowLeft
import com.composables.icons.lucide.Lucide

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun FloatingTopBar(
    title: String,
    scrollBehavior: TopAppBarScrollBehavior?,
    expandable: Boolean,
    topLevel: Boolean = false,
    onBackClick: (() -> Unit)? = null,
    navigationIcon: ImageVector = Lucide.ArrowLeft,
    navigationLabel: String = stringResource(R.string.back),
    count: Int? = null,
    onCountClick: (() -> Unit)? = null,
    searchContent: (@Composable () -> Unit)? = null,
    searchAction: AppBarSearchAction? = null,
    actions: @Composable (ActionPillScope.() -> Unit)? = null,
) {
    val style = LocalAppChromeStyle.current
    val modern = style == AccentBarStyle.MODERN
    val canExpand = modern && useExpandedAppBar(expandable)
    val range = TopAppBarDefaults.LargeAppBarExpandedHeight - TopAppBarDefaults.LargeAppBarCollapsedHeight
    val limit = with(LocalDensity.current) { -range.toPx() }
    SideEffect { if (canExpand) scrollBehavior?.state?.heightOffsetLimit = limit }
    val searchTransition by animateFloatAsState(
        targetValue = if (searchContent == null) 1f else 0f,
        animationSpec = tween(expressiveDuration(ExpressiveMotion.ShortTravel), easing = ExpressiveMotion.emphasized),
        label = "Search header expansion",
    )
    val expansion = if (canExpand) (1f - (scrollBehavior?.state?.collapsedFraction ?: 1f)) * searchTransition else 0f
    val scheme = MaterialTheme.colorScheme
    val typography = MaterialTheme.typography
    val corner = if (topLevel) AppChrome.sheetCorner else AppChrome.secondaryHeaderCorner
    val dockShape = if (modern) RoundedCornerShape(bottomStart = corner, bottomEnd = corner) else MaterialTheme.shapes.large
    val dockSpace = if (modern) Modifier else Modifier.windowInsetsPadding(TopAppBarDefaults.windowInsets)
        .padding(horizontal = 12.dp, vertical = 6.dp).widthIn(max = 840.dp)
    val intake = if (modern) Modifier.windowInsetsPadding(TopAppBarDefaults.windowInsets) else Modifier
    val fill = if (modern) {
        Modifier.expressiveDockGlass(scheme.surfaceContainerHigh, if (topLevel) AppChrome.headerTint else LocalGlassAppearance.current.surfaceAlpha)
    } else Modifier.background(floatingBarColor(style))
    Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.TopCenter) {
        Box(
            dockSpace.fillMaxWidth().shadow(if (modern) 8.dp else 4.dp, dockShape, clip = true)
                .then(if (modern) Modifier else Modifier.border(1.dp, scheme.outlineVariant, dockShape)).pointerInput(Unit) {},
            contentAlignment = Alignment.TopCenter,
        ) {
            Box(Modifier.matchParentSize().then(fill))
            BoxWithConstraints(intake.widthIn(max = 840.dp).fillMaxWidth()) {
                val maxActions = (maxWidth - if (onBackClick == null) 136.dp else 184.dp).coerceAtLeast(48.dp)
                val search: @Composable () -> Unit = {
                    if (searchContent != null || searchAction != null) {
                        val padding = if (modern) Modifier.padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 4.dp)
                        else Modifier.padding(start = 8.dp, end = 8.dp, top = 2.dp, bottom = 8.dp)
                        Box(Modifier.fillMaxWidth().then(padding)) {
                            if (searchContent != null) searchContent() else searchAction?.let { AppBarSearchEntry(it) }
                        }
                    }
                }
                val headline: @Composable () -> Unit = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        val titleStyle = when (style) {
                            AccentBarStyle.MODERN -> lerp(typography.headlineSmall, typography.headlineLarge, expansion)
                            AccentBarStyle.MINIMAL -> typography.titleMedium
                            AccentBarStyle.RETRO -> typography.titleLarge
                        }
                        if (modern && topLevel) {
                            DockText(title, titleStyle, Modifier.weight(1f, fill = false), title = true)
                        } else Text(
                            title, Modifier.weight(1f, fill = false).semantics { heading() }, style = titleStyle,
                            fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis,
                        )
                        if (count != null) {
                            Spacer(Modifier.width(6.dp))
                            CountBadge(count, scheme.surfaceContainerHigh, scheme.onSurfaceVariant, onCountClick)
                        }
                    }
                }
                val back: @Composable () -> Unit = {
                    if (onBackClick != null) FilledTonalIconButton(
                        onClick = onBackClick,
                        shape = if (modern) CookiePlate else CircleShape,
                        colors = IconButtonDefaults.filledTonalIconButtonColors(
                            containerColor = scheme.surfaceContainerHighest, contentColor = scheme.onSurface,
                        ),
                    ) { Icon(navigationIcon, navigationLabel) }
                }
                val buttons: @Composable RowScope.() -> Unit = {
                    if (actions != null) HeaderButtonGroup(Modifier.widthIn(max = maxActions), actions)
                }
                Column(Modifier.fillMaxWidth()) {
                    if (modern) {
                        Spacer(Modifier.height(range * expansion))
                        search()
                        CenterAlignedTopAppBar(
                            title = headline, navigationIcon = back, actions = buttons,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                            windowInsets = WindowInsets(0, 0, 0, 0), expandedHeight = 56.dp,
                            colors = topBarColors(style),
                        )
                    } else {
                        TopAppBar(
                            title = headline, navigationIcon = back, actions = buttons,
                            modifier = Modifier.padding(start = if (onBackClick == null) 12.dp else 2.dp, end = 4.dp),
                            windowInsets = WindowInsets(0, 0, 0, 0), expandedHeight = 56.dp,
                            scrollBehavior = if (searchContent == null) scrollBehavior else null, colors = topBarColors(style),
                        )
                        search()
                    }
                }
            }
        }
    }
}
