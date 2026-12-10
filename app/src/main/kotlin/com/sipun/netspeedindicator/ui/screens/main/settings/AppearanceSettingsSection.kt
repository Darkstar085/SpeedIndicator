package com.sipun.netspeedindicator.ui.screens.main.settings

import android.os.Build
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.FormatPaint
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sipun.netspeedindicator.R
import com.sipun.netspeedindicator.ui.components.GlassBottomSheet
import com.sipun.netspeedindicator.ui.components.GlassButton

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

            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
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
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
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
                    ThemePreviewCard(
                        title = stringResource(R.string.pure_black_theme),
                        selected = selectedThemeIndex == 3,
                        onClick = { onSelectTheme(3) },
                        modifier = Modifier.weight(1f),
                        previewContent = {
                            SolidThemeMiniPreview(
                                bg = Color(0xFF000000),
                                card = Color(0xFF0B0D12),
                                bar = Color.White,
                                border = Color.White.copy(alpha = 0.14f)
                            )
                        }
                    )
                }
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
    previewContent: @Composable () -> Unit
) {
    val primary = MaterialTheme.colorScheme.primary
    val containerColor = if (selected) {
        primary.copy(alpha = 0.14f)
    } else {
        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
    }
    val borderStroke = BorderStroke(
        width = if (selected) 1.5.dp else 1.dp,
        color = if (selected) primary else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)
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
            previewContent()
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
                if (selected) {
                    Box(
                        modifier = Modifier
                            .size(18.dp)
                            .background(primary, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(12.dp)
                        )
                    }
                }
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
