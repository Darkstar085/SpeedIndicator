package com.sipun.netspeedindicator.ui.screens.main.settings

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.graphics.drawable.toBitmap
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import com.sipun.netspeedindicator.R
import com.sipun.netspeedindicator.core.update.AppUpdate
import com.sipun.netspeedindicator.core.update.UpdateManager
import com.sipun.netspeedindicator.core.util.PermissionUtils
import com.sipun.netspeedindicator.ui.components.AppCard
import com.sipun.netspeedindicator.ui.components.AppTopBar
import com.sipun.netspeedindicator.ui.components.UpdateFlowDialog
import com.sipun.netspeedindicator.ui.components.UsageAccessRestrictedDialog
import com.sipun.netspeedindicator.ui.theme.AppDialogTheme
import com.sipun.netspeedindicator.ui.theme.dimens
import com.sipun.netspeedindicator.ui.util.AutoHideBottomBarEffect
import com.sipun.netspeedindicator.ui.util.LocalBottomBarVisible
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private enum class SettingsCategory {
    APPEARANCE,
    DISPLAY,
    PERMISSIONS,
    ABOUT,
}

@Composable
fun SettingsScreen(viewModel: SettingsViewModel = hiltViewModel()) {
    val uiState by viewModel.uiState.collectAsState()
    val lifecycleOwner = LocalLifecycleOwner.current
    LaunchedEffect(lifecycleOwner) {
        lifecycleOwner.lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) {
            viewModel.onEvent(SettingsUiEvent.OnResume)
        }
    }
    SettingsScreenContent(uiState = uiState, onEvent = viewModel::onEvent)
}

