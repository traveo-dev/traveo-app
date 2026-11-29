package com.traveo.app.core.designsystem.shimmer

import android.provider.Settings
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.isSimple
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.addOutline
import androidx.compose.ui.graphics.drawscope.ContentDrawScope
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.findRootCoordinates
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.node.CompositionLocalConsumerModifierNode
import androidx.compose.ui.node.DrawModifierNode
import androidx.compose.ui.node.GlobalPositionAwareModifierNode
import androidx.compose.ui.node.ModifierNodeElement
import androidx.compose.ui.node.currentValueOf
import androidx.compose.ui.node.invalidateDraw
import androidx.compose.ui.platform.InspectorInfo
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.lerp
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

/**
 * Visual tone for shimmer surfaces.
 * Uses low-opacity neutral tints so placeholders adapt naturally to their underlying surface
 * without heavy grey contrast.
 */
enum class ShimmerTone {
    /** Default subtle shimmer for light (`#FFFFFF`, `#F6F6F6`) and dark theme surfaces. */
    Subtle,
    /** Subtle light-on-dark shimmer for dark hero cards (`#121212`) even in light mode. */
    OnDark,
    /** Translucent white shimmer for brand-colored (`#006AFF`) or image overlay elements. */
    OnBrand
}

object ShimmerDefaults {
    val Shape: Shape = RoundedCornerShape(8.dp)
    val TextShape: Shape = RoundedCornerShape(6.dp)
    const val DurationMillis: Int = 1550
    const val FadeOutMillis: Int = 220
    val BandWidth: Dp = 260.dp
    const val TiltSlope: Float = 0.35f
}

private val ShimmerEasing = CubicBezierEasing(0.37f, 0.0f, 0.2f, 1.0f)

private val LightSubtleBase = Color(0xFF121212).copy(alpha = 0.042f)
private val LightSubtleHighlight = Color(0xFF121212).copy(alpha = 0.010f)

private val DarkSubtleBase = Color.White.copy(alpha = 0.060f)
private val DarkSubtleHighlight = Color.White.copy(alpha = 0.130f)

private val OnDarkBase = Color.White.copy(alpha = 0.075f)
private val OnDarkHighlight = Color.White.copy(alpha = 0.165f)

private val OnBrandBase = Color.White.copy(alpha = 0.180f)
private val OnBrandHighlight = Color.White.copy(alpha = 0.340f)

private fun resolvePalette(tone: ShimmerTone, isDarkTheme: Boolean): Pair<Color, Color> = when (tone) {
    ShimmerTone.Subtle -> if (isDarkTheme) DarkSubtleBase to DarkSubtleHighlight else LightSubtleBase to LightSubtleHighlight
    ShimmerTone.OnDark -> OnDarkBase to OnDarkHighlight
    ShimmerTone.OnBrand -> OnBrandBase to OnBrandHighlight
}

@Stable
internal class ShimmerClock {
    var progress by mutableFloatStateOf(0f)
        internal set

    internal var subscriberCount by mutableIntStateOf(0)
        private set

    fun acquire() {
        subscriberCount++
    }

    fun release() {
        subscriberCount = (subscriberCount - 1).coerceAtLeast(0)
    }
}

@Stable
internal data class ShimmerThemeState(
    val clock: ShimmerClock,
    val isDarkTheme: Boolean
)

internal val LocalShimmerTheme = compositionLocalOf<ShimmerThemeState?> { null }

/**
 * Provides a single shared, reference-counted shimmer clock for the subtree.
 * Automatically pauses animation work (0 frame callbacks) when no shimmer is visible,
 * and respects system reduced-motion settings.
 */
@Composable
fun ShimmerHost(
    isDarkTheme: Boolean,
    content: @Composable () -> Unit
) {
    val isInspection = LocalInspectionMode.current
    val clock = remember { ShimmerClock().apply { if (isInspection) progress = 0.42f } }
    val isActive = clock.subscriberCount > 0 && !isInspection

    val context = LocalContext.current
    val animatorsEnabled = remember(context) {
        runCatching {
            Settings.Global.getFloat(
                context.contentResolver,
                Settings.Global.ANIMATOR_DURATION_SCALE,
                1f
            ) > 0f
        }.getOrDefault(true)
    }

    LaunchedEffect(isActive, animatorsEnabled) {
        if (!isActive) {
            clock.progress = if (isInspection) 0.42f else 0f
            return@LaunchedEffect
        }
        if (!animatorsEnabled) {
            clock.progress = 0.42f
            return@LaunchedEffect
        }
        val anim = Animatable(0f)
        while (true) {
            anim.snapTo(0f)
            anim.animateTo(
                targetValue = 1f,
                animationSpec = tween(
                    durationMillis = ShimmerDefaults.DurationMillis,
                    easing = ShimmerEasing
                )
            ) {
                clock.progress = value
            }
        }
    }

    val state = remember(clock, isDarkTheme) { ShimmerThemeState(clock, isDarkTheme) }
    CompositionLocalProvider(LocalShimmerTheme provides state) {
        content()
    }
}

