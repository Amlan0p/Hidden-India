package `in`.hiddenindia.app.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.EventNote
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.OfflinePin
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Bookmark
import androidx.compose.material.icons.outlined.EventNote
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Map
import androidx.compose.material.icons.outlined.OfflinePin
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import `in`.hiddenindia.app.ui.theme.GlassBlue
import `in`.hiddenindia.app.ui.theme.GlassPeriwinkle
import `in`.hiddenindia.app.ui.theme.GlassViolet
import `in`.hiddenindia.app.ui.theme.Inter
import `in`.hiddenindia.app.ui.theme.LocalHiddenIndiaIsDark
import `in`.hiddenindia.app.ui.theme.accentGradientBrush

// Reuses the exact original Hidden India icons, labels, and tab order.
sealed class Screen(val route: String, val title: String, val selectedIcon: ImageVector, val unselectedIcon: ImageVector) {
    object Discover : Screen("home", "Discover", Icons.Filled.Explore, Icons.Outlined.Explore)
    object TripPlanner : Screen("planner", "Plan", Icons.Filled.EventNote, Icons.Outlined.EventNote)
    object AskAi : Screen("chat", "Ask AI", Icons.Filled.AutoAwesome, Icons.Outlined.AutoAwesome)
    object MapExplorer : Screen("map", "Map", Icons.Filled.Map, Icons.Outlined.Map)
    object Vault : Screen("vault", "Offline", Icons.Filled.OfflinePin, Icons.Outlined.OfflinePin)
    object Favorites : Screen("favorites", "Saved", Icons.Filled.Bookmark, Icons.Outlined.Bookmark)
}

private val NavItems = listOf(
    Screen.Discover,
    Screen.TripPlanner,
    Screen.AskAi,
    Screen.MapExplorer,
    Screen.Vault,
    Screen.Favorites
)

/**
 * Refined floating smoked-glass dock:
 * - Clean rounded rectangle capsule (26.dp) with comfortable breathing room for all 6 tabs
 * - Replaces the oversized glowing circle with a slim translucent indigo->violet pill
 *   and subtle top glowing accent bar that slides smoothly between tabs
 * - Preserves progressive atmospheric fade/blur curtain behind the dock and original icons/labels
 */
