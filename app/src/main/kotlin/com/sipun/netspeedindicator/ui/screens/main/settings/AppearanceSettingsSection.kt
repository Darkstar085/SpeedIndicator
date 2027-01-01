package com.sipun.netspeedindicator.ui.screens.main.settings

import android.os.Build
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Contrast
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.FormatPaint
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.NightlightRound
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.SliderState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sipun.netspeedindicator.R
import com.sipun.netspeedindicator.ui.components.GlassBottomSheet
import com.sipun.netspeedindicator.ui.components.GlassButton
import com.sipun.netspeedindicator.ui.components.LensLiftSliderThumb
import com.sipun.netspeedindicator.ui.components.LensLiftSliderTrack
import com.sipun.netspeedindicator.ui.theme.LocalAccentBrush

@Composable
internal fun AppearanceSettingsSection(
    uiState: SettingsUiState,
    darkThemeEnabled: Boolean,
    onShowThemeDialog: () -> Unit,
    onEvent: (SettingsUiEvent) -> Unit
) {
    SettingsSection(title = stringResource(R.string.appearance)) {
        SettingsItem(
            Icons.Default.DarkMode,
            MaterialTheme.colorScheme.primary,
            stringResource(R.string.app_theme),
            stringResource(R.string.theme_options_desc),
            onShowThemeDialog
        ) {
            val (modeIcon, modeLabel) = when (uiState.appTheme) {
                1 -> Icons.Default.LightMode to stringResource(R.string.light)
                2 -> Icons.Default.DarkMode to stringResource(R.string.dark)
                else -> Icons.Default.Contrast to stringResource(R.string.system)
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.12f))
                        .padding(start = 4.dp, end = 10.dp, top = 3.dp, bottom = 3.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(20.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = modeIcon,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(12.dp)
                        )
                    }
                    Text(
                        text = modeLabel,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                Icon(
                    imageVector = Icons.Default.ChevronRight,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                    modifier = Modifier.size(19.dp)
                )
            }
        }
        if (darkThemeEnabled) {
            SettingsDivider()
            SettingsItem(
                Icons.Default.NightlightRound,
                MaterialTheme.colorScheme.primary,
                stringResource(R.string.pure_black_theme),
                stringResource(R.string.pure_black_desc)
            ) {
                CustomSwitch(uiState.pureBlackTheme) {
                    onEvent(SettingsUiEvent.OnPureBlackThemeChanged(it))
                }
            }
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

    LiquidGlassSettingsSection(
        enabled = uiState.liquidGlassEnabled,
        tint = uiState.glassTint,
        darkThemeEnabled = darkThemeEnabled,
        onToggle = { onEvent(SettingsUiEvent.OnLiquidGlassChanged(it)) },
        onTintChange = { onEvent(SettingsUiEvent.OnGlassTintChanged(it)) }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun LiquidGlassSettingsSection(
    enabled: Boolean,
    tint: Float,
    darkThemeEnabled: Boolean,
    onToggle: (Boolean) -> Unit,
    onTintChange: (Float) -> Unit
) {
    SettingsSection(title = stringResource(R.string.liquid_glass)) {
        SettingsItem(
            Icons.Default.AutoAwesome,
            MaterialTheme.colorScheme.primary,
            stringResource(R.string.liquid_glass),
            stringResource(R.string.liquid_glass_desc)
        ) {
            CustomSwitch(enabled) { onToggle(it) }
        }
        if (enabled) {
            SettingsDivider()
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                val primary = MaterialTheme.colorScheme.primary
                val overlayColor = (if (darkThemeEnabled) Color(0xFF12141A) else Color.White).copy(
                    alpha = if (darkThemeEnabled) 0.16f + tint * 0.56f else 0.24f + tint * 0.56f
                )
                val previewContentColor = if (darkThemeEnabled) Color.White else Color(0xFF0F172A)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(112.dp)
                        .clip(RoundedCornerShape(22.dp))
                        .drawBehind {
                            drawRect(
                                Brush.linearGradient(
                                    colors = if (darkThemeEnabled) {
                                        listOf(Color(0xFF1A103C), Color(0xFF0F172A))
                                    } else {
                                        listOf(Color(0xFFE0ECFF), Color(0xFFF5F3FF))
                                    },
                                    start = Offset.Zero,
                                    end = Offset(size.width, size.height)
                                )
                            )
                            drawCircle(
                                brush = Brush.radialGradient(
                                    colors = listOf(primary.copy(alpha = 0.85f), Color.Transparent),
                                    center = Offset(size.width * 0.18f, size.height * 0.28f),
                                    radius = size.width * 0.44f
                                ),
                                center = Offset(size.width * 0.18f, size.height * 0.28f),
                                radius = size.width * 0.44f
                            )
                            drawCircle(
                                brush = Brush.radialGradient(
                                    colors = listOf(Color(0xFFEC4899).copy(alpha = 0.72f), Color.Transparent),
                                    center = Offset(size.width * 0.52f, size.height * 0.85f),
                                    radius = size.width * 0.42f
                                ),
                                center = Offset(size.width * 0.52f, size.height * 0.85f),
                                radius = size.width * 0.42f
                            )
                            drawCircle(
                                brush = Brush.radialGradient(
                                    colors = listOf(Color(0xFF38BDF8).copy(alpha = 0.82f), Color.Transparent),
                                    center = Offset(size.width * 0.86f, size.height * 0.24f),
                                    radius = size.width * 0.44f
                                ),
                                center = Offset(size.width * 0.86f, size.height * 0.24f),
                                radius = size.width * 0.44f
                            )
                        },
                    contentAlignment = Alignment.BottomCenter
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp)
                            .height(54.dp)
                            .clip(CircleShape)
                            .background(overlayColor, CircleShape)
                            .border(
                                0.85.dp,
                                Brush.verticalGradient(
                                    listOf(
                                        Color.White.copy(alpha = if (darkThemeEnabled) 0.52f else 0.90f),
                                        Color.White.copy(alpha = if (darkThemeEnabled) 0.14f else 0.45f)
                                    )
                                ),
                                CircleShape
                            )
                            .padding(start = 8.dp, end = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(LocalAccentBrush.current, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Speed,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(R.string.app_name),
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold,
                                color = previewContentColor,
                                maxLines = 1
                            )
                            Text(
                                text = stringResource(R.string.glass_preview_label),
                                style = MaterialTheme.typography.labelSmall,
                                color = previewContentColor.copy(alpha = 0.72f),
                                maxLines = 1
                            )
                        }
                        Text(
                            text = "12.4 MB/s",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = primary
                        )
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.glass_strength),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "${(tint * 100).toInt()}%",
                        style = MaterialTheme.typography.labelMedium,
                        color = primary
                    )
                }
                val sliderState = remember { SliderState(value = tint, trackRange = 0f..1f) }
                val tintInteraction = remember { MutableInteractionSource() }
                LaunchedEffect(tint) {
                    if (sliderState.value != tint) sliderState.value = tint
                }
                Slider(
                    state = sliderState,
                    onValueChange = {
                        sliderState.value = it
                        onTintChange(it)
                    },
                    interactionSource = tintInteraction,
                    thumb = { LensLiftSliderThumb(tintInteraction) },
                    track = { state -> LensLiftSliderTrack(fraction = state.value) }
                )
            }
        }
    }
}