/**
 * Applies a subtle, screen-synchronized shimmer placeholder over the modified composable
 * when [visible] is true, and smoothly crossfades to the real content when [visible] becomes false.
 *
 * Uses [Modifier.Node] with zero recompositions per animation frame and zero boilerplate:
 * attach directly to existing `Text`, `Image`, `Box`, or card elements.
 */
fun Modifier.shimmer(
    visible: Boolean = true,
    shape: Shape = ShimmerDefaults.Shape,
    tone: ShimmerTone = ShimmerTone.Subtle
): Modifier = this then ShimmerNodeElement(
    visible = visible,
    shape = shape,
    tone = tone
)

/**
 * Zero-boilerplate shimmer modifier that automatically follows the enclosing [TraveoRefreshBox]'s
 * loading state via [LocalTraveoLoading]—no need to thread `isLoading` through child composables.
 */
@Composable
fun Modifier.shimmerPlaceholder(
    shape: Shape = ShimmerDefaults.Shape,
    tone: ShimmerTone = ShimmerTone.Subtle
): Modifier = shimmer(
    visible = LocalTraveoLoading.current,
    shape = shape,
    tone = tone
)

/**
 * Convenience placeholder block for skeleton-only elements (e.g. standalone boxes or spacers).
 */
@Composable
fun ShimmerBox(
    modifier: Modifier = Modifier,
    shape: Shape = ShimmerDefaults.Shape,
    tone: ShimmerTone = ShimmerTone.Subtle
) {
    Box(
        modifier = modifier.shimmer(
            visible = true,
            shape = shape,
            tone = tone
        )
    )
}

/**
 * Multi-line staggered text placeholder so paragraphs look airy and natural rather than
 * a single heavy block.
 */
@Composable
fun ShimmerLines(
    modifier: Modifier = Modifier,
    lines: Int = 3,
    lineHeight: Dp = 12.dp,
    lineSpacing: Dp = 8.dp,
    lastLineFraction: Float = 0.62f,
    tone: ShimmerTone = ShimmerTone.Subtle
) {
    val lineFractions = remember(lines, lastLineFraction) {
        List(lines) { index ->
            when {
                index == lines - 1 -> lastLineFraction
                index % 3 == 1 -> 0.96f
                index % 3 == 2 -> 0.90f
                else -> 1f
            }
        }
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(lineSpacing)
    ) {
        lineFractions.forEach { fraction ->
            ShimmerBox(
                modifier = Modifier
                    .fillMaxWidth(fraction)
                    .height(lineHeight),
                shape = ShimmerDefaults.TextShape,
                tone = tone
            )
        }
    }
}

private data class ShimmerNodeElement(
    val visible: Boolean,
    val shape: Shape,
    val tone: ShimmerTone
) : ModifierNodeElement<ShimmerModifierNode>() {

    override fun create(): ShimmerModifierNode = ShimmerModifierNode(
        visible = visible,
        shape = shape,
        tone = tone
    )

    override fun update(node: ShimmerModifierNode) {
        node.update(visible = visible, shape = shape, tone = tone)
    }

    override fun InspectorInfo.inspectableProperties() {
        name = "shimmer"
        properties["visible"] = visible
        properties["shape"] = shape
        properties["tone"] = tone
    }
}

