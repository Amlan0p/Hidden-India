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
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import `in`.hiddenindia.app.data.Destination
import `in`.hiddenindia.app.ui.theme.GlassAmber
import `in`.hiddenindia.app.ui.theme.GlassBlue
import `in`.hiddenindia.app.ui.theme.GlassSky
import `in`.hiddenindia.app.ui.theme.GlassTeal
import `in`.hiddenindia.app.ui.theme.GlassViolet
import `in`.hiddenindia.app.ui.theme.Gold
import `in`.hiddenindia.app.ui.theme.Inter
import `in`.hiddenindia.app.ui.theme.JetBrainsMono
import `in`.hiddenindia.app.ui.theme.LocalHiddenIndiaIsDark
import `in`.hiddenindia.app.ui.theme.PlayfairDisplay
import `in`.hiddenindia.app.ui.theme.RubberEaseOut
import `in`.hiddenindia.app.ui.theme.accentGradientBrush

private fun categoryAccentColor(category: String): Color = when (category.trim().lowercase()) {
    "heritage" -> Gold
    "nature" -> GlassSky
    "spiritual" -> GlassAmber
    "food" -> GlassTeal
    "beaches" -> Color(0xFF38BDF8)
    "mountains" -> Color(0xFF818CF8)
    "adventure" -> Color(0xFFFB7185)
    "culture" -> Color(0xFFA78BFA)
    "offbeat" -> Color(0xFF34D399)
    "wildlife" -> Color(0xFFA3E635)
    else -> GlassBlue
}

private val CardScrimBrush = Brush.verticalGradient(
    0.0f to Color(0x4D04060D),
    0.32f to Color.Transparent,
    0.55f to Color(0x8A05070F),
    0.78f to Color(0xE005070F),
    1.0f to Color(0xF704050B)
)

/**
 * Full-bleed Midnight AMOLED Glass Location Card with category-tinted ambient halo glow:
 * - Soft colored radial glow behind & rimming the photo frame (memoized for 120Hz scrolling)
 * - Seamless photographic fade into smoked translucent bottom glass layer (no harsh seam!)
 * - Clean top pills: Category dot badge + frosted Offline & Bookmark action circles
 * - Editorial Playfair title, crisp location, single-line metadata, tactile press scale,
 *   and glowing electric blue->violet "Explore ->" CTA.
 */
