package com.sipun.netspeedindicator.ui.screens.main.settings

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.PowerManager
import android.provider.Settings
import androidx.core.net.toUri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sipun.netspeedindicator.core.util.AutoStartPermissionUtils
import com.sipun.netspeedindicator.core.util.PermissionUtils
import com.sipun.netspeedindicator.data.preferences.AccentGradient
import com.sipun.netspeedindicator.data.preferences.AccentStyle
import com.sipun.netspeedindicator.data.preferences.PreferenceManager
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val preferenceManager: PreferenceManager
) : ViewModel() {
    private val _hasNotificationPermission = MutableStateFlow(true)
    private val _hasUsagePermission = MutableStateFlow(false)
    private val _canInstallUnknownApps = MutableStateFlow(false)
    private val _isBatteryOptimizationDisabled = MutableStateFlow(false)
    private val _isAutoStartAvailable = MutableStateFlow(false)

    val uiState: StateFlow<SettingsUiState> = combine(
        preferenceManager.appTheme,
        preferenceManager.dynamicColor,
        preferenceManager.customColor,
        preferenceManager.pureBlackTheme,
        preferenceManager.lockScreenNotification
    ) { appTheme, dynamicColor, customColor, pureBlackTheme, lockScreenNotification ->
        SettingsUiState(
            appTheme = appTheme,
            dynamicColor = dynamicColor,
            customColor = customColor,
            pureBlackTheme = pureBlackTheme,
            lockScreenNotification = lockScreenNotification
        )
    }.combine(preferenceManager.accentStyle) { state, accentStyle ->
        state.copy(accentStyle = accentStyle)
    }.combine(preferenceManager.accentGradient) { state, accentGradient ->
        state.copy(accentGradient = accentGradient)
    }.combine(preferenceManager.customGradientStart) { state, start ->
        state.copy(customGradientStart = start)
    }.combine(preferenceManager.customGradientEnd) { state, end ->
        state.copy(customGradientEnd = end)
    }.combine(preferenceManager.liquidGlassEnabled) { state, enabled ->
        state.copy(liquidGlassEnabled = enabled)
    }.combine(preferenceManager.glassTint) { state, tint ->
        state.copy(glassTint = tint)
    }.combine(preferenceManager.showUploadSpeed) { state, showUploadSpeed ->
        state.copy(showUploadSpeed = showUploadSpeed)
    }.combine(_hasNotificationPermission) { state, hasNotificationPermission ->
        state.copy(hasNotificationPermission = hasNotificationPermission)
    }.combine(_hasUsagePermission) { state, hasUsagePermission ->
        state.copy(hasUsagePermission = hasUsagePermission)
    }.combine(_canInstallUnknownApps) { state, canInstallUnknownApps ->
        state.copy(canInstallUnknownApps = canInstallUnknownApps)
    }.combine(_isBatteryOptimizationDisabled) { state, isDisabled ->
        state.copy(isBatteryOptimizationDisabled = isDisabled)
    }.combine(_isAutoStartAvailable) { state, isAvailable ->
        state.copy(isAutoStartAvailable = isAvailable)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), SettingsUiState())

    init {
        checkPermissions()
    }

    fun onEvent(event: SettingsUiEvent) {
        when (event) {
            SettingsUiEvent.OnResume -> checkPermissions()
            is SettingsUiEvent.OnThemeSelected -> {
                viewModelScope.launch {
                    preferenceManager.setAppTheme(if (event.theme == 3) 2 else event.theme)
                    preferenceManager.setPureBlackTheme(event.theme == 3)
                }
            }

            is SettingsUiEvent.OnCustomColorChanged -> viewModelScope.launch {
                preferenceManager.setCustomColor(event.color)
            }

            is SettingsUiEvent.OnAccentStyleChanged -> viewModelScope.launch {
                preferenceManager.setAccentStyle(event.style)
            }

            is SettingsUiEvent.OnAccentGradientChanged -> viewModelScope.launch {
                preferenceManager.setAccentGradient(event.gradient)
            }

            is SettingsUiEvent.OnCustomGradientChanged -> viewModelScope.launch {
                preferenceManager.setCustomGradientColors(event.start, event.end)
            }

            is SettingsUiEvent.OnLiquidGlassChanged -> viewModelScope.launch {
                preferenceManager.setLiquidGlassEnabled(event.enabled)
            }

            is SettingsUiEvent.OnGlassTintChanged -> viewModelScope.launch {
                preferenceManager.setGlassTint(event.tint)
            }

            is SettingsUiEvent.OnDynamicColorChanged -> viewModelScope.launch {
                preferenceManager.setDynamicColor(event.enabled)
            }

            is SettingsUiEvent.OnPureBlackThemeChanged -> viewModelScope.launch {
                preferenceManager.setPureBlackTheme(
                    event.enabled
                )
            }

            is SettingsUiEvent.OnLockScreenNotificationChanged -> viewModelScope.launch {
                preferenceManager.setLockScreenNotification(
                    event.enabled
                )
            }

            is SettingsUiEvent.OnNotificationBarChanged -> viewModelScope.launch {
                preferenceManager.setShowUploadSpeed(
                    event.enabled
                )
            }

            SettingsUiEvent.OnRequestNotificationPermission -> PermissionUtils.openNotificationSettings(
                context
            )

            SettingsUiEvent.OnRequestUsagePermission -> PermissionUtils.openUsageAccessSettings(
                context
            )

            SettingsUiEvent.OnRequestInstallUnknownApps -> requestInstallUnknownApps()
            SettingsUiEvent.OnRequestBatteryOptimization -> requestDisableBatteryOptimization()
            SettingsUiEvent.OnRequestAutoStart -> AutoStartPermissionUtils.requestAutoStartPermission(
                context
            )
        }
    }

    private fun checkPermissions() {
        _hasNotificationPermission.value = PermissionUtils.hasNotificationPermission(context)
        _hasUsagePermission.value = PermissionUtils.hasUsageStatsPermission(context)
        _canInstallUnknownApps.value = context.packageManager.canRequestPackageInstalls()
        _isBatteryOptimizationDisabled.value = checkBatteryOptimization()
        _isAutoStartAvailable.value =
            AutoStartPermissionUtils.isAutoStartPermissionAvailable(context)
    }

    private fun checkBatteryOptimization(): Boolean {
        val powerManager = context.getSystemService(Context.POWER_SERVICE) as PowerManager
        return powerManager.isIgnoringBatteryOptimizations(context.packageName)
    }

    private fun requestInstallUnknownApps() {
        try {
            val intent = Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES).apply {
                data = "package:${context.packageName}".toUri()
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
            }
            context.startActivity(intent)
        } catch (_: Exception) {
            context.startActivity(Intent(Settings.ACTION_SECURITY_SETTINGS).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
            })
        }
    }

    @SuppressLint("BatteryLife")
    private fun requestDisableBatteryOptimization() {
        try {
            val intent = Intent().apply {
                action = Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS
                data = "package:${context.packageName}".toUri()
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
            }
            context.startActivity(intent)
        } catch (e: Exception) {
            val intent = Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
            }
            context.startActivity(intent)
        }
    }
}
