package com.sipun.netspeedindicator.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsDraggedAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.CornerBasedShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.isSpecified
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.sipun.netspeedindicator.ui.theme.LocalGlassTint
import com.sipun.netspeedindicator.ui.theme.LocalLiquidGlassEnabled
import io.github.itshedimisawi.vitro.Glass
import io.github.itshedimisawi.vitro.GlassAppearance
import io.github.itshedimisawi.vitro.GlassBackdrop
import io.github.itshedimisawi.vitro.glassEffect
import kotlinx.coroutines.launch
import kotlin.math.abs

@Stable
class GlassOverlayHost {
    var owner by mutableStateOf<Any?>(null)
        private set
    var content by mutableStateOf<(@Composable () -> Unit)?>(null)
        private set

    fun show(owner: Any? = null, overlay: @Composable () -> Unit) {
        this.owner = owner
        content = overlay
    }

    fun clear(owner: Any? = null) {
        if (owner == null || this.owner === owner) {
            this.owner = null
            content = null
        }
    }
}

val LocalGlassBackdrop = compositionLocalOf<GlassBackdrop?> { null }
val LocalInsideGlassBackdrop = staticCompositionLocalOf { false }
val LocalGlassOverlayHost = compositionLocalOf<GlassOverlayHost?> { null }

enum class PillVariant { Tonal, Primary, Neutral }

@Composable
internal fun isDarkUi(): Boolean =
    MaterialTheme.colorScheme.background.luminance() < 0.5f

internal fun appGlassConfig(
    isDark: Boolean,
    interactive: Boolean = false,
    glassTint: Float = 0.42f,
    tint: Color = Color.Unspecified,
    clear: Boolean = false
): Glass {
    val resolvedTint = glassTint.coerceIn(0f, 1f)
    val base = if (clear) Glass.Clear else Glass.Regular
    val resolvedBlur = if (clear) {
        (6f + resolvedTint * 10f).dp
    } else {
        (8f + resolvedTint * 14f).dp
    }
    var glass = base.copy(
        blurRadius = resolvedBlur,
        appearance = if (isDark) GlassAppearance.Dark else GlassAppearance.Light,
        refractionHeight = if (clear) 12.dp else 14.dp,
        refractionAmount = if (clear) 24.dp else 30.dp,
        dispersion = 0.035f,
        saturation = if (clear) 1.24f else 1.32f,
        brightness = when {
            isDark -> 0.04f + resolvedTint * 0.04f
            clear -> 0.04f
            tint.isSpecified -> 0.06f
            else -> 0.08f + resolvedTint * 0.08f
        },
        highlightIntensity = if (isDark) 1.32f else 1.18f
    )
    glass = when {
        tint.isSpecified -> glass.tint(tint)
        isDark -> glass.tint(Color.White.copy(alpha = 0.06f + resolvedTint * 0.14f))
        !clear -> glass.tint(Color.White.copy(alpha = 0.22f + resolvedTint * 0.36f))
        else -> glass
    }
    if (interactive) glass = glass.interactive()
    if (!isDark) {
        glass = glass.copy(
            shadowRadius = if (tint.isSpecified) 10.dp else 8.dp,
            shadowOffset = if (tint.isSpecified) 3.dp else 2.dp,
            shadowOpacity = if (tint.isSpecified) 0.09f else 0.055f
        )
    }
    return glass
}

@Composable
internal fun rememberSpecularBorderBrush(): Brush {
    val isDark = isDarkUi()
    return remember(isDark) {
        if (isDark) {
            Brush.linearGradient(
                listOf(
                    Color.White.copy(alpha = 0.42f),
                    Color.White.copy(alpha = 0.14f),
                    Color.White.copy(alpha = 0.06f)
                ),
                start = Offset.Zero,
                end = Offset(420f, 420f)
            )
        } else {
            Brush.linearGradient(
                listOf(
                    Color.White.copy(alpha = 0.98f),
                    Color.White.copy(alpha = 0.45f),
                    Color.Black.copy(alpha = 0.08f)
                ),
                start = Offset.Zero,
                end = Offset(420f, 420f)
            )
        }
    }
}

