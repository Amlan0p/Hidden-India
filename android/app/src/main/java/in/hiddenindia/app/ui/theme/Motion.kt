package `in`.hiddenindia.app.ui.theme

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.IndicationNodeFactory
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.drawscope.ContentDrawScope
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.node.DelegatableNode
import androidx.compose.ui.node.DrawModifierNode
import kotlinx.coroutines.launch

/** App-wide press feedback: anything using Modifier.clickable dips slightly and springs back. */
object PressScaleIndication : IndicationNodeFactory {
    override fun create(interactionSource: InteractionSource): DelegatableNode =
        PressScaleNode(interactionSource)

    override fun equals(other: Any?): Boolean = other === this
    override fun hashCode(): Int = -1
}

private class PressScaleNode(private val source: InteractionSource) : Modifier.Node(), DrawModifierNode {
    private val pressScale = Animatable(1f)

    override fun onAttach() {
        coroutineScope.launch {
            source.interactions.collect { interaction ->
                when (interaction) {
                    is PressInteraction.Press -> launch { pressScale.animateTo(0.96f, tween(90)) }
                    is PressInteraction.Release, is PressInteraction.Cancel -> launch {
                        pressScale.animateTo(1f, spring(dampingRatio = 0.55f, stiffness = Spring.StiffnessMedium))
                    }
                }
            }
        }
    }

    override fun ContentDrawScope.draw() {
        scale(pressScale.value) {
            this@draw.drawContent()
        }
    }
}

/** A light band sweeping across a loading image. Animates purely in the draw phase with cached shader. */
@Composable
fun Modifier.shimmer(): Modifier {
    val transition = rememberInfiniteTransition(label = "image_shimmer")
    val progress = transition.animateFloat(
        initialValue = -1f,
        targetValue = 2f,
        animationSpec = infiniteRepeatable(tween(1300, easing = LinearEasing), RepeatMode.Restart),
        label = "image_shimmer_progress"
    )
    val highlight = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f)
    return drawWithCache {
        val bandHalfWidth = size.width * 0.6f
        val shimmerBrush = Brush.linearGradient(
            colors = listOf(highlight.copy(alpha = 0f), highlight, highlight.copy(alpha = 0f)),
            start = Offset(-bandHalfWidth, 0f),
            end = Offset(bandHalfWidth, size.height)
        )
        onDrawBehind {
            val offsetX = size.width * progress.value
            translate(left = offsetX) {
                drawRect(
                    brush = shimmerBrush,
                    topLeft = Offset(-bandHalfWidth, 0f),
                    size = androidx.compose.ui.geometry.Size(bandHalfWidth * 2f, size.height)
                )
            }
        }
    }
}
