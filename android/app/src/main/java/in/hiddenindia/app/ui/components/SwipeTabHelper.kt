package `in`.hiddenindia.app.ui.components

import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.awaitHorizontalTouchSlopOrCancellation
import androidx.compose.foundation.gestures.drag
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import kotlin.math.abs

/**
 * Lightweight, scroll-safe horizontal swipe gesture for switching tabs inside screens
 * (such as LazyColumn-based screens where nesting a HorizontalPager would break scrolling).
 *
 * Respects vertical scrolling and child horizontal scrollers (tab strips, chips, maps):
 * only consumes the gesture after a clear unconsumed horizontal drag exceeds [thresholdDp].
 */
fun Modifier.horizontalTabSwipe(
    enabled: Boolean = true,
    canSwipeLeft: Boolean = true,
    canSwipeRight: Boolean = true,
    thresholdDp: Float = 64f,
    onSwipeLeft: () -> Unit = {},
    onSwipeRight: () -> Unit = {}
): Modifier = composed {
    if (!enabled || (!canSwipeLeft && !canSwipeRight)) return@composed this
    val thresholdPx = with(LocalDensity.current) { thresholdDp.dp.toPx() }
    this.pointerInput(enabled, canSwipeLeft, canSwipeRight, thresholdPx) {
        awaitEachGesture {
            val down = awaitFirstDown(requireUnconsumed = false)
            var totalDx = 0f
            var totalDy = 0f
            val change = awaitHorizontalTouchSlopOrCancellation(down.id) { ch, over ->
                val delta = ch.positionChange()
                totalDx += delta.x
                totalDy += delta.y
                // Only claim if clearly more horizontal than vertical and allowed in that direction
                val goingLeft = over < 0f
                val allowed = if (goingLeft) canSwipeLeft else canSwipeRight
                if (!ch.isConsumed && allowed && abs(over) > 0f && abs(totalDx) >= abs(totalDy) * 1.25f) {
                    ch.consume()
                }
            }
            if (change != null && change.isConsumed) {
                var dragDx = totalDx
                var dragDy = totalDy
                val completed = drag(change.id) { dragChange ->
                    val delta = dragChange.positionChange()
                    dragDx += delta.x
                    dragDy += delta.y
                    if (abs(dragDx) > abs(dragDy) * 1.2f) {
                        dragChange.consume()
                    }
                }
                if (completed && abs(dragDx) >= thresholdPx && abs(dragDx) > abs(dragDy) * 1.2f) {
                    if (dragDx < 0f && canSwipeLeft) {
                        onSwipeLeft()
                    } else if (dragDx > 0f && canSwipeRight) {
                        onSwipeRight()
                    }
                }
            }
        }
    }
}
