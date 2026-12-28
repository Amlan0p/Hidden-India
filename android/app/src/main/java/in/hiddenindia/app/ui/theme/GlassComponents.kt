package `in`.hiddenindia.app.ui.theme

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Shared Midnight Indigo Glass / Cloud Periwinkle Frost styling primitives.
 * Works smoothly down to minSdk 24 (uses layered translucency + directional
 * specular borders + subtle ambient depth gradients so scrolling stays 60fps).
 */

fun accentGradientBrush(): Brush = Brush.horizontalGradient(
    colors = listOf(GlassBlue, GlassPeriwinkle, GlassViolet)
)

fun accentDiagonalBrush(): Brush = Brush.linearGradient(
    colors = listOf(GlassBlue, GlassViolet)
)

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
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(glassBackdropBrush(isDark))
    ) {
        // Subtle top-right indigo glow orb (kept compact so most of the canvas stays #000000)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.radialGradient(
                        colors = if (isDark) listOf(
                            Color(0xFF3949AB).copy(alpha = 0.16f),
                            Color.Transparent
                        ) else listOf(
                            Color(0xFF6B8AFF).copy(alpha = 0.14f),
                            Color.Transparent
                        ),
                        center = androidx.compose.ui.geometry.Offset(880f, 160f),
                        radius = 560f
                    )
                )
        )
        // Faint upper-left violet glow orb behind hero cards
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.radialGradient(
                        colors = if (isDark) listOf(
                            Color(0xFF5B3FC4).copy(alpha = 0.11f),
                            Color.Transparent
                        ) else listOf(
                            Color(0xFF8B6BFF).copy(alpha = 0.10f),
                            Color.Transparent
                        ),
                        center = androidx.compose.ui.geometry.Offset(140f, 520f),
                        radius = 500f
                    )
                )
        )
        androidx.compose.runtime.CompositionLocalProvider(
            androidx.compose.material3.LocalContentColor provides MaterialTheme.colorScheme.onBackground
        ) {
            content()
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

@Composable
fun GlassSegmentedTabs(
    tabs: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    isDark: Boolean = LocalHiddenIndiaIsDark.current
) {
    if (tabs.isEmpty()) return
    BoxWithConstraints(
        modifier = modifier
            .height(42.dp)
            .glassPanel(cornerRadius = 50.dp, elevated = false, isDark = isDark)
            .padding(4.dp)
    ) {
        val segmentWidth = maxWidth / tabs.size
        val indicatorOffset by animateDpAsState(
            targetValue = segmentWidth * selectedIndex.coerceIn(0, tabs.lastIndex),
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioLowBouncy,
                stiffness = Spring.StiffnessMediumLow
            ),
            label = "segmented_tab_offset"
        )

        // Sliding glowing gradient pill
        Box(
            modifier = Modifier
                .offset(x = indicatorOffset)
                .width(segmentWidth)
                .fillMaxHeight()
                .clip(RoundedCornerShape(50))
                .background(accentGradientBrush())
        )

        Row(
            modifier = Modifier.fillMaxSize(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            tabs.forEachIndexed { index, label ->
                val selected = index == selectedIndex
                val textColor by animateColorAsState(
                    targetValue = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                    animationSpec = tween(durationMillis = 180),
                    label = "segmented_tab_color_$index"
                )
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(50))
                        .clickable { onSelect(index) }
                        .padding(horizontal = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = label,
                        fontFamily = Inter,
                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                        fontSize = 13.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        color = textColor
                    )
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