@Composable
fun AppBottomNavigation(
    currentRoute: String,
    onNavigate: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val isDark = LocalHiddenIndiaIsDark.current
    val baseRoute = currentRoute.substringBefore("?").substringBefore("/")

    val selectedIndex = NavItems.indexOfFirst { screen ->
        baseRoute == screen.route ||
            (screen == Screen.Discover && baseRoute in listOf("home", "discover")) ||
            (screen == Screen.AskAi && baseRoute == "chat")
    }

    val dockShape = RoundedCornerShape(26.dp)
    val dockBg = if (isDark) {
        Brush.verticalGradient(
            listOf(Color(0xEE101424), Color(0xF5070912))
        )
    } else {
        Brush.verticalGradient(
            listOf(Color(0xFAFFFFFF), Color(0xF2EEF2FE))
        )
    }
    val dockBorder = if (isDark) {
        Brush.verticalGradient(
            listOf(Color.White.copy(alpha = 0.22f), Color(0xFF7B93FF).copy(alpha = 0.12f))
        )
    } else {
        Brush.verticalGradient(
            listOf(Color.White, Color(0xFF6B82D6).copy(alpha = 0.22f))
        )
    }

    // Smooth progressive fade curtain behind the floating dock
    val progressiveCurtain = if (isDark) {
        Brush.verticalGradient(
            0.00f to Color.Transparent,
            0.28f to Color(0x28020308),
            0.58f to Color(0x78020308),
            0.82f to Color(0xCC000000),
            1.00f to Color(0xF5000000)
        )
    } else {
        Brush.verticalGradient(
            0.00f to Color.Transparent,
            0.30f to Color(0x2EEDF1FC),
            0.60f to Color(0x80EDF1FC),
            0.85f to Color(0xD8EDF1FC),
            1.00f to Color(0xF5EDF1FC)
        )
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .testTag("bottom_nav_bar"),
        contentAlignment = Alignment.BottomCenter
    ) {
        // Progressive fade curtain so content dissolves smoothly behind the dock
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(120.dp)
                .background(progressiveCurtain)
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(start = 14.dp, end = 14.dp, bottom = 10.dp)
        ) {
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(72.dp)
                    .shadow(
                        elevation = if (isDark) 20.dp else 12.dp,
                        shape = dockShape,
                        ambientColor = if (isDark) Color(0xAA000000) else Color(0x264D6BFF),
                        spotColor = if (isDark) Color(0xCC000000) else Color(0x2E4D6BFF)
                    )
                    .clip(dockShape)
                    .background(dockBg)
                    .border(1.dp, dockBorder, dockShape)
                    .padding(horizontal = 8.dp, vertical = 6.dp)
            ) {
                val itemWidth = maxWidth / NavItems.size

                // Slim spring-animated translucent selection pill
                if (selectedIndex >= 0) {
                    val indicatorOffset by animateDpAsState(
                        targetValue = itemWidth * selectedIndex,
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioLowBouncy,
                            stiffness = Spring.StiffnessMediumLow
                        ),
                        label = "nav_pill_offset"
                    )
                    Box(
                        modifier = Modifier
                            .offset(x = indicatorOffset)
                            .width(itemWidth)
                            .fillMaxHeight()
                            .padding(horizontal = 2.dp, vertical = 1.dp)
                            .clip(RoundedCornerShape(20.dp))
                            .background(
                                Brush.verticalGradient(
                                    if (isDark) listOf(
                                        GlassBlue.copy(alpha = 0.24f),
                                        GlassViolet.copy(alpha = 0.16f)
                                    ) else listOf(
                                        GlassBlue.copy(alpha = 0.16f),
                                        GlassViolet.copy(alpha = 0.10f)
                                    )
                                )
                            )
                            .border(
                                width = 0.8.dp,
                                color = if (isDark) GlassPeriwinkle.copy(alpha = 0.42f) else GlassBlue.copy(alpha = 0.30f),
                                shape = RoundedCornerShape(20.dp)
                            )
                    )
                }

                Row(
                    modifier = Modifier.fillMaxSize(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    NavItems.forEachIndexed { index, screen ->
                        val isSelected = index == selectedIndex
                        val scale by animateFloatAsState(
                            targetValue = if (isSelected) 1.12f else 0.94f,
                            animationSpec = spring(
                                dampingRatio = Spring.DampingRatioMediumBouncy,
                                stiffness = Spring.StiffnessMediumLow
                            ),
                            label = "nav_icon_scale_${screen.route}"
                        )
                        val iconTint by animateColorAsState(
                            targetValue = when {
                                isSelected && isDark -> Color(0xFFB7C8FF)
                                isSelected -> GlassBlue
                                isDark -> Color(0xFF838EB2)
                                else -> Color(0xFF647094)
                            },
                            animationSpec = tween(durationMillis = 160),
                            label = "nav_icon_tint_${screen.route}"
                        )
                        val labelTint by animateColorAsState(
                            targetValue = when {
                                isSelected && isDark -> Color.White
                                isSelected -> GlassBlue
                                isDark -> Color(0xFF838EB2)
                                else -> Color(0xFF647094)
                            },
                            animationSpec = tween(durationMillis = 160),
                            label = "nav_label_tint_${screen.route}"
                        )

                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .clip(RoundedCornerShape(20.dp))
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null,
                                    onClick = { onNavigate(screen.route) }
                                )
                                .testTag("nav_item_${screen.route}"),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = if (isSelected) screen.selectedIcon else screen.unselectedIcon,
                                contentDescription = screen.title,
                                tint = iconTint,
                                modifier = Modifier
                                    .size(21.dp)
                                    .scale(scale)
                            )
                            Text(
                                text = screen.title,
                                fontFamily = Inter,
                                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                                fontSize = 10.sp,
                                maxLines = 1,
                                letterSpacing = 0.05.sp,
                                color = labelTint,
                                modifier = Modifier.padding(top = 4.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
