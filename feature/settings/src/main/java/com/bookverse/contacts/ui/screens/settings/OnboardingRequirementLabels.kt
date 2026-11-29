package com.bookverse.contacts.ui.screens.settings

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import com.bookverse.contacts.feature.settings.R
import com.composables.icons.lucide.AlarmClock
import com.composables.icons.lucide.Bell
import com.composables.icons.lucide.History
import com.composables.icons.lucide.Lucide
import com.composables.icons.lucide.Phone
import com.composables.icons.lucide.Smartphone
import com.composables.icons.lucide.Users
import com.bookverse.contacts.core.ui.R as CoreUiR

internal fun requirementTitleRes(requirement: PhoneStatusRequirement): Int = when (requirement) {
    PhoneStatusRequirement.DEFAULT_DIALER -> R.string.onboarding_requirement_default
    PhoneStatusRequirement.NOTIFICATIONS -> R.string.call_notifications
    PhoneStatusRequirement.CONTACTS -> CoreUiR.string.tab_contacts
    PhoneStatusRequirement.CALL_LOG -> R.string.call_log
    PhoneStatusRequirement.PHONE_STATE -> R.string.phone_state
    PhoneStatusRequirement.CALL_PHONE -> R.string.calls
    PhoneStatusRequirement.EXACT_ALARMS -> R.string.onboarding_requirement_exact_alarms
}

internal fun requirementReasonRes(requirement: PhoneStatusRequirement): Int = when (requirement) {
    PhoneStatusRequirement.DEFAULT_DIALER -> R.string.onboarding_reason_default
    PhoneStatusRequirement.NOTIFICATIONS -> R.string.onboarding_reason_notifications
    PhoneStatusRequirement.CONTACTS -> R.string.onboarding_reason_contacts
    PhoneStatusRequirement.CALL_LOG -> R.string.onboarding_reason_history
    PhoneStatusRequirement.PHONE_STATE -> R.string.onboarding_reason_phone_state
    PhoneStatusRequirement.CALL_PHONE -> R.string.onboarding_reason_calls
    PhoneStatusRequirement.EXACT_ALARMS -> R.string.onboarding_reason_exact_alarms
}

internal fun requirementIcon(requirement: PhoneStatusRequirement): ImageVector = when (requirement) {
    PhoneStatusRequirement.DEFAULT_DIALER -> Lucide.Smartphone
    PhoneStatusRequirement.NOTIFICATIONS -> Lucide.Bell
    PhoneStatusRequirement.CONTACTS -> Lucide.Users
    PhoneStatusRequirement.CALL_LOG -> Lucide.History
    PhoneStatusRequirement.PHONE_STATE -> Lucide.Smartphone
    PhoneStatusRequirement.CALL_PHONE -> Lucide.Phone
    PhoneStatusRequirement.EXACT_ALARMS -> Lucide.AlarmClock
}

internal fun setupOutcomeRes(outcome: SetupOutcome): Int = when (outcome) {
    SetupOutcome.GRANTED -> R.string.onboarding_status_ready
    SetupOutcome.PENDING -> R.string.onboarding_status_pending
    SetupOutcome.DENIED -> R.string.onboarding_status_denied
    SetupOutcome.BLOCKED -> R.string.onboarding_status_blocked
    SetupOutcome.UNAVAILABLE -> R.string.onboarding_status_unavailable
}

@Composable
internal fun setupActionLabel(
    requirement: PhoneStatusRequirement,
    outcome: SetupOutcome,
    notificationsRequireSettings: Boolean = false,
): String = stringResource(
    when {
        outcome == SetupOutcome.BLOCKED || (requirement == PhoneStatusRequirement.NOTIFICATIONS && notificationsRequireSettings) -> CoreUiR.string.open_settings
        outcome == SetupOutcome.UNAVAILABLE || outcome == SetupOutcome.DENIED -> R.string.onboarding_retry
        else -> when (requirement) {
            PhoneStatusRequirement.DEFAULT_DIALER -> R.string.onboarding_allow_default
            PhoneStatusRequirement.NOTIFICATIONS -> R.string.onboarding_allow_notifications
            PhoneStatusRequirement.CONTACTS -> R.string.onboarding_allow_contacts
            PhoneStatusRequirement.CALL_LOG -> R.string.onboarding_allow_history
            PhoneStatusRequirement.PHONE_STATE -> R.string.onboarding_allow_phone_state
            PhoneStatusRequirement.CALL_PHONE -> R.string.onboarding_allow_calls
            PhoneStatusRequirement.EXACT_ALARMS -> R.string.onboarding_allow_exact_alarms
        }
    },
)
