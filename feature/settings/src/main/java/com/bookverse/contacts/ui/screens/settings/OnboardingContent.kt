package com.bookverse.contacts.ui.screens.settings

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.bookverse.contacts.data.model.ToolsOrderConfig
import com.bookverse.contacts.data.model.ToolsPreset
import com.bookverse.contacts.feature.settings.R
import com.bookverse.contacts.ui.components.CookiePlate
import com.bookverse.contacts.ui.components.GroupRowGap
import com.bookverse.contacts.ui.components.connectedRowShape
import com.bookverse.contacts.ui.components.FramedSurface
import com.bookverse.contacts.ui.components.expressiveListColor
import com.composables.icons.lucide.Check
import com.composables.icons.lucide.CodeXml
import com.composables.icons.lucide.Lucide
import com.composables.icons.lucide.Palette
import com.composables.icons.lucide.Phone
import com.composables.icons.lucide.ShieldCheck
import com.bookverse.contacts.core.ui.R as CoreUiR

@Composable
internal fun OnboardingContent(
    step: OnboardingStep,
    setupState: PhoneSetupUiState,
    accentColor: Color,
    onNext: () -> Unit,
    onBack: () -> Unit,
    onRequest: (PhoneStatusRequirement) -> Unit,
    onFinish: () -> Unit,
    toolsOrder: ToolsOrderConfig = ToolsOrderConfig.default(),
    passwordManagerEnabled: Boolean = true,
    onPresetSelected: (ToolsPreset) -> Unit = {},
    onToolHiddenChanged: (String, Boolean) -> Unit = { _, _ -> },
    onToolsMenuHiddenChanged: (Boolean) -> Unit = {},
) {
    val pages = rememberSaveableStateHolder()
    OnboardingScene(
        step = step, onBack = onBack,
        welcome = {
            pages.SaveableStateProvider(OnboardingStep.WELCOME.name) {
                WelcomePage {
                    OptionalToolsSection(
                        toolsOrder, passwordManagerEnabled, accentColor,
                        onPresetSelected, onToolHiddenChanged, onToolsMenuHiddenChanged,
                    )
                }
            }
        },
        peekActions = { stacked ->
            SetupActions(
                primary = stringResource(R.string.onboarding_get_started), onPrimary = onNext,
                secondary = stringResource(R.string.onboarding_not_now), onSecondary = onFinish,
                stacked = stacked, enabled = true, accentColor = accentColor,
            )
        },
        requirements = { stacked, footerLimit ->
            pages.SaveableStateProvider(OnboardingStep.PHONE_SETUP.name) {
                Column(Modifier.fillMaxSize()) {
                    RequirementsList(setupState, Modifier.weight(1f))
                    val next = setupState.phoneStatus.nextRequirement
                    SetupActions(
                        primary = if (next == null) stringResource(R.string.onboarding_enter)
                        else setupActionLabel(next, setupState.outcome(next), setupState.phoneStatus.notificationsRequireSettings),
                        onPrimary = { if (next == null) onFinish() else onRequest(next) },
                        secondary = if (next != null) stringResource(R.string.onboarding_continue_later) else null,
                        onSecondary = onFinish, stacked = stacked, enabled = setupState.requesting == null,
                        accentColor = accentColor, modifier = Modifier.heightIn(max = footerLimit),
                    )
                }
            }
        },
    )
}

