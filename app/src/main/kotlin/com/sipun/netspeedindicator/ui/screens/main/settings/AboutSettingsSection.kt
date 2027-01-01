package com.sipun.netspeedindicator.ui.screens.main.settings

import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BugReport
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import com.airbnb.lottie.compose.LottieAnimation
import com.airbnb.lottie.compose.LottieCompositionSpec
import com.airbnb.lottie.compose.LottieConstants
import com.airbnb.lottie.compose.rememberLottieComposition
import com.sipun.netspeedindicator.R
import com.sipun.netspeedindicator.ui.components.AppCard
import com.sipun.netspeedindicator.ui.components.ConcentricPillButton
import com.sipun.netspeedindicator.ui.components.GlassBottomSheet
import com.sipun.netspeedindicator.ui.components.PillVariant
import com.sipun.netspeedindicator.ui.components.isDarkUi
import com.sipun.netspeedindicator.ui.components.rememberAlphaHairlineColor
import com.sipun.netspeedindicator.ui.components.rememberGlassInnerColor

private const val REPOSITORY_URL = "https://github.com/Darkstar085/SpeedIndicator"
private const val TELEGRAM_URL = "https://t.me/Darkstar085"
private const val UPI_URL = "upi://pay?pa=darkstar085@upi&pn=Net%20Speed%20Indicator&cu=INR"
private const val PAYPAL_URL = "https://paypal.me/Sipun"
private const val KOFI_URL = "https://ko-fi.com/darkstar085"

@Composable
internal fun AboutSettingsSection(
    appIcon: ImageBitmap,
    versionName: String,
    isCheckingUpdates: Boolean,
    onCheckUpdates: () -> Unit,
    onShowSupport: () -> Unit,
    onShowLicense: () -> Unit
) {
    val context = LocalContext.current
    val isDark = isDarkUi()
    val accent = MaterialTheme.colorScheme.primary
    val openUrl: (String) -> Unit = { url ->
        try {
            context.startActivity(Intent(Intent.ACTION_VIEW, url.toUri()))
        } catch (_: Exception) {}
    }

    AppCard(Modifier.fillMaxWidth()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            accent.copy(alpha = if (isDark) 0.16f else 0.10f),
                            Color.Transparent
                        )
                    )
                )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(62.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(accent.copy(alpha = if (isDark) 0.18f else 0.12f)),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        bitmap = appIcon,
                        contentDescription = stringResource(R.string.app_name),
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(6.dp)
                            .clip(RoundedCornerShape(14.dp))
                    )
                }
                Spacer(Modifier.height(10.dp))
                Text(
                    text = stringResource(R.string.app_name),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(Modifier.height(6.dp))
                Surface(
                    shape = CircleShape,
                    color = accent.copy(alpha = if (isDark) 0.18f else 0.12f),
                    border = BorderStroke(
                        0.75.dp,
                        accent.copy(alpha = if (isDark) 0.32f else 0.24f)
                    )
                ) {
                    Text(
                        text = stringResource(R.string.version_display, versionName),
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 5.dp),
                        style = MaterialTheme.typography.labelLarge,
                        color = if (isDark) Color.White else accent
                    )
                }
                Spacer(Modifier.height(10.dp))
                Text(
                    text = stringResource(R.string.about_app_tagline),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(14.dp))
                ConcentricPillButton(
                    onClick = onCheckUpdates,
                    enabled = !isCheckingUpdates,
                    variant = PillVariant.Tonal,
                    modifier = Modifier.fillMaxWidth(0.84f)
                ) {
                    if (isCheckingUpdates) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            strokeWidth = 2.dp,
                            color = accent
                        )
                        Text(
                            text = stringResource(R.string.checking_for_updates),
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Default.SystemUpdate,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = stringResource(R.string.check_for_updates),
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
                Spacer(Modifier.height(10.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = stringResource(R.string.about_update_hint),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }

    Text(
        text = stringResource(R.string.get_involved),
        style = MaterialTheme.typography.labelLarge,
        fontWeight = FontWeight.Bold,
        color = accent,
        modifier = Modifier.padding(start = 6.dp, top = 4.dp)
    )

    val dividerColor = MaterialTheme.colorScheme.onSurface.copy(alpha = if (isDark) 0.09f else 0.08f)
    AppCard(Modifier.fillMaxWidth()) {
        AboutActionRow(
            icon = ImageVector.vectorResource(R.drawable.ic_github),
            title = stringResource(R.string.about_source_title),
            subtitle = stringResource(R.string.github_source_desc),
            onClick = { openUrl(REPOSITORY_URL) }
        )
        AboutRowDivider(dividerColor)
        AboutActionRow(
            icon = Icons.Default.BugReport,
            title = stringResource(R.string.about_contact_title),
            subtitle = stringResource(R.string.about_contact_desc),
            onClick = { openUrl(TELEGRAM_URL) }
        )
        AboutRowDivider(dividerColor)
        AboutActionRow(
            icon = Icons.Default.Favorite,
            title = stringResource(R.string.about_support_title),
            subtitle = stringResource(R.string.about_support_desc),
            onClick = onShowSupport
        )
        AboutRowDivider(dividerColor)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onShowLicense)
                .padding(horizontal = 16.dp, vertical = 13.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .background(
                        brush = com.sipun.netspeedindicator.ui.theme.LocalAccentBrush.current,
                        shape = RoundedCornerShape(14.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Description,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(24.dp)
                )
            }
            Spacer(Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.about_license_title),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = stringResource(R.string.about_license_desc),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(Modifier.width(12.dp))
            Box(
                Modifier
                    .width(1.dp)
                    .height(34.dp)
                    .background(MaterialTheme.colorScheme.outlineVariant)
            )
            Spacer(Modifier.width(14.dp))
            Text(
                text = stringResource(R.string.about_copyright_short),
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.End,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }

    val heartComposition by rememberLottieComposition(
        LottieCompositionSpec.RawRes(R.raw.love)
    )
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 32.dp, bottom = 24.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = stringResource(R.string.made_with_prefix),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.width(4.dp))
        LottieAnimation(
            composition = heartComposition,
            iterations = LottieConstants.IterateForever,
            modifier = Modifier.size(22.dp)
        )
        Spacer(Modifier.width(4.dp))
        Text(
            text = stringResource(R.string.made_with_suffix),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun AboutRowDivider(color: Color) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 70.dp, end = 14.dp)
            .height(0.75.dp)
            .background(color)
    )
}

