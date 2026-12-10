package com.sipun.netspeedindicator.ui.screens.main.settings

import android.content.Intent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BugReport
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.net.toUri
import com.sipun.netspeedindicator.R
import com.sipun.netspeedindicator.ui.components.AppCard
import com.sipun.netspeedindicator.ui.theme.LocalAccentBrush

private const val REPOSITORY_URL = "https://github.com/Darkstar085/SpeedIndicator"
private const val TELEGRAM_URL = "https://t.me/Darkstar085"
private const val UPI_URL = "upi://pay?pa=darkstar085@upi&pn=Net%20Speed%20Indicator&cu=INR"
private const val PAYPAL_URL = "https://paypal.me/Sipun"
private const val KOFI_URL = "https://ko-fi.com/darkstar085"

@Composable
internal fun AboutSettingsSection(
    appIcon: ImageBitmap,
    versionName: String,
    onCheckUpdates: () -> Unit,
    onShowSupport: () -> Unit
) {
    val context = LocalContext.current
    val openUrl: (String) -> Unit = { url ->
        runCatching {
            context.startActivity(Intent(Intent.ACTION_VIEW, url.toUri()))
        }
    }

    AppCard(Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f),
                modifier = Modifier.size(72.dp)
            ) {
                Image(
                    bitmap = appIcon,
                    contentDescription = stringResource(R.string.app_name),
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(8.dp)
                        .clip(RoundedCornerShape(16.dp))
                )
            }
            Spacer(Modifier.height(14.dp))
            Text(
                text = stringResource(R.string.app_name),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(Modifier.height(8.dp))
            Surface(
                shape = RoundedCornerShape(50),
                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)
            ) {
                Text(
                    text = stringResource(R.string.version_display, versionName),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 5.dp)
                )
            }
            Spacer(Modifier.height(12.dp))
            Text(
                text = stringResource(R.string.about_app_tagline),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(18.dp))
            Button(
                onClick = onCheckUpdates,
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.Transparent,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .clip(CircleShape)
                    .background(LocalAccentBrush.current)
            ) {
                Text(
                    text = stringResource(R.string.check_for_updates),
                    fontWeight = FontWeight.SemiBold
                )
            }
            Spacer(Modifier.height(10.dp))
            Text(
                text = stringResource(R.string.about_update_hint),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }

    Text(
        text = stringResource(R.string.get_involved),
        style = MaterialTheme.typography.labelMedium,
        fontWeight = FontWeight.Bold,
        letterSpacing = 0.8.sp,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(start = 6.dp, top = 4.dp)
    )

    AppCard(Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 6.dp)
        ) {
            AboutActionRow(
                icon = ImageVector.vectorResource(R.drawable.ic_github),
                title = stringResource(R.string.about_source_title),
                subtitle = stringResource(R.string.github_source_desc),
                onClick = { openUrl(REPOSITORY_URL) }
            )
            AboutActionRow(
                icon = Icons.Default.BugReport,
                title = stringResource(R.string.about_contact_title),
                subtitle = stringResource(R.string.about_contact_desc),
                onClick = { openUrl(TELEGRAM_URL) }
            )
            AboutActionRow(
                icon = Icons.Default.Favorite,
                title = stringResource(R.string.about_support_title),
                subtitle = stringResource(R.string.about_support_desc),
                onClick = onShowSupport
            )
            AboutActionRow(
                icon = Icons.Default.Info,
                title = stringResource(R.string.about_license_title),
                subtitle = stringResource(R.string.about_license_desc),
                onClick = { openUrl("$REPOSITORY_URL/blob/main/LICENSE") }
            )
        }
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 8.dp, bottom = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        AnimatedHeartCredit()
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun SupportBottomSheet(onDismiss: () -> Unit) {
    val context = LocalContext.current
    val openUrl: (String) -> Unit = { url ->
        onDismiss()
        runCatching {
            context.startActivity(Intent(Intent.ACTION_VIEW, url.toUri()))
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
                .padding(bottom = 28.dp)
        ) {
            Text(
                text = stringResource(R.string.support_sheet_title),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp)
            )
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
            ) {
                AboutActionRow(
                    icon = ImageVector.vectorResource(R.drawable.ic_upi),
                    title = stringResource(R.string.support_upi_title),
                    subtitle = stringResource(R.string.support_upi_desc),
                    onClick = { openUrl(UPI_URL) }
                )
                AboutActionRow(
                    icon = ImageVector.vectorResource(R.drawable.ic_paypal),
                    title = stringResource(R.string.support_paypal_title),
                    subtitle = stringResource(R.string.support_paypal_desc),
                    onClick = { openUrl(PAYPAL_URL) }
                )
                AboutActionRow(
                    icon = ImageVector.vectorResource(R.drawable.ic_kofi),
                    title = stringResource(R.string.support_kofi_title),
                    subtitle = stringResource(R.string.support_kofi_desc),
                    onClick = { openUrl(KOFI_URL) }
                )
            }
        }
    }
}
