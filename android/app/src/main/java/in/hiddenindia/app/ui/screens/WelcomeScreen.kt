package `in`.hiddenindia.app.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import `in`.hiddenindia.app.R
import `in`.hiddenindia.app.ui.theme.GlassBlue
import `in`.hiddenindia.app.ui.theme.GlassGradientButton
import `in`.hiddenindia.app.ui.theme.GlassTeal
import `in`.hiddenindia.app.ui.theme.GlassViolet
import `in`.hiddenindia.app.ui.theme.Inter
import `in`.hiddenindia.app.ui.theme.JetBrainsMono
import `in`.hiddenindia.app.ui.theme.PlayfairDisplay
import `in`.hiddenindia.app.ui.theme.ThemeController
import `in`.hiddenindia.app.ui.theme.accentGradientBrush
import `in`.hiddenindia.app.ui.viewmodel.MainViewModel

/**
 * Full-bleed Midnight Glass Welcome Screen:
 * - Balanced top sky layout with top-left heritage pill, breathing halo emblem,
 *   editorial Playfair wordmark, luminous divider rule, and compact feature highlights
 * - Subtle slow ken-burns breathing zoom on the Taj Mahal twilight backdrop
 * - Staggered smooth entrance animations (zero emojis — custom vector icons only)
 */
