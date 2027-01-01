package com.sipun.netspeedindicator.ui.screens.main.settings

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsDraggedAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.SliderState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.airbnb.lottie.compose.LottieAnimation
import com.airbnb.lottie.compose.LottieCompositionSpec
import com.airbnb.lottie.compose.animateLottieCompositionAsState
import com.airbnb.lottie.compose.rememberLottieComposition
import com.sipun.netspeedindicator.R
import com.sipun.netspeedindicator.data.preferences.AccentGradient
import com.sipun.netspeedindicator.data.preferences.AccentStyle
import com.sipun.netspeedindicator.ui.components.AppCard
import com.sipun.netspeedindicator.ui.components.AppSwitch
import com.sipun.netspeedindicator.ui.components.GlassSurface
import com.sipun.netspeedindicator.ui.theme.AppDialogTheme
import com.sipun.netspeedindicator.ui.theme.LocalAccentBrush
import com.sipun.netspeedindicator.ui.theme.LocalAccentContainerBrush
import com.sipun.netspeedindicator.ui.theme.accentGradientColors

@Composable
internal fun AnimatedHeartCredit() {
    val loveComposition by rememberLottieComposition(
        LottieCompositionSpec.RawRes(R.raw.love)
    )
    val loveProgress by animateLottieCompositionAsState(
        composition = loveComposition,
        iterations = Int.MAX_VALUE
    )

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(
            text = stringResource(R.string.made_with_prefix),
            fontWeight = FontWeight.Medium,
            fontSize = 15.sp,
            color = MaterialTheme.colorScheme.onSurface
        )
        LottieAnimation(
            composition = loveComposition,
            progress = { loveProgress },
            modifier = Modifier.size(28.dp)
        )
        Text(
            text = stringResource(R.string.made_with_suffix),
            fontWeight = FontWeight.Medium,
            fontSize = 15.sp,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
internal fun StatusChip(text: String, positive: Boolean) {
    val isDark = MaterialTheme.colorScheme.surface.red < 0.5f
    val containerColor = if (positive) {
        Color(0xFF16A34A).copy(alpha = if (isDark) 0.22f else 0.14f)
    } else {
        MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.62f)
    }
    val contentColor = if (positive) {
        if (isDark) Color(0xFF4ADE80) else Color(0xFF15803D)
    } else {
        MaterialTheme.colorScheme.onErrorContainer
    }

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        modifier = Modifier
            .clip(RoundedCornerShape(9.dp))
            .background(containerColor)
            .padding(horizontal = 8.dp, vertical = 5.dp)
    ) {
        Icon(
            imageVector = if (positive) Icons.Default.Check else Icons.Default.Close,
            contentDescription = null,
            tint = contentColor,
            modifier = Modifier.size(13.dp)
        )
        Text(
            text = text,
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium,
            color = contentColor
        )
        Icon(
            Icons.Default.ChevronRight,
            null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(18.dp)
        )
    }
}

@Composable
internal fun TrailingValue(text: String, showChevron: Boolean = false) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        Text(
            text,
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        if (showChevron) {
            Icon(
                Icons.Default.ChevronRight,
                null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(19.dp)
            )
        }
    }
}

@Composable
internal fun SettingsDivider() {
    HorizontalDivider(
        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.12f),
        modifier = Modifier.padding(horizontal = 14.dp)
    )
}

@Composable
internal fun SettingsHubRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 18.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(46.dp)
                .background(
                    brush = LocalAccentBrush.current,
                    shape = RoundedCornerShape(14.dp)
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(24.dp)
            )
        }
        Spacer(Modifier.width(16.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Spacer(Modifier.width(12.dp))
        Icon(
            imageVector = Icons.Default.ChevronRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
            modifier = Modifier.size(20.dp)
        )
    }
}