@Composable
internal fun ThemePickerBottomSheet(
    visible: Boolean,
    selectedThemeIndex: Int,
    onSelectTheme: (Int) -> Unit,
    onDismiss: () -> Unit
) {
    GlassBottomSheet(visible = visible, onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = stringResource(R.string.choose_app_theme),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ThemePreviewCard(
                    title = stringResource(R.string.system),
                    selected = selectedThemeIndex == 0,
                    onClick = { onSelectTheme(0) },
                    modifier = Modifier.weight(1f),
                    previewContent = { SystemThemeMiniPreview() }
                )
                ThemePreviewCard(
                    title = stringResource(R.string.light),
                    selected = selectedThemeIndex == 1,
                    isLightPreview = true,
                    onClick = { onSelectTheme(1) },
                    modifier = Modifier.weight(1f),
                    previewContent = {
                        SolidThemeMiniPreview(
                            bg = Color(0xFFF8FAFC),
                            card = Color.White,
                            bar = Color(0xFF1E293B),
                            border = Color(0xFFE2E8F0)
                        )
                    }
                )
                ThemePreviewCard(
                    title = stringResource(R.string.dark),
                    selected = selectedThemeIndex == 2,
                    onClick = { onSelectTheme(2) },
                    modifier = Modifier.weight(1f),
                    previewContent = {
                        SolidThemeMiniPreview(
                            bg = Color(0xFF161B22),
                            card = Color(0xFF21262D),
                            bar = Color(0xFFD1D5DB),
                            border = Color.White.copy(alpha = 0.08f)
                        )
                    }
                )
            }

            GlassButton(
                onClick = onDismiss,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = stringResource(R.string.ok),
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp
                )
            }
        }
    }
}

