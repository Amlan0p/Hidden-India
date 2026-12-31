package `in`.hiddenindia.app.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.awaitHorizontalTouchSlopOrCancellation
import androidx.compose.foundation.gestures.drag
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.input.pointer.util.addPointerInputChange
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import `in`.hiddenindia.app.ui.theme.LocalHiddenIndiaIsDark
import `in`.hiddenindia.app.ui.theme.glassTransitionBackdrop
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlin.math.abs

/**
 * Shared guard toggled by interactive embedded views (such as Leaflet MapWebView) so
 * horizontal pans inside the map never trigger parent tab-switching swipes, while swiping
 * anywhere else on the screen (headers, cards, empty space) still switches tabs smoothly.
 */
object SwipeGestureGuard {
    @Volatile
    var blockTabSwipe: Boolean = false
}

/**
 * Lightweight, scroll-safe horizontal swipe gesture for switching tabs inside screens
 * (such as LazyColumn-based screens where nesting a HorizontalPager would break scrolling).
 *
 * Uses [rememberUpdatedState] so callbacks and edge guards never go stale across middle tabs
 * where `canSwipeLeft` and `canSwipeRight` both remain true.
 */
fun Modifier.horizontalTabSwipe(
    enabled: Boolean = true,
    canSwipeLeft: Boolean = true,
    canSwipeRight: Boolean = true,
    thresholdDp: Float = 56f,
    onSwipeLeft: () -> Unit = {},
    onSwipeRight: () -> Unit = {}
): Modifier = composed {
    val currentEnabled by rememberUpdatedState(enabled)
    val currentCanSwipeLeft by rememberUpdatedState(canSwipeLeft)
    val currentCanSwipeRight by rememberUpdatedState(canSwipeRight)
    val currentOnSwipeLeft by rememberUpdatedState(onSwipeLeft)
    val currentOnSwipeRight by rememberUpdatedState(onSwipeRight)
    val thresholdPx = with(LocalDensity.current) { thresholdDp.dp.toPx() }

    this.pointerInput(thresholdPx) {
        awaitEachGesture {
            val down = awaitFirstDown(requireUnconsumed = false)
            if (!currentEnabled || SwipeGestureGuard.blockTabSwipe) return@awaitEachGesture
            if (!currentCanSwipeLeft && !currentCanSwipeRight) return@awaitEachGesture

            var totalDx = 0f
            var totalDy = 0f
            var abortedForChild = false

            val change = awaitHorizontalTouchSlopOrCancellation(down.id) { ch, over ->
                if (!currentEnabled || SwipeGestureGuard.blockTabSwipe) {
                    abortedForChild = true
                    return@awaitHorizontalTouchSlopOrCancellation
                }
                val delta = ch.positionChange()
                totalDx += delta.x
                totalDy += delta.y
                // Only claim if clearly more horizontal than vertical and allowed in that direction
                val goingLeft = over < 0f
                val allowed = if (goingLeft) currentCanSwipeLeft else currentCanSwipeRight
                if (!ch.isConsumed && allowed && abs(over) > 0f && abs(totalDx) >= abs(totalDy) * 1.2f) {
                    ch.consume()
                }
            }

            if (!abortedForChild && !SwipeGestureGuard.blockTabSwipe && change != null && change.isConsumed) {
                var dragDx = totalDx
                var dragDy = totalDy
                val completed = drag(change.id) { dragChange ->
                    val delta = dragChange.positionChange()
                    dragDx += delta.x
                    dragDy += delta.y
                    if (abs(dragDx) > abs(dragDy) * 1.15f) {
                        dragChange.consume()
                    }
                }
                if (completed && abs(dragDx) >= thresholdPx && abs(dragDx) > abs(dragDy) * 1.15f) {
                    if (dragDx < 0f && currentCanSwipeLeft) {
                        currentOnSwipeLeft()
                    } else if (dragDx > 0f && currentCanSwipeRight) {
                        currentOnSwipeRight()
                    }
                }
            }
        }
    }
}

private val TabSlideEase = CubicBezierEasing(0.22f, 1f, 0.36f, 1f)