@Composable
internal fun AboutActionRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 13.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(46.dp)
                .background(
                    brush = LocalAccentBrush.current,
                    shape = RoundedCornerShape(14.dp)
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(24.dp)
            )
        }
        Spacer(Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
internal fun SettingsSection(title: String, content: @Composable () -> Unit) {
    Column(Modifier.fillMaxWidth()) {
        Text(
            title.uppercase(),
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary,
            letterSpacing = 1.sp,
            modifier = Modifier.padding(start = 4.dp, bottom = 5.dp)
        )
        AppCard(Modifier.fillMaxWidth()) { content() }
    }
}

@Composable
internal fun SettingsItem(
    icon: ImageVector,
    iconTint: Color,
    title: String,
    subtitle: String,
    onClick: (() -> Unit)? = null,
    trailingContent: @Composable () -> Unit
) {
    Row(
        Modifier
            .fillMaxWidth()
            .then(if (onClick != null) Modifier.clickable { onClick() } else Modifier)
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                Modifier
                    .size(46.dp)
                    .background(
                        brush = LocalAccentBrush.current,
                        shape = RoundedCornerShape(14.dp)
                    ),
                contentAlignment = Alignment.Center
            ) { Icon(icon, null, tint = Color.White, modifier = Modifier.size(24.dp)) }
            Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                Text(
                    title,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    subtitle,
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1
                )
            }
        }
        trailingContent()
    }
}

