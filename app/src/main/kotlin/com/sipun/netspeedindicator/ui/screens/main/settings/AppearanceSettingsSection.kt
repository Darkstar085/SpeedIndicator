package com.sipun.netspeedindicator.ui.screens.main.settings

import android.os.Build
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FormatPaint
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import com.sipun.netspeedindicator.R

@Composable
internal fun AppearanceSettingsSection(
    uiState: SettingsUiState,
    darkThemeEnabled: Boolean,
    onShowThemeDialog: () -> Unit,
    onEvent: (SettingsUiEvent) -> Unit
) {
    SettingsSection(title = stringResource(R.string.appearance)) {
        SettingsItem(
            Icons.Default.Palette,
            MaterialTheme.colorScheme.primary,
            stringResource(R.string.app_theme),
            stringResource(R.string.theme_options_desc),
            onShowThemeDialog
        ) {
            TrailingValue(
                stringResource(
                    when {
                        uiState.pureBlackTheme && darkThemeEnabled -> R.string.pure_black_theme
                        uiState.appTheme == 1 -> R.string.light
                        uiState.appTheme == 2 -> R.string.dark
                        else -> R.string.system
                    }
                ),
                true
            )
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            SettingsDivider()
            SettingsItem(
                Icons.Default.FormatPaint,
                MaterialTheme.colorScheme.primary,
                stringResource(R.string.dynamic_color),
                stringResource(R.string.dynamic_color_desc)
            ) {
                CustomSwitch(uiState.dynamicColor) {
                    onEvent(SettingsUiEvent.OnDynamicColorChanged(it))
                }
            }
        }
        if (!uiState.dynamicColor || Build.VERSION.SDK_INT < Build.VERSION_CODES.S) {
            SettingsDivider()
            CustomColorSelector(
                color = Color(uiState.customColor),
                style = uiState.accentStyle,
                gradient = uiState.accentGradient,
                customGradientStart = uiState.customGradientStart,
                customGradientEnd = uiState.customGradientEnd,
                onColorChange = { onEvent(SettingsUiEvent.OnCustomColorChanged(it)) },
                onStyleChange = { onEvent(SettingsUiEvent.OnAccentStyleChanged(it)) },
                onGradientChange = { onEvent(SettingsUiEvent.OnAccentGradientChanged(it)) },
                onCustomGradientChange = { start, end ->
                    onEvent(SettingsUiEvent.OnCustomGradientChanged(start, end))
                }
            )
        }
    }
}
