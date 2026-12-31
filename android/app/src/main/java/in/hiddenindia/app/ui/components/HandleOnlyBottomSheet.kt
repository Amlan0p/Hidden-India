package `in`.hiddenindia.app.ui.components

import android.os.Build
import android.view.WindowManager
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.window.DialogWindowProvider
import androidx.core.view.WindowCompat
import `in`.hiddenindia.app.ui.theme.LocalHiddenIndiaIsDark
import kotlinx.coroutines.launch

/**
 * Custom bottom sheet whose swipe-to-dismiss gesture is strictly isolated to the
 * top drag handle bar. Inner lists and scrollable columns never fight nested-scroll
 * handoffs or accidentally pull the entire sheet down.
 */
@Composable
fun HandleOnlyBottomSheet(
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
    containerColor: Color = MaterialTheme.colorScheme.surface,
    contentColor: Color = MaterialTheme.colorScheme.onSurface,
    scrimColor: Color = Color.Black.copy(alpha = 0.56f),
    dragHandleColor: Color = if (LocalHiddenIndiaIsDark.current) Color.White.copy(alpha = 0.24f) else Color(0xFFCBD4F2),
    content: @Composable ColumnScope.() -> Unit
) {
    val density = LocalDensity.current
    val scope = rememberCoroutineScope()

    val fallbackOffsetPx = with(density) { 640.dp.toPx() }
    val minDismissPx = with(density) { 64.dp.toPx() }
    val maxDismissPx = with(density) { 140.dp.toPx() }
    val dismissVelocityPxPerSec = with(density) { 750.dp.toPx() }

    var sheetHeightPx by remember { mutableFloatStateOf(0f) }
    var isDismissing by remember { mutableStateOf(false) }

    val entryProgress = remember { Animatable(0f) }
    val dragOffsetY = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        entryProgress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 220, easing = FastOutSlowInEasing)
        )
    }

    fun dismissAnimated() {
        if (isDismissing) return
        isDismissing = true
        scope.launch {
            val closedOffset = if (sheetHeightPx > 0f) sheetHeightPx else fallbackOffsetPx
            if (dragOffsetY.value > 0f) {
                launch {
                    entryProgress.animateTo(0f, tween(durationMillis = 170, easing = FastOutLinearInEasing))
                }
                dragOffsetY.animateTo(
                    targetValue = closedOffset,
                    animationSpec = tween(durationMillis = 170, easing = FastOutLinearInEasing)
                )
            } else {
                entryProgress.animateTo(
                    targetValue = 0f,
                    animationSpec = tween(durationMillis = 170, easing = FastOutLinearInEasing)
                )
            }
            onDismissRequest()
        }
    }

    Dialog(
        onDismissRequest = { dismissAnimated() },
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false
        )
    ) {
        val view = LocalView.current
        SideEffect {
            val window = (view.parent as? DialogWindowProvider)?.window ?: return@SideEffect
            WindowCompat.setDecorFitsSystemWindows(window, false)
            window.setDimAmount(0f)
            window.clearFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                window.isNavigationBarContrastEnforced = false
            }
        }

        val navBottomPx = WindowInsets.navigationBars.getBottom(density)
        val imeBottomPx = WindowInsets.ime.getBottom(density)
        val extraNavBottomDp = with(density) { (navBottomPx - imeBottomPx).coerceAtLeast(0).toDp() }

        Box(modifier = Modifier.fillMaxSize()) {
            // Animated backdrop scrim — tap outside sheet to dismiss
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        val closedOffset = if (sheetHeightPx > 0f) sheetHeightPx else fallbackOffsetPx
                        val dragRatio = (dragOffsetY.value / closedOffset).coerceIn(0f, 1f)
                        alpha = (entryProgress.value * (1f - dragRatio)).coerceIn(0f, 1f)
                    }
                    .background(scrimColor)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = { dismissAnimated() }
                    )
            )

            // Bottom-anchored sheet container above keyboard, never overlapping status bar
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.statusBars)
                    .windowInsetsPadding(WindowInsets.ime)
                    .padding(top = 24.dp),
                contentAlignment = Alignment.BottomCenter
            ) {
                Surface(
                    modifier = modifier
                        .fillMaxWidth()
                        .onSizeChanged { size ->
                            sheetHeightPx = size.height.toFloat()
                        }
                        .graphicsLayer {
                            val closedOffset = if (sheetHeightPx > 0f) sheetHeightPx else fallbackOffsetPx
                            val baseOffset = (1f - entryProgress.value) * closedOffset
                            translationY = (baseOffset + dragOffsetY.value).coerceAtLeast(0f)
                        }
                        // Consume taps on non-interactive sheet padding so they don't reach the scrim
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = {}
                        ),
                    shape = shape,
                    color = containerColor,
                    contentColor = contentColor,
                    shadowElevation = 16.dp
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = extraNavBottomDp)
                    ) {
                        // Isolated drag handle zone: ONLY dragging this top bar pulls the sheet down
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(34.dp)
                                .pointerInput(Unit) {
                                    val velocityTracker = VelocityTracker()
                                    var accumulatedDrag = 0f
                                    detectVerticalDragGestures(
                                        onDragStart = {
                                            velocityTracker.resetTracking()
                                            accumulatedDrag = dragOffsetY.value
                                        },
                                        onVerticalDrag = { change, dragAmount ->
                                            change.consume()
                                            velocityTracker.addPosition(change.uptimeMillis, change.position)
                                            accumulatedDrag = (accumulatedDrag + dragAmount).coerceAtLeast(0f)
                                            scope.launch { dragOffsetY.snapTo(accumulatedDrag) }
                                        },
                                        onDragCancel = {
                                            if (!isDismissing) {
                                                scope.launch {
                                                    dragOffsetY.animateTo(
                                                        0f,
                                                        spring(dampingRatio = 0.82f, stiffness = Spring.StiffnessMediumLow)
                                                    )
                                                }
                                            }
                                        },
                                        onDragEnd = {
                                            val closedOffset = if (sheetHeightPx > 0f) sheetHeightPx else fallbackOffsetPx
                                            val threshold = (closedOffset * 0.25f).coerceIn(minDismissPx, maxDismissPx)
                                            val velocityY = velocityTracker.calculateVelocity().y
                                            if (accumulatedDrag > threshold || velocityY > dismissVelocityPxPerSec) {
                                                dismissAnimated()
                                            } else {
                                                scope.launch {
                                                    dragOffsetY.animateTo(
                                                        0f,
                                                        spring(dampingRatio = 0.82f, stiffness = Spring.StiffnessMediumLow)
                                                    )
                                                }
                                            }
                                        }
                                    )
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .width(42.dp)
                                    .height(4.5.dp)
                                    .clip(RoundedCornerShape(50))
                                    .background(dragHandleColor)
                            )
                        }

                        // Sheet body content — completely free from sheet drag/nested-scroll interference
                        content()
                    }
                }
            }
        }
    }
}