@Composable
internal fun CustomSwitch(
    checked: Boolean,
    enabled: Boolean = true,
    onCheckedChange: (Boolean) -> Unit
) {
    AppSwitch(
        checked = checked,
        enabled = enabled,
        onCheckedChange = onCheckedChange
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun CustomColorSelector(
    color: Color,
    style: AccentStyle,
    gradient: AccentGradient,
    customGradientStart: Int,
    customGradientEnd: Int,
    onColorChange: (Int) -> Unit,
    onStyleChange: (AccentStyle) -> Unit,
    onGradientChange: (AccentGradient) -> Unit,
    onCustomGradientChange: (Int, Int) -> Unit
) {
    val presetColors = listOf(
        Color(0xFF42A5F5),
        Color(0xFF5E5CE6),
        Color(0xFFAF52DE),
        Color(0xFFFF375F),
        Color(0xFFE92B2B),
        Color(0xFFFF9F0A),
        Color(0xFF30D158),
        Color(0xFF40C8E0)
    )
    val gradients = AccentGradient.entries.filter { it != AccentGradient.CUSTOM }
    val hsv = remember(color) {
        FloatArray(3).also { android.graphics.Color.colorToHSV(color.toArgb(), it) }
    }
    var hue by remember(color) { mutableFloatStateOf(hsv[0]) }
    var showCustomGradientEditor by remember { mutableStateOf(false) }
    val startHsv = remember(customGradientStart) {
        FloatArray(3).also { android.graphics.Color.colorToHSV(customGradientStart, it) }
    }
    val endHsv = remember(customGradientEnd) {
        FloatArray(3).also { android.graphics.Color.colorToHSV(customGradientEnd, it) }
    }
    var customStartHue by remember(showCustomGradientEditor, customGradientStart) {
        mutableFloatStateOf(startHsv[0])
    }
    var customEndHue by remember(showCustomGradientEditor, customGradientEnd) {
        mutableFloatStateOf(endHsv[0])
    }

    Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp)) {
        val hexLabel = String.format("#%06X", 0xFFFFFF and color.toArgb())
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    stringResource(R.string.custom_color),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    stringResource(R.string.custom_color_desc),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 2.dp)
                )
            }
            Row(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(color.copy(alpha = 0.14f))
                    .border(0.85.dp, color.copy(alpha = 0.30f), CircleShape)
                    .padding(horizontal = 10.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .clip(CircleShape)
                        .background(color)
                        .border(0.5.dp, Color.White.copy(alpha = 0.45f), CircleShape)
                )
                Text(
                    text = hexLabel,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }
        Row(
            Modifier
                .fillMaxWidth()
                .padding(top = 12.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.38f))
                .border(0.85.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f), RoundedCornerShape(20.dp))
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            AccentStyle.entries.forEach { option ->
                val selected = style == option
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(15.dp))
                        .background(
                            if (selected) MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)
                            else Color.Transparent
                        )
                        .clickable { onStyleChange(option) }
                        .padding(vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (option == AccentStyle.SOLID) stringResource(R.string.solid_color)
                        else stringResource(R.string.gradient),
                        textAlign = TextAlign.Center,
                        color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }

        if (style == AccentStyle.GRADIENT) {
            Text(
                stringResource(R.string.choose_gradient),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 10.dp, bottom = 2.dp)
            )
            gradients.chunked(4).forEach { rowGradients ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    rowGradients.forEach { preset ->
                        val colors = accentGradientColors(preset)
                        val selected = gradient == preset
                        Column(
                            Modifier.weight(1f).clip(RoundedCornerShape(12.dp))
                                .clickable { onGradientChange(preset) }.padding(bottom = 3.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Box(
                                Modifier.fillMaxWidth().height(48.dp).clip(RoundedCornerShape(12.dp))
                                    .background(Brush.horizontalGradient(colors))
                                    .then(if (selected) Modifier.border(2.dp, MaterialTheme.colorScheme.onSurface, RoundedCornerShape(12.dp)) else Modifier),
                                contentAlignment = Alignment.Center
                            ) {
                                if (selected) {
                                    Icon(Icons.Default.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(22.dp))
                                }
                            }
                            Text(
                                preset.name.lowercase().replace('_', ' ').replaceFirstChar { it.uppercase() },
                                color = if (selected) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                                style = MaterialTheme.typography.labelSmall,
                                maxLines = 1,
                                softWrap = false,
                                modifier = Modifier.padding(top = 4.dp)
                            )
                        }
                    }
                    repeat(4 - rowGradients.size) { Spacer(Modifier.weight(1f)) }
                }
            }
            Surface(
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp).clickable { showCustomGradientEditor = true },
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))
            ) {
                Row(
                    Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        Modifier.size(width = 64.dp, height = 42.dp).clip(RoundedCornerShape(10.dp))
                            .background(Brush.horizontalGradient(listOf(Color(customGradientStart), Color(customGradientEnd))))
                    )
                    Column(Modifier.weight(1f)) {
                        Text(stringResource(R.string.custom_gradient), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurface)
                        Text(stringResource(R.string.custom_gradient_desc), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Text(stringResource(R.string.edit), color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.labelLarge)
                }
            }
            if (showCustomGradientEditor) {
                val startColor = Color.hsv(customStartHue, 0.85f, 0.95f)
                val endColor = Color.hsv(customEndHue, 0.85f, 0.95f)
                Dialog(
                    onDismissRequest = { showCustomGradientEditor = false },
                    properties = DialogProperties(usePlatformDefaultWidth = false)
                ) {
                    AppDialogTheme {
                        GlassSurface(
                            modifier = Modifier.fillMaxWidth(0.88f),
                            shape = RoundedCornerShape(28.dp),
                            backdrop = null
                        ) {
                            Column(
                                modifier = Modifier.padding(22.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text(
                                    stringResource(R.string.custom_gradient),
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Box(
                                    Modifier.fillMaxWidth().height(76.dp).clip(RoundedCornerShape(14.dp))
                                        .background(Brush.horizontalGradient(listOf(startColor, endColor)))
                                )
                                Text(stringResource(R.string.start_color), style = MaterialTheme.typography.labelMedium)
                                HueSlider(customStartHue, startColor) { customStartHue = it }
                                Text(stringResource(R.string.end_color), style = MaterialTheme.typography.labelMedium)
                                HueSlider(customEndHue, endColor) { customEndHue = it }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.End
                                ) {
                                    TextButton(onClick = { showCustomGradientEditor = false }) {
                                        Text(stringResource(R.string.cancel))
                                    }
                                    TextButton(onClick = {
                                        onCustomGradientChange(startColor.toArgb(), endColor.toArgb())
                                        onGradientChange(AccentGradient.CUSTOM)
                                        onStyleChange(AccentStyle.GRADIENT)
                                        showCustomGradientEditor = false
                                    }) { Text(stringResource(R.string.apply_gradient)) }
                                }
                            }
                        }
                    }
                }
            }
        } else {
            Row(
                Modifier.fillMaxWidth().padding(top = 14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                presetColors.forEach { preset ->
                    val selected = color.toArgb() == preset.toArgb()
                    Box(
                        Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .then(
                                if (selected) {
                                    Modifier
                                        .background(preset.copy(alpha = 0.14f))
                                        .border(2.dp, preset, CircleShape)
                                        .padding(3.dp)
                                } else {
                                    Modifier
                                        .padding(3.dp)
                                        .border(
                                            0.85.dp,
                                            MaterialTheme.colorScheme.onSurface.copy(alpha = 0.14f),
                                            CircleShape
                                        )
                                }
                            )
                            .clickable {
                                val presetHsv = FloatArray(3)
                                android.graphics.Color.colorToHSV(preset.toArgb(), presetHsv)
                                hue = presetHsv[0]
                                onColorChange(preset.toArgb())
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            Modifier
                                .size(if (selected) 26.dp else 30.dp)
                                .clip(CircleShape)
                                .background(preset)
                                .then(
                                    if (selected) Modifier.border(
                                        0.85.dp,
                                        Color.White.copy(alpha = 0.35f),
                                        CircleShape
                                    ) else Modifier
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            if (selected) {
                                Icon(
                                    Icons.Default.Check,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(15.dp)
                                )
                            }
                        }
                    }
                }
            }
            HueSlider(hue, color) {
                hue = it
                onColorChange(android.graphics.Color.HSVToColor(floatArrayOf(it, 0.78f, 0.92f)))
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun HueSlider(value: Float, activeColor: Color, onValueChange: (Float) -> Unit) {
    val hueColors = remember {
        (0..360 step 30).map { Color.hsv(it.toFloat(), 0.78f, 0.92f) }
    }
    val sliderState = remember {
        SliderState(value = value, trackRange = 0f..360f)
    }
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val dragged by interactionSource.collectIsDraggedAsState()
    val active = pressed || dragged
    val thumbScale by animateFloatAsState(
        targetValue = if (active) 1.38f else 1f,
        animationSpec = spring(dampingRatio = 0.62f, stiffness = 420f),
        label = "hue_thumb_scale"
    )
    val ringColor by animateColorAsState(
        targetValue = if (active) Color.White.copy(alpha = 0.45f) else Color.White,
        animationSpec = tween(160),
        label = "hue_ring_color"
    )
    LaunchedEffect(value) {
        if (sliderState.value != value) sliderState.value = value
    }
    Box(
        Modifier.fillMaxWidth().height(44.dp).padding(top = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Box(
            Modifier
                .fillMaxWidth()
                .height(14.dp)
                .clip(CircleShape)
                .background(Brush.horizontalGradient(hueColors))
                .border(0.75.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.14f), CircleShape)
        )
        Slider(
            state = sliderState,
            onValueChange = {
                sliderState.value = it
                onValueChange(it)
            },
            interactionSource = interactionSource,
            colors = SliderDefaults.colors(
                thumbColor = Color.White,
                activeTrackColor = Color.Transparent,
                inactiveTrackColor = Color.Transparent,
                activeTickColor = Color.Transparent,
                inactiveTickColor = Color.Transparent
            ),
            thumb = {
                Box(
                    Modifier
                        .size(26.dp)
                        .graphicsLayer {
                            scaleX = thumbScale
                            scaleY = thumbScale
                        }
                        .shadow(if (active) 8.dp else 3.dp, CircleShape, ambientColor = Color.Black.copy(alpha = 0.25f))
                        .background(Color.White, CircleShape)
                        .border(2.5.dp, ringColor, CircleShape)
                        .padding(4.dp)
                        .background(activeColor, CircleShape)
                )
            },
            modifier = Modifier.fillMaxWidth()
        )
    }
}