@Composable
internal fun rememberAlphaHairlineColor(): Color =
    MaterialTheme.colorScheme.onSurface.copy(alpha = if (isDarkUi()) 0.12f else 0.10f)

@Composable
internal fun rememberGlassOverlayTint(): Color {
    val isDark = isDarkUi()
    val glassTint = LocalGlassTint.current.coerceIn(0f, 1f)
    return if (isDark) {
        MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.62f + glassTint * 0.26f)
    } else {
        Color.White.copy(alpha = 0.68f + glassTint * 0.24f)
    }
}

@Composable
internal fun rememberGlassInnerColor(): Color {
    return if (isDarkUi()) {
        Color.White.copy(alpha = 0.08f)
    } else {
        Color.White.copy(alpha = 0.62f)
    }
}

@Composable
internal fun glassContainerColor(isDark: Boolean, hasBackdrop: Boolean = true): Color = when {
    hasBackdrop && isDark -> MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.72f)
    hasBackdrop -> Color.White.copy(alpha = 0.86f)
    isDark -> MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.96f)
    else -> MaterialTheme.colorScheme.surface.copy(alpha = 0.96f)
}

@Composable
internal fun glassBorderStroke(isDark: Boolean): BorderStroke = BorderStroke(
    width = 0.85.dp,
    brush = rememberSpecularBorderBrush()
)

fun Modifier.pressScale(
    interactionSource: InteractionSource,
    pressedScale: Float = 0.96f
): Modifier = composed {
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) pressedScale else 1f,
        animationSpec = spring(dampingRatio = 0.56f, stiffness = Spring.StiffnessMediumLow),
        label = "press_scale"
    )
    graphicsLayer {
        scaleX = scale
        scaleY = scale
    }
}

private fun Modifier.blockSiblingTaps(): Modifier =
    pointerInput(Unit) {
        awaitPointerEventScope {
            while (true) {
                awaitPointerEvent()
            }
        }
    }

@Composable
fun Modifier.appGlassSurface(
    shape: CornerBasedShape = CircleShape,
    tint: Color = Color.Unspecified,
    interactive: Boolean = false,
    clear: Boolean = false,
    interactionSource: InteractionSource? = null,
    fallbackBackground: Color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.96f)
): Modifier {
    val isDark = isDarkUi()
    val glassEnabled = LocalLiquidGlassEnabled.current
    val backdrop = LocalGlassBackdrop.current
    val insideBackdrop = LocalInsideGlassBackdrop.current
    val glassTint = LocalGlassTint.current
    val specular = rememberSpecularBorderBrush()
    val hairline = rememberAlphaHairlineColor()
    return if (glassEnabled && backdrop != null && !insideBackdrop) {
        this
            .glassEffect(
                backdrop = backdrop,
                glass = appGlassConfig(
                    isDark = isDark,
                    interactive = interactive,
                    glassTint = glassTint,
                    tint = tint,
                    clear = clear
                ),
                shape = shape,
                interactionSource = interactionSource
            )
            .border(0.85.dp, specular, shape)
    } else {
        this
            .clip(shape)
            .background(fallbackBackground, shape)
            .border(0.85.dp, hairline, shape)
    }
}

@Composable
fun GlassSurface(
    modifier: Modifier = Modifier,
    shape: CornerBasedShape = RoundedCornerShape(28.dp),
    backdrop: GlassBackdrop? = LocalGlassBackdrop.current,
    interactive: Boolean = false,
    content: @Composable () -> Unit
) {
    val isDark = isDarkUi()
    val glassEnabled = LocalLiquidGlassEnabled.current && backdrop != null && !LocalInsideGlassBackdrop.current
    val glassTint = LocalGlassTint.current
    val glassModifier = if (glassEnabled) {
        Modifier.glassEffect(
            backdrop = backdrop,
            glass = appGlassConfig(isDark, interactive, glassTint),
            shape = shape
        )
    } else {
        Modifier
    }

    Surface(
        modifier = modifier.then(glassModifier),
        shape = shape,
        color = glassContainerColor(isDark, hasBackdrop = glassEnabled),
        tonalElevation = 0.dp,
        border = glassBorderStroke(isDark),
        content = content
    )
}