@Composable
fun WelcomeScreen(
    viewModel: MainViewModel,
    themeController: ThemeController,
    onLogin: () -> Unit,
    onSignup: () -> Unit,
    modifier: Modifier = Modifier
) {
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { visible = true }

    val infinite = rememberInfiniteTransition(label = "welcome_ambient")
    val bgScale by infinite.animateFloat(
        initialValue = 1.0f,
        targetValue = 1.05f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 12000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "bg_ken_burns"
    )
    val haloScale by infinite.animateFloat(
        initialValue = 0.96f,
        targetValue = 1.12f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "logo_halo_scale"
    )
    val haloAlpha by infinite.animateFloat(
        initialValue = 0.35f,
        targetValue = 0.08f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "logo_halo_alpha"
    )

    Box(modifier = modifier.fillMaxSize()) {
        // Full-bleed twilight hero artwork with gentle slow breathing zoom
        Image(
            painter = painterResource(R.drawable.welcome_hero_midnight),
            contentDescription = "Taj Mahal at dusk",
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .scale(bgScale)
        )

        // Atmospheric indigo gradient top & bottom for razor-sharp typography
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0.0f to Color(0xDD070B1E),
                        0.32f to Color(0x880E1638),
                        0.56f to Color(0x18090D1F),
                        0.76f to Color(0xB8090D1F),
                        1.0f to Color(0xF7060814)
                    )
                )
        )

        // Top bar: Heritage badge pill (balances the top area!) + theme toggle circle
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.statusBars)
                .padding(horizontal = 20.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(Color.White.copy(alpha = 0.11f))
                    .border(0.8.dp, Color.White.copy(alpha = 0.24f), RoundedCornerShape(50))
                    .padding(horizontal = 12.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.AutoAwesome,
                    contentDescription = null,
                    tint = Color(0xFFAEC2FF),
                    modifier = Modifier.size(13.dp)
                )
                Text(
                    text = "167+ HIDDEN GEMS",
                    fontFamily = JetBrainsMono,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 9.5.sp,
                    letterSpacing = 0.8.sp,
                    color = Color.White.copy(alpha = 0.92f)
                )
            }

            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.14f))
                    .border(0.8.dp, Color.White.copy(alpha = 0.28f), CircleShape)
                    .clickable { themeController.toggle() },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (themeController.isDark) Icons.Filled.LightMode else Icons.Filled.DarkMode,
                    contentDescription = "Toggle theme",
                    tint = Color.White,
                    modifier = Modifier.size(19.dp)
                )
            }
        }

        // Enriched centered hero masthead filling the calm upper twilight sky gracefully
        AnimatedVisibility(
            visible = visible,
            enter = fadeIn(tween(650, easing = FastOutSlowInEasing)) +
                slideInVertically(tween(650, easing = FastOutSlowInEasing)) { -it / 6 },
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.TopCenter)
                .windowInsetsPadding(WindowInsets.statusBars)
                .padding(top = 74.dp, start = 24.dp, end = 24.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Pulsing halo ring + luminous circular brand emblem
                Box(
                    modifier = Modifier.size(112.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(102.dp)
                            .scale(haloScale)
                            .alpha(haloAlpha)
                            .clip(CircleShape)
                            .background(
                                Brush.radialGradient(
                                    listOf(GlassBlue, GlassViolet.copy(alpha = 0.5f), Color.Transparent)
                                )
                            )
                    )
                    Box(
                        modifier = Modifier
                            .size(86.dp)
                            .shadow(24.dp, CircleShape, spotColor = GlassBlue.copy(alpha = 0.72f))
                            .clip(CircleShape)
                            .background(
                                Brush.verticalGradient(
                                    listOf(Color.White.copy(alpha = 0.24f), Color(0xFF5B7CFA).copy(alpha = 0.30f))
                                )
                            )
                            .border(
                                width = 1.5.dp,
                                brush = Brush.linearGradient(
                                    listOf(Color.White.copy(alpha = 0.75f), Color(0xFF93ADFF).copy(alpha = 0.45f))
                                ),
                                shape = CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Image(
                            painter = painterResource(R.drawable.ic_temple_hindu),
                            contentDescription = "Hidden India emblem",
                            modifier = Modifier.size(44.dp),
                            colorFilter = ColorFilter.tint(Color.White)
                        )
                        Icon(
                            imageVector = Icons.Filled.LocationOn,
                            contentDescription = null,
                            tint = Color(0xFF9EC0FF),
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .padding(bottom = 3.dp)
                                .size(16.dp)
                        )
                    }
                }

                Spacer(Modifier.height(10.dp))

                Text(
                    text = "Hidden India",
                    fontFamily = PlayfairDisplay,
                    fontWeight = FontWeight.Bold,
                    fontSize = 44.sp,
                    lineHeight = 48.sp,
                    color = Color.White,
                    textAlign = TextAlign.Center
                )

                // Crisp luminous hairline divider with centered diamond accent
                Row(
                    modifier = Modifier.padding(top = 10.dp, bottom = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .width(42.dp)
                            .height(1.dp)
                            .background(
                                Brush.horizontalGradient(listOf(Color.Transparent, Color.White.copy(alpha = 0.65f)))
                            )
                    )
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .rotate(45f)
                            .background(accentGradientBrush())
                    )
                    Box(
                        modifier = Modifier
                            .width(42.dp)
                            .height(1.dp)
                            .background(
                                Brush.horizontalGradient(listOf(Color.White.copy(alpha = 0.65f), Color.Transparent))
                            )
                    )
                }

                Text(
                    text = "Explore  •  Discover  •  Experience",
                    fontFamily = Inter,
                    fontWeight = FontWeight.Medium,
                    fontSize = 14.sp,
                    letterSpacing = 0.9.sp,
                    color = Color.White.copy(alpha = 0.90f),
                    textAlign = TextAlign.Center
                )

                Spacer(Modifier.height(18.dp))

                // Compact glass feature trio filling the upper twilight sky cleanly
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    WelcomeFeaturePill(Icons.Filled.AutoAwesome, "AI Guided", Color(0xFFB3C4FF))
                    WelcomeFeaturePill(Icons.Filled.Map, "Offline Maps", GlassTeal)
                    WelcomeFeaturePill(Icons.Filled.Translate, "17 Languages", Color(0xFFF5C14A))
                }
            }
        }

        // Bottom call-to-action glass area (kept crisp & familiar)
        AnimatedVisibility(
            visible = visible,
            enter = fadeIn(tween(700, delayMillis = 120, easing = FastOutSlowInEasing)) +
                slideInVertically(tween(700, delayMillis = 120, easing = FastOutSlowInEasing)) { it / 5 },
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(horizontal = 24.dp, vertical = 28.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Uncover 167+ hidden gems\nof Incredible India",
                    fontFamily = Inter,
                    fontWeight = FontWeight.Medium,
                    fontSize = 15.sp,
                    lineHeight = 22.sp,
                    color = Color.White.copy(alpha = 0.90f),
                    textAlign = TextAlign.Center
                )

                Spacer(Modifier.height(20.dp))

                GlassGradientButton(
                    text = "Get Started",
                    trailingIcon = Icons.Filled.ArrowForward,
                    onClick = onLogin,
                    modifier = Modifier.fillMaxWidth(),
                    height = 54.dp
                )

                Spacer(Modifier.height(14.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(Color.White.copy(alpha = 0.12f))
                            .border(0.8.dp, Color.White.copy(alpha = 0.24f), RoundedCornerShape(50))
                            .clickable(onClick = onSignup)
                            .padding(horizontal = 20.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "New here?",
                            fontFamily = Inter,
                            fontSize = 13.sp,
                            color = Color.White.copy(alpha = 0.78f)
                        )
                        Text(
                            text = "Create Account",
                            fontFamily = Inter,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp,
                            color = Color(0xFFB5C7FF)
                        )
                    }
                }

                Spacer(Modifier.height(14.dp))

                Row(
                    horizontalArrangement = Arrangement.spacedBy(18.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    listOf("AI Planner", "Offline Maps", "17 Languages").forEach { tag ->
                        Text(
                            text = tag,
                            fontFamily = JetBrainsMono,
                            fontSize = 10.sp,
                            letterSpacing = 0.6.sp,
                            color = Color.White.copy(alpha = 0.62f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun WelcomeFeaturePill(
    icon: ImageVector,
    label: String,
    tint: Color
) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(Color(0x660A1026))
            .border(0.8.dp, Color.White.copy(alpha = 0.20f), RoundedCornerShape(50))
            .padding(horizontal = 10.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(13.dp)
        )
        Text(
            text = label,
            fontFamily = Inter,
            fontWeight = FontWeight.Medium,
            fontSize = 11.sp,
            color = Color.White.copy(alpha = 0.90f),
            maxLines = 1
        )
    }
}