@Composable
fun DestinationCard(
    destination: Destination,
    isFavorite: Boolean,
    isDownloaded: Boolean,
    onCardClick: () -> Unit,
    onToggleFavorite: () -> Unit,
    onToggleDownload: () -> Unit,
    isFavoritePending: Boolean = false,
    isDownloading: Boolean = false,
    modifier: Modifier = Modifier
) {
    val isDark = LocalHiddenIndiaIsDark.current
    val accent = remember(destination.category) { categoryAccentColor(destination.category) }
    val cardShape = remember { RoundedCornerShape(26.dp) }
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val pressScale by animateFloatAsState(
        targetValue = if (pressed) 0.975f else 1f,
        animationSpec = tween(durationMillis = 100, easing = RubberEaseOut),
        label = "dest_card_press"
    )

    val borderBrush = remember(accent, isDark) {
        Brush.linearGradient(
            colors = listOf(
                accent.copy(alpha = if (isDark) 0.55f else 0.42f),
                Color.White.copy(alpha = 0.22f),
                GlassViolet.copy(alpha = if (isDark) 0.24f else 0.14f),
                accent.copy(alpha = if (isDark) 0.18f else 0.10f)
            ),
            start = Offset(0f, 0f),
            end = Offset(900f, 900f)
        )
    }
    val topGlowBrush = remember(accent) {
        Brush.radialGradient(
            colors = listOf(accent.copy(alpha = 0.20f), Color.Transparent),
            center = Offset(120f, 80f),
            radius = 520f
        )
    }
    val bottomGlowBrush = remember(accent) {
        Brush.radialGradient(
            colors = listOf(accent.copy(alpha = 0.14f), Color.Transparent),
            center = Offset(920f, 820f),
            radius = 480f
        )
    }

    val budgetLabel = remember(destination.estimatedBudgetPerDay) {
        destination.estimatedBudgetPerDay.trim().let {
            if (it.contains("/")) it.replace(" / ", "/") else "$it/day"
        }
    }
    val months = remember(destination.bestTimeToVisit) {
        val openParen = destination.bestTimeToVisit.indexOf('(')
        if (openParen != -1) {
            destination.bestTimeToVisit.substring(0, openParen).trim()
        } else {
            destination.bestTimeToVisit.trim()
        }
    }

    // Outer ambient glow wrapper so the photo casts a soft tinted halo onto AMOLED black
    Box(
        modifier = modifier
            .fillMaxWidth()
            .graphicsLayer {
                scaleX = pressScale
                scaleY = pressScale
            }
            .shadow(
                elevation = if (isDark) 18.dp else 10.dp,
                shape = cardShape,
                ambientColor = accent.copy(alpha = if (isDark) 0.50f else 0.22f),
                spotColor = accent.copy(alpha = if (isDark) 0.60f else 0.26f)
            )
            .clip(cardShape)
            .background(if (isDark) Color(0xFF060811) else Color(0xFF0E1326))
            .border(width = 1.dp, brush = borderBrush, shape = cardShape)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onCardClick
            )
            .testTag("destination_card_${destination.id}")
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(282.dp)
        ) {
            // Full-bleed hero photograph — loading/Retry sits cleanly in the upper open sky zone
            val candidateUrl = destination.listImage
            SmartNetworkImage(
                url = candidateUrl,
                fallbackUrl = destination.coverImage.takeIf { it.isNotBlank() && it != candidateUrl },
                previewUrl = "file:///android_asset/cover_thumbs/${destination.id}.webp",
                query = destination.name,
                category = destination.category.ifBlank { "Destination" },
                placeholderAlignment = Alignment.TopCenter,
                placeholderTopPadding = 54.dp,
                modifier = Modifier.fillMaxSize()
            )

            // Subtle ambient category light leak blooming from top-left over the photo
            Box(modifier = Modifier.fillMaxSize().background(topGlowBrush))

            // Smooth cinematic dark scrim melting the photo into the smoked glass content zone
            Box(modifier = Modifier.fillMaxSize().background(CardScrimBrush))

            // Soft bottom-right secondary violet ambient glow inside the card
            Box(modifier = Modifier.fillMaxSize().background(bottomGlowBrush))

            // ---- Top Floating Glass Controls ----
            Row(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .fillMaxWidth()
                    .padding(14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Category glowing dot glass pill
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(Color(0x9E080B18))
                        .border(0.8.dp, accent.copy(alpha = 0.48f), RoundedCornerShape(50))
                        .padding(horizontal = 11.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .clip(CircleShape)
                            .background(accent)
                    )
                    Text(
                        text = destination.category.ifBlank { "Hidden Gem" },
                        fontFamily = Inter,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 11.sp,
                        color = Color.White
                    )
                }

                // Compact glass action pair: Offline + Bookmark
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(
                                if (isDownloaded) GlassTeal.copy(alpha = 0.28f)
                                else Color(0x9E080B18)
                            )
                            .border(
                                0.8.dp,
                                if (isDownloaded) GlassTeal.copy(alpha = 0.65f) else Color.White.copy(alpha = 0.24f),
                                CircleShape
                            )
                            .clickable(enabled = !isDownloaded && !isDownloading, onClick = onToggleDownload),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (isDownloaded) Icons.Filled.Check else if (isDownloading) Icons.Filled.Sync else Icons.Filled.Download,
                            contentDescription = "Save offline",
                            tint = if (isDownloaded) GlassTeal else Color.White,
                            modifier = Modifier.size(17.dp)
                        )
                    }

                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(Color(0x9E080B18))
                            .border(0.8.dp, Color.White.copy(alpha = 0.24f), CircleShape)
                            .clickable(enabled = !isFavoritePending, onClick = onToggleFavorite),
                        contentAlignment = Alignment.Center
                    ) {
                        if (isFavoritePending) {
                            CircularProgressIndicator(modifier = Modifier.size(14.dp), strokeWidth = 2.dp, color = Color.White)
                        } else {
                            Icon(
                                imageVector = if (isFavorite) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                                contentDescription = "Save to favorites",
                                tint = if (isFavorite) Color(0xFFFF6B81) else Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }

            // ---- Bottom Editorial Content Overlaid Directly Over Ambient Fade ----
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 15.dp)
            ) {
                // Location eyebrow
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        Icons.Filled.LocationOn,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(13.dp)
                    )
                    Text(
                        text = destination.state,
                        fontFamily = Inter,
                        fontWeight = FontWeight.Medium,
                        fontSize = 11.sp,
                        color = Color.White.copy(alpha = 0.86f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(Modifier.height(2.dp))

                Text(
                    text = destination.name,
                    fontFamily = PlayfairDisplay,
                    fontWeight = FontWeight.Bold,
                    fontSize = 24.sp,
                    lineHeight = 27.sp,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(Modifier.height(4.dp))

                Text(
                    text = destination.description,
                    fontFamily = Inter,
                    fontSize = 12.sp,
                    lineHeight = 16.sp,
                    color = Color(0xFFC8D0EC),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(Modifier.height(12.dp))

                // Sleek bottom metadata + glowing Explore CTA row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier.weight(1f).padding(end = 10.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(Color.White.copy(alpha = 0.10f))
                                .border(0.6.dp, Color.White.copy(alpha = 0.18f), RoundedCornerShape(50))
                                .padding(horizontal = 9.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(Icons.Filled.CalendarMonth, contentDescription = null, tint = Color(0xFF9FB5FF), modifier = Modifier.size(11.dp))
                            Text(
                                text = months,
                                fontFamily = Inter,
                                fontSize = 10.sp,
                                color = Color.White.copy(alpha = 0.90f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Text(
                            text = budgetLabel,
                            fontFamily = JetBrainsMono,
                            fontSize = 10.sp,
                            color = Color.White.copy(alpha = 0.88f),
                            maxLines = 1,
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(Color.White.copy(alpha = 0.10f))
                                .border(0.6.dp, Color.White.copy(alpha = 0.18f), RoundedCornerShape(50))
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }

                    Row(
                        modifier = Modifier
                            .shadow(
                                elevation = 12.dp,
                                shape = RoundedCornerShape(50),
                                spotColor = GlassViolet.copy(alpha = 0.65f)
                            )
                            .clip(RoundedCornerShape(50))
                            .background(accentGradientBrush())
                            .border(0.8.dp, Color.White.copy(alpha = 0.30f), RoundedCornerShape(50))
                            .clickable(onClick = onCardClick)
                            .padding(horizontal = 15.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            "Explore",
                            fontFamily = Inter,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 12.sp,
                            color = Color.White
                        )
                        Icon(
                            Icons.Filled.ArrowForward,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
            }
        }
    }
}
