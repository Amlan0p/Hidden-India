package `in`.hiddenindia.app.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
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
