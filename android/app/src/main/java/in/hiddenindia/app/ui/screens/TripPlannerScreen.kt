package `in`.hiddenindia.app.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Brush
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Castle
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Savings
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.Terrain
import androidx.compose.material.icons.filled.Water
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import `in`.hiddenindia.app.data.Destination
import `in`.hiddenindia.app.data.ImagePrefetcher
import `in`.hiddenindia.app.data.ImageRepository
import `in`.hiddenindia.app.ui.components.DestinationPickerSheet
import `in`.hiddenindia.app.ui.components.SmartNetworkImage
import `in`.hiddenindia.app.ui.theme.GlassAmber
import `in`.hiddenindia.app.ui.theme.GlassBlue
import `in`.hiddenindia.app.ui.theme.GlassPeriwinkle
import `in`.hiddenindia.app.ui.theme.GlassSky
import `in`.hiddenindia.app.ui.theme.GlassTeal
import `in`.hiddenindia.app.ui.theme.GlassViolet
import `in`.hiddenindia.app.ui.theme.Gold
import `in`.hiddenindia.app.ui.theme.Inter
import `in`.hiddenindia.app.ui.theme.JetBrainsMono
import `in`.hiddenindia.app.ui.theme.LocalHiddenIndiaIsDark
import `in`.hiddenindia.app.ui.theme.PlayfairDisplay
import `in`.hiddenindia.app.ui.theme.accentDiagonalBrush
import `in`.hiddenindia.app.ui.theme.accentGradientBrush
import `in`.hiddenindia.app.ui.theme.glassBorderBrush
import `in`.hiddenindia.app.ui.theme.glassFillColor
import `in`.hiddenindia.app.ui.viewmodel.MainViewModel

private val DAY_OPTIONS = listOf(1, 2, 3, 4, 5, 7)

private data class BudgetTier(
    val key: String,
    val subtitle: String,
    val price: String,
    val icon: ImageVector,
    val accent: Color
)

private val BUDGET_TIERS = listOf(
    BudgetTier("Budget", "Hostels & dhabas", "₹1,500/day", Icons.Filled.Savings, GlassTeal),
    BudgetTier("Moderate", "Havelis & cafes", "₹3,000/day", Icons.Filled.AccountBalanceWallet, GlassBlue),
    BudgetTier("Comfortable", "Boutique stays", "₹5,000/day", Icons.Filled.Diamond, GlassAmber)
)

private data class InterestOption(
    val label: String,
    val icon: ImageVector,
    val tint: Color
)

private val INTEREST_OPTIONS = listOf(
    InterestOption("Heritage", Icons.Filled.Castle, Gold),
    InterestOption("Culture", Icons.Filled.Palette, Color(0xFFA78BFA)),
    InterestOption("Food", Icons.Filled.Restaurant, GlassAmber),
    InterestOption("Photography", Icons.Filled.CameraAlt, GlassSky),
    InterestOption("Stepwells", Icons.Filled.Water, GlassTeal),
    InterestOption("Art & Craft", Icons.Filled.Brush, Color(0xFFFB7185)),
    InterestOption("Nature & Trails", Icons.Filled.Terrain, Color(0xFF34D399)),
    InterestOption("Spiritual", Icons.Filled.SelfImprovement, Color(0xFF818CF8))
)

private val TRAVEL_PACE_OPTIONS = listOf("Balanced", "Slow & Immersive", "Active Explorer")

