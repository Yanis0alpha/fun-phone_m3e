package com.bookverse.contacts.ui.screens.settings

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.dp
import com.bookverse.contacts.feature.settings.R
import com.bookverse.contacts.ui.components.AppScreenScaffold
import com.bookverse.contacts.ui.components.GroupRowGap
import com.bookverse.contacts.ui.components.SecondaryTopBar
import com.bookverse.contacts.ui.components.connectedRowShape
import com.bookverse.contacts.ui.components.expressiveListColor
import com.bookverse.contacts.ui.components.rememberAppBarScrollBehavior
import com.composables.icons.lucide.Check
import com.composables.icons.lucide.Lucide
import com.composables.icons.lucide.Minus
import com.composables.icons.lucide.ShieldCheck
import com.composables.icons.lucide.Smartphone

@Composable
fun PhoneStatusScreen(onBackClick: () -> Unit) {
    val setup = rememberPhoneSetupActions()
    val context = LocalContext.current
    val requestScreening = rememberCallScreeningRoleRequest(onResult = { setup.controller.refresh(readPhoneStatus(context)) })
    BackHandler(onBack = onBackClick)
    PhoneStatusContent(setup.controller.uiState, onBackClick, setup.request, requestScreening)
}

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
internal fun PhoneStatusContent(
    state: PhoneSetupUiState,
    onBack: () -> Unit,
    onRequest: (PhoneStatusRequirement) -> Unit,
    onScreening: () -> Unit,
) {
    val status = state.phoneStatus
    val next = status.nextRequirement
    val scroll = rememberAppBarScrollBehavior()
    AppScreenScaffold(
        modifier = Modifier.fillMaxSize().nestedScroll(scroll.nestedScrollConnection),
        topBar = {
            SecondaryTopBar(title = stringResource(R.string.phone_status_title), onBackClick = onBack, expandable = true, scrollBehavior = scroll)
        },
        backgroundPatternKey = "phone-status",
    ) { inner ->
        LazyColumn(
            Modifier.fillMaxSize().padding(inner).testTag("phone_status_list"), contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(GroupRowGap),
        ) {
            item("summary") {
                StatusTile(0, Lucide.Smartphone, stringResource(R.string.status_resume)) {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        PhoneStatusRequirement.entries.forEach { requirement ->
                            StatusBadge(stringResource(requirementTitleRes(requirement)), status.isGranted(requirement))
                        }
                        StatusBadge(stringResource(R.string.call_screening_title), status.hasCallScreening)
                    }
                }
            }
            item("next") {
                StatusTile(1, if (next == null) Lucide.Check else requirementIcon(next),
                    stringResource(if (next == null) R.string.phone_status_ready_title else requirementTitleRes(next))) {
                    Text(stringResource(if (next == null) R.string.phone_status_ready_description else recoveryReason(next)))
                    CurrentStatus(stringResource(if (next == null) R.string.phone_status_state_ready else setupOutcomeRes(state.outcome(next))))
                    if (next != null) Button(onClick = { onRequest(next) }, enabled = state.requesting == null, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) {
                        Text(setupActionLabel(next, state.outcome(next), status.notificationsRequireSettings))
                    }
                }
            }
            item("screening") {
                StatusTile(2, Lucide.ShieldCheck, stringResource(R.string.call_screening_title)) {
                    Text(stringResource(when {
                        status.hasCallScreening -> R.string.call_screening_active_description
                        status.canRequestCallScreening -> R.string.call_screening_inactive_description
                        else -> R.string.call_screening_unavailable_description
                    }))
                    CurrentStatus(stringResource(if (status.hasCallScreening) R.string.call_screening_active else R.string.call_screening_inactive))
                    if (!status.hasCallScreening && status.canRequestCallScreening) {
                        Button(onClick = onScreening, enabled = state.requesting == null, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) {
                            Text(stringResource(R.string.call_screening_enable_action))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StatusTile(index: Int, icon: ImageVector, title: String, content: @Composable () -> Unit) {
    Surface(Modifier.fillMaxWidth(), shape = connectedRowShape(index, 2), color = expressiveListColor(), contentColor = MaterialTheme.colorScheme.onSurface) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                SetupIcon(icon)
                Text(title, Modifier.semantics { heading() }, style = MaterialTheme.typography.titleMedium)
            }
            content()
        }
    }
}

@Composable
private fun CurrentStatus(label: String) {
    Text(stringResource(R.string.phone_status_current_state, label), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
}

/** A readable status, not a disabled button advertising a nonexistent action. */
@Composable
private fun StatusBadge(label: String, ready: Boolean) {
    val scheme = MaterialTheme.colorScheme
    val description = stringResource(if (ready) R.string.onboarding_status_ready else R.string.onboarding_status_pending)
    Surface(
        modifier = Modifier.semantics(mergeDescendants = true) { stateDescription = description }, shape = CircleShape,
        color = if (ready) scheme.secondaryContainer else scheme.surfaceContainerHigh,
        contentColor = if (ready) scheme.onSecondaryContainer else scheme.onSurfaceVariant,
    ) {
        Row(Modifier.padding(horizontal = 10.dp, vertical = 6.dp), horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(if (ready) Lucide.Check else Lucide.Minus, null, Modifier.size(16.dp))
            Text(label, style = MaterialTheme.typography.labelMedium)
        }
    }
}

private fun recoveryReason(requirement: PhoneStatusRequirement): Int = when (requirement) {
    PhoneStatusRequirement.DEFAULT_DIALER -> R.string.phone_status_reason_default_dialer
    PhoneStatusRequirement.NOTIFICATIONS -> R.string.phone_status_reason_notifications
    PhoneStatusRequirement.CONTACTS -> R.string.phone_status_reason_contacts
    PhoneStatusRequirement.CALL_LOG -> R.string.phone_status_reason_call_log
    PhoneStatusRequirement.PHONE_STATE -> R.string.phone_status_reason_phone_state
    PhoneStatusRequirement.CALL_PHONE -> R.string.phone_status_reason_call_phone
    PhoneStatusRequirement.EXACT_ALARMS -> R.string.phone_status_reason_exact_alarms
}