private class ShimmerModifierNode(
    private var visible: Boolean,
    private var shape: Shape,
    private var tone: ShimmerTone
) : Modifier.Node(),
    DrawModifierNode,
    GlobalPositionAwareModifierNode,
    CompositionLocalConsumerModifierNode {

    private var acquiredClock: ShimmerClock? = null
    private var fadeJob: Job? = null
    private val shimmerAlpha = Animatable(if (visible) 1f else 0f)

    private var rootOffset: Offset = Offset.Zero
    private var rootWidthPx: Float = 0f

    private var cachedSize: Size = Size.Unspecified
    private var cachedDirection: LayoutDirection? = null
    private var cachedShape: Shape? = null
    private var cachedOutline: Outline? = null
    private var cachedPath: Path? = null
    private val contentFadePaint = Paint()

    override fun onAttach() {
        if (visible) {
            acquireClock()
        }
    }

    override fun onDetach() {
        fadeJob?.cancel()
        fadeJob = null
        releaseClock()
    }

    override fun onReset() {
        fadeJob?.cancel()
        fadeJob = null
        releaseClock()
        rootOffset = Offset.Zero
        rootWidthPx = 0f
        cachedSize = Size.Unspecified
        cachedOutline = null
        cachedPath = null
    }

    fun update(visible: Boolean, shape: Shape, tone: ShimmerTone) {
        val visibilityChanged = this.visible != visible
        val visualChanged = this.shape != shape || this.tone != tone

        this.visible = visible
        this.shape = shape
        this.tone = tone

        if (visibilityChanged) {
            fadeJob?.cancel()
            fadeJob = null
            if (visible) {
                acquireClock()
                if (isAttached) {
                    coroutineScope.launch {
                        shimmerAlpha.snapTo(1f)
                        invalidateDraw()
                    }
                }
            } else if (isAttached) {
                fadeJob = coroutineScope.launch {
                    try {
                        shimmerAlpha.animateTo(
                            targetValue = 0f,
                            animationSpec = tween(
                                durationMillis = ShimmerDefaults.FadeOutMillis,
                                easing = FastOutSlowInEasing
                            )
                        )
                    } finally {
                        releaseClock()
                        invalidateDraw()
                    }
                }
            }
        }

        if (visibilityChanged || visualChanged) {
            invalidateDraw()
        }
    }

    override fun onGloballyPositioned(coordinates: LayoutCoordinates) {
        if (!coordinates.isAttached) return
        rootOffset = coordinates.positionInRoot()
        rootWidthPx = coordinates.findRootCoordinates().size.width.toFloat()
    }

    override fun ContentDrawScope.draw() {
        val alpha = shimmerAlpha.value
        if (!visible && alpha <= 0.001f) {
            drawContent()
            return
        }

        // Crossfade real content in while shimmer dissolves out (skip content entirely while loading).
        if (!visible) {
            val contentAlpha = (1f - alpha).coerceIn(0f, 1f)
            if (contentAlpha > 0.001f) {
                contentFadePaint.alpha = contentAlpha
                drawContext.canvas.saveLayer(
                    bounds = Rect(Offset.Zero, size),
                    paint = contentFadePaint
                )
                drawContent()
                drawContext.canvas.restore()
            }
        }

        val themeState = currentValueOf(LocalShimmerTheme)
        val isDark = themeState?.isDarkTheme ?: false
        val progress = themeState?.clock?.progress ?: 0.42f
        val (baseColor, highlightColor) = resolvePalette(tone, isDark)

        val bandWidthPx = ShimmerDefaults.BandWidth.toPx()
        val effectiveRootWidth = if (rootWidthPx > 0f) rootWidthPx else size.width
        val sweepX = lerp(
            start = -bandWidthPx,
            stop = effectiveRootWidth + bandWidthPx * 1.4f,
            fraction = progress
        )

        val halfBand = bandWidthPx * 0.5f
        val tilt = ShimmerDefaults.TiltSlope
        val centerLocalX = sweepX - rootOffset.x - rootOffset.y * tilt

        val brush = Brush.linearGradient(
            0.00f to baseColor,
            0.24f to baseColor,
            0.50f to highlightColor,
            0.76f to baseColor,
            1.00f to baseColor,
            start = Offset(centerLocalX - halfBand, -halfBand * tilt),
            end = Offset(centerLocalX + halfBand, halfBand * tilt),
            tileMode = TileMode.Clamp
        )

        val outline = obtainOutline(size, layoutDirection)
        drawOutlinedBrush(outline, brush, alpha)
    }

    private fun ContentDrawScope.obtainOutline(size: Size, layoutDirection: LayoutDirection): Outline {
        val current = cachedOutline
        if (current != null &&
            cachedSize == size &&
            cachedDirection == layoutDirection &&
            cachedShape == shape
        ) {
            return current
        }

        val created = shape.createOutline(size, layoutDirection, this)
        cachedSize = size
        cachedDirection = layoutDirection
        cachedShape = shape
        cachedOutline = created
        cachedPath = if (created is Outline.Rounded && created.roundRect.isSimple) {
            null
        } else {
            Path().apply { addOutline(created) }
        }
        return created
    }

    private fun ContentDrawScope.drawOutlinedBrush(
        outline: Outline,
        brush: Brush,
        alpha: Float
    ) {
        when (outline) {
            is Outline.Rectangle -> drawRect(brush = brush, alpha = alpha)
            is Outline.Rounded -> {
                if (outline.roundRect.isSimple) {
                    drawRoundRect(
                        brush = brush,
                        cornerRadius = outline.roundRect.topLeftCornerRadius,
                        alpha = alpha
                    )
                } else {
                    val path = cachedPath ?: Path().apply { addOutline(outline) }
                    clipPath(path) { drawRect(brush = brush, alpha = alpha) }
                }
            }
            is Outline.Generic -> {
                val path = cachedPath ?: Path().apply { addOutline(outline) }
                clipPath(path) { drawRect(brush = brush, alpha = alpha) }
            }
        }
    }

    private fun acquireClock() {
        val clock = currentValueOf(LocalShimmerTheme)?.clock ?: return
        if (acquiredClock !== clock) {
            acquiredClock?.release()
            clock.acquire()
            acquiredClock = clock
        }
    }

    private fun releaseClock() {
        acquiredClock?.release()
        acquiredClock = null
    }
}
