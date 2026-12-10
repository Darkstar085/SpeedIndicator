package com.sipun.netspeedindicator.ui.components

import androidx.activity.compose.PredictiveBackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.CornerBasedShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import com.sipun.netspeedindicator.ui.theme.LocalAccentBrush
import io.github.itshedimisawi.vitro.Glass
import io.github.itshedimisawi.vitro.GlassBackdrop
import io.github.itshedimisawi.vitro.glassEffect
import kotlinx.coroutines.CancellationException

val LocalGlassBackdrop = compositionLocalOf<GlassBackdrop?> { null }

internal fun appGlassConfig(isDark: Boolean, interactive: Boolean = false): Glass {
    val base = if (isDark) {
        Glass.Regular.copy(
            blurRadius = 26.dp,
            refractionHeight = 18.dp,
            refractionAmount = 34.dp,
            brightness = 0.16f,
            highlightIntensity = 1.55f
        )
    } else {
        Glass.Regular.copy(
            blurRadius = 26.dp,
            refractionHeight = 18.dp,
            refractionAmount = 30.dp,
            brightness = 0.30f,
            highlightIntensity = 1.45f
        )
    }
    return if (interactive) base.interactive() else base
}

@Composable
internal fun glassContainerColor(isDark: Boolean, hasBackdrop: Boolean = true): Color = when {
    hasBackdrop && isDark -> MaterialTheme.colorScheme.surface.copy(alpha = 0.72f)
    hasBackdrop -> MaterialTheme.colorScheme.surface.copy(alpha = 0.82f)
    isDark -> MaterialTheme.colorScheme.surface.copy(alpha = 0.94f)
    else -> MaterialTheme.colorScheme.surface.copy(alpha = 0.96f)
}

@Composable
internal fun glassBorderStroke(isDark: Boolean): BorderStroke = if (isDark) {
    BorderStroke(
        width = 1.3.dp,
        brush = Brush.verticalGradient(
            colors = listOf(
                MaterialTheme.colorScheme.onSurface.copy(alpha = 0.42f),
                MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.10f)
            )
        )
    )
} else {
    BorderStroke(
        width = 1.3.dp,
        brush = Brush.verticalGradient(
            colors = listOf(
                Color.White.copy(alpha = 0.98f),
                MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.32f)
            )
        )
    )
}

@Composable
fun GlassSurface(
    modifier: Modifier = Modifier,
    shape: CornerBasedShape = RoundedCornerShape(28.dp),
    backdrop: GlassBackdrop? = LocalGlassBackdrop.current,
    interactive: Boolean = false,
    content: @Composable () -> Unit
) {
    val isDark = MaterialTheme.colorScheme.surface.red < 0.5f
    val glassModifier = if (backdrop != null) {
        Modifier.glassEffect(
            backdrop = backdrop,
            glass = appGlassConfig(isDark, interactive),
            shape = shape
        )
    } else {
        Modifier
    }

    Surface(
        modifier = modifier.then(glassModifier),
        shape = shape,
        color = glassContainerColor(isDark, hasBackdrop = backdrop != null),
        tonalElevation = 0.dp,
        border = glassBorderStroke(isDark),
        content = content
    )
}

@Composable
fun GlassButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    backdrop: GlassBackdrop? = null,
    content: @Composable RowScope.() -> Unit
) {
    val shape = CircleShape
    Surface(
        modifier = modifier
            .height(48.dp)
            .clip(shape)
            .clickable(enabled = enabled, onClick = onClick),
        shape = shape,
        color = Color.Transparent,
        tonalElevation = 0.dp,
        border = BorderStroke(
            1.2.dp,
            Brush.verticalGradient(
                colors = listOf(
                    Color.White.copy(alpha = 0.50f),
                    Color.White.copy(alpha = 0.12f)
                )
            )
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(LocalAccentBrush.current, alpha = if (enabled) 1f else 0.45f),
            contentAlignment = Alignment.Center
        ) {
            CompositionLocalProvider(LocalContentColor provides MaterialTheme.colorScheme.onPrimary) {
                Row(
                    modifier = Modifier.padding(horizontal = 18.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                    content = content
                )
            }
        }
    }
}

@Composable
fun GlassOutlinedButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    backdrop: GlassBackdrop? = null,
    content: @Composable RowScope.() -> Unit
) {
    val isDark = MaterialTheme.colorScheme.surface.red < 0.5f
    val shape = CircleShape
    Surface(
        modifier = modifier
            .height(48.dp)
            .clip(shape)
            .clickable(onClick = onClick),
        shape = shape,
        color = if (isDark) {
            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
        } else {
            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.72f)
        },
        tonalElevation = 0.dp,
        border = glassBorderStroke(isDark)
    ) {
        CompositionLocalProvider(LocalContentColor provides MaterialTheme.colorScheme.onSurface) {
            Row(
                modifier = Modifier.padding(horizontal = 18.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
                content = content
            )
        }
    }
}

@Composable
fun GlassDialog(
    visible: Boolean,
    onDismissRequest: () -> Unit,
    content: @Composable () -> Unit
) {
    var backProgress by remember { mutableFloatStateOf(0f) }
    PredictiveBackHandler(enabled = visible) { progress ->
        try {
            progress.collect { backProgress = it.progress }
            backProgress = 0f
            onDismissRequest()
        } catch (_: CancellationException) {
            backProgress = 0f
        }
    }

    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(tween(200, easing = FastOutSlowInEasing)),
        exit = fadeOut(tween(150, easing = FastOutLinearInEasing))
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.55f * (1f - backProgress * 0.4f)))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onDismissRequest
                ),
            contentAlignment = Alignment.Center
        ) {
            GlassSurface(
                shape = RoundedCornerShape(28.dp),
                modifier = Modifier
                    .fillMaxWidth(0.88f)
                    .graphicsLayer {
                        val scale = 1f - backProgress * 0.08f
                        scaleX = scale
                        scaleY = scale
                        alpha = 1f - backProgress * 0.25f
                    }
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {}
                    )
            ) {
                content()
            }
        }
    }
}

@Composable
fun GlassBottomSheet(
    visible: Boolean,
    onDismissRequest: () -> Unit,
    content: @Composable ColumnScope.() -> Unit
) {
    var backProgress by remember { mutableFloatStateOf(0f) }
    PredictiveBackHandler(enabled = visible) { progress ->
        try {
            progress.collect { backProgress = it.progress }
            backProgress = 0f
            onDismissRequest()
        } catch (_: CancellationException) {
            backProgress = 0f
        }
    }

    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(tween(200, easing = FastOutSlowInEasing)),
        exit = fadeOut(tween(160, easing = FastOutLinearInEasing))
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.55f * (1f - backProgress * 0.4f)))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onDismissRequest
                ),
            contentAlignment = Alignment.BottomCenter
        ) {
            val sheetShape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
            GlassSurface(
                shape = sheetShape,
                modifier = Modifier
                    .animateEnterExit(
                        enter = slideInVertically(tween(260, easing = FastOutSlowInEasing)) { it / 2 },
                        exit = slideOutVertically(tween(200, easing = FastOutLinearInEasing)) { it / 2 }
                    )
                    .graphicsLayer {
                        translationY = backProgress * 160f
                    }
                    .fillMaxWidth()
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {}
                    )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(top = 12.dp, bottom = 24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .width(40.dp)
                            .height(4.dp)
                            .background(
                                MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f),
                                CircleShape
                            )
                    )
                    content()
                }
            }
        }
    }
}