@Composable
private fun ThemePreviewCard(
    title: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isLightPreview: Boolean = false,
    previewContent: @Composable () -> Unit
) {
    val primary = MaterialTheme.colorScheme.primary
    val isDark = MaterialTheme.colorScheme.surface.red < 0.5f
    val containerColor = if (selected) {
        primary.copy(alpha = if (isDark) 0.18f else 0.12f)
    } else {
        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = if (isDark) 0.45f else 0.65f)
    }
    val borderStroke = BorderStroke(
        width = if (selected) 2.dp else 1.dp,
        color = if (selected) primary else MaterialTheme.colorScheme.onSurface.copy(alpha = if (isDark) 0.16f else 0.14f)
    )

    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        color = containerColor,
        border = borderStroke,
        tonalElevation = 0.dp
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(modifier = Modifier.fillMaxWidth()) {
                previewContent()
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(6.dp)
                        .size(22.dp)
                        .clip(CircleShape)
                        .background(
                            if (selected) primary else Color.Transparent,
                            CircleShape
                        )
                        .border(
                            1.5.dp,
                            when {
                                selected -> Color.White.copy(alpha = 0.95f)
                                isLightPreview -> Color(0xFF475569).copy(alpha = 0.72f)
                                else -> Color.White.copy(alpha = 0.68f)
                            },
                            CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    if (selected) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(13.dp)
                        )
                    }
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
                    color = if (selected) primary else MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}

@Composable
private fun SystemThemeMiniPreview() {
    val primary = MaterialTheme.colorScheme.primary
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(76.dp)
            .clip(RoundedCornerShape(12.dp))
            .border(1.dp, Color.White.copy(alpha = 0.10f), RoundedCornerShape(12.dp))
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .background(Color(0xFFF1F5F9))
                .padding(6.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Box(
                modifier = Modifier
                    .width(20.dp)
                    .height(5.dp)
                    .background(Color(0xFF94A3B8), CircleShape)
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(22.dp)
                    .background(Color.White, RoundedCornerShape(6.dp))
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .background(Color(0xFFE2E8F0), CircleShape)
            )
        }
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .background(Color(0xFF0F172A))
                .padding(6.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Box(
                modifier = Modifier
                    .width(20.dp)
                    .height(5.dp)
                    .background(primary, CircleShape)
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(22.dp)
                    .background(Color(0xFF1E293B), RoundedCornerShape(6.dp))
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .background(Color(0xFF1E293B), CircleShape)
            )
        }
    }
}

@Composable
private fun SolidThemeMiniPreview(
    bg: Color,
    card: Color,
    bar: Color,
    border: Color
) {
    val primary = MaterialTheme.colorScheme.primary
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .height(76.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(bg)
            .border(1.dp, border, RoundedCornerShape(12.dp))
            .padding(8.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Box(
            modifier = Modifier
                .width(34.dp)
                .height(6.dp)
                .background(bar, CircleShape)
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(28.dp)
                .background(card, RoundedCornerShape(8.dp))
                .border(1.dp, border, RoundedCornerShape(8.dp))
        )
        Box(
            modifier = Modifier
                .width(46.dp)
                .height(9.dp)
                .align(Alignment.CenterHorizontally)
                .background(primary, CircleShape)
        )
    }
}
