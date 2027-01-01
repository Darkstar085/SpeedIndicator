package com.sipun.netspeedindicator.ui.screens.main.settings

import androidx.activity.BackEventCompat
import androidx.activity.compose.PredictiveBackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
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
import com.sipun.netspeedindicator.ui.components.GlassButton
import com.sipun.netspeedindicator.ui.components.GlassDialog
import com.sipun.netspeedindicator.ui.components.LocalGlassBackdrop
import com.sipun.netspeedindicator.ui.components.UpdateFlowDialog
import com.sipun.netspeedindicator.ui.components.UsageAccessRestrictedDialog
import com.sipun.netspeedindicator.ui.theme.AppDialogTheme
import com.sipun.netspeedindicator.ui.theme.dimens
import com.sipun.netspeedindicator.ui.util.AutoHideBottomBarEffect
import com.sipun.netspeedindicator.ui.util.LocalBottomBarVisible
import kotlinx.coroutines.CancellationException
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
internal fun SettingsScreenContent(
    uiState: SettingsUiState,
    onEvent: (SettingsUiEvent) -> Unit = {}
) {
    val systemDarkTheme = isSystemInDarkTheme()
    val darkThemeEnabled = uiState.appTheme == 2 || (uiState.appTheme == 0 && systemDarkTheme)
    var showThemeDialog by remember { mutableStateOf(false) }
    var showSupportSheet by remember { mutableStateOf(false) }
    var showLicenseSheet by remember { mutableStateOf(false) }
    var isCheckingUpdates by remember { mutableStateOf(false) }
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

    var backGestureProgress by remember { mutableFloatStateOf(0f) }
    var isSwipingFromLeft by remember { mutableStateOf(true) }

    PredictiveBackHandler(enabled = selectedCategory != null) { progress ->
        try {
            progress.collect { backEvent ->
                backGestureProgress = backEvent.progress
                isSwipingFromLeft = backEvent.swipeEdge == BackEventCompat.EDGE_LEFT
            }
            selectedCategoryName = null
        } catch (_: CancellationException) {
            backGestureProgress = 0f
        }
    }

    val bottomBarVisible = LocalBottomBarVisible.current
    LaunchedEffect(selectedCategory) {
        bottomBarVisible.value = selectedCategory == null
        if (selectedCategory == null) backGestureProgress = 0f
    }
    DisposableEffect(Unit) {
        onDispose { bottomBarVisible.value = true }
    }

    val navBarBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        AnimatedContent(
            targetState = selectedCategory,
            transitionSpec = {
                if (targetState != null) {
                    (fadeIn(tween(260, easing = FastOutSlowInEasing)) +
                        slideInHorizontally(tween(260, easing = FastOutSlowInEasing)) { it / 6 }) togetherWith
                        (fadeOut(tween(180, easing = FastOutLinearInEasing)) +
                            slideOutHorizontally(tween(240, easing = FastOutSlowInEasing)) { -it / 10 })
                } else {
                    (fadeIn(tween(240, easing = FastOutSlowInEasing)) +
                        slideInHorizontally(tween(240, easing = FastOutSlowInEasing)) { -it / 10 }) togetherWith
                        (fadeOut(tween(180, easing = FastOutLinearInEasing)) +
                            slideOutHorizontally(tween(240, easing = FastOutSlowInEasing)) { it / 6 })
                }
            },
            label = "settings_category",
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    if (selectedCategory != null && backGestureProgress > 0f) {
                        translationX = (if (isSwipingFromLeft) 1f else -1f) * backGestureProgress * 64f
                        alpha = 1f - (backGestureProgress * 0.25f)
                    }
                }
        ) { category ->
            val topTitle = when (category) {
                null -> stringResource(R.string.settings)
                SettingsCategory.APPEARANCE -> stringResource(R.string.appearance)
                SettingsCategory.DISPLAY -> stringResource(R.string.display)
                SettingsCategory.PERMISSIONS -> stringResource(R.string.system)
                SettingsCategory.ABOUT -> stringResource(R.string.about)
            }
            val topSubtitle = if (category == null) {
                stringResource(R.string.preferences_and_customization)
            } else {
                ""
            }
            val scrollState = rememberScrollState()
            if (category == null) {
                AutoHideBottomBarEffect(scrollState)
            }
            Column(modifier = Modifier.fillMaxSize()) {
                AppTopBar(
                    title = topTitle,
                    subTitle = topSubtitle,
                    showTrailingIcon = false,
                    onBackClick = category?.let { { selectedCategoryName = null } }
                )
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
                        isCheckingUpdates = isCheckingUpdates,
                        onCheckUpdates = {
                            if (isCheckingUpdates) return@AboutSettingsSection
                            isCheckingUpdates = true
                            scope.launch {
                                try {
                                    val update = withContext(Dispatchers.IO) {
                                        UpdateManager.findLatestUpdate(context)
                                    }
                                    if (update != null) {
                                        UpdateManager.savePendingUpdate(context, update)
                                        manualUpdate = update
                                    } else {
                                        showNoUpdateDialog = true
                                    }
                                } finally {
                                    isCheckingUpdates = false
                                }
                            }
                        },
                        onShowSupport = { showSupportSheet = true },
                        onShowLicense = { showLicenseSheet = true }
                    )
                }
            }
            }
        }

        ThemePickerBottomSheet(
            visible = showThemeDialog,
            selectedThemeIndex = uiState.appTheme,
            onSelectTheme = { value ->
                onEvent(SettingsUiEvent.OnThemeSelected(value))
            },
            onDismiss = { showThemeDialog = false }
        )

        SupportBottomSheet(
            visible = showSupportSheet,
            onDismiss = { showSupportSheet = false }
        )

        LicenseBottomSheet(
            visible = showLicenseSheet,
            onDismiss = { showLicenseSheet = false }
        )

        GlassDialog(
            visible = showNoUpdateDialog,
            onDismissRequest = { showNoUpdateDialog = false }
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Icon(
                    Icons.Default.CheckCircle,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(40.dp)
                )
                Text(
                    text = stringResource(R.string.no_update_available_title),
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = stringResource(R.string.no_update_available_message, versionName),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 14.sp,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(4.dp))
                GlassButton(
                    onClick = { showNoUpdateDialog = false },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(stringResource(R.string.ok), fontWeight = FontWeight.SemiBold)
                }
            }
        }

        manualUpdate?.let { update ->
            CompositionLocalProvider(LocalGlassBackdrop provides null) {
                UpdateFlowDialog(
                    update = update,
                    appIcon = appIcon,
                    onDismiss = { manualUpdate = null }
                )
            }
        }

        if (showRestrictedDialog) {
            CompositionLocalProvider(LocalGlassBackdrop provides null) {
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
}