/**
 * Interactive 1:1 finger-tracked overlapping cover pager:
 * - Dragging moves the incoming page straight from the side edge over the current page, while
 *   the current page tucks underneath (26% parallax, subtle 0.94 scale, 0.42 dim).
 * - Users can pause/hold midway, drag back to cancel, or flick past threshold to complete.
 * - External tab taps run the same snappy 260ms cover transition.
 * - Respects [SwipeGestureGuard.blockTabSwipe] (safe around Leaflet MapView) and vertical scroll.
 */
@Composable
fun InteractiveCoverPager(
    pageCount: Int,
    selectedIndex: Int,
    onSelectIndex: (Int) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    drawOpaqueBackdrop: Boolean = true,
    content: @Composable (Int) -> Unit
) {
    val safeSelected = selectedIndex.coerceIn(0, (pageCount - 1).coerceAtLeast(0))
    val isDark = LocalHiddenIndiaIsDark.current
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current
    val flickVelocityPx = remember(density) { with(density) { 480.dp.toPx() } }
    val cancelVelocityPx = remember(density) { with(density) { 260.dp.toPx() } }

    var widthPx by remember { mutableFloatStateOf(0f) }
    var internalIndex by remember { mutableIntStateOf(safeSelected) }
    var isDragging by remember { mutableStateOf(false) }
    var rawDragOffset by remember { mutableFloatStateOf(0f) }
    var tapTargetIndex by remember { mutableStateOf<Int?>(null) }
    val settleOffset = remember { Animatable(0f) }
    var settleJob by remember { mutableStateOf<Job?>(null) }

    val latestEnabled by rememberUpdatedState(enabled)
    val latestPageCount by rememberUpdatedState(pageCount)
    val latestOnSelect by rememberUpdatedState(onSelectIndex)

    // Keep internal index valid if pageCount shrinks (e.g., loading a shorter itinerary)
    LaunchedEffect(pageCount) {
        val maxIdx = (pageCount - 1).coerceAtLeast(0)
        if (internalIndex > maxIdx) {
            internalIndex = maxIdx
            tapTargetIndex = null
            rawDragOffset = 0f
            settleOffset.snapTo(0f)
        }
    }

    // Animate external tab switches (tapping bottom dock icon or Day/Section tab chip)
    LaunchedEffect(safeSelected) {
        if (isDragging || safeSelected == internalIndex) return@LaunchedEffect
        val w = widthPx
        if (w <= 1f || pageCount <= 1) {
            internalIndex = safeSelected
            tapTargetIndex = null
            rawDragOffset = 0f
            settleOffset.snapTo(0f)
            return@LaunchedEffect
        }
        settleJob?.cancel()
        val direction = if (safeSelected > internalIndex) -1f else 1f
        tapTargetIndex = safeSelected
        settleOffset.snapTo(0f)
        val job = scope.launch {
            try {
                settleOffset.animateTo(
                    targetValue = direction * w,
                    animationSpec = tween(durationMillis = 260, easing = TabSlideEase)
                )
                internalIndex = safeSelected
                tapTargetIndex = null
                rawDragOffset = 0f
                settleOffset.snapTo(0f)
            } catch (_: kotlinx.coroutines.CancellationException) {
                // Interrupted by a new tap or user grab — leave cleanup to caller
            }
        }
        settleJob = job
    }

    // Single source of truth for current horizontal offset (negative = dragging left / forward)
    val currentOffsetProvider: () -> Float = { if (isDragging) rawDragOffset else settleOffset.value }

    // Only compose the incoming page while dragging or settling (zero idle overhead at 120Hz)
    val incomingIndex by remember(pageCount) {
        derivedStateOf {
            val tapIdx = tapTargetIndex
            if (tapIdx != null && tapIdx in 0 until pageCount && tapIdx != internalIndex) {
                tapIdx
            } else {
                val off = if (isDragging) rawDragOffset else settleOffset.value
                when {
                    off < -0.5f && internalIndex < pageCount - 1 -> internalIndex + 1
                    off > 0.5f && internalIndex > 0 -> internalIndex - 1
                    else -> null
                }
            }
        }
    }

    val isTransitionActive: () -> Boolean = {
        isDragging || tapTargetIndex != null || abs(settleOffset.value) > 0.5f
    }

    Box(
        modifier = modifier
            .clipToBounds()
            .onSizeChanged { size ->
                widthPx = size.width.toFloat()
            }
            .pointerInput(Unit) {
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    if (!latestEnabled || latestPageCount <= 1 || SwipeGestureGuard.blockTabSwipe) {
                        return@awaitEachGesture
                    }

                    val velocityTracker = VelocityTracker()
                    velocityTracker.addPointerInputChange(down)

                    var totalDx = 0f
                    var totalDy = 0f
                    var abortedForChild = false

                    val change = awaitHorizontalTouchSlopOrCancellation(down.id) { ch, over ->
                        if (!latestEnabled || SwipeGestureGuard.blockTabSwipe) {
                            abortedForChild = true
                            return@awaitHorizontalTouchSlopOrCancellation
                        }
                        val delta = ch.positionChange()
                        totalDx += delta.x
                        totalDy += delta.y
                        velocityTracker.addPointerInputChange(ch)
                        val goingLeft = over < 0f
                        val canGo = if (goingLeft) internalIndex < latestPageCount - 1 else internalIndex > 0
                        if (!ch.isConsumed && canGo && abs(over) > 0f && abs(totalDx) >= abs(totalDy) * 1.25f) {
                            ch.consume()
                        }
                    }

                    if (abortedForChild || SwipeGestureGuard.blockTabSwipe || change == null || !change.isConsumed) {
                        return@awaitEachGesture
                    }

                    val w = widthPx.coerceAtLeast(1f)
                    // Grab cleanly even if a previous settle animation is still finishing
                    val carriedOffset = if (tapTargetIndex == null) settleOffset.value else 0f
                    settleJob?.cancel()
                    tapTargetIndex = null
                    val minOff = if (internalIndex < latestPageCount - 1) -w else 0f
                    val maxOff = if (internalIndex > 0) w else 0f
                    rawDragOffset = (carriedOffset + totalDx).coerceIn(minOff, maxOff)
                    isDragging = true

                    val completed = drag(change.id) { dragChange ->
                        val delta = dragChange.positionChange()
                        velocityTracker.addPointerInputChange(dragChange)
                        val next = (rawDragOffset + delta.x).coerceIn(minOff, maxOff)
                        rawDragOffset = next
                        dragChange.consume()
                    }

                    val releaseOffset = rawDragOffset
                    val velocityX = velocityTracker.calculateVelocity().x
                    val progress = (abs(releaseOffset) / w).coerceIn(0f, 1f)

                    val commitForward = releaseOffset < -0.5f &&
                        internalIndex < latestPageCount - 1 &&
                        (velocityX < -flickVelocityPx || (progress >= 0.30f && velocityX <= cancelVelocityPx))
                    val commitBackward = releaseOffset > 0.5f &&
                        internalIndex > 0 &&
                        (velocityX > flickVelocityPx || (progress >= 0.30f && velocityX >= -cancelVelocityPx))

                    val shouldCommit = completed && (commitForward || commitBackward)
                    val targetOffset = when {
                        commitForward && completed -> -w
                        commitBackward && completed -> w
                        else -> 0f
                    }
                    val targetIdx = when {
                        commitForward && completed -> internalIndex + 1
                        commitBackward && completed -> internalIndex - 1
                        else -> internalIndex
                    }

                    settleJob?.cancel()
                    val job = scope.launch {
                        settleOffset.snapTo(releaseOffset)
                        isDragging = false
                        val remainingFraction = if (shouldCommit) (1f - progress) else progress
                        val duration = (remainingFraction * 240f).toInt().coerceIn(85, 240)
                        settleOffset.animateTo(
                            targetValue = targetOffset,
                            animationSpec = tween(durationMillis = duration, easing = TabSlideEase)
                        )
                        if (shouldCommit && targetIdx != internalIndex) {
                            internalIndex = targetIdx
                            latestOnSelect(targetIdx)
                        }
                        rawDragOffset = 0f
                        settleOffset.snapTo(0f)
                    }
                    settleJob = job
                }
            }
    ) {
        // Base (outgoing) page — stays underneath and tucks back slightly with scale & dim
        val baseIdx = internalIndex.coerceIn(0, (pageCount - 1).coerceAtLeast(0))
        if (pageCount > 0) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .zIndex(0f)
                    .graphicsLayer {
                        val w = widthPx.coerceAtLeast(1f)
                        val off = currentOffsetProvider()
                        val progress = (abs(off) / w).coerceIn(0f, 1f)
                        val dir = if (off <= 0f) 1f else -1f
                        translationX = -dir * w * 0.26f * progress
                        val s = 1f - 0.06f * progress
                        scaleX = s
                        scaleY = s
                        alpha = 1f - 0.58f * progress
                    }
            ) {
                key(baseIdx) {
                    content(baseIdx)
                }
            }
        }

        // Incoming page — glides 1:1 with the finger directly over the base page
        val topIdx = incomingIndex
        if (topIdx != null) {
            val slideFromRight = when {
                tapTargetIndex != null -> topIdx > baseIdx
                else -> currentOffsetProvider() < 0f
            }
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .zIndex(1f)
                    .graphicsLayer {
                        val w = widthPx.coerceAtLeast(1f)
                        val off = currentOffsetProvider()
                        translationX = if (slideFromRight) w + off else -w + off
                    }
                    .let { mod ->
                        if (drawOpaqueBackdrop) {
                            mod.glassTransitionBackdrop(isDark = isDark, isActive = isTransitionActive)
                        } else {
                            mod
                        }
                    }
            ) {
                key(topIdx) {
                    content(topIdx)
                }
            }
        }
    }
}

