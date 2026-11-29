package com.bookverse.contacts.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.border
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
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
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.lerp
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.bookverse.contacts.core.ui.R
import com.bookverse.contacts.settings.AnimationSpeed.Companion.LocalAnimationSpeed
import com.bookverse.contacts.ui.theme.AccentBarStyle
import com.bookverse.contacts.ui.theme.LocalAppChromeStyle
import com.composables.icons.lucide.ArrowLeft
import com.composables.icons.lucide.Lucide

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun FloatingTopBar(
    title: String,
    scrollBehavior: TopAppBarScrollBehavior?,
    expandable: Boolean,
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
        animationSpec = tween(LocalAnimationSpeed.current.durationMs.coerceAtMost(250)),
        label = "Search header expansion",
    )
    val expansion = if (canExpand) (1f - (scrollBehavior?.state?.collapsedFraction ?: 1f)) * searchTransition else 0f
    val scheme = MaterialTheme.colorScheme
    val container = floatingBarColor(style)
    val typography = MaterialTheme.typography
    BoxWithConstraints(
        Modifier.fillMaxWidth().windowInsetsPadding(TopAppBarDefaults.windowInsets)
            .padding(horizontal = 12.dp, vertical = 6.dp),
        contentAlignment = Alignment.TopCenter,
    ) {
        val width = minOf(maxWidth, 840.dp)
        val maxActions = (width - if (onBackClick == null) 136.dp else 184.dp).coerceAtLeast(48.dp)
        Column(Modifier.width(width)) {
            Spacer(Modifier.height(range * expansion))
            val frame = MaterialTheme.shapes.large
            Box(Modifier.fillMaxWidth().shadow(4.dp, frame, clip = true).border(1.dp, scheme.outlineVariant, frame)) {
                val fill = if (modern && LocalBackdropAllowed.current) {
                    Modifier.appBackdropSurface(color = container)
                } else {
                    Modifier.background(container)
                }
                Box(Modifier.matchParentSize().then(fill))
                Column {
                    TopAppBar(
                        modifier = Modifier.padding(start = if (onBackClick == null) 12.dp else 2.dp, end = 4.dp),
                        windowInsets = WindowInsets(0, 0, 0, 0),
                        expandedHeight = 56.dp,
                        scrollBehavior = if (modern || searchContent != null) null else scrollBehavior,
                        colors = topBarColors(style),
                        navigationIcon = {
                            if (onBackClick != null) FilledTonalIconButton(
                                onClick = onBackClick,
                                colors = IconButtonDefaults.filledTonalIconButtonColors(
                                    containerColor = scheme.surfaceContainerHighest, contentColor = scheme.onSurface,
                                ),
                            ) { Icon(navigationIcon, navigationLabel) }
                        },
                        title = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    title, Modifier.weight(1f, fill = false).semantics { heading() },
                                    style = if (style == AccentBarStyle.MINIMAL) {
                                        typography.titleMedium
                                    } else {
                                        lerp(typography.titleLarge, typography.headlineLarge, expansion)
                                    },
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1, overflow = TextOverflow.Ellipsis,
                                )
                                if (count != null) {
                                    Spacer(Modifier.width(6.dp))
                                    CountBadge(count, scheme.surfaceContainerHigh, scheme.onSurfaceVariant, onCountClick)
                                }
                            }
                        },
                        actions = {
                            if (actions != null) HeaderButtonGroup(Modifier.widthIn(max = maxActions), actions)
                        },
                    )
                    if (searchContent != null || searchAction != null) {
                        Box(Modifier.fillMaxWidth().padding(start = 8.dp, end = 8.dp, top = 2.dp, bottom = 8.dp)) {
                            if (searchContent != null) searchContent() else searchAction?.let { AppBarSearchEntry(it) }
                        }
                    }
                }
            }
        }
    }
}
