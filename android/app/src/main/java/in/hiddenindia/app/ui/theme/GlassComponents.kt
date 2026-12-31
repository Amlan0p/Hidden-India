package `in`.hiddenindia.app.ui.theme

import android.os.SystemClock
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationVector1D
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.ClipOp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sqrt

/**
 * Shared Midnight Indigo Glass / Cloud Periwinkle Frost styling primitives.
 * Works smoothly down to minSdk 24 (uses layered translucency + directional
 * specular borders + subtle ambient depth gradients so scrolling stays 60fps).
 */

private val CachedAccentGradientBrush: Brush = Brush.horizontalGradient(
    colors = listOf(GlassBlue, GlassPeriwinkle, GlassViolet)
)

private val CachedAccentDiagonalBrush: Brush = Brush.linearGradient(
    colors = listOf(GlassBlue, GlassViolet)
)

fun accentGradientBrush(): Brush = CachedAccentGradientBrush

fun accentDiagonalBrush(): Brush = CachedAccentDiagonalBrush

fun glassBackdropBrush(isDark: Boolean): Brush = if (isDark) {
    Brush.verticalGradient(
        0.0f to Color(0xFF000000),
        1.0f to Color(0xFF000000)
    )
} else {
    Brush.verticalGradient(
        0.0f to Color(0xFFE7EDFF),
        0.35f to Color(0xFFF0F4FE),
        0.75f to Color(0xFFF4F6FC),
        1.0f to Color(0xFFEDF1FC)
    )
}

fun sosBackdropBrush(isDark: Boolean): Brush = if (isDark) {
    Brush.verticalGradient(
        0.0f to Color(0xFF420C16),
        0.36f to Color(0xFF1A060B),
        0.74f to Color(0xFF070205),
        1.0f to Color(0xFF000000)
    )
} else {
    Brush.verticalGradient(
        0.0f to Color(0xFFFFE4E6),
        0.45f to Color(0xFFFFF1F2),
        1.0f to Color(0xFFF5F6FC)
    )
}

fun glassBorderBrush(isDark: Boolean, alphaBoost: Float = 1f): Brush = if (isDark) {
    Brush.verticalGradient(
        0.0f to Color.White.copy(alpha = (0.26f * alphaBoost).coerceIn(0f, 1f)),
        0.5f to Color(0xFF93ADFF).copy(alpha = (0.16f * alphaBoost).coerceIn(0f, 1f)),
        1.0f to Color(0xFF6B7FD4).copy(alpha = (0.09f * alphaBoost).coerceIn(0f, 1f))
    )
} else {
    Brush.verticalGradient(
        0.0f to Color.White.copy(alpha = (0.95f * alphaBoost).coerceIn(0f, 1f)),
        1.0f to Color(0xFF6B82D6).copy(alpha = (0.22f * alphaBoost).coerceIn(0f, 1f))
    )
}

fun glassFillColor(isDark: Boolean, elevated: Boolean = false): Color = when {
    isDark && elevated -> DarkGlassFillElevated
    isDark -> DarkGlassFill
    elevated -> LightGlassFillElevated
    else -> LightGlassFill
}

@Composable
fun Modifier.glassPanel(
    cornerRadius: Dp = 20.dp,
    elevated: Boolean = false,
    borderAlpha: Float = 1f,
    overrideFill: Color? = null,
    isDark: Boolean = LocalHiddenIndiaIsDark.current
): Modifier {
    val shape = RoundedCornerShape(cornerRadius)
    val fill = overrideFill ?: glassFillColor(isDark, elevated)
    return this
        .clip(shape)
        .background(fill)
        .border(
            width = 1.dp,
            brush = glassBorderBrush(isDark, borderAlpha),
            shape = shape
        )
}

@Composable
fun Modifier.glassShape(
    shape: Shape,
    elevated: Boolean = false,
    borderAlpha: Float = 1f,
    overrideFill: Color? = null,
    isDark: Boolean = LocalHiddenIndiaIsDark.current
): Modifier {
    val fill = overrideFill ?: glassFillColor(isDark, elevated)
    return this
        .clip(shape)
        .background(fill)
        .border(
            width = 1.dp,
            brush = glassBorderBrush(isDark, borderAlpha),
            shape = shape
        )
}

