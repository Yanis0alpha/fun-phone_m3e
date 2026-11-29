package com.bookverse.contacts.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.bookverse.contacts.core.ui.R
import com.composables.icons.lucide.Lucide
import com.composables.icons.lucide.Smartphone

@Composable
fun PermissionBanner(
    onReviewPhoneStatus: () -> Unit,
    onChooseTools: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    Surface(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
        shape = RoundedCornerShape(24.dp),
        color = expressiveListColor(),
        contentColor = colors.onSurface,
    ) {
        Column(
            modifier = Modifier.heightIn(max = 280.dp).verticalScroll(rememberScrollState()).padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(40.dp).background(colors.secondaryContainer, CookiePlate), contentAlignment = Alignment.Center) {
                    Icon(Lucide.Smartphone, null, tint = colors.onSecondaryContainer, modifier = Modifier.size(22.dp))
                }
                Text(stringResource(R.string.permission_banner_title), style = MaterialTheme.typography.titleMedium)
            }
            Text(stringResource(R.string.permission_banner_description), style = MaterialTheme.typography.bodyMedium)
            Column(verticalArrangement = Arrangement.spacedBy(GroupRowGap)) {
                Button(
                    onClick = onReviewPhoneStatus,
                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                    shape = connectedRowShape(0, 1),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colors.primary,
                        contentColor = colors.onPrimary,
                    ),
                ) { Text(stringResource(R.string.permission_banner_cta)) }
                Button(
                    onClick = onChooseTools,
                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                    shape = connectedRowShape(1, 1),
                    colors = ButtonDefaults.buttonColors(containerColor = colors.surfaceContainerHigh, contentColor = colors.onSurface),
                ) { Text(stringResource(R.string.onboarding_choose_tools)) }
            }
        }
    }
}