@Composable
private fun SettingsScreenContent(
    uiState: SettingsUiState,
    onEvent: (SettingsUiEvent) -> Unit = {}
) {
    val systemDarkTheme = isSystemInDarkTheme()
    val darkThemeEnabled = uiState.appTheme == 2 || (uiState.appTheme == 0 && systemDarkTheme)
    var showThemeDialog by remember { mutableStateOf(false) }
    var showSupportSheet by remember { mutableStateOf(false) }
    var manualUpdate by remember { mutableStateOf<AppUpdate?>(null) }
    var showNoUpdateDialog by remember { mutableStateOf(false) }
    var showRestrictedDialog by remember { mutableStateOf(false) }
    var selectedCategoryName by rememberSaveable { mutableStateOf<String?>(null) }
    val selectedCategory = selectedCategoryName?.let { name ->
        SettingsCategory.entries.firstOrNull { it.name == name }
    }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val versionName = remember {
        context.packageManager.getPackageInfo(
            context.packageName,
            0
        ).versionName.orEmpty()
    }
    val appIcon = remember {
        context.packageManager.getApplicationIcon(context.applicationInfo).toBitmap()
            .asImageBitmap()
    }

    BackHandler(enabled = selectedCategory != null) {
        selectedCategoryName = null
    }

    val bottomBarVisible = LocalBottomBarVisible.current
    LaunchedEffect(selectedCategory) {
        bottomBarVisible.value = selectedCategory == null
    }
    DisposableEffect(Unit) {
        onDispose { bottomBarVisible.value = true }
    }

    val topTitle = when (selectedCategory) {
        null -> stringResource(R.string.settings)
        SettingsCategory.APPEARANCE -> stringResource(R.string.appearance)
        SettingsCategory.DISPLAY -> stringResource(R.string.display)
        SettingsCategory.PERMISSIONS -> stringResource(R.string.system)
        SettingsCategory.ABOUT -> stringResource(R.string.about)
    }
    val topSubtitle = if (selectedCategory == null) {
        stringResource(R.string.preferences_and_customization)
    } else {
        ""
    }

    Scaffold(
        contentWindowInsets = WindowInsets(0),
        topBar = {
            AppTopBar(
                title = topTitle,
                subTitle = topSubtitle,
                showTrailingIcon = false,
                onBackClick = selectedCategory?.let { { selectedCategoryName = null } }
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { paddingValues ->
        val navBarBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
        AnimatedContent(
            targetState = selectedCategory,
            transitionSpec = {
                if (targetState != null) {
                    (fadeIn() + slideInHorizontally { it / 6 }) togetherWith
                        (fadeOut() + slideOutHorizontally { -it / 6 })
                } else {
                    (fadeIn() + slideInHorizontally { -it / 6 }) togetherWith
                        (fadeOut() + slideOutHorizontally { it / 6 })
                }
            },
            label = "settings_category",
            modifier = Modifier
                .fillMaxSize()
                .padding(top = paddingValues.calculateTopPadding())
        ) { category ->
            val scrollState = rememberScrollState()
            if (category == null) {
                AutoHideBottomBarEffect(scrollState)
            }
            Column(
                Modifier
                    .fillMaxSize()
                    .verticalScroll(scrollState)
                    .padding(horizontal = dimens.horizontalPadding)
                    .padding(bottom = dimens.verticalPadding + navBarBottom),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                when (category) {
                    null -> {
                        AppCard(Modifier.fillMaxWidth()) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 8.dp)
                            ) {
                                SettingsHubRow(
                                    icon = Icons.Default.Palette,
                                    title = stringResource(R.string.appearance),
                                    subtitle = stringResource(R.string.settings_hub_appearance_desc),
                                    onClick = { selectedCategoryName = SettingsCategory.APPEARANCE.name }
                                )
                                SettingsHubRow(
                                    icon = Icons.Default.NotificationsActive,
                                    title = stringResource(R.string.display),
                                    subtitle = stringResource(R.string.settings_hub_display_desc),
                                    onClick = { selectedCategoryName = SettingsCategory.DISPLAY.name }
                                )
                                SettingsHubRow(
                                    icon = Icons.Default.VerifiedUser,
                                    title = stringResource(R.string.system),
                                    subtitle = stringResource(R.string.settings_hub_system_desc),
                                    onClick = { selectedCategoryName = SettingsCategory.PERMISSIONS.name }
                                )
                                SettingsHubRow(
                                    icon = Icons.Default.Info,
                                    title = stringResource(R.string.about),
                                    subtitle = stringResource(R.string.settings_hub_about_desc),
                                    onClick = { selectedCategoryName = SettingsCategory.ABOUT.name }
                                )
                            }
                        }
                    }

                    SettingsCategory.APPEARANCE -> AppearanceSettingsSection(
                        uiState = uiState,
                        darkThemeEnabled = darkThemeEnabled,
                        onShowThemeDialog = { showThemeDialog = true },
                        onEvent = onEvent
                    )

                    SettingsCategory.DISPLAY -> DisplaySettingsSection(
                        uiState = uiState,
                        onEvent = onEvent
                    )

                    SettingsCategory.PERMISSIONS -> PermissionsSettingsSection(
                        uiState = uiState,
                        onShowRestrictedDialog = { showRestrictedDialog = true },
                        onEvent = onEvent
                    )

                    SettingsCategory.ABOUT -> AboutSettingsSection(
                        appIcon = appIcon,
                        versionName = versionName,
                        onCheckUpdates = {
                            scope.launch {
                                val update = withContext(Dispatchers.IO) {
                                    UpdateManager.findLatestUpdate(context)
                                }
                                if (update != null) {
                                    UpdateManager.savePendingUpdate(context, update)
                                    manualUpdate = update
                                } else {
                                    showNoUpdateDialog = true
                                }
                            }
                        },
                        onShowSupport = { showSupportSheet = true }
                    )
                }
            }
        }

        if (showThemeDialog) {
            val selectedThemeIndex = if (uiState.pureBlackTheme && uiState.appTheme == 2) 3 else uiState.appTheme
            val themeOptions = listOf(
                Triple(0, stringResource(R.string.system), stringResource(R.string.theme_system_desc)),
                Triple(1, stringResource(R.string.light), stringResource(R.string.theme_light_desc)),
                Triple(2, stringResource(R.string.dark), stringResource(R.string.theme_dark_desc)),
                Triple(3, stringResource(R.string.pure_black_theme), stringResource(R.string.theme_pure_black_desc))
            )
            AppDialogTheme {
                AlertDialog(
                    onDismissRequest = { showThemeDialog = false },
                    title = { Text(stringResource(R.string.choose_app_theme), fontWeight = FontWeight.Bold) },
                    text = {
                        Column {
                            themeOptions.forEach { (value, label, desc) ->
                                Row(
                                    Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            onEvent(SettingsUiEvent.OnThemeSelected(value))
                                            showThemeDialog = false
                                        }
                                        .padding(vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    RadioButton(
                                        selected = selectedThemeIndex == value,
                                        onClick = {
                                            onEvent(SettingsUiEvent.OnThemeSelected(value))
                                            showThemeDialog = false
                                        }
                                    )
                                    Column(
                                        Modifier
                                            .padding(start = 12.dp)
                                            .weight(1f)
                                    ) {
                                        Text(
                                            text = label,
                                            fontWeight = FontWeight.Medium,
                                            fontSize = 16.sp,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = desc,
                                            fontSize = 13.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    },
                    confirmButton = {
                        TextButton(onClick = { showThemeDialog = false }) {
                            Text(stringResource(R.string.cancel))
                        }
                    },
                    shape = RoundedCornerShape(24.dp)
                )
            }
        }

        if (showSupportSheet) {
            SupportBottomSheet(onDismiss = { showSupportSheet = false })
        }

        if (showNoUpdateDialog) {
            AlertDialog(
                onDismissRequest = { showNoUpdateDialog = false },
                icon = {
                    Icon(
                        Icons.Default.CheckCircle,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(40.dp)
                    )
                },
                title = {
                    Text(
                        text = stringResource(R.string.no_update_available_title),
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                },
                text = {
                    Text(
                        text = stringResource(R.string.no_update_available_message, versionName),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 14.sp,
                        textAlign = TextAlign.Center
                    )
                },
                confirmButton = {
                    Button(
                        onClick = { showNoUpdateDialog = false },
                        shape = RoundedCornerShape(13.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        )
                    ) {
                        Text(stringResource(R.string.ok), fontWeight = FontWeight.SemiBold)
                    }
                },
                shape = RoundedCornerShape(26.dp),
                containerColor = MaterialTheme.colorScheme.surface,
                tonalElevation = 0.dp
            )
        }

        manualUpdate?.let { update ->
            UpdateFlowDialog(
                update = update,
                appIcon = appIcon,
                onDismiss = { manualUpdate = null }
            )
        }

        if (showRestrictedDialog) {
            UsageAccessRestrictedDialog(
                onOpenUsageAccess = {
                    showRestrictedDialog = false
                    onEvent(SettingsUiEvent.OnRequestUsagePermission)
                },
                onOpenAppInfo = {
                    showRestrictedDialog = false
                    PermissionUtils.openAppInfoSettings(context)
                },
                onDismiss = { showRestrictedDialog = false }
            )
        }
    }
}