/**
 * Full-screen canvas behind every screen.
 * Dark mode: true AMOLED #000000 base with faint, localized indigo & violet glow orbs
 * so OLED black dominates while glass cards still catch subtle depth.
 * Light mode: airy Cloud Periwinkle Frost gradient.
 */
@Composable
fun GlassAmbientBackground(
    modifier: Modifier = Modifier,
    isDark: Boolean = LocalHiddenIndiaIsDark.current,
    content: @Composable () -> Unit
) {
    val backdropBrush = remember(isDark) { glassBackdropBrush(isDark) }
    val topOrbBrush = remember(isDark) {
        Brush.radialGradient(
            colors = if (isDark) listOf(
                Color(0xFF3949AB).copy(alpha = 0.16f),
                Color.Transparent
            ) else listOf(
                Color(0xFF6B8AFF).copy(alpha = 0.14f),
                Color.Transparent
            ),
            center = Offset(880f, 160f),
            radius = 560f
        )
    }
    val leftOrbBrush = remember(isDark) {
        Brush.radialGradient(
            colors = if (isDark) listOf(
                Color(0xFF5B3FC4).copy(alpha = 0.11f),
                Color.Transparent
            ) else listOf(
                Color(0xFF8B6BFF).copy(alpha = 0.10f),
                Color.Transparent
            ),
            center = Offset(140f, 520f),
            radius = 500f
        )
    }
    Box(
        modifier = modifier
            .fillMaxSize()
            .drawBehind {
                drawRect(brush = backdropBrush)
                drawRect(brush = topOrbBrush)
                drawRect(brush = leftOrbBrush)
            }
    ) {
        androidx.compose.runtime.CompositionLocalProvider(
            androidx.compose.material3.LocalContentColor provides MaterialTheme.colorScheme.onBackground
        ) {
            content()
        }
    }
}

/**
 * Conditionally paints the matching opaque ambient backdrop inside the draw phase only
 * (zero recomposition, zero overdraw while idle). Used so sliding tabs cleanly cover the
 * previous tab during transitions without transparent bleed-through.
 */
@Composable
fun Modifier.glassTransitionBackdrop(
    isDark: Boolean,
    isActive: () -> Boolean
): Modifier {
    val backdropBrush = remember(isDark) { glassBackdropBrush(isDark) }
    val topOrbBrush = remember(isDark) {
        Brush.radialGradient(
            colors = if (isDark) listOf(
                Color(0xFF3949AB).copy(alpha = 0.16f),
                Color.Transparent
            ) else listOf(
                Color(0xFF6B8AFF).copy(alpha = 0.14f),
                Color.Transparent
            ),
            center = Offset(880f, 160f),
            radius = 560f
        )
    }
    val leftOrbBrush = remember(isDark) {
        Brush.radialGradient(
            colors = if (isDark) listOf(
                Color(0xFF5B3FC4).copy(alpha = 0.11f),
                Color.Transparent
            ) else listOf(
                Color(0xFF8B6BFF).copy(alpha = 0.10f),
                Color.Transparent
            ),
            center = Offset(140f, 520f),
            radius = 500f
        )
    }
    val edgeColor = remember(isDark) {
        if (isDark) Color.White.copy(alpha = 0.14f) else Color(0xFF4D6BFF).copy(alpha = 0.16f)
    }
    return this.drawBehind {
        if (isActive()) {
            drawRect(brush = backdropBrush)
            drawRect(brush = topOrbBrush)
            drawRect(brush = leftOrbBrush)
            drawLine(color = edgeColor, start = Offset(0f, 0f), end = Offset(0f, size.height), strokeWidth = 2f)
            drawLine(color = edgeColor, start = Offset(size.width, 0f), end = Offset(size.width, size.height), strokeWidth = 2f)
        }
    }
}

