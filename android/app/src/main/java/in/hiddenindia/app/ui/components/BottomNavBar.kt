package `in`.hiddenindia.app.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.EventNote
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.OfflinePin
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Bookmark
import androidx.compose.material.icons.outlined.EventNote
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Map
import androidx.compose.material.icons.outlined.OfflinePin
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import `in`.hiddenindia.app.ui.theme.GlassBlue
import `in`.hiddenindia.app.ui.theme.GlassPeriwinkle
import `in`.hiddenindia.app.ui.theme.GlassViolet
import `in`.hiddenindia.app.ui.theme.Inter
import `in`.hiddenindia.app.ui.theme.LocalHiddenIndiaIsDark
import `in`.hiddenindia.app.ui.theme.RubberEaseOut
import `in`.hiddenindia.app.ui.theme.rememberRubberSegmentDrag
import `in`.hiddenindia.app.ui.theme.rememberRubberSegmentState
import `in`.hiddenindia.app.ui.theme.rubberSegmentClip
import `in`.hiddenindia.app.ui.theme.rubberSegmentInverseClip

// Reuses the exact original Hidden India icons, labels, and tab order.
sealed class Screen(val route: String, val title: String, val selectedIcon: ImageVector, val unselectedIcon: ImageVector) {
    object Discover : Screen("home", "Discover", Icons.Filled.Explore, Icons.Outlined.Explore)
    object TripPlanner : Screen("planner", "Plan", Icons.Filled.EventNote, Icons.Outlined.EventNote)
    object AskAi : Screen("chat", "Ask AI", Icons.Filled.AutoAwesome, Icons.Outlined.AutoAwesome)
    object MapExplorer : Screen("map", "Map", Icons.Filled.Map, Icons.Outlined.Map)
    object Vault : Screen("vault", "Offline", Icons.Filled.OfflinePin, Icons.Outlined.OfflinePin)
    object Favorites : Screen("favorites", "Saved", Icons.Filled.Bookmark, Icons.Outlined.Bookmark)
    object Profile : Screen("profile", "Profile", Icons.Filled.Person, Icons.Outlined.Person)
}

private val NavItems = listOf(
    Screen.Discover,
    Screen.TripPlanner,
    Screen.MapExplorer,
    Screen.Vault,
    Screen.Profile
)

/**
 * Refined floating smoked-glass dock with ReactBits Rubber Segment physics:
 * - Clean rounded rectangle capsule (26.dp, 72.dp tall) with comfortable room for all 5 tabs
 * - Independent leading/trailing elastic pill edges that stretch across gaps and squash on arrival
 * - Masked active icon/label layer so icons light up cleanly inside the pill without distortion
 * - Supports horizontal pill scrubbing with hyperbolic edge rubber-banding and momentum flick
 * - Preserves progressive atmospheric fade/blur curtain behind the dock and original icons/labels
 */