/**
 * Interactive overlapping cover pager for variable-height content blocks inside a `LazyColumn`
 * (such as Day 1/Day 2 itineraries or Destination Detail sections).
 * Unlike [InteractiveCoverPager] (which uses `matchParentSize` for full-screen tabs), this
 * lets the active page determine its height naturally while the incoming page overlays it.
 */
@Composable
fun InteractiveCoverContent(
    pageCount: Int,
    selectedIndex: Int,
    onSelectIndex: (Int) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    drawOpaqueBackdrop: Boolean = true,
    content: @Composable (Int) -> Unit
) {
    val safeSelected = selectedIndex.coerceIn(0, (pageCount - 1).coerceAtLeast(0))
    val isDark = LocalHiddenIndiaIsDark.current
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current
    val flickVelocityPx = remember(density) { with(density) { 480.dp.toPx() } }
    val cancelVelocityPx = remember(density) { with(density) { 260.dp.toPx() } }

    var widthPx by remember { mutableFloatStateOf(0f) }
    var internalIndex by remember { mutableIntStateOf(safeSelected) }
    var isDragging by remember { mutableStateOf(false) }
    var rawDragOffset by remember { mutableFloatStateOf(0f) }
    var tapTargetIndex by remember { mutableStateOf<Int?>(null) }
    val settleOffset = remember { Animatable(0f) }
    var settleJob by remember { mutableStateOf<Job?>(null) }

    val latestEnabled by rememberUpdatedState(enabled)
    val latestPageCount by rememberUpdatedState(pageCount)
    val latestOnSelect by rememberUpdatedState(onSelectIndex)

    LaunchedEffect(pageCount) {
        val maxIdx = (pageCount - 1).coerceAtLeast(0)
        if (internalIndex > maxIdx) {
            internalIndex = maxIdx
            tapTargetIndex = null
            rawDragOffset = 0f
            settleOffset.snapTo(0f)
        }
    }

    LaunchedEffect(safeSelected) {
        if (isDragging || safeSelected == internalIndex) return@LaunchedEffect
        val w = widthPx
        if (w <= 1f || pageCount <= 1) {
            internalIndex = safeSelected
            tapTargetIndex = null
            rawDragOffset = 0f
            settleOffset.snapTo(0f)
            return@LaunchedEffect
        }
        settleJob?.cancel()
        val direction = if (safeSelected > internalIndex) -1f else 1f
        tapTargetIndex = safeSelected
        settleOffset.snapTo(0f)
        val job = scope.launch {
            try {
                settleOffset.animateTo(
                    targetValue = direction * w,
                    animationSpec = tween(durationMillis = 240, easing = TabSlideEase)
                )
                internalIndex = safeSelected
                tapTargetIndex = null
                rawDragOffset = 0f
                settleOffset.snapTo(0f)
            } catch (_: kotlinx.coroutines.CancellationException) {
            }
        }
        settleJob = job
    }

    val currentOffsetProvider: () -> Float = { if (isDragging) rawDragOffset else settleOffset.value }

    val incomingIndex by remember(pageCount) {
        derivedStateOf {
            val tapIdx = tapTargetIndex
            if (tapIdx != null && tapIdx in 0 until pageCount && tapIdx != internalIndex) {
                tapIdx
            } else {
                val off = if (isDragging) rawDragOffset else settleOffset.value
                when {
                    off < -0.5f && internalIndex < pageCount - 1 -> internalIndex + 1
                    off > 0.5f && internalIndex > 0 -> internalIndex - 1
                    else -> null
                }
            }
        }
    }

    val isTransitionActive: () -> Boolean = {
        isDragging || tapTargetIndex != null || abs(settleOffset.value) > 0.5f
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clipToBounds()
            .onSizeChanged { size ->
                widthPx = size.width.toFloat()
            }
            .pointerInput(Unit) {
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    if (!latestEnabled || latestPageCount <= 1 || SwipeGestureGuard.blockTabSwipe) {
                        return@awaitEachGesture
                    }

                    val velocityTracker = VelocityTracker()
                    velocityTracker.addPointerInputChange(down)

                    var totalDx = 0f
                    var totalDy = 0f
                    var abortedForChild = false

                    val change = awaitHorizontalTouchSlopOrCancellation(down.id) { ch, over ->
                        if (!latestEnabled || SwipeGestureGuard.blockTabSwipe) {
                            abortedForChild = true
                            return@awaitHorizontalTouchSlopOrCancellation
                        }
                        val delta = ch.positionChange()
                        totalDx += delta.x
                        totalDy += delta.y
                        velocityTracker.addPointerInputChange(ch)
                        val goingLeft = over < 0f
                        val canGo = if (goingLeft) internalIndex < latestPageCount - 1 else internalIndex > 0
                        if (!ch.isConsumed && canGo && abs(over) > 0f && abs(totalDx) >= abs(totalDy) * 1.25f) {
                            ch.consume()
                        }
                    }

                    if (abortedForChild || SwipeGestureGuard.blockTabSwipe || change == null || !change.isConsumed) {
                        return@awaitEachGesture
                    }

                    val w = widthPx.coerceAtLeast(1f)
                    val carriedOffset = if (tapTargetIndex == null) settleOffset.value else 0f
                    settleJob?.cancel()
                    tapTargetIndex = null
                    val minOff = if (internalIndex < latestPageCount - 1) -w else 0f
                    val maxOff = if (internalIndex > 0) w else 0f
                    rawDragOffset = (carriedOffset + totalDx).coerceIn(minOff, maxOff)
                    isDragging = true

                    val completed = drag(change.id) { dragChange ->
                        val delta = dragChange.positionChange()
                        velocityTracker.addPointerInputChange(dragChange)
                        rawDragOffset = (rawDragOffset + delta.x).coerceIn(minOff, maxOff)
                        dragChange.consume()
                    }

                    val releaseOffset = rawDragOffset
                    val velocityX = velocityTracker.calculateVelocity().x
                    val progress = (abs(releaseOffset) / w).coerceIn(0f, 1f)

                    val commitForward = releaseOffset < -0.5f &&
                        internalIndex < latestPageCount - 1 &&
                        (velocityX < -flickVelocityPx || (progress >= 0.30f && velocityX <= cancelVelocityPx))
                    val commitBackward = releaseOffset > 0.5f &&
                        internalIndex > 0 &&
                        (velocityX > flickVelocityPx || (progress >= 0.30f && velocityX >= -cancelVelocityPx))

                    val shouldCommit = completed && (commitForward || commitBackward)
                    val targetOffset = when {
                        commitForward && completed -> -w
                        commitBackward && completed -> w
                        else -> 0f
                    }
                    val targetIdx = when {
                        commitForward && completed -> internalIndex + 1
                        commitBackward && completed -> internalIndex - 1
                        else -> internalIndex
                    }

                    settleJob?.cancel()
                    val job = scope.launch {
                        settleOffset.snapTo(releaseOffset)
                        isDragging = false
                        val remainingFraction = if (shouldCommit) (1f - progress) else progress
                        val duration = (remainingFraction * 230f).toInt().coerceIn(85, 230)
                        settleOffset.animateTo(
                            targetValue = targetOffset,
                            animationSpec = tween(durationMillis = duration, easing = TabSlideEase)
                        )
                        if (shouldCommit && targetIdx != internalIndex) {
                            internalIndex = targetIdx
                            latestOnSelect(targetIdx)
                        }
                        rawDragOffset = 0f
                        settleOffset.snapTo(0f)
                    }
                    settleJob = job
                }
            }
    ) {
        val baseIdx = internalIndex.coerceIn(0, (pageCount - 1).coerceAtLeast(0))
        if (pageCount > 0) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .zIndex(0f)
                    .graphicsLayer {
                        val w = widthPx.coerceAtLeast(1f)
                        val off = currentOffsetProvider()
                        val progress = (abs(off) / w).coerceIn(0f, 1f)
                        val dir = if (off <= 0f) 1f else -1f
                        translationX = -dir * w * 0.24f * progress
                        val s = 1f - 0.05f * progress
                        scaleX = s
                        scaleY = s
                        alpha = 1f - 0.58f * progress
                    }
            ) {
                key(baseIdx) {
                    content(baseIdx)
                }
            }
        }

        val topIdx = incomingIndex
        if (topIdx != null) {
            val slideFromRight = when {
                tapTargetIndex != null -> topIdx > baseIdx
                else -> currentOffsetProvider() < 0f
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .zIndex(1f)
                    .graphicsLayer {
                        val w = widthPx.coerceAtLeast(1f)
                        val off = currentOffsetProvider()
                        translationX = if (slideFromRight) w + off else -w + off
                    }
                    .let { mod ->
                        if (drawOpaqueBackdrop) {
                            mod.glassTransitionBackdrop(isDark = isDark, isActive = isTransitionActive)
                        } else {
                            mod
                        }
                    }
            ) {
                key(topIdx) {
                    content(topIdx)
                }
            }
        }
    }
}