@Composable
fun GlassGradientButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    leadingIcon: ImageVector? = null,
    trailingIcon: ImageVector? = null,
    enabled: Boolean = true,
    height: Dp = 52.dp,
    brush: Brush = accentGradientBrush()
) {
    Box(
        modifier = modifier
            .height(height)
            .shadow(
                elevation = if (enabled) 10.dp else 0.dp,
                shape = RoundedCornerShape(50),
                ambientColor = GlassViolet.copy(alpha = 0.35f),
                spotColor = GlassBlue.copy(alpha = 0.45f)
            )
            .clip(RoundedCornerShape(50))
            .background(
                if (enabled) brush else Brush.horizontalGradient(
                    listOf(Color.Gray.copy(alpha = 0.4f), Color.Gray.copy(alpha = 0.3f))
                )
            )
            .border(
                width = 0.8.dp,
                color = Color.White.copy(alpha = if (enabled) 0.28f else 0.08f),
                shape = RoundedCornerShape(50)
            )
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 24.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (leadingIcon != null) {
                Icon(
                    imageVector = leadingIcon,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(8.dp))
            }
            Text(
                text = text,
                color = Color.White,
                fontFamily = Inter,
                fontWeight = FontWeight.SemiBold,
                fontSize = 15.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (trailingIcon != null) {
                Spacer(Modifier.width(8.dp))
                Icon(
                    imageVector = trailingIcon,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
fun GlassIconCircle(
    icon: ImageVector,
    contentDescription: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 40.dp,
    iconSize: Dp = 20.dp,
    tint: Color = MaterialTheme.colorScheme.onSurface,
    overrideFill: Color? = null,
    isDark: Boolean = LocalHiddenIndiaIsDark.current
) {
    Box(
        modifier = modifier
            .size(size)
            .glassShape(
                shape = CircleShape,
                elevated = true,
                overrideFill = overrideFill,
                isDark = isDark
            )
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = tint,
            modifier = Modifier.size(iconSize)
        )
    }
}

/** Easing matching ReactBits Rubber Segment (`cubic-bezier(0.23, 1, 0.32, 1)`). */
val RubberEaseOut = CubicBezierEasing(0.23f, 1f, 0.32f, 1f)

/**
 * Dual-edge elastic pill state inspired by ReactBits Rubber Segment:
 * - Independent leading & trailing `Animatable` edges (`leftPx`, `rightPx`)
 * - 2-phase tap transition: dilation/stretch (`190ms` ease-out) -> spring handoff (`105ms`)
 *   with trailing-edge arrival squash (`squashPx`) that relaxes smoothly to exact slot bounds
 * - Draggable thumb with hyperbolic edge rubber-banding and momentum flick selection
 */
@Stable
class RubberSegmentState internal constructor(
    val leftPx: Animatable<Float, AnimationVector1D>,
    val rightPx: Animatable<Float, AnimationVector1D>,
    internal val slotWidthPx: Float,
    internal val slotCount: Int,
    internal val squashPx: Float,
    internal val stretchFactor: Float,
    internal val slopPx: Float,
    internal val flickVelocityPx: Float,
    internal val maxVelocityPx: Float
) {
    val innerWidthPx: Float get() = slotWidthPx * slotCount
    var isHeld by mutableStateOf(false)
        internal set
    internal var animJob: Job? = null
    internal var lastDragTarget: Int? = null
    internal var prevIndex: Int = 0
    internal val clipPath: Path = Path()
}

@Composable
fun rememberRubberSegmentState(
    slotCount: Int,
    selectedIndex: Int,
    slotWidthPx: Float,
    squashDp: Dp = 3.dp,
    stretchFactor: Float = 1.0f
): RubberSegmentState {
    val density = LocalDensity.current
    val scope = rememberCoroutineScope()
    val safeIndex = selectedIndex.coerceIn(0, (slotCount - 1).coerceAtLeast(0))
    val initialLeft = safeIndex * slotWidthPx
    val initialRight = initialLeft + slotWidthPx

    val leftAnim = remember { Animatable(initialLeft) }
    val rightAnim = remember { Animatable(initialRight) }

    val squashPx = with(density) { squashDp.toPx() }
    val slopPx = with(density) { 10.dp.toPx() }
    val flickVelocityPx = with(density) { 110.dp.toPx() }
    val maxVelocityPx = with(density) { 2400.dp.toPx() }

    val state = remember(slotCount, slotWidthPx, squashPx, stretchFactor) {
        RubberSegmentState(
            leftPx = leftAnim,
            rightPx = rightAnim,
            slotWidthPx = slotWidthPx,
            slotCount = slotCount,
            squashPx = squashPx,
            stretchFactor = stretchFactor,
            slopPx = slopPx,
            flickVelocityPx = flickVelocityPx,
            maxVelocityPx = maxVelocityPx
        ).apply { prevIndex = safeIndex }
    }

    // Keep edges snapped if width/slotCount changes (e.g. orientation change or first layout).
    LaunchedEffect(slotWidthPx, slotCount) {
        if (slotWidthPx <= 0f || slotCount <= 0) return@LaunchedEffect
        val targetL = safeIndex * slotWidthPx
        state.animJob?.cancel()
        leftAnim.snapTo(targetL)
        rightAnim.snapTo(targetL + slotWidthPx)
        state.prevIndex = safeIndex
    }

    // Trigger snappy 2-phase rubber stretch -> squash landing whenever selectedIndex changes externally/by tap.
    LaunchedEffect(safeIndex, slotWidthPx, slotCount) {
        if (slotWidthPx <= 0f || slotCount <= 0) return@LaunchedEffect
        if (state.lastDragTarget == safeIndex) {
            state.lastDragTarget = null
            state.prevIndex = safeIndex
            return@LaunchedEffect
        }
        val from = state.prevIndex
        state.prevIndex = safeIndex
        if (from == safeIndex) return@LaunchedEffect
        state.launchRubberTransition(
            scope = scope,
            from = from,
            to = safeIndex,
            momentum = false,
            initialVelocity = 0f
        )
    }

    return state
}

internal fun RubberSegmentState.launchRubberTransition(
    scope: kotlinx.coroutines.CoroutineScope,
    from: Int,
    to: Int,
    momentum: Boolean,
    initialVelocity: Float
) {
    if (slotWidthPx <= 0f || slotCount <= 0) return
    animJob?.cancel()

    val clampedTo = to.coerceIn(0, slotCount - 1)
    val aL = leftPx.value
    val aR = rightPx.value
    val bL = clampedTo * slotWidthPx
    val bR = bL + slotWidthPx
    val movingRight = bL >= aL
    val dir = if (movingRight) 1f else -1f

    // Snappy, zero-overshoot springs: keeps the sleek glide-stretch while moving,
    // then lands directly on the exact tab edge without moving past and bouncing back.
    val leadSpring = spring<Float>(
        dampingRatio = Spring.DampingRatioNoBouncy,
        stiffness = 1150f
    )
    val trailSpring = spring<Float>(
        dampingRatio = Spring.DampingRatioNoBouncy,
        stiffness = 780f
    )
    val momentumSpring = spring<Float>(
        dampingRatio = Spring.DampingRatioNoBouncy,
        stiffness = 950f
    )

    animJob = scope.launch {
        var phase1LeftVel = 0f
        var phase1RightVel = 0f
        if (!momentum) {
            // Brief stretch lead so the pill glides organically across tabs (zero overshoot).
            val dist = abs(clampedTo - from).coerceAtLeast(1)
            val u = (stretchFactor * 0.85f / sqrt(dist.toFloat())).coerceIn(0f, 1f)
            val dilateL = bL + (minOf(aL, bL) - bL) * u
            val dilateR = bR + (maxOf(aR, bR) - bR) * u

            val dLeft = launch { leftPx.animateTo(dilateL, tween(80, easing = RubberEaseOut)) }
            val dRight = launch { rightPx.animateTo(dilateR, tween(80, easing = RubberEaseOut)) }

            delay(38L)
            phase1LeftVel = leftPx.velocity
            phase1RightVel = rightPx.velocity
            dLeft.cancel()
            dRight.cancel()
        }

        val leadVel = if (momentum) {
            initialVelocity.coerceIn(-maxVelocityPx, maxVelocityPx)
        } else {
            (if (movingRight) phase1RightVel else phase1LeftVel).coerceIn(-maxVelocityPx, maxVelocityPx)
        }
        val trailVel = if (momentum) {
            (initialVelocity * 0.65f).coerceIn(-maxVelocityPx, maxVelocityPx)
        } else {
            (if (movingRight) phase1LeftVel else phase1RightVel).coerceIn(-maxVelocityPx, maxVelocityPx)
        }

        val activeLeadSpring = if (momentum) momentumSpring else leadSpring
        val activeTrailSpring = if (momentum) momentumSpring else trailSpring

        val leadJob = launch {
            if (movingRight) {
                rightPx.animateTo(bR, activeLeadSpring, initialVelocity = leadVel)
            } else {
                leftPx.animateTo(bL, activeLeadSpring, initialVelocity = leadVel)
            }
        }
        val trailJob = launch {
            if (movingRight) {
                leftPx.animateTo(bL, activeTrailSpring, initialVelocity = trailVel)
            } else {
                rightPx.animateTo(bR, activeTrailSpring, initialVelocity = trailVel)
            }
        }
        leadJob.join()
        trailJob.join()
    }
}

/**
 * Masks an overlay layer strictly to the rubber pill bounds `[leftPx, rightPx]`
 * so active text/icons invert cleanly with zero stretching, distortion, or per-frame allocation.
 */
fun Modifier.rubberSegmentClip(
    state: RubberSegmentState,
    cornerRadiusPx: Float,
    insetHorizontalPx: Float = 0f,
    insetVerticalPx: Float = 0f
): Modifier = drawWithContent {
    val l = (state.leftPx.value + insetHorizontalPx).coerceIn(0f, size.width)
    val r = (state.rightPx.value - insetHorizontalPx).coerceIn(l, size.width)
    val t = insetVerticalPx.coerceIn(0f, size.height)
    val b = (size.height - insetVerticalPx).coerceIn(t, size.height)
    val w = (r - l).coerceAtLeast(0f)
    val h = (b - t).coerceAtLeast(0f)
    val cr = cornerRadiusPx.coerceAtMost(w / 2f).coerceAtMost(h / 2f)
    state.clipPath.reset()
    state.clipPath.addRoundRect(
        RoundRect(left = l, top = t, right = r, bottom = b, cornerRadius = CornerRadius(cr, cr))
    )
    clipPath(state.clipPath) {
        this@drawWithContent.drawContent()
    }
}

/**
 * Inverse mask that punches out the rubber pill bounds `[leftPx, rightPx]` from the idle layer
 * so translucent pills never show ghosted outlined icons or muted text underneath.
 */
fun Modifier.rubberSegmentInverseClip(
    state: RubberSegmentState,
    cornerRadiusPx: Float,
    insetHorizontalPx: Float = 0f,
    insetVerticalPx: Float = 0f,
    active: Boolean = true
): Modifier = if (!active) this else drawWithContent {
    val l = (state.leftPx.value + insetHorizontalPx).coerceIn(0f, size.width)
    val r = (state.rightPx.value - insetHorizontalPx).coerceIn(l, size.width)
    val t = insetVerticalPx.coerceIn(0f, size.height)
    val b = (size.height - insetVerticalPx).coerceIn(t, size.height)
    val w = (r - l).coerceAtLeast(0f)
    val h = (b - t).coerceAtLeast(0f)
    val cr = cornerRadiusPx.coerceAtMost(w / 2f).coerceAtMost(h / 2f)
    state.clipPath.reset()
    state.clipPath.addRoundRect(
        RoundRect(left = l, top = t, right = r, bottom = b, cornerRadius = CornerRadius(cr, cr))
    )
    clipPath(state.clipPath, clipOp = ClipOp.Difference) {
        this@drawWithContent.drawContent()
    }
}

/**
 * Composable-scoped drag modifier that safely launches momentum landing coroutines
 * and feeds exact pointer velocity into the Rubber Segment physics with zero frame lag.
 */
@Composable
fun Modifier.rememberRubberSegmentDrag(
    state: RubberSegmentState,
    selectedIndex: Int,
    enabled: Boolean = true,
    onSelect: (Int) -> Unit
): Modifier {
    val scope = rememberCoroutineScope()
    if (!enabled || state.slotWidthPx <= 0f || state.slotCount <= 1) return this
    return this.pointerInput(state, selectedIndex) {
        val velocityTracker = VelocityTracker()
        var holding = false
        var grabOffsetX = 0f

        detectHorizontalDragGestures(
            onDragStart = { startOffset ->
                val x = startOffset.x
                holding = x in (state.leftPx.value - state.slopPx)..(state.rightPx.value + state.slopPx)
                if (!holding) return@detectHorizontalDragGestures
                state.animJob?.cancel()
                state.isHeld = true
                grabOffsetX = x - state.leftPx.value
                velocityTracker.resetTracking()
            },
            onHorizontalDrag = { change, _ ->
                if (!holding) return@detectHorizontalDragGestures
                change.consume()
                velocityTracker.addPosition(change.uptimeMillis, change.position)

                val w = state.slotWidthPx
                val maxLeft = (state.innerWidthPx - w).coerceAtLeast(0f)
                val rawLeft = change.position.x - grabOffsetX
                val rubber = 0.55f

                val (nextL, nextR) = when {
                    rawLeft < 0f -> {
                        val over = -rawLeft
                        val compress = (over * w * rubber) / (w + rubber * over)
                        0f to (w - compress).coerceAtLeast(w * 0.48f)
                    }
                    rawLeft > maxLeft -> {
                        val over = rawLeft - maxLeft
                        val compress = (over * w * rubber) / (w + rubber * over)
                        (maxLeft + compress).coerceAtMost(state.innerWidthPx - w * 0.48f) to state.innerWidthPx
                    }
                    else -> rawLeft to (rawLeft + w)
                }
                scope.launch(start = CoroutineStart.UNDISPATCHED) {
                    state.leftPx.snapTo(nextL)
                    state.rightPx.snapTo(nextR)
                }
            },
            onDragEnd = {
                if (!holding) return@detectHorizontalDragGestures
                holding = false
                state.isHeld = false

                val vx = velocityTracker.calculateVelocity().x
                val isFlick = abs(vx) > state.flickVelocityPx
                // ReactBits glide = 75 -> d = 1 - 0.1 * 0.05^0.75 ~= 0.98943 (~94ms projection)
                val d = 1f - 0.1f * 0.05f.pow(0.75f)
                val projectedLeft = state.leftPx.value + (vx / 1000f) * (d / (1f - d))
                var target = (projectedLeft / state.slotWidthPx).roundToInt().coerceIn(0, state.slotCount - 1)
                if (isFlick && target == selectedIndex) {
                    target = (selectedIndex + if (vx > 0f) 1 else -1).coerceIn(0, state.slotCount - 1)
                }

                state.lastDragTarget = target
                state.prevIndex = target
                if (target != selectedIndex) onSelect(target)
                state.launchRubberTransition(
                    scope = scope,
                    from = selectedIndex,
                    to = target,
                    momentum = isFlick,
                    initialVelocity = vx
                )
            },
            onDragCancel = {
                if (!holding) return@detectHorizontalDragGestures
                holding = false
                state.isHeld = false
                state.launchRubberTransition(
                    scope = scope,
                    from = selectedIndex,
                    to = selectedIndex,
                    momentum = false,
                    initialVelocity = 0f
                )
            }
        )
    }
}

@Composable
fun GlassSegmentedTabs(
    tabs: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    isDark: Boolean = LocalHiddenIndiaIsDark.current
) {
    if (tabs.isEmpty()) return
    val density = LocalDensity.current
    val pillBrush = remember { accentGradientBrush() }

    BoxWithConstraints(
        modifier = modifier
            .height(42.dp)
            .glassPanel(cornerRadius = 50.dp, elevated = false, isDark = isDark)
            .padding(4.dp)
    ) {
        val segmentWidthPx = with(density) { (maxWidth / tabs.size).toPx() }
        val thumbRadiusPx = with(density) { maxHeight.toPx() / 2f }
        val rubberState = rememberRubberSegmentState(
            slotCount = tabs.size,
            selectedIndex = selectedIndex,
            slotWidthPx = segmentWidthPx,
            squashDp = 3.dp,
            stretchFactor = 1.0f
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .rememberRubberSegmentDrag(
                    state = rubberState,
                    selectedIndex = selectedIndex,
                    onSelect = onSelect
                )
        ) {
            // Layer 1: Base interactive track with muted labels + crisp 0.96 press feedback
            Row(
                modifier = Modifier.fillMaxSize(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                tabs.forEachIndexed { index, label ->
                    val selected = index == selectedIndex
                    val interactionSource = remember { MutableInteractionSource() }
                    val pressed by interactionSource.collectIsPressedAsState()
                    val pressScale by animateFloatAsState(
                        targetValue = if (pressed && !selected) 0.96f else 1f,
                        animationSpec = tween(durationMillis = 100, easing = RubberEaseOut),
                        label = "seg_press_$index"
                    )
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clip(RoundedCornerShape(50))
                            .clickable(
                                interactionSource = interactionSource,
                                indication = null,
                                onClick = { onSelect(index) }
                            )
                            .graphicsLayer {
                                scaleX = pressScale
                                scaleY = pressScale
                            }
                            .padding(horizontal = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = label,
                            fontFamily = Inter,
                            fontWeight = FontWeight.Medium,
                            fontSize = 13.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Layer 2: Rubber-stretched gradient thumb + crisp clipped white active labels
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .drawBehind {
                        val l = rubberState.leftPx.value.coerceIn(0f, size.width)
                        val r = rubberState.rightPx.value.coerceIn(l, size.width)
                        val w = (r - l).coerceAtLeast(0f)
                        val cr = thumbRadiusPx.coerceAtMost(w / 2f).coerceAtMost(size.height / 2f)
                        drawRoundRect(
                            brush = pillBrush,
                            topLeft = Offset(l, 0f),
                            size = Size(w, size.height),
                            cornerRadius = CornerRadius(cr, cr)
                        )
                    }
                    .rubberSegmentClip(state = rubberState, cornerRadiusPx = thumbRadiusPx)
            ) {
                Row(
                    modifier = Modifier.fillMaxSize(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    tabs.forEach { label ->
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .padding(horizontal = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = label,
                                fontFamily = Inter,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 13.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                color = Color.White
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun GlassCategoryTile(
    label: String,
    icon: ImageVector,
    tint: Color,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isDark: Boolean = LocalHiddenIndiaIsDark.current
) {
    val shape = RoundedCornerShape(18.dp)
    Column(
        modifier = modifier
            .clip(shape)
            .background(
                if (selected) tint.copy(alpha = if (isDark) 0.24f else 0.16f)
                else glassFillColor(isDark, elevated = false)
            )
            .border(
                width = if (selected) 1.5.dp else 1.dp,
                color = if (selected) tint.copy(alpha = 0.78f) else tint.copy(alpha = if (isDark) 0.28f else 0.22f),
                shape = shape
            )
            .clickable(onClick = onClick)
            .padding(vertical = 12.dp, horizontal = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(tint.copy(alpha = if (isDark) 0.18f else 0.14f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = tint,
                modifier = Modifier.size(20.dp)
            )
        }
        Text(
            text = label,
            fontFamily = Inter,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
            fontSize = 11.sp,
            color = if (selected && isDark) Color.White else MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

private val LatticeEaseInOut = CubicBezierEasing(0.4f, 0f, 0.3f, 1f)
private val LatticeOrbit3x3: List<Int?> = listOf(0, 1, 2, 7, null, 3, 6, 5, 4)

/**
 * ReactBits Lattice Loader dot matrix (`3x3 orbit`, `step = 90ms`, `scale = 1.2`,
 * `loop = 8` -> `864ms` cycle, `lit = 0.62`, idle `0.15` at `0.78x` scale, dim center hole).
 */
@Composable
fun LatticeDots(
    modifier: Modifier = Modifier,
    color: Color = Color(0xFFB7C8FF),
    cellSize: Dp = 5.5.dp,
    gap: Dp = 2.dp,
    stepMs: Int = 90,
    idleOpacity: Float = 0.15f,
    glow: Boolean = false,
    glowColor: Color = color,
    square: Boolean = false
) {
    val patScale = 1.2f
    val loop = 8f
    val cycleMs = (stepMs * patScale * loop).roundToInt()
    val infinite = rememberInfiniteTransition(label = "lattice_loader")
    val progress by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = cycleMs, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "lattice_progress"
    )
    val totalSize = cellSize * 3 + gap * 2

    Canvas(modifier = modifier.size(totalSize)) {
        val cellPx = cellSize.toPx()
        val gapPx = gap.toPx()
        val radius = cellPx / 2f
        val sqCorner = (cellPx * 0.25f).coerceAtLeast(1f)

        for (i in 0 until 9) {
            val row = i / 3
            val col = i % 3
            val x = col * (cellPx + gapPx)
            val y = row * (cellPx + gapPx)
            val unit = LatticeOrbit3x3[i]

            val alpha: Float
            val scale: Float
            val k: Float
            if (unit == null) {
                alpha = idleOpacity * 0.47f
                scale = 1f
                k = 0f
            } else {
                val offset = (unit * stepMs * patScale) / cycleMs
                val phase = (progress - offset + 1f) % 1f
                k = when {
                    phase < 0.18f -> LatticeEaseInOut.transform(phase / 0.18f)
                    phase < 0.42f -> 1f
                    phase < 0.62f -> 1f - LatticeEaseInOut.transform((phase - 0.42f) / 0.20f)
                    else -> 0f
                }
                alpha = idleOpacity + (1f - idleOpacity) * k
                scale = 0.78f + (1f - 0.78f) * k
            }

            val cx = x + radius
            val cy = y + radius
            val drawSize = cellPx * scale
            if (glow && k > 0.05f) {
                drawCircle(
                    color = glowColor.copy(alpha = 0.22f * k),
                    radius = radius * 1.48f,
                    center = Offset(cx, cy)
                )
            }
            if (square) {
                drawRoundRect(
                    color = color.copy(alpha = alpha),
                    topLeft = Offset(cx - drawSize / 2f, cy - drawSize / 2f),
                    size = Size(drawSize, drawSize),
                    cornerRadius = CornerRadius(sqCorner * scale, sqCorner * scale)
                )
            } else {
                drawCircle(
                    color = color.copy(alpha = alpha),
                    radius = radius * scale,
                    center = Offset(cx, cy)
                )
            }
        }
    }
}

/**
 * Full ReactBits Lattice Loader row: compact orbiting 3x3 lattice grid + label + tabular stopwatch chip.
 */
@Composable
fun LatticeLoader(
    label: String = "Thinking",
    modifier: Modifier = Modifier,
    color: Color = Color(0xFFB7C8FF),
    labelColor: Color = MaterialTheme.colorScheme.onSurfaceVariant,
    cellSize: Dp = 3.2.dp,
    gap: Dp = 1.5.dp,
    glow: Boolean = true,
    showTimer: Boolean = true
) {
    var deciseconds by remember { mutableStateOf(0) }
    LaunchedEffect(showTimer) {
        if (!showTimer) return@LaunchedEffect
        val startedAt = SystemClock.elapsedRealtime()
        deciseconds = 0
        while (true) {
            delay(100L)
            deciseconds = ((SystemClock.elapsedRealtime() - startedAt) / 100L).toInt()
        }
    }
    val timerText = if (deciseconds < 600) {
        "${deciseconds / 10}.${deciseconds % 10}s"
    } else {
        "${deciseconds / 600}m ${(deciseconds % 600) / 10}.${deciseconds % 10}s"
    }

    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(7.dp)
    ) {
        LatticeDots(
            color = color,
            cellSize = cellSize,
            gap = gap,
            glow = glow,
            glowColor = color
        )
        Text(
            text = label,
            fontFamily = Inter,
            fontWeight = FontWeight.Medium,
            fontSize = 12.5.sp,
            letterSpacing = (-0.15).sp,
            color = labelColor
        )
        if (showTimer) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(5.dp))
                    .background(labelColor.copy(alpha = 0.09f))
                    .padding(horizontal = 5.dp, vertical = 2.dp)
            ) {
                Text(
                    text = timerText,
                    fontFamily = JetBrainsMono,
                    fontSize = 10.sp,
                    color = labelColor.copy(alpha = 0.78f),
                    maxLines = 1
                )
            }
        }
    }
}