@Composable
internal fun LicenseBottomSheet(
    visible: Boolean,
    onDismiss: () -> Unit
) {
    val cardShape = RoundedCornerShape(20.dp)
    val scrollState = rememberScrollState()
    val innerColor = rememberGlassInnerColor()
    GlassBottomSheet(visible = visible, onDismissRequest = onDismiss) {
        Text(
            text = stringResource(R.string.about_license_title),
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.padding(horizontal = 4.dp, vertical = 10.dp)
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 380.dp)
                .clip(cardShape)
                .background(innerColor, cardShape)
                .border(0.85.dp, rememberAlphaHairlineColor(), cardShape)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(scrollState)
                    .padding(16.dp)
            ) {
                Text(
                    text = stringResource(R.string.mit_license_text),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (scrollState.canScrollForward) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(32.dp)
                        .align(Alignment.BottomCenter)
                        .background(
                            Brush.verticalGradient(
                                listOf(Color.Transparent, innerColor)
                            )
                        )
                )
            }
        }
        Spacer(Modifier.height(14.dp))
        ConcentricPillButton(
            onClick = onDismiss,
            variant = PillVariant.Tonal,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = stringResource(R.string.close),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
internal fun SupportBottomSheet(
    visible: Boolean,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val dividerColor = MaterialTheme.colorScheme.onSurface.copy(alpha = if (isDarkUi()) 0.09f else 0.08f)
    val cardShape = RoundedCornerShape(20.dp)
    val openUrl: (String) -> Unit = { url ->
        onDismiss()
        try {
            context.startActivity(Intent(Intent.ACTION_VIEW, url.toUri()))
        } catch (_: Exception) {}
    }

    GlassBottomSheet(visible = visible, onDismissRequest = onDismiss) {
        Text(
            text = stringResource(R.string.support_sheet_title),
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.padding(horizontal = 4.dp, vertical = 10.dp)
        )
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(cardShape)
                .background(rememberGlassInnerColor(), cardShape)
                .border(0.85.dp, rememberAlphaHairlineColor(), cardShape)
        ) {
            AboutActionRow(
                icon = ImageVector.vectorResource(R.drawable.ic_upi),
                title = stringResource(R.string.support_upi_title),
                subtitle = stringResource(R.string.support_upi_desc),
                onClick = { openUrl(UPI_URL) }
            )
            AboutRowDivider(dividerColor)
            AboutActionRow(
                icon = ImageVector.vectorResource(R.drawable.ic_paypal),
                title = stringResource(R.string.support_paypal_title),
                subtitle = stringResource(R.string.support_paypal_desc),
                onClick = { openUrl(PAYPAL_URL) }
            )
            AboutRowDivider(dividerColor)
            AboutActionRow(
                icon = ImageVector.vectorResource(R.drawable.ic_kofi),
                title = stringResource(R.string.support_kofi_title),
                subtitle = stringResource(R.string.support_kofi_desc),
                onClick = { openUrl(KOFI_URL) }
            )
        }
        Spacer(Modifier.height(14.dp))
        ConcentricPillButton(
            onClick = onDismiss,
            variant = PillVariant.Tonal,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = stringResource(R.string.close),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}