@Composable
fun ConcentricPillButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    variant: PillVariant = PillVariant.Tonal,
    height: Dp = 48.dp,
    inset: Dp = 4.dp,
    content: @Composable RowScope.() -> Unit
) {
    val primary = MaterialTheme.colorScheme.primary
    val onSurface = MaterialTheme.colorScheme.onSurface
    val outerRadius = height / 2f
    val innerRadius = (outerRadius - inset - 0.85.dp).coerceAtLeast(outerRadius / 2f)
    val outerShape = RoundedCornerShape(outerRadius)
    val innerShape = RoundedCornerShape(innerRadius)
    val (outerFill, outerBorder, innerFill, contentColor) = when (variant) {
        PillVariant.Tonal -> listOf(
            primary.copy(alpha = 0.08f),
            primary.copy(alpha = 0.24f),
            primary.copy(alpha = 0.16f),
            primary
        )
        PillVariant.Primary -> listOf(
            primary.copy(alpha = 0.16f),
            primary.copy(alpha = 0.34f),
            primary,
            MaterialTheme.colorScheme.onPrimary
        )
        PillVariant.Neutral -> listOf(
            onSurface.copy(alpha = 0.05f),
            onSurface.copy(alpha = 0.14f),
            onSurface.copy(alpha = 0.06f),
            onSurface
        )
    }
    val interactionSource = remember { MutableInteractionSource() }
    val hasGlass = LocalLiquidGlassEnabled.current &&
        LocalGlassBackdrop.current != null &&
        !LocalInsideGlassBackdrop.current

    Box(
        modifier = modifier
            .height(height)
            .pressScale(interactionSource, 0.96f)
            .graphicsLayer { alpha = if (enabled) 1f else 0.45f }
            .then(
                if (hasGlass) {
                    Modifier.appGlassSurface(
                        shape = outerShape,
                        tint = outerFill,
                        interactive = enabled,
                        interactionSource = interactionSource
                    )
                } else {
                    Modifier
                        .clip(outerShape)
                        .background(outerFill, outerShape)
                        .border(0.85.dp, outerBorder, outerShape)
                }
            )
            .clickable(
                enabled = enabled,
                interactionSource = interactionSource,
                indication = if (hasGlass) null else ripple(),
                onClick = onClick
            )
            .padding(inset),
        contentAlignment = Alignment.Center
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .clip(innerShape)
                .background(innerFill, innerShape)
                .padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally)
        ) {
            CompositionLocalProvider(LocalContentColor provides contentColor) {
                content()
            }
        }
    }
}

@Composable
fun GlassButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    content: @Composable RowScope.() -> Unit
) {
    ConcentricPillButton(
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        variant = PillVariant.Primary,
        content = content
    )
}

@Composable
fun GlassOutlinedButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable RowScope.() -> Unit
) {
    ConcentricPillButton(
        onClick = onClick,
        modifier = modifier,
        variant = PillVariant.Neutral,
        content = content
    )
}