@Composable
fun AppBottomNavigation(
    currentRoute: String,
    onNavigate: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val isDark = LocalHiddenIndiaIsDark.current
    val density = LocalDensity.current
    val baseRoute = currentRoute.substringBefore("?").substringBefore("/")

    val selectedIndex = NavItems.indexOfFirst { screen ->
        baseRoute == screen.route ||
            (screen == Screen.Discover && baseRoute == "home")
    }
    var lastValidSelectedIndex by remember { mutableIntStateOf(selectedIndex.coerceAtLeast(0)) }
    if (selectedIndex >= 0) {
        lastValidSelectedIndex = selectedIndex
    }

    val dockShape = remember { RoundedCornerShape(26.dp) }
    val dockBg = remember(isDark) {
        if (isDark) {
            Brush.verticalGradient(
                listOf(Color(0xEE101424), Color(0xF5070912))
            )
        } else {
            Brush.verticalGradient(
                listOf(Color(0xFAFFFFFF), Color(0xF2EEF2FE))
            )
        }
    }
    val dockBorder = remember(isDark) {
        if (isDark) {
            Brush.verticalGradient(
                listOf(Color.White.copy(alpha = 0.22f), Color(0xFF7B93FF).copy(alpha = 0.12f))
            )
        } else {
            Brush.verticalGradient(
                listOf(Color.White, Color(0xFF6B82D6).copy(alpha = 0.22f))
            )
        }
    }
    val thumbBrush = remember(isDark) {
        Brush.verticalGradient(
            if (isDark) listOf(
                GlassBlue.copy(alpha = 0.26f),
                GlassViolet.copy(alpha = 0.18f)
            ) else listOf(
                GlassBlue.copy(alpha = 0.18f),
                GlassViolet.copy(alpha = 0.11f)
            )
        )
    }
    val thumbBorderColor = if (isDark) GlassPeriwinkle.copy(alpha = 0.44f) else GlassBlue.copy(alpha = 0.32f)

    // Smooth progressive fade curtain behind the floating dock
    val progressiveCurtain = remember(isDark) {
        if (isDark) {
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
    }

    val idleColor = if (isDark) Color(0xFF838EB2) else Color(0xFF647094)
    val activeIconColor = if (isDark) Color(0xFFB7C8FF) else GlassBlue
    val activeLabelColor = if (isDark) Color.White else GlassBlue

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
                val itemWidthPx = with(density) { (maxWidth / NavItems.size).toPx() }
                val thumbRadiusPx = with(density) { 20.dp.toPx() }
                val insetHPx = with(density) { 2.dp.toPx() }
                val insetVPx = with(density) { 1.dp.toPx() }
                val borderStrokePx = with(density) { 0.8.dp.toPx() }

                val rubberState = rememberRubberSegmentState(
                    slotCount = NavItems.size,
                    selectedIndex = lastValidSelectedIndex,
                    slotWidthPx = itemWidthPx,
                    squashDp = 4.dp,
                    stretchFactor = 1.0f
                )

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .rememberRubberSegmentDrag(
                            state = rubberState,
                            selectedIndex = lastValidSelectedIndex,
                            enabled = selectedIndex >= 0,
                            onSelect = { target -> onNavigate(NavItems[target].route) }
                        )
                ) {
                    // Layer 1: Base interactive track with outlined icons + 0.96 press feedback
                    // Inverse-clipped outside the translucent rubber pill so idle/active layers never ghost
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .rubberSegmentInverseClip(
                                state = rubberState,
                                cornerRadiusPx = thumbRadiusPx,
                                insetHorizontalPx = insetHPx,
                                insetVerticalPx = insetVPx,
                                active = selectedIndex >= 0
                            ),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        NavItems.forEachIndexed { index, screen ->
                            val isSelected = index == selectedIndex
                            val interactionSource = remember { MutableInteractionSource() }
                            val pressed by interactionSource.collectIsPressedAsState()
                            val pressScale by animateFloatAsState(
                                targetValue = if (pressed && !isSelected) 0.96f else 1f,
                                animationSpec = tween(durationMillis = 100, easing = RubberEaseOut),
                                label = "nav_press_${screen.route}"
                            )

                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .clip(RoundedCornerShape(20.dp))
                                    .clickable(
                                        interactionSource = interactionSource,
                                        indication = null,
                                        onClick = { onNavigate(screen.route) }
                                    )
                                    .graphicsLayer {
                                        scaleX = pressScale
                                        scaleY = pressScale
                                    }
                                    .testTag("nav_item_${screen.route}"),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    imageVector = screen.unselectedIcon,
                                    contentDescription = screen.title,
                                    tint = idleColor,
                                    modifier = Modifier.size(21.dp)
                                )
                                Text(
                                    text = screen.title,
                                    fontFamily = Inter,
                                    fontWeight = FontWeight.Medium,
                                    fontSize = 10.sp,
                                    maxLines = 1,
                                    letterSpacing = 0.05.sp,
                                    color = idleColor,
                                    modifier = Modifier.padding(top = 4.dp)
                                )
                            }
                        }
                    }

                    // Layer 2: Rubber-stretched glass pill + crisp specular border + masked filled icons
                    if (selectedIndex >= 0) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .drawBehind {
                                    val l = (rubberState.leftPx.value + insetHPx).coerceIn(0f, size.width)
                                    val r = (rubberState.rightPx.value - insetHPx).coerceIn(l, size.width)
                                    val t = insetVPx.coerceIn(0f, size.height)
                                    val b = (size.height - insetVPx).coerceIn(t, size.height)
                                    val w = (r - l).coerceAtLeast(0f)
                                    val h = (b - t).coerceAtLeast(0f)
                                    val cr = thumbRadiusPx.coerceAtMost(w / 2f).coerceAtMost(h / 2f)
                                    drawRoundRect(
                                        brush = thumbBrush,
                                        topLeft = Offset(l, t),
                                        size = Size(w, h),
                                        cornerRadius = CornerRadius(cr, cr)
                                    )
                                    drawRoundRect(
                                        color = thumbBorderColor,
                                        topLeft = Offset(l, t),
                                        size = Size(w, h),
                                        cornerRadius = CornerRadius(cr, cr),
                                        style = Stroke(width = borderStrokePx)
                                    )
                                }
                                .rubberSegmentClip(
                                    state = rubberState,
                                    cornerRadiusPx = thumbRadiusPx,
                                    insetHorizontalPx = insetHPx,
                                    insetVerticalPx = insetVPx
                                )
                        ) {
                            Row(
                                modifier = Modifier.fillMaxSize(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceEvenly
                            ) {
                                NavItems.forEach { screen ->
                                    Column(
                                        modifier = Modifier
                                            .weight(1f)
                                            .fillMaxHeight(),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.Center
                                    ) {
                                        Icon(
                                            imageVector = screen.selectedIcon,
                                            contentDescription = null,
                                            tint = activeIconColor,
                                            modifier = Modifier
                                                .size(21.dp)
                                                .graphicsLayer {
                                                    scaleX = 1.08f
                                                    scaleY = 1.08f
                                                }
                                        )
                                        Text(
                                            text = screen.title,
                                            fontFamily = Inter,
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 10.sp,
                                            maxLines = 1,
                                            letterSpacing = 0.05.sp,
                                            color = activeLabelColor,
                                            modifier = Modifier.padding(top = 4.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