private fun plannerCategoryAccent(category: String): Color = when (category.trim().lowercase()) {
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

/**
 * Fully redesigned AMOLED Midnight Glass AI Trip Planner studio.
 * Preserves every option, picker sheet, curatedDays notice, callback, and testTag.
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun TripPlannerScreen(
    viewModel: MainViewModel,
    preselectedDestination: Destination?,
    onItineraryGenerated: () -> Unit,
    onOpenDestination: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val isDark = LocalHiddenIndiaIsDark.current
    val allDestinations by viewModel.allDestinations.collectAsState()
    val isGenerating by viewModel.isGeneratingTrip.collectAsState()
    val itineraryError by viewModel.itineraryError.collectAsState()
    val currentItinerary by viewModel.currentItinerary.collectAsState()
    var hasRequestedGeneration by remember { mutableStateOf(false) }

    LaunchedEffect(isGenerating) {
        if (hasRequestedGeneration && !isGenerating) {
            hasRequestedGeneration = false
            if (currentItinerary != null) onItineraryGenerated()
        }
    }

    var selectedDestination by remember(preselectedDestination, allDestinations) {
        mutableStateOf(preselectedDestination ?: allDestinations.firstOrNull())
    }
    val plannerContext = LocalContext.current
    LaunchedEffect(selectedDestination?.id) {
        selectedDestination?.let { dest ->
            ImagePrefetcher.prefetchDestination(plannerContext, dest)
        }
    }
    var sheetOpen by remember { mutableStateOf(false) }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var days by remember { mutableStateOf(3) }
    var budgetStyle by remember { mutableStateOf("Moderate") }
    var travelPace by remember { mutableStateOf("Balanced") } // TODO(backend): not yet sent to AiRepository.planTrip
    val selectedInterests = remember { mutableStateListOf("Heritage", "Culture", "Food") }

    val states = remember(allDestinations) { listOf("All") + allDestinations.map { it.state }.distinct().sorted() }
    val categories = remember(allDestinations) { listOf("All") + allDestinations.map { it.category }.distinct().sorted() }
    val curatedDays = remember(selectedDestination) {
        selectedDestination?.let { dest ->
            val spots = dest.places.size + dest.localFoods.size + dest.localExperiences.size
            maxOf(1, (spots + 1) / 3)
        } ?: 3
    }

    if (sheetOpen) {
        DestinationPickerSheet(
            destinations = allDestinations,
            selectedId = selectedDestination?.id,
            states = states,
            categories = categories,
            sheetState = sheetState,
            onDismiss = { sheetOpen = false },
            onSelect = { selectedDestination = it; sheetOpen = false }
        )
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.statusBars),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 124.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // ---- Editorial Studio Header ----
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 6.dp, bottom = 2.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(
                                Brush.horizontalGradient(
                                    listOf(
                                        GlassBlue.copy(alpha = if (isDark) 0.22f else 0.14f),
                                        GlassViolet.copy(alpha = if (isDark) 0.22f else 0.14f)
                                    )
                                )
                            )
                            .border(
                                0.8.dp,
                                GlassPeriwinkle.copy(alpha = if (isDark) 0.45f else 0.30f),
                                RoundedCornerShape(50)
                            )
                            .padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.AutoAwesome,
                            contentDescription = null,
                            tint = if (isDark) Color(0xFFB3C4FF) else GlassBlue,
                            modifier = Modifier.size(12.dp)
                        )
                        Text(
                            text = "GROUNDED AI CURATION",
                            fontFamily = JetBrainsMono,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 9.5.sp,
                            letterSpacing = 0.8.sp,
                            color = if (isDark) Color(0xFFD6E0FF) else MaterialTheme.colorScheme.primary
                        )
                    }

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(glassFillColor(isDark, elevated = false))
                            .border(0.8.dp, glassBorderBrush(isDark, 0.9f), RoundedCornerShape(50))
                            .padding(horizontal = 10.dp, vertical = 5.dp)
                    ) {
                        Text(
                            text = "${allDestinations.size} Destinations",
                            fontFamily = JetBrainsMono,
                            fontWeight = FontWeight.Medium,
                            fontSize = 10.sp,
                            color = if (isDark) Color(0xFFB9C6F0) else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Text(
                    text = "AI Trip Planner",
                    fontFamily = PlayfairDisplay,
                    fontWeight = FontWeight.Bold,
                    fontSize = 30.sp,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.padding(top = 2.dp)
                )
                Text(
                    text = "Craft a day-by-day route from verified local places, hidden gems, and heritage eateries.",
                    fontFamily = Inter,
                    fontSize = 13.sp,
                    lineHeight = 19.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // ---- 01. Cinematic Destination Hero Selector ----
        item {
            val dest = selectedDestination
            val accent = plannerCategoryAccent(dest?.category.orEmpty())
            val heroShape = RoundedCornerShape(26.dp)
            val heroThumbUrl = remember(dest?.coverImage, dest?.listImage) {
                dest?.let {
                    ImageRepository.heroUrlFor(it.coverImage)?.takeIf { url -> url.isNotBlank() }
                        ?: it.listImage
                }.orEmpty()
            }
            val regionLabel = remember(dest?.state, dest?.region) {
                if (dest == null) ""
                else {
                    val regionClean = dest.region.trim().let { r ->
                        when {
                            r.isBlank() -> ""
                            r.contains("India", ignoreCase = true) -> r
                            else -> "$r India"
                        }
                    }
                    listOf(dest.state.trim(), regionClean).filter { it.isNotBlank() }.joinToString(" • ")
                }
            }

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Separate "Select Destination" button above the picture
                val selectorShape = RoundedCornerShape(18.dp)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(selectorShape)
                        .background(if (isDark) Color(0xE80C1020) else Color(0xFAFFFFFF))
                        .border(
                            width = 1.dp,
                            brush = glassBorderBrush(isDark, alphaBoost = 0.95f),
                            shape = selectorShape
                        )
                        .clickable { sheetOpen = true }
                        .padding(horizontal = 14.dp, vertical = 12.dp)
                        .testTag("dropdown_destination_picker"),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(24.dp)
                                .clip(CircleShape)
                                .background(accentDiagonalBrush()),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "01",
                                fontFamily = JetBrainsMono,
                                fontWeight = FontWeight.Bold,
                                fontSize = 9.5.sp,
                                color = Color.White
                            )
                        }
                        Text(
                            text = "Select Destination",
                            fontFamily = Inter,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 14.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        if (dest != null) {
                            Text(
                                text = dest.name,
                                fontFamily = Inter,
                                fontWeight = FontWeight.Medium,
                                fontSize = 12.5.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Icon(
                            imageVector = Icons.Filled.ExpandMore,
                            contentDescription = "Select Destination",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                // Clean hero photo card with ambient glow and smooth bottom-black fade
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(
                            elevation = if (isDark) 20.dp else 12.dp,
                            shape = heroShape,
                            ambientColor = accent.copy(alpha = if (isDark) 0.50f else 0.22f),
                            spotColor = accent.copy(alpha = if (isDark) 0.58f else 0.26f)
                        )
                        .clip(heroShape)
                        .background(if (isDark) Color(0xFF060811) else Color(0xFF0E1326))
                        .border(
                            width = 1.dp,
                            brush = Brush.linearGradient(
                                colors = listOf(
                                    accent.copy(alpha = if (isDark) 0.55f else 0.42f),
                                    Color.White.copy(alpha = 0.24f),
                                    GlassViolet.copy(alpha = if (isDark) 0.28f else 0.16f),
                                    accent.copy(alpha = if (isDark) 0.18f else 0.10f)
                                ),
                                start = Offset(0f, 0f),
                                end = Offset(900f, 700f)
                            ),
                            shape = heroShape
                        )
                        .clickable { sheetOpen = true }
                        .testTag("hero_destination_picker")
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(198.dp)
                    ) {
                        if (dest != null) {
                            SmartNetworkImage(
                                url = heroThumbUrl,
                                fallbackUrl = dest.coverImage.takeIf { it.isNotBlank() && it != heroThumbUrl },
                                query = dest.name,
                                category = dest.category,
                                contentScale = ContentScale.Crop,
                                highRes = true,
                                placeholderAlignment = Alignment.TopCenter,
                                placeholderTopPadding = 44.dp,
                                modifier = Modifier.fillMaxSize()
                            )
                        }

                        // Subtle category ambient glow blooming from top-left
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.radialGradient(
                                        colors = listOf(accent.copy(alpha = 0.22f), Color.Transparent),
                                        center = Offset(100f, 60f),
                                        radius = 480f
                                    )
                                )
                        )

                        // Smooth top + bottom-black fade scrim matching DestinationCard
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        0.0f to Color(0x6604060D),
                                        0.28f to Color.Transparent,
                                        0.52f to Color(0x9605070F),
                                        0.74f to Color(0xE605070F),
                                        1.0f to Color(0xFA030408)
                                    )
                                )
                        )

                        // Top floating glass labels (category + tap-to-change hint)
                        Row(
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (dest != null) {
                                Row(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(50))
                                        .background(Color(0x9E080B18))
                                        .border(0.8.dp, accent.copy(alpha = 0.48f), RoundedCornerShape(50))
                                        .padding(horizontal = 10.dp, vertical = 4.5.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(6.5.dp)
                                            .clip(CircleShape)
                                            .background(accent)
                                    )
                                    Text(
                                        text = dest.category.ifBlank { "Hidden Gem" },
                                        fontFamily = Inter,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 10.5.sp,
                                        color = Color.White,
                                        maxLines = 1
                                    )
                                }
                            } else {
                                Spacer(Modifier.width(1.dp))
                            }

                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .background(Color(0x9E080B18))
                                    .border(0.8.dp, Color.White.copy(alpha = 0.24f), RoundedCornerShape(50))
                                    .padding(horizontal = 10.dp, vertical = 4.5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.SwapHoriz,
                                    contentDescription = "Change destination",
                                    tint = Color(0xFFD6E0FF),
                                    modifier = Modifier.size(13.dp)
                                )
                                Text(
                                    text = "Tap to change",
                                    fontFamily = Inter,
                                    fontWeight = FontWeight.Medium,
                                    fontSize = 10.5.sp,
                                    color = Color.White,
                                    maxLines = 1
                                )
                            }
                        }

                        // Bottom overlaid destination details + Explore Lore pill
                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp)
                    ) {
                        if (dest != null) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.LocationOn,
                                    contentDescription = null,
                                    tint = accent,
                                    modifier = Modifier.size(13.dp)
                                )
                                Text(
                                    text = regionLabel,
                                    fontFamily = Inter,
                                    fontWeight = FontWeight.Medium,
                                    fontSize = 11.5.sp,
                                    color = Color(0xFFD6E0FF),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 2.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.Bottom
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = dest.name,
                                        fontFamily = PlayfairDisplay,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 27.sp,
                                        color = Color.White,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    val snippet = dest.tagline.ifBlank { dest.description }
                                    if (snippet.isNotBlank()) {
                                        Text(
                                            text = snippet,
                                            fontFamily = Inter,
                                            fontSize = 12.sp,
                                            color = Color(0xFFD1D9F2),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.padding(top = 1.dp)
                                        )
                                    }
                                }

                                Spacer(Modifier.width(10.dp))

                                Row(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(50))
                                        .background(Color(0xA611162A))
                                        .border(0.8.dp, Color.White.copy(alpha = 0.24f), RoundedCornerShape(50))
                                        .clickable { onOpenDestination(dest.id) }
                                        .padding(horizontal = 11.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = "Lore",
                                        fontFamily = Inter,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 11.sp,
                                        color = Color.White
                                    )
                                    Icon(
                                        imageVector = Icons.Filled.ArrowForward,
                                        contentDescription = "Explore lore",
                                        tint = accent,
                                        modifier = Modifier.size(13.dp)
                                    )
                                }
                            }
                        } else {
                            Text(
                                text = "Select a destination",
                                fontFamily = PlayfairDisplay,
                                fontWeight = FontWeight.Bold,
                                fontSize = 24.sp,
                                color = Color.White
                            )
                        }
                    }
                }
            }
            }
        }

        // ---- 02. Duration Glass Card ----
        item {
            PlannerGlassCard(isDark = isDark) {
                PlannerSectionHeader(
                    step = "02",
                    title = "TRIP DURATION",
                    isDark = isDark,
                    trailing = {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(
                                    GlassBlue.copy(alpha = if (isDark) 0.18f else 0.12f)
                                )
                                .border(
                                    0.8.dp,
                                    GlassBlue.copy(alpha = if (isDark) 0.48f else 0.30f),
                                    RoundedCornerShape(50)
                                )
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = "$days ${if (days == 1) "Day" else "Days"} • ${if (days > 1) days - 1 else 0} Nights",
                                fontFamily = JetBrainsMono,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 10.5.sp,
                                color = if (isDark) Color(0xFFBAC9FF) else MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                )

                Spacer(Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    DAY_OPTIONS.forEach { num ->
                        val isSelected = days == num
                        val pillShape = RoundedCornerShape(14.dp)
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .then(
                                    if (isSelected) Modifier.shadow(
                                        elevation = 10.dp,
                                        shape = pillShape,
                                        ambientColor = GlassViolet.copy(alpha = 0.40f),
                                        spotColor = GlassBlue.copy(alpha = 0.50f)
                                    ) else Modifier
                                )
                                .clip(pillShape)
                                .background(
                                    if (isSelected) accentDiagonalBrush()
                                    else Brush.linearGradient(
                                        if (isDark) listOf(Color(0xFF121729), Color(0xFF0E1220))
                                        else listOf(Color(0xFFEEF2FF), Color(0xFFE7ECFD))
                                    )
                                )
                                .border(
                                    width = if (isSelected) 1.dp else 0.8.dp,
                                    color = if (isSelected) Color.White.copy(alpha = 0.35f)
                                    else if (isDark) Color.White.copy(alpha = 0.10f)
                                    else Color(0xFFCBD4F2),
                                    shape = pillShape
                                )
                                .clickable { days = num }
                                .padding(vertical = 11.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "${num}D",
                                fontFamily = JetBrainsMono,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                fontSize = 12.5.sp,
                                color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                if (selectedDestination != null && days > curatedDays) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 12.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(GlassAmber.copy(alpha = if (isDark) 0.12f else 0.10f))
                            .border(0.8.dp, GlassAmber.copy(alpha = 0.35f), RoundedCornerShape(12.dp))
                            .padding(horizontal = 11.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Info,
                            contentDescription = null,
                            tint = GlassAmber,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "${selectedDestination?.name} has verified places for roughly $curatedDays day${if (curatedDays > 1) "s" else ""}.",
                            fontFamily = Inter,
                            fontSize = 11.5.sp,
                            color = if (isDark) Color(0xFFFDE6B8) else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }

        // ---- 03. Budget Level Glass Cards ----
        item {
            PlannerGlassCard(isDark = isDark) {
                PlannerSectionHeader(step = "03", title = "BUDGET LEVEL", isDark = isDark)
                Spacer(Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(9.dp)
                ) {
                    BUDGET_TIERS.forEach { tier ->
                        val isSelected = budgetStyle == tier.key
                        val tileShape = RoundedCornerShape(18.dp)
                        val bgColor by animateColorAsState(
                            targetValue = when {
                                isSelected && isDark -> tier.accent.copy(alpha = 0.16f)
                                isSelected -> tier.accent.copy(alpha = 0.12f)
                                isDark -> Color(0xFF0E1220)
                                else -> Color(0xFFF2F5FE)
                            },
                            animationSpec = tween(220),
                            label = "budget_bg"
                        )

                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clip(tileShape)
                                .background(bgColor)
                                .border(
                                    width = if (isSelected) 1.3.dp else 0.8.dp,
                                    color = if (isSelected) tier.accent.copy(alpha = 0.78f)
                                    else if (isDark) Color.White.copy(alpha = 0.10f)
                                    else Color(0xFFCBD4F2),
                                    shape = tileShape
                                )
                                .clickable { budgetStyle = tier.key }
                                .padding(11.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(30.dp)
                                        .clip(CircleShape)
                                        .background(tier.accent.copy(alpha = if (isDark) 0.20f else 0.14f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = tier.icon,
                                        contentDescription = null,
                                        tint = tier.accent,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                                if (isSelected) {
                                    Box(
                                        modifier = Modifier
                                            .size(18.dp)
                                            .clip(CircleShape)
                                            .background(tier.accent),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Check,
                                            contentDescription = "Selected",
                                            tint = Color(0xFF060811),
                                            modifier = Modifier.size(11.dp)
                                        )
                                    }
                                }
                            }

                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = tier.key,
                                    fontFamily = Inter,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = tier.subtitle,
                                    fontFamily = Inter,
                                    fontSize = 10.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = tier.price,
                                    fontFamily = JetBrainsMono,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 9.5.sp,
                                    color = if (isSelected) tier.accent else if (isDark) Color(0xFFB4BEDE) else tier.accent,
                                    modifier = Modifier.padding(top = 2.dp),
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }
        }

        // ---- 04. Key Interests Chip Cloud ----
        item {
            PlannerGlassCard(isDark = isDark) {
                PlannerSectionHeader(
                    step = "04",
                    title = "KEY INTERESTS",
                    isDark = isDark,
                    trailing = {
                        Text(
                            text = "${selectedInterests.size} selected",
                            fontFamily = JetBrainsMono,
                            fontSize = 10.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                )

                Spacer(Modifier.height(12.dp))

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    INTEREST_OPTIONS.forEach { option ->
                        val isSelected = selectedInterests.contains(option.label)
                        val chipShape = RoundedCornerShape(50)
                        Row(
                            modifier = Modifier
                                .clip(chipShape)
                                .background(
                                    if (isSelected) option.tint.copy(alpha = if (isDark) 0.20f else 0.14f)
                                    else if (isDark) Color(0xFF0E1220)
                                    else Color(0xFFF0F4FD)
                                )
                                .border(
                                    width = if (isSelected) 1.dp else 0.8.dp,
                                    color = if (isSelected) option.tint.copy(alpha = 0.72f)
                                    else if (isDark) Color.White.copy(alpha = 0.10f)
                                    else Color(0xFFCBD4F2),
                                    shape = chipShape
                                )
                                .clickable {
                                    if (isSelected) {
                                        if (selectedInterests.size > 1) selectedInterests.remove(option.label)
                                    } else {
                                        selectedInterests.add(option.label)
                                    }
                                }
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = option.icon,
                                contentDescription = null,
                                tint = if (isSelected) option.tint else option.tint.copy(alpha = 0.72f),
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = option.label,
                                fontFamily = Inter,
                                fontSize = 12.sp,
                                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                                color = if (isSelected && isDark) Color.White else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }

        // ---- 05. Travel Pace Glass Track ----
        item {
            PlannerGlassCard(isDark = isDark) {
                PlannerSectionHeader(step = "05", title = "TRAVEL PACE", isDark = isDark)
                Spacer(Modifier.height(12.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(if (isDark) Color(0xFF0B0E1A) else Color(0xFFEBEFFD))
                        .border(
                            0.8.dp,
                            if (isDark) Color.White.copy(alpha = 0.08f) else Color(0xFFCBD4F2),
                            RoundedCornerShape(18.dp)
                        )
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TRAVEL_PACE_OPTIONS.forEach { pace ->
                        val isSelected = travelPace == pace
                        val paceShape = RoundedCornerShape(14.dp)
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(paceShape)
                                .background(
                                    if (isSelected) accentDiagonalBrush()
                                    else Brush.horizontalGradient(listOf(Color.Transparent, Color.Transparent))
                                )
                                .clickable { travelPace = pace }
                                .padding(vertical = 10.dp, horizontal = 6.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = pace,
                                fontFamily = Inter,
                                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                                fontSize = 11.5.sp,
                                textAlign = TextAlign.Center,
                                maxLines = 2,
                                lineHeight = 14.sp,
                                color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        // ---- Gradient Glass Generate CTA ----
        item {
            val enabled = selectedDestination != null && !isGenerating
            val ctaShape = RoundedCornerShape(50)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .shadow(
                            elevation = if (enabled) 16.dp else 0.dp,
                            shape = ctaShape,
                            ambientColor = GlassViolet.copy(alpha = 0.45f),
                            spotColor = GlassBlue.copy(alpha = 0.55f)
                        )
                        .clip(ctaShape)
                        .background(
                            if (enabled) accentGradientBrush()
                            else Brush.horizontalGradient(
                                listOf(
                                    Color(0xFF3E4A7A).copy(alpha = 0.65f),
                                    Color(0xFF4C3E7A).copy(alpha = 0.65f)
                                )
                            )
                        )
                        .border(
                            width = 1.dp,
                            color = Color.White.copy(alpha = if (enabled) 0.30f else 0.12f),
                            shape = ctaShape
                        )
                        .clickable(enabled = enabled) {
                            val dest = selectedDestination ?: return@clickable
                            hasRequestedGeneration = true
                            viewModel.generateItinerary(
                                destination = dest,
                                days = days,
                                budget = budgetStyle,
                                interests = selectedInterests.toList()
                            )
                        }
                        .padding(horizontal = 20.dp)
                        .testTag("btn_generate_itinerary"),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (isGenerating) {
                            CircularProgressIndicator(
                                color = Color.White,
                                modifier = Modifier.size(18.dp),
                                strokeWidth = 2.dp
                            )
                            Spacer(Modifier.width(10.dp))
                            Text(
                                text = "CURATING ${(selectedDestination?.name ?: "").uppercase()}…",
                                fontFamily = JetBrainsMono,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                letterSpacing = 0.5.sp,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Filled.AutoAwesome,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "GENERATE ${(selectedDestination?.name ?: "").uppercase()} JOURNEY",
                                fontFamily = JetBrainsMono,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                letterSpacing = 0.5.sp,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                if (itineraryError != null) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color(0xFFEF4444).copy(alpha = if (isDark) 0.14f else 0.10f))
                            .border(0.8.dp, Color(0xFFEF4444).copy(alpha = 0.45f), RoundedCornerShape(14.dp))
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Info,
                            contentDescription = null,
                            tint = Color(0xFFFF6B6B),
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = itineraryError ?: "",
                            color = if (isDark) Color(0xFFFFB4B4) else Color(0xFFB91C1C),
                            fontFamily = Inter,
                            fontSize = 12.sp,
                            modifier = Modifier.testTag("txt_itinerary_error")
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PlannerGlassCard(
    isDark: Boolean,
    content: @Composable () -> Unit
) {
    val shape = RoundedCornerShape(22.dp)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(
                if (isDark) Color(0xE00A0D18) else Color(0xF5FFFFFF)
            )
            .border(
                width = 1.dp,
                brush = glassBorderBrush(isDark, alphaBoost = if (isDark) 0.95f else 0.90f),
                shape = shape
            )
            .padding(16.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            content()
        }
    }
}

@Composable
private fun PlannerSectionHeader(
    step: String,
    title: String,
    isDark: Boolean,
    trailing: (@Composable () -> Unit)? = null
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(22.dp)
                    .clip(CircleShape)
                    .background(accentDiagonalBrush()),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = step,
                    fontFamily = JetBrainsMono,
                    fontWeight = FontWeight.Bold,
                    fontSize = 9.5.sp,
                    color = Color.White
                )
            }
            Text(
                text = title,
                fontFamily = JetBrainsMono,
                fontWeight = FontWeight.SemiBold,
                fontSize = 11.sp,
                letterSpacing = 0.8.sp,
                color = if (isDark) Color(0xFFE6ECFF) else MaterialTheme.colorScheme.onSurface
            )
        }
        trailing?.invoke()
    }
}