@Composable
fun AppSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    checkedTrackColor: Color = MaterialTheme.colorScheme.primary
) {
    val isDark = isDarkUi()
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val trackColor by animateColorAsState(
        targetValue = when {
            checked -> checkedTrackColor
            isDark -> Color.White.copy(alpha = 0.20f)
            else -> Color.Black.copy(alpha = 0.14f)
        },
        animationSpec = tween(220),
        label = "switch_track_color"
    )
    val thumbWidth by animateDpAsState(
        targetValue = if (pressed) 30.dp else 24.dp,
        animationSpec = spring(dampingRatio = 0.62f, stiffness = 460f),
        label = "switch_thumb_width"
    )
    val thumbOffset by animateDpAsState(
        targetValue = if (checked) (52.dp - 3.dp - thumbWidth) else 3.dp,
        animationSpec = spring(dampingRatio = 0.60f, stiffness = 380f),
        label = "switch_thumb_offset"
    )

    Box(
        modifier = modifier
            .width(52.dp)
            .height(30.dp)
            .graphicsLayer { alpha = if (enabled) 1f else 0.45f }
            .clip(CircleShape)
            .background(trackColor, CircleShape)
            .border(
                0.75.dp,
                if (checked) Color.White.copy(alpha = 0.18f)
                else MaterialTheme.colorScheme.onSurface.copy(alpha = if (isDark) 0.12f else 0.08f),
                CircleShape
            )
            .clickable(
                enabled = enabled,
                role = Role.Switch,
                interactionSource = interactionSource,
                indication = null,
                onClick = { onCheckedChange(!checked) }
            ),
        contentAlignment = Alignment.CenterStart
    ) {
        Box(
            modifier = Modifier
                .offset { IntOffset(thumbOffset.roundToPx(), 0) }
                .width(thumbWidth)
                .height(24.dp)
                .shadow(3.dp, CircleShape, ambientColor = Color.Black.copy(alpha = 0.28f))
                .clip(CircleShape)
                .background(Color.White, CircleShape)
        )
    }
}

@Composable
fun LensLiftSliderThumb(
    interactionSource: InteractionSource,
    modifier: Modifier = Modifier
) {
    val isDark = isDarkUi()
    val pressed by interactionSource.collectIsPressedAsState()
    val dragged by interactionSource.collectIsDraggedAsState()
    val active = pressed || dragged
    val scaleX by animateFloatAsState(
        targetValue = if (active) 1.48f else 1f,
        animationSpec = spring(dampingRatio = 0.62f, stiffness = 420f),
        label = "thumb_scale_x"
    )
    val scaleY by animateFloatAsState(
        targetValue = if (active) 1.42f else 1f,
        animationSpec = spring(dampingRatio = 0.62f, stiffness = 420f),
        label = "thumb_scale_y"
    )
    val elevation by animateDpAsState(
        targetValue = if (active) 10.dp else 3.dp,
        animationSpec = spring(dampingRatio = 0.68f, stiffness = 400f),
        label = "thumb_elevation"
    )
    val fill by animateColorAsState(
        targetValue = if (active) {
            Color.White.copy(alpha = if (isDark) 0.24f else 0.44f)
        } else {
            Color.White
        },
        animationSpec = tween(160),
        label = "thumb_fill"
    )
    val rimBrush = remember(active) {
        if (active) {
            Brush.verticalGradient(
                listOf(Color.White.copy(alpha = 0.92f), Color.White.copy(alpha = 0.34f))
            )
        } else {
            Brush.verticalGradient(
                listOf(Color.White, Color.White.copy(alpha = 0.72f))
            )
        }
    }
    Box(
        modifier = modifier
            .width(28.dp)
            .height(18.dp)
            .graphicsLayer {
                this.scaleX = scaleX
                this.scaleY = scaleY
            }
            .shadow(elevation, CircleShape, ambientColor = Color.Black.copy(alpha = 0.25f))
            .clip(CircleShape)
            .background(fill, CircleShape)
            .border(1.2.dp, rimBrush, CircleShape)
    )
}

@Composable
fun LensLiftSliderTrack(
    fraction: Float,
    modifier: Modifier = Modifier
) {
    val activeColor = MaterialTheme.colorScheme.primary
    val inactiveColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.16f)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(6.dp)
            .clip(CircleShape)
            .background(inactiveColor, CircleShape)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(fraction.coerceIn(0f, 1f))
                .height(6.dp)
                .clip(CircleShape)
                .background(activeColor, CircleShape)
        )
    }
}