@Composable
private fun WelcomePage(tools: @Composable () -> Unit) {
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val introHeight = minOf(maxHeight * 0.52f, 340.dp)
        LazyColumn(
            Modifier.fillMaxSize().testTag("onboarding_body"),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            item("welcome") { WelcomeIntro(Modifier.heightIn(min = introHeight)) }
            item("tools") { tools() }
            item("benefits") {
                Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(GroupRowGap)) {
                    WelcomeBenefit(0, Lucide.ShieldCheck, R.string.onboarding_value_private_title, R.string.onboarding_value_private_body)
                    WelcomeBenefit(1, Lucide.Phone, R.string.onboarding_value_calls_title, R.string.onboarding_value_calls_body)
                    WelcomeBenefit(2, Lucide.Palette, R.string.onboarding_value_personal_title, R.string.onboarding_value_personal_body)
                }
            }
            item("note") {
                Text(
                    stringResource(R.string.onboarding_footer_note), modifier = Modifier.padding(horizontal = 8.dp),
                    style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun WelcomeIntro(modifier: Modifier) {
    val scheme = MaterialTheme.colorScheme
    Column(modifier, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            SetupIcon(Lucide.Phone)
            Column {
                Text(stringResource(CoreUiR.string.app_name), style = MaterialTheme.typography.titleSmall, color = scheme.onSurface)
                Text(stringResource(R.string.onboarding_step_count, 1, 2), style = MaterialTheme.typography.labelMedium, color = scheme.onSurfaceVariant)
            }
        }
        Text(
            stringResource(R.string.onboarding_welcome_title), Modifier.widthIn(max = 360.dp).semantics { heading() },
            style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.SemiBold, color = scheme.primary,
        )
        Text(stringResource(R.string.onboarding_welcome_subtitle), style = MaterialTheme.typography.bodyLarge, color = scheme.onSurfaceVariant)
        Surface(shape = CircleShape, color = scheme.secondaryContainer, contentColor = scheme.onSecondaryContainer) {
            Row(Modifier.padding(horizontal = 12.dp, vertical = 6.dp), horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically) {
                Icon(Lucide.CodeXml, null, Modifier.size(16.dp))
                Text(stringResource(R.string.onboarding_badge_open_source), style = MaterialTheme.typography.labelMedium)
            }
        }
    }
}

@Composable
private fun WelcomeBenefit(index: Int, icon: ImageVector, title: Int, description: Int) {
    FramedSurface(Modifier.fillMaxWidth().semantics(mergeDescendants = true) {}, shape = connectedRowShape(index, 2),
        color = expressiveListColor(), contentColor = MaterialTheme.colorScheme.onSurface) {
        Row(Modifier.padding(12.dp), horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
            SetupIcon(icon)
            Column(Modifier.weight(1f)) {
                Text(stringResource(title), style = MaterialTheme.typography.titleSmall)
                Text(stringResource(description), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
private fun RequirementsList(state: PhoneSetupUiState, modifier: Modifier) {
    val scheme = MaterialTheme.colorScheme
    val entries = PhoneStatusRequirement.entries
    LazyColumn(
        modifier.fillMaxWidth().testTag("onboarding_body"), contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(GroupRowGap),
    ) {
        item("intro") {
            Column(Modifier.fillMaxWidth().padding(bottom = 16.dp), horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(stringResource(R.string.onboarding_step_count, 2, 2), style = MaterialTheme.typography.labelLarge, color = scheme.onSurfaceVariant)
                Text(stringResource(R.string.onboarding_setup_title), Modifier.semantics { heading() },
                    style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.SemiBold, color = scheme.primary, textAlign = TextAlign.Center)
                Text(stringResource(R.string.onboarding_setup_subtitle), style = MaterialTheme.typography.bodyLarge,
                    color = scheme.onSurfaceVariant, textAlign = TextAlign.Center)
                Text(stringResource(R.string.onboarding_requirements_count, entries.count { state.phoneStatus.isGranted(it) }, entries.size),
                    style = MaterialTheme.typography.labelLarge, color = scheme.onSurface, textAlign = TextAlign.Center)
            }
        }
        itemsIndexed(entries, key = { _, item -> item.name }) { index, requirement ->
            val outcome = state.outcome(requirement)
            val active = requirement == state.phoneStatus.nextRequirement
            FramedSurface(
                Modifier.fillMaxWidth().semantics(mergeDescendants = true) {}, shape = connectedRowShape(index, entries.lastIndex),
                selected = active, color = if (active) scheme.primaryContainer else expressiveListColor(),
                contentColor = if (active) scheme.onPrimaryContainer else scheme.onSurface,
                border = if (active) BorderStroke(1.dp, scheme.primary) else null,
            ) {
                Row(Modifier.padding(14.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    SetupIcon(if (outcome == SetupOutcome.GRANTED) Lucide.Check else requirementIcon(requirement))
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(stringResource(requirementTitleRes(requirement)), style = MaterialTheme.typography.titleMedium)
                        Text(stringResource(setupOutcomeRes(outcome)), style = MaterialTheme.typography.labelMedium)
                        if (active) {
                            Text(stringResource(requirementReasonRes(requirement)), style = MaterialTheme.typography.bodyMedium)
                            val help = when (outcome) {
                                SetupOutcome.BLOCKED -> R.string.onboarding_blocked_help
                                SetupOutcome.DENIED -> R.string.onboarding_denied_help
                                SetupOutcome.UNAVAILABLE -> R.string.onboarding_unavailable_help
                                else -> null
                            }
                            if (help != null) Text(stringResource(help), style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
        }
        item("privacy") {
            Row(Modifier.padding(12.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Icon(Lucide.ShieldCheck, null, Modifier.size(20.dp), tint = scheme.primary)
                Text(stringResource(R.string.perm_privacy_note), style = MaterialTheme.typography.bodySmall, color = scheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
internal fun SetupIcon(icon: ImageVector) {
    val scheme = MaterialTheme.colorScheme
    Box(Modifier.size(40.dp).background(scheme.secondaryContainer, CookiePlate), contentAlignment = Alignment.Center) {
        Icon(icon, null, Modifier.size(22.dp), tint = scheme.onSecondaryContainer)
    }
}
