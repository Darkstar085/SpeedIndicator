package com.sipun.netspeedindicator.ui.screens.main.settings

import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BatteryChargingFull
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.DataUsage
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.RocketLaunch
import androidx.compose.material.icons.filled.Security
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.sipun.netspeedindicator.R
import com.sipun.netspeedindicator.core.util.PermissionUtils

@Composable
internal fun PermissionsSettingsSection(
    uiState: SettingsUiState,
    onShowRestrictedDialog: () -> Unit,
    onEvent: (SettingsUiEvent) -> Unit
) {
    val context = LocalContext.current
    SettingsSection(title = stringResource(R.string.system)) {
        SettingsItem(
            Icons.Default.Notifications,
            MaterialTheme.colorScheme.primary,
            stringResource(R.string.notifications),
            stringResource(R.string.notifications_permission_desc),
            { onEvent(SettingsUiEvent.OnRequestNotificationPermission) }
        ) {
            StatusChip(
                text = stringResource(if (uiState.hasNotificationPermission) R.string.allowed else R.string.not_allowed),
                positive = uiState.hasNotificationPermission
            )
        }
        SettingsDivider()
        SettingsItem(
            Icons.Default.DataUsage,
            MaterialTheme.colorScheme.primary,
            stringResource(R.string.usage_access),
            stringResource(R.string.required_for_data_tracking),
            {
                if (!uiState.hasUsagePermission && PermissionUtils.isLikelyRestrictedSideload(context)) {
                    onShowRestrictedDialog()
                } else {
                    onEvent(SettingsUiEvent.OnRequestUsagePermission)
                }
            }
        ) {
            StatusChip(
                text = stringResource(if (uiState.hasUsagePermission) R.string.granted else R.string.not_granted),
                positive = uiState.hasUsagePermission
            )
        }
        SettingsDivider()
        SettingsItem(
            Icons.Default.Security,
            MaterialTheme.colorScheme.primary,
            stringResource(R.string.install_unknown_apps),
            stringResource(R.string.allow_install_unknown_apps),
            { onEvent(SettingsUiEvent.OnRequestInstallUnknownApps) }
        ) {
            StatusChip(
                text = stringResource(if (uiState.canInstallUnknownApps) R.string.allowed else R.string.not_allowed),
                positive = uiState.canInstallUnknownApps
            )
        }
        SettingsDivider()
        SettingsItem(
            Icons.Default.BatteryChargingFull,
            MaterialTheme.colorScheme.primary,
            stringResource(R.string.battery_optimization),
            stringResource(R.string.disable_for_accurate_monitoring),
            { onEvent(SettingsUiEvent.OnRequestBatteryOptimization) }
        ) {
            CustomSwitch(uiState.isBatteryOptimizationDisabled) {
                onEvent(SettingsUiEvent.OnRequestBatteryOptimization)
            }
        }
        if (uiState.isAutoStartAvailable) {
            SettingsDivider()
            SettingsItem(
                Icons.Default.RocketLaunch,
                MaterialTheme.colorScheme.primary,
                stringResource(R.string.auto_start),
                stringResource(R.string.launch_on_device_boot),
                { onEvent(SettingsUiEvent.OnRequestAutoStart) }
            ) {
                Icon(
                    Icons.Default.ChevronRight,
                    null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(19.dp)
                )
            }
        }
    }
}
