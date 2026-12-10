package com.sipun.netspeedindicator.ui.screens.main.settings

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LockClock
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.sipun.netspeedindicator.R

@Composable
internal fun DisplaySettingsSection(
    uiState: SettingsUiState,
    onEvent: (SettingsUiEvent) -> Unit
) {
    SettingsSection(title = stringResource(R.string.display)) {
        SettingsItem(
            Icons.Default.LockClock,
            MaterialTheme.colorScheme.primary,
            stringResource(R.string.lock_screen_notification),
            stringResource(R.string.show_speed_on_lockscreen)
        ) {
            CustomSwitch(uiState.lockScreenNotification) {
                onEvent(SettingsUiEvent.OnLockScreenNotificationChanged(it))
            }
        }
        SettingsDivider()
        SettingsItem(
            Icons.Default.NotificationsActive,
            MaterialTheme.colorScheme.primary,
            stringResource(R.string.notification_bar),
            stringResource(R.string.persistent_speed_monitor)
        ) {
            CustomSwitch(uiState.showUploadSpeed) {
                onEvent(SettingsUiEvent.OnNotificationBarChanged(it))
            }
        }
    }
}