@Composable
fun GlassDialog(
    visible: Boolean,
    onDismissRequest: () -> Unit,
    dismissOnBackdropClick: Boolean = true,
    content: @Composable () -> Unit
) {
    val overlayHost = LocalGlassOverlayHost.current
    val owner = remember { Any() }
    val currentContent by rememberUpdatedState(content)
    val currentOnDismiss by rememberUpdatedState(onDismissRequest)
    val currentDismissOnBackdrop by rememberUpdatedState(dismissOnBackdropClick)

    if (overlayHost != null) {
        LaunchedEffect(visible, overlayHost) {
            if (visible) {
                overlayHost.show(owner) {
                    GlassDialogOverlay(
                        onDismissRequest = {
                            overlayHost.clear(owner)
                            currentOnDismiss()
                        },
                        dismissOnBackdropClick = currentDismissOnBackdrop,
                        content = currentContent
                    )
                }
            } else {
                overlayHost.clear(owner)
            }
        }
        DisposableEffect(overlayHost) {
            onDispose { overlayHost.clear(owner) }
        }
    } else if (visible) {
        GlassDialogOverlay(
            onDismissRequest = onDismissRequest,
            dismissOnBackdropClick = dismissOnBackdropClick,
            content = content
        )
    }
}

@Composable
private fun GlassDialogOverlay(
    onDismissRequest: () -> Unit,
    dismissOnBackdropClick: Boolean = true,
    content: @Composable () -> Unit
) {
    val isDark = isDarkUi()
    val scope = rememberCoroutineScope()
    val scale = remember { Animatable(0.94f) }
    val alpha = remember { Animatable(0f) }
    var dismissing by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        launch {
            scale.animateTo(
                1f,
                spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = 440f)
            )
        }
        launch { alpha.animateTo(1f, tween(180)) }
    }

    fun animateDismiss() {
        if (dismissing || !dismissOnBackdropClick) return
        dismissing = true
        scope.launch {
            launch { scale.animateTo(0.94f, tween(150)) }
            alpha.animateTo(0f, tween(150))
            onDismissRequest()
        }
    }

    BackHandler(enabled = dismissOnBackdropClick) { animateDismiss() }

    val dialogShape = RoundedCornerShape(28.dp)
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = (if (isDark) 0.44f else 0.22f) * alpha.value))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = { animateDismiss() }
                )
        )
        Box(
            modifier = Modifier
                .padding(horizontal = 24.dp, vertical = 24.dp)
                .widthIn(max = 460.dp)
                .fillMaxWidth()
                .graphicsLayer {
                    scaleX = scale.value
                    scaleY = scale.value
                    this.alpha = alpha.value
                }
                .clip(dialogShape)
                .blockSiblingTaps()
        ) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .appGlassSurface(
                        shape = dialogShape,
                        tint = rememberGlassOverlayTint(),
                        fallbackBackground = MaterialTheme.colorScheme.surfaceContainerHigh
                    )
            )
            CompositionLocalProvider(
                LocalContentColor provides MaterialTheme.colorScheme.onSurface,
                LocalInsideGlassBackdrop provides true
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
    val overlayHost = LocalGlassOverlayHost.current
    val owner = remember { Any() }
    val currentContent by rememberUpdatedState(content)
    val currentOnDismiss by rememberUpdatedState(onDismissRequest)

    if (overlayHost != null) {
        LaunchedEffect(visible, overlayHost) {
            if (visible) {
                overlayHost.show(owner) {
                    GlassBottomSheetOverlay(
                        onDismissRequest = {
                            overlayHost.clear(owner)
                            currentOnDismiss()
                        },
                        content = currentContent
                    )
                }
            } else {
                overlayHost.clear(owner)
            }
        }
        DisposableEffect(overlayHost) {
            onDispose { overlayHost.clear(owner) }
        }
    } else if (visible) {
        GlassBottomSheetOverlay(
            onDismissRequest = onDismissRequest,
            content = content
        )
    }
}