/**
 * Snappy overlapping sheet-slide transition used across swipeable sub-tabs.
 * Incoming content slides prominently from the swipe side on top while the outgoing
 * content tucks slightly underneath with subtle scale and fade.
 */
@Composable
fun SwipeTabAnimatedContent(
    targetIndex: Int,
    modifier: Modifier = Modifier,
    label: String = "swipe_tab_content",
    content: @Composable (Int) -> Unit
) {
    AnimatedContent(
        targetState = targetIndex,
        modifier = modifier,
        transitionSpec = {
            val forward = targetState > initialState
            val enter = slideInHorizontally(
                animationSpec = tween(durationMillis = 240, easing = TabSlideEase),
                initialOffsetX = { fullWidth ->
                    val offset = (fullWidth * 0.72f).toInt().coerceAtLeast(1)
                    if (forward) offset else -offset
                }
            ) + fadeIn(
                animationSpec = tween(durationMillis = 120, easing = TabSlideEase)
            )
            val exit = slideOutHorizontally(
                animationSpec = tween(durationMillis = 240, easing = TabSlideEase),
                targetOffsetX = { fullWidth ->
                    val offset = (fullWidth * 0.24f).toInt().coerceAtLeast(1)
                    if (forward) -offset else offset
                }
            ) + scaleOut(
                targetScale = 0.95f,
                animationSpec = tween(durationMillis = 240, easing = TabSlideEase)
            ) + fadeOut(
                animationSpec = tween(durationMillis = 190, easing = TabSlideEase)
            )
            (enter togetherWith exit).apply {
                targetContentZIndex = 1f
            }.using(SizeTransform(clip = false))
        },
        label = label
    ) { index ->
        content(index)
    }
}