@Composable
private fun GlassBottomSheetOverlay(
    onDismissRequest: () -> Unit,
    content: @Composable ColumnScope.() -> Unit
) {
    val isDark = isDarkUi()
    val density = LocalDensity.current
    val scope = rememberCoroutineScope()
    val startOffsetPx = with(density) { 420.dp.toPx() }
    val dismissThresholdPx = with(density) { 120.dp.toPx() }
    val offsetY = remember { Animatable(startOffsetPx) }
    val scale = remember { Animatable(0.92f) }
    val backdropAlpha = remember { Animatable(0f) }
    var dragAccumulator by remember { mutableFloatStateOf(0f) }
    var dismissing by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        launch {
            offsetY.animateTo(
                0f,
                spring(dampingRatio = 0.62f, stiffness = Spring.StiffnessMediumLow)
            )
        }
        launch {
            scale.animateTo(
                1f,
                spring(dampingRatio = 0.58f, stiffness = Spring.StiffnessMediumLow)
            )
        }
        launch { backdropAlpha.animateTo(1f, tween(220)) }
    }

    fun animateDismiss() {
        if (dismissing) return
        dismissing = true
        scope.launch {
            launch { offsetY.animateTo(startOffsetPx, tween(220)) }
            launch { scale.animateTo(0.92f, tween(220)) }
            backdropAlpha.animateTo(0f, tween(220))
            onDismissRequest()
        }
    }

    BackHandler { animateDismiss() }

    val sheetShape = RoundedCornerShape(30.dp)
    val dragFraction = (offsetY.value.coerceAtLeast(0f) / startOffsetPx).coerceIn(0f, 1f)
    val upwardStretch = if (offsetY.value < 0f) {
        (abs(offsetY.value) / with(density) { 300.dp.toPx() }).coerceIn(0f, 0.04f)
    } else {
        0f
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Color.Black.copy(alpha = (if (isDark) 0.45f else 0.25f) * backdropAlpha.value * (1f - dragFraction))
                )
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = { animateDismiss() }
                )
        )

        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .widthIn(max = 560.dp)
                .fillMaxWidth()
                .statusBarsPadding()
                .navigationBarsPadding()
                .imePadding()
                .padding(horizontal = 10.dp, vertical = 10.dp)
                .graphicsLayer {
                    transformOrigin = TransformOrigin(0.5f, 1f)
                    translationY = offsetY.value
                    scaleX = scale.value * (1f - upwardStretch * 0.55f)
                    scaleY = scale.value * (1f + upwardStretch)
                }
                .pointerInput(Unit) {
                    detectVerticalDragGestures(
                        onDragStart = { dragAccumulator = offsetY.value },
                        onVerticalDrag = { change, dragAmount ->
                            change.consume()
                            val current = offsetY.value
                            val next = if (current + dragAmount < 0f) {
                                current + dragAmount * (0.28f / (1f + abs(current) / 90f))
                            } else {
                                current + dragAmount
                            }
                            dragAccumulator = next
                            scope.launch { offsetY.snapTo(next) }
                        },
                        onDragEnd = {
                            if (dragAccumulator > dismissThresholdPx) {
                                animateDismiss()
                            } else {
                                scope.launch {
                                    offsetY.animateTo(
                                        0f,
                                        spring(dampingRatio = 0.58f, stiffness = Spring.StiffnessMediumLow)
                                    )
                                }
                            }
                        },
                        onDragCancel = {
                            scope.launch {
                                offsetY.animateTo(
                                    0f,
                                    spring(dampingRatio = 0.58f, stiffness = Spring.StiffnessMediumLow)
                                )
                            }
                        }
                    )
                }
        ) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .appGlassSurface(
                        shape = sheetShape,
                        tint = rememberGlassOverlayTint(),
                        fallbackBackground = MaterialTheme.colorScheme.surfaceContainerHigh
                    )
            )
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .padding(top = 10.dp, bottom = 6.dp)
                        .width(36.dp)
                        .height(4.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.36f))
                )
                CompositionLocalProvider(
                    LocalContentColor provides MaterialTheme.colorScheme.onSurface,
                    LocalInsideGlassBackdrop provides true
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        content = content
                    )
                }
            }
        }
    }
}
