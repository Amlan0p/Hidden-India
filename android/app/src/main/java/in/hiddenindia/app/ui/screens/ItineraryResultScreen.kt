package `in`.hiddenindia.app.ui.screens

import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BeachAccess
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Castle
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LocalCafe
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.OfflinePin
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Terrain
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import `in`.hiddenindia.app.data.Destination
import `in`.hiddenindia.app.data.ItineraryActivity
import `in`.hiddenindia.app.ui.components.SmartNetworkImage
import `in`.hiddenindia.app.ui.components.SwipeTabAnimatedContent
import `in`.hiddenindia.app.ui.components.horizontalTabSwipe
import `in`.hiddenindia.app.ui.theme.ForestGreen
import `in`.hiddenindia.app.ui.theme.GlassAmber
import `in`.hiddenindia.app.ui.theme.GlassBlue
import `in`.hiddenindia.app.ui.theme.GlassSky
import `in`.hiddenindia.app.ui.theme.GlassTeal
import `in`.hiddenindia.app.ui.theme.GlassViolet
import `in`.hiddenindia.app.ui.theme.Gold
import `in`.hiddenindia.app.ui.theme.HeritageGold
import `in`.hiddenindia.app.ui.theme.Inter
import `in`.hiddenindia.app.ui.theme.JetBrainsMono
import `in`.hiddenindia.app.ui.theme.LocalHiddenIndiaIsDark
import `in`.hiddenindia.app.ui.theme.PlayfairDisplay
import `in`.hiddenindia.app.ui.theme.TerracottaPrimary
import `in`.hiddenindia.app.ui.theme.accentGradientBrush
import `in`.hiddenindia.app.ui.theme.glassBorderBrush
import `in`.hiddenindia.app.ui.theme.glassFillColor
import `in`.hiddenindia.app.ui.viewmodel.AuthFormState
import `in`.hiddenindia.app.ui.viewmodel.AuthViewModel
import `in`.hiddenindia.app.ui.viewmodel.MainViewModel

private data class ActivityStyle(
    val icon: ImageVector,
    val tint: Color,
    val mapKind: String
)

private fun iconForCategory(category: String?, hint: String = ""): ActivityStyle {
    val cat = (category ?: "").trim().lowercase()
    val text = "$cat ${hint.lowercase()}"
    return when {
        cat == "food" || cat.contains("culinary") || cat.contains("dining") ->
            ActivityStyle(Icons.Default.Restaurant, Color(0xFFF59E0B), "food")
        cat == "cafe" || cat.contains("coffee") || cat.contains("tea") ->
            ActivityStyle(Icons.Default.LocalCafe, Color(0xFFF59E0B), "food")
        cat == "gem" || cat.contains("secret") || cat.contains("hidden gem") ->
            ActivityStyle(Icons.Default.Diamond, Color(0xFF14B8A6), "gem")
        cat == "experience" || cat.contains("workshop") || cat.contains("community") || cat.contains("craft") ->
            ActivityStyle(Icons.Default.Explore, Color(0xFFA855F7), "experience")
        cat.contains("beach") || cat.contains("coast") || cat.contains("island") ->
            ActivityStyle(Icons.Default.BeachAccess, Color(0xFF14B8A6), "place")
        cat.contains("art") || cat.contains("gallery") || cat.contains("textile") ->
            ActivityStyle(Icons.Default.Palette, Color(0xFFEC4899), "place")
        cat.contains("heritage") || cat.contains("history") || cat.contains("monument") ->
            ActivityStyle(Icons.Default.Castle, Color(0xFF3B82F6), "place")
        cat.contains("spiritual") || cat.contains("temple") || cat.contains("religious") ->
            ActivityStyle(Icons.Default.AccountBalance, Color(0xFF3B82F6), "place")
        cat.contains("nature") || cat.contains("mountain") || cat.contains("forest") || cat.contains("park") ->
            ActivityStyle(
                if (text.contains("beach") || text.contains("shore") || text.contains("coast") || text.contains("lagoon"))
                    Icons.Default.BeachAccess else Icons.Default.Terrain,
                Color(0xFF10B981),
                "place"
            )
        // Keyword fallback when no explicit category is present
        Regex("\\b(lunch|dinner|breakfast|brunch|meal|dish|eat|dine|cafe|coffee|tea|restaurant|roast|curry|biryani|thali|seafood|street food|bakery|dessert|snack|tasting|cuisine)\\b").containsMatchIn(text) ->
            ActivityStyle(Icons.Default.Restaurant, Color(0xFFF59E0B), "food")
        Regex("\\b(workshop|pottery|cooking class|kayak|kayaking|dive|diving|scuba|snorkel|snorkeling|safari|boat|cruise|ferry|tour|experience|session|homestay|village visit|dance|performance|stargazing|yoga|trek|hike|walk)\\b").containsMatchIn(text) ->
            ActivityStyle(Icons.Default.Explore, Color(0xFFA855F7), "experience")
        Regex("\\b(beach|shore|lagoon|bay|coast|coral|waterfall|lake|river|island|mangrove)\\b").containsMatchIn(text) ->
            ActivityStyle(Icons.Default.BeachAccess, Color(0xFF14B8A6), "place")
        Regex("\\b(fort|palace|castle|ruin|ruins|heritage|historic|memorial|stepwell|haveli|museum|monument|gate)\\b").containsMatchIn(text) ->
            ActivityStyle(Icons.Default.Castle, Color(0xFF3B82F6), "place")
        Regex("\\b(temple|shrine|church|mosque|monastery|ghat|ashram|spiritual)\\b").containsMatchIn(text) ->
            ActivityStyle(Icons.Default.AccountBalance, Color(0xFF3B82F6), "place")
        Regex("\\b(art|gallery|mural|sculpture|studio|handloom|weaving)\\b").containsMatchIn(text) ->
            ActivityStyle(Icons.Default.Palette, Color(0xFFEC4899), "place")
        Regex("\\b(hill|peak|forest|park|sanctuary|viewpoint|mountain|valley|cave|canyon|garden|sunrise|sunset|nature|reserve)\\b").containsMatchIn(text) ->
            ActivityStyle(Icons.Default.Terrain, Color(0xFF10B981), "place")
        else ->
            ActivityStyle(Icons.Default.Place, Color(0xFFFF8C1A), "place")
    }
}

private fun resolveActivityStyle(act: ItineraryActivity, destination: Destination?): ActivityStyle {
    val hint = "${act.placeName} ${act.activity} ${act.description}"
    if (destination != null) {
        val town = destination.name.trim().lowercase()
        val nameLower = act.placeName.trim().lowercase()

        // Prefer exact matches before fuzzy matches
        val exactFood = destination.localFoods.find { it.name.trim().lowercase() == nameLower }
        if (exactFood != null) return iconForCategory("Food", hint)

        val exactExp = destination.localExperiences.find { it.title.trim().lowercase() == nameLower }
        if (exactExp != null) return iconForCategory("Experience", "${exactExp.category} $hint")

        val exactPlace = destination.places.find { it.name.trim().lowercase() == nameLower }
        if (exactPlace != null) {
            return if (exactPlace.isSecretGem) iconForCategory("Gem", hint)
            else iconForCategory(exactPlace.category, hint)
        }

        val matchedFood = destination.localFoods.find { matchesName(it.name, act.placeName, town) }
        if (matchedFood != null) return iconForCategory("Food", hint)

        val matchedExp = destination.localExperiences.find { matchesName(it.title, act.placeName, town) }
        if (matchedExp != null) return iconForCategory("Experience", "${matchedExp.category} $hint")

        val matchedPlace = destination.places.find { matchesName(it.name, act.placeName, town) }
        if (matchedPlace != null) {
            return if (matchedPlace.isSecretGem) iconForCategory("Gem", hint)
            else iconForCategory(matchedPlace.category, hint)
        }
    }
    return iconForCategory(null, hint)
}

/**
 * Port of web src/pages/ItineraryResultPage.tsx. Adds the pieces that were missing from the
 * native version: the Trip Parameters card, a real day-by-day tab switch (native previously
 * stacked every day at once instead of one at a time), Save-to-Offline-Vault, and the
 * "View on Map" modal — coordinates for each timeline item are resolved the same way as web
 * (matching activity/place names against the destination's places/food/experiences).
 */
@Composable
fun ItineraryResultScreen(
    viewModel: MainViewModel,
    authViewModel: AuthViewModel,
    onBack: () -> Unit,
    onViewDestination: (String) -> Unit,
    onViewOnMap: (destinationId: String, markerId: String, lat: Double, lng: Double) -> Unit = { _, _, _, _ -> },
    modifier: Modifier = Modifier
) {
    val itinerary by viewModel.currentItinerary.collectAsState()
    val context = LocalContext.current
    val savedItineraries by authViewModel.savedItineraries.collectAsState()
    val itineraryActionState by authViewModel.itineraryActionState.collectAsState()
    val allDestinations by viewModel.allDestinations.collectAsState()
    val downloadedPackIds by viewModel.downloadedPackIds.collectAsState()

    val plan = itinerary ?: return
    val isSaved = savedItineraries.any { it.id == plan.id }
    val isSaving = itineraryActionState is AuthFormState.Loading
    val isDownloaded = downloadedPackIds.contains(plan.destinationId)
    val destinationData: Destination? = remember(allDestinations, plan.destinationId) {
        allDestinations.find { it.id == plan.destinationId }
    }

    var selectedDay by remember(plan.id) { mutableStateOf(plan.dayPlans.firstOrNull()?.dayNumber ?: 1) }

    androidx.compose.runtime.LaunchedEffect(itineraryActionState) {
        val state = itineraryActionState
        if (state is AuthFormState.Error) {
            android.widget.Toast.makeText(context, state.message, android.widget.Toast.LENGTH_SHORT).show()
        }
    }

    val resolvedImagesByDay = remember(plan.dayPlans, destinationData) {
        val town = destinationData?.name?.trim()?.lowercase() ?: ""
        plan.dayPlans.associate { dayPlan ->
            val usedKeys = mutableSetOf<String>()
            val map = mutableMapOf<String, Pair<String, String?>>() // thumbnailUrl -> optional fullUrl fallback
            dayPlan.activities.forEach { act ->
                val nameLower = act.placeName.trim().lowercase()

                fun pickPlace(predicate: (String) -> Boolean) = destinationData?.places?.firstOrNull { place ->
                    val primary = place.listImage
                    predicate(place.name) && primary.isNotBlank() && !usedKeys.contains(place.image.ifBlank { primary })
                }?.let { Pair(it.listImage, it.image.takeIf { full -> full.isNotBlank() && full != it.listImage }) to it.image.ifBlank { it.listImage } }

                fun pickFood(predicate: (String) -> Boolean) = destinationData?.localFoods?.firstOrNull { food ->
                    val primary = food.listImage.orEmpty()
                    predicate(food.name) && primary.isNotBlank() && !usedKeys.contains(food.image.orEmpty().ifBlank { primary })
                }?.let {
                    val primary = it.listImage.orEmpty()
                    val full = it.image?.takeIf { f -> f.isNotBlank() && f != primary }
                    Pair(primary, full) to it.image.orEmpty().ifBlank { primary }
                }

                fun pickExp(predicate: (String) -> Boolean) = destinationData?.localExperiences?.firstOrNull { exp ->
                    val primary = exp.listImage.orEmpty()
                    predicate(exp.title) && primary.isNotBlank() && !usedKeys.contains(exp.image.orEmpty().ifBlank { primary })
                }?.let {
                    val primary = it.listImage.orEmpty()
                    val full = it.image?.takeIf { f -> f.isNotBlank() && f != primary }
                    Pair(primary, full) to it.image.orEmpty().ifBlank { primary }
                }

                val match = pickPlace { it.trim().lowercase() == nameLower }
                    ?: pickFood { it.trim().lowercase() == nameLower }
                    ?: pickExp { it.trim().lowercase() == nameLower }
                    ?: pickPlace { matchesName(it, act.placeName, town) }
                    ?: pickFood { matchesName(it, act.placeName, town) }
                    ?: pickExp { matchesName(it, act.placeName, town) }

                if (match != null) {
                    usedKeys.add(match.second)
                    map[act.placeName] = match.first
                }
            }
            dayPlan.dayNumber to map
        }
    }

    val isDark = LocalHiddenIndiaIsDark.current
    val heroAccent = remember(destinationData?.category) {
        itineraryCategoryAccent(destinationData?.category.orEmpty())
    }

    Column(modifier = modifier.fillMaxSize()) {
        // Sleek smoked-glass header bar with circular glass action buttons
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(if (isDark) Color(0xE005070E) else Color(0xF0FFFFFF))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(glassFillColor(isDark, elevated = true))
                            .border(0.8.dp, glassBorderBrush(isDark, 0.9f), CircleShape)
                            .clickable(onClick = onBack)
                            .testTag("btn_itinerary_back"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = "Back",
                            tint = if (isDark) Color.White else MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "${plan.destinationName}, ${plan.state}",
                            fontFamily = PlayfairDisplay,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${plan.days}-Day Curated Journey • ${plan.budgetStyle}",
                            fontFamily = Inter,
                            fontSize = 11.5.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(
                                if (isSaved) HeritageGold.copy(alpha = if (isDark) 0.22f else 0.16f)
                                else glassFillColor(isDark, elevated = true)
                            )
                            .border(
                                0.8.dp,
                                if (isSaved) HeritageGold.copy(alpha = 0.65f) else Color.White.copy(alpha = if (isDark) 0.18f else 0.3f),
                                CircleShape
                            )
                            .clickable(enabled = !isSaving && !isSaved) { authViewModel.saveItineraryToAccount(plan) }
                            .testTag("btn_itinerary_save"),
                        contentAlignment = Alignment.Center
                    ) {
                        if (isSaving) {
                            androidx.compose.material3.CircularProgressIndicator(
                                modifier = Modifier.size(16.dp),
                                strokeWidth = 2.dp,
                                color = if (isDark) Color.White else TerracottaPrimary
                            )
                        } else {
                            Icon(
                                imageVector = if (isSaved) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                                contentDescription = if (isSaved) "Saved to your trips" else "Save to your trips",
                                tint = if (isSaved) HeritageGold else if (isDark) Color.White else MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.size(17.dp)
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(
                                if (isDownloaded) GlassTeal.copy(alpha = if (isDark) 0.24f else 0.16f)
                                else glassFillColor(isDark, elevated = true)
                            )
                            .border(
                                0.8.dp,
                                if (isDownloaded) GlassTeal.copy(alpha = 0.65f) else Color.White.copy(alpha = if (isDark) 0.18f else 0.3f),
                                CircleShape
                            )
                            .clickable(enabled = !isDownloaded) { viewModel.toggleDownloadPack(plan.destinationId) }
                            .testTag("btn_itinerary_offline"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (isDownloaded) Icons.Default.Check else Icons.Default.OfflinePin,
                            contentDescription = if (isDownloaded) "Saved to Offline Vault" else "Save to Offline Vault",
                            tint = if (isDownloaded) GlassTeal else if (isDark) Color.White else MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(17.dp)
                        )
                    }

                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(glassFillColor(isDark, elevated = true))
                            .border(0.8.dp, Color.White.copy(alpha = if (isDark) 0.18f else 0.3f), CircleShape)
                            .clickable {
                                val shareText = "Hidden India Itinerary for ${plan.destinationName} (${plan.days} Days):\n\n${plan.summary}\n\nTotal Estimated Cost: ${plan.totalCost}"
                                val sendIntent = Intent().apply {
                                    action = Intent.ACTION_SEND
                                    putExtra(Intent.EXTRA_TEXT, shareText)
                                    type = "text/plain"
                                }
                                context.startActivity(Intent.createChooser(sendIntent, "Share Itinerary"))
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Share,
                            contentDescription = "Share",
                            tint = if (isDark) Color.White else MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(17.dp)
                        )
                    }
                }
            }

            HorizontalDivider(
                modifier = Modifier.align(Alignment.BottomCenter),
                thickness = 0.8.dp,
                color = if (isDark) Color.White.copy(alpha = 0.08f) else Color(0xFFD6DEF5)
            )
        }

        val actualDays = plan.dayPlans.size
        val requestedDays = plan.requestedDays
        val selectedDayIndex = plan.dayPlans.indexOfFirst { it.dayNumber == selectedDay }.let { if (it >= 0) it else 0 }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .horizontalTabSwipe(
                    enabled = plan.dayPlans.size > 1,
                    canSwipeLeft = selectedDayIndex < plan.dayPlans.lastIndex,
                    canSwipeRight = selectedDayIndex > 0,
                    onSwipeLeft = {
                        plan.dayPlans.getOrNull(selectedDayIndex + 1)?.let { selectedDay = it.dayNumber }
                    },
                    onSwipeRight = {
                        plan.dayPlans.getOrNull(selectedDayIndex - 1)?.let { selectedDay = it.dayNumber }
                    }
                ),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 124.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Destination Hero Cover — matches DestinationCard ambient glow & progressive bottom-black fade
            if (destinationData != null) {
                item {
                    val heroThumbUrl = remember(destinationData.coverImage, destinationData.listImage) {
                        `in`.hiddenindia.app.data.ImageRepository.heroUrlFor(destinationData.coverImage)
                            ?.takeIf { it.isNotBlank() }
                            ?: destinationData.listImage
                    }
                    val cardShape = RoundedCornerShape(26.dp)
                    val budgetLabel = destinationData.estimatedBudgetPerDay.trim().let {
                        if (it.isBlank()) ""
                        else if (it.contains("/")) it.replace(" / ", "/") else "$it/day"
                    }
                    val bestTime = destinationData.bestTimeToVisit.substringBefore("(").trim()

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .shadow(
                                elevation = if (isDark) 20.dp else 12.dp,
                                shape = cardShape,
                                ambientColor = heroAccent.copy(alpha = if (isDark) 0.55f else 0.25f),
                                spotColor = heroAccent.copy(alpha = if (isDark) 0.65f else 0.30f)
                            )
                            .clip(cardShape)
                            .background(if (isDark) Color(0xFF060811) else Color(0xFF0E1326))
                            .border(
                                width = 1.dp,
                                brush = Brush.linearGradient(
                                    colors = listOf(
                                        heroAccent.copy(alpha = if (isDark) 0.55f else 0.42f),
                                        Color.White.copy(alpha = 0.22f),
                                        GlassViolet.copy(alpha = if (isDark) 0.26f else 0.14f),
                                        heroAccent.copy(alpha = if (isDark) 0.18f else 0.10f)
                                    ),
                                    start = Offset(0f, 0f),
                                    end = Offset(900f, 900f)
                                ),
                                shape = cardShape
                            )
                            .clickable { onViewDestination(plan.destinationId) }
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(258.dp)
                        ) {
                            SmartNetworkImage(
                                url = heroThumbUrl,
                                fallbackUrl = destinationData.coverImage.takeIf { it.isNotBlank() && it != heroThumbUrl },
                                previewUrl = destinationData.listImage.takeIf { it.isNotBlank() && it != heroThumbUrl },
                                query = destinationData.name,
                                category = destinationData.category,
                                contentScale = ContentScale.Crop,
                                highRes = true,
                                placeholderAlignment = Alignment.TopCenter,
                                placeholderTopPadding = 46.dp,
                                modifier = Modifier.fillMaxSize()
                            )

                            // Subtle ambient category light leak blooming from top-left
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.radialGradient(
                                            colors = listOf(
                                                heroAccent.copy(alpha = 0.20f),
                                                Color.Transparent
                                            ),
                                            center = Offset(120f, 70f),
                                            radius = 520f
                                        )
                                    )
                            )

                            // Smooth cinematic black fade melting bottom photo into dark smoked layer
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.verticalGradient(
                                            0.0f to Color(0x4D04060D),
                                            0.28f to Color.Transparent,
                                            0.50f to Color(0x9405070F),
                                            0.72f to Color(0xE605070F),
                                            1.0f to Color(0xFA030408)
                                        )
                                    )
                            )

                            // Subtle secondary accent glow inside lower-right corner
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.radialGradient(
                                            colors = listOf(
                                                heroAccent.copy(alpha = 0.14f),
                                                Color.Transparent
                                            ),
                                            center = Offset(920f, 780f),
                                            radius = 460f
                                        )
                                    )
                            )

                            // Top floating smoked-glass badges
                            Row(
                                modifier = Modifier
                                    .align(Alignment.TopStart)
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    if (destinationData.category.isNotBlank()) {
                                        Row(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(50))
                                                .background(Color(0xA6080B18))
                                                .border(0.8.dp, heroAccent.copy(alpha = 0.50f), RoundedCornerShape(50))
                                                .padding(horizontal = 10.dp, vertical = 5.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(7.dp)
                                                    .clip(CircleShape)
                                                    .background(heroAccent)
                                            )
                                            Text(
                                                text = destinationData.category,
                                                fontFamily = Inter,
                                                fontWeight = FontWeight.SemiBold,
                                                fontSize = 11.sp,
                                                color = Color.White
                                            )
                                        }
                                    }
                                    if (destinationData.state.isNotBlank()) {
                                        Row(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(50))
                                                .background(Color(0x9E080B18))
                                                .border(0.8.dp, Color.White.copy(alpha = 0.22f), RoundedCornerShape(50))
                                                .padding(horizontal = 10.dp, vertical = 5.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.LocationOn,
                                                contentDescription = null,
                                                tint = heroAccent,
                                                modifier = Modifier.size(12.dp)
                                            )
                                            Text(
                                                text = destinationData.state,
                                                fontFamily = Inter,
                                                fontWeight = FontWeight.Medium,
                                                fontSize = 11.sp,
                                                color = Color.White
                                            )
                                        }
                                    }
                                }

                                Row(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(50))
                                        .background(Color(0x9E080B18))
                                        .border(0.8.dp, Color.White.copy(alpha = 0.24f), RoundedCornerShape(50))
                                        .padding(horizontal = 10.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    Text(
                                        text = "Guide",
                                        fontFamily = Inter,
                                        fontWeight = FontWeight.Medium,
                                        fontSize = 10.5.sp,
                                        color = Color.White
                                    )
                                    Icon(
                                        imageVector = Icons.Default.ArrowForward,
                                        contentDescription = "Open guide",
                                        tint = heroAccent,
                                        modifier = Modifier.size(12.dp)
                                    )
                                }
                            }

                            // Bottom editorial content sitting cleanly over the darkened fade
                            Column(
                                modifier = Modifier
                                    .align(Alignment.BottomStart)
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 15.dp)
                            ) {
                                Text(
                                    text = destinationData.name,
                                    fontFamily = PlayfairDisplay,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 29.sp,
                                    color = Color.White,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                if (destinationData.tagline.isNotBlank()) {
                                    Text(
                                        text = destinationData.tagline,
                                        fontFamily = Inter,
                                        fontSize = 12.5.sp,
                                        lineHeight = 17.sp,
                                        color = Color(0xFFD9E0F7),
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.padding(top = 2.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.height(10.dp))
                                Row(
                                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    if (bestTime.isNotBlank()) {
                                        Row(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(50))
                                                .background(Color(0x8C101526))
                                                .border(0.7.dp, Color.White.copy(alpha = 0.16f), RoundedCornerShape(50))
                                                .padding(horizontal = 9.dp, vertical = 4.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Schedule,
                                                contentDescription = null,
                                                tint = Gold,
                                                modifier = Modifier.size(11.dp)
                                            )
                                            Text(
                                                text = bestTime,
                                                fontFamily = JetBrainsMono,
                                                fontSize = 9.5.sp,
                                                color = Color.White.copy(alpha = 0.94f),
                                                maxLines = 1
                                            )
                                        }
                                    }
                                    if (budgetLabel.isNotBlank()) {
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(50))
                                                .background(Gold.copy(alpha = 0.16f))
                                                .border(0.7.dp, Gold.copy(alpha = 0.42f), RoundedCornerShape(50))
                                                .padding(horizontal = 9.dp, vertical = 4.dp)
                                        ) {
                                            Text(
                                                text = budgetLabel,
                                                fontFamily = JetBrainsMono,
                                                fontSize = 9.5.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                color = Gold,
                                                maxLines = 1
                                            )
                                        }
                                    }
                                    if (destinationData.places.isNotEmpty()) {
                                        Row(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(50))
                                                .background(GlassBlue.copy(alpha = 0.18f))
                                                .border(0.7.dp, GlassBlue.copy(alpha = 0.42f), RoundedCornerShape(50))
                                                .padding(horizontal = 9.dp, vertical = 4.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Place,
                                                contentDescription = null,
                                                tint = Color(0xFF93B8FF),
                                                modifier = Modifier.size(11.dp)
                                            )
                                            Text(
                                                text = "${destinationData.places.size} Spots",
                                                fontFamily = JetBrainsMono,
                                                fontSize = 9.5.sp,
                                                color = Color.White.copy(alpha = 0.95f),
                                                maxLines = 1
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Notice if requested days exceeds available content
            if (requestedDays > actualDays) {
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(GlassAmber.copy(alpha = if (isDark) 0.12f else 0.10f))
                            .border(0.8.dp, GlassAmber.copy(alpha = 0.40f), RoundedCornerShape(14.dp))
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Info,
                            contentDescription = null,
                            tint = GlassAmber,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(10.dp))
                        Text(
                            text = "${plan.destinationName} has content for nearly $actualDays day${if (actualDays > 1) "s" else ""}, so this screen shows content for only $actualDays day${if (actualDays > 1) "s" else ""}.",
                            fontFamily = Inter,
                            fontSize = 11.5.sp,
                            color = if (isDark) Color(0xFFFDE6B8) else MaterialTheme.colorScheme.onSurface,
                            lineHeight = 16.sp
                        )
                    }
                }
            }

            // Redesigned Trip Snapshot — sleek boarding-pass glass layout (zero uneven nested boxes)
            item {
                val panelShape = RoundedCornerShape(22.dp)
                val dividerColor = if (isDark) Color.White.copy(alpha = 0.08f) else Color(0xFFE0E6F7)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(panelShape)
                        .background(if (isDark) Color(0xE80A0D18) else Color(0xF8FFFFFF))
                        .border(1.dp, glassBorderBrush(isDark, 0.95f), panelShape)
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Header eyebrow
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(7.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(GlassBlue)
                        )
                        Text(
                            text = "TRIP SNAPSHOT",
                            fontFamily = JetBrainsMono,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold,
                            letterSpacing = 0.9.sp,
                            color = if (isDark) Color(0xFFB3C4FF) else GlassBlue
                        )
                    }

                    // Row 1: Full-width Destination row so long state names fit cleanly
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(11.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(GlassBlue.copy(alpha = if (isDark) 0.18f else 0.12f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.LocationOn,
                                contentDescription = null,
                                tint = GlassBlue,
                                modifier = Modifier.size(17.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "DESTINATION",
                                fontFamily = JetBrainsMono,
                                fontSize = 8.5.sp,
                                letterSpacing = 0.6.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "${plan.destinationName}, ${plan.state}",
                                fontFamily = Inter,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 13.5.sp,
                                color = if (isDark) Color.White else MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    HorizontalDivider(thickness = 0.8.dp, color = dividerColor)

                    // Row 2: Perfectly balanced 2-column Duration | Budget row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .background(GlassViolet.copy(alpha = if (isDark) 0.18f else 0.12f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Schedule,
                                    contentDescription = null,
                                    tint = GlassViolet,
                                    modifier = Modifier.size(15.dp)
                                )
                            }
                            Column {
                                Text(
                                    text = "DURATION",
                                    fontFamily = JetBrainsMono,
                                    fontSize = 8.5.sp,
                                    letterSpacing = 0.6.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = "$actualDays ${if (actualDays == 1) "Day" else "Days"}, ${if (actualDays > 1) actualDays - 1 else 0} Nights",
                                    fontFamily = Inter,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 12.5.sp,
                                    color = if (isDark) Color.White else MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        Box(
                            modifier = Modifier
                                .padding(horizontal = 10.dp)
                                .width(0.8.dp)
                                .height(30.dp)
                                .background(dividerColor)
                        )

                        Row(
                            modifier = Modifier.weight(0.9f),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .background(GlassAmber.copy(alpha = if (isDark) 0.18f else 0.12f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.AccountBalanceWallet,
                                    contentDescription = null,
                                    tint = GlassAmber,
                                    modifier = Modifier.size(15.dp)
                                )
                            }
                            Column {
                                Text(
                                    text = "BUDGET",
                                    fontFamily = JetBrainsMono,
                                    fontSize = 8.5.sp,
                                    letterSpacing = 0.6.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = plan.budgetStyle,
                                    fontFamily = Inter,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 12.5.sp,
                                    color = if (isDark) Color.White else MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }

                    HorizontalDivider(thickness = 0.8.dp, color = dividerColor)

                    // Row 3: Clean pill chips for Interests
                    val interestList = plan.interests.filter { it.isNotBlank() }.ifEmpty { listOf("Curated Mix") }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(7.dp)
                    ) {
                        Text(
                            text = "FOCUS",
                            fontFamily = JetBrainsMono,
                            fontSize = 8.5.sp,
                            letterSpacing = 0.6.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(end = 2.dp)
                        )
                        interestList.forEach { tag ->
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .background(GlassTeal.copy(alpha = if (isDark) 0.14f else 0.10f))
                                    .border(0.7.dp, GlassTeal.copy(alpha = if (isDark) 0.36f else 0.28f), RoundedCornerShape(50))
                                    .padding(horizontal = 10.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = tag,
                                    fontFamily = Inter,
                                    fontWeight = FontWeight.Medium,
                                    fontSize = 11.sp,
                                    color = if (isDark) Color(0xFFD6FFF8) else Color(0xFF0F766E),
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }

            // Redesigned AI Summary Card — luminous violet/indigo ambient top rim + emerald Est. pill
            item {
                val summaryShape = RoundedCornerShape(22.dp)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(
                            elevation = if (isDark) 14.dp else 8.dp,
                            shape = summaryShape,
                            ambientColor = GlassViolet.copy(alpha = if (isDark) 0.28f else 0.12f),
                            spotColor = GlassBlue.copy(alpha = if (isDark) 0.24f else 0.10f)
                        )
                        .clip(summaryShape)
                        .background(if (isDark) Color(0xE80C1020) else Color(0xF8FFFFFF))
                        .border(
                            width = 1.dp,
                            brush = Brush.linearGradient(
                                colors = listOf(
                                    GlassBlue.copy(alpha = if (isDark) 0.45f else 0.30f),
                                    GlassViolet.copy(alpha = if (isDark) 0.38f else 0.24f),
                                    Color.White.copy(alpha = if (isDark) 0.12f else 0.40f)
                                ),
                                start = Offset(0f, 0f),
                                end = Offset(900f, 500f)
                            ),
                            shape = summaryShape
                        )
                ) {
                    // Subtle localized indigo-violet glow at top-left
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .background(
                                Brush.radialGradient(
                                    colors = listOf(
                                        GlassViolet.copy(alpha = if (isDark) 0.14f else 0.07f),
                                        Color.Transparent
                                    ),
                                    center = Offset(100f, 40f),
                                    radius = 420f
                                )
                            )
                    )

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .background(accentGradientBrush())
                                    .padding(horizontal = 10.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.AutoAwesome,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(12.dp)
                                )
                                Text(
                                    text = "AI CURATED PLAN",
                                    fontFamily = JetBrainsMono,
                                    fontSize = 9.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 0.6.sp,
                                    color = Color.White
                                )
                            }

                            if (plan.totalCost.isNotBlank()) {
                                Row(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(50))
                                        .background(GlassTeal.copy(alpha = if (isDark) 0.16f else 0.12f))
                                        .border(0.8.dp, GlassTeal.copy(alpha = 0.48f), RoundedCornerShape(50))
                                        .padding(horizontal = 10.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(6.dp)
                                            .clip(CircleShape)
                                            .background(GlassTeal)
                                    )
                                    Text(
                                        text = "Est. ${plan.totalCost}",
                                        fontFamily = JetBrainsMono,
                                        fontSize = 10.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isDark) GlassTeal else Color(0xFF0F766E)
                                    )
                                }
                            }
                        }

                        HorizontalDivider(
                            thickness = 0.8.dp,
                            color = if (isDark) Color.White.copy(alpha = 0.08f) else Color(0xFFE0E6F7)
                        )

                        Text(
                            text = plan.summary,
                            fontFamily = Inter,
                            fontSize = 13.5.sp,
                            color = if (isDark) Color(0xFFD2DAF5) else Color(0xFF2B3452),
                            lineHeight = 21.sp
                        )
                    }
                }
            }

            // Day tabs (web only shows one day at a time; native previously stacked all days)
            if (plan.dayPlans.size > 1) {
                item {
                    Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        plan.dayPlans.forEach { dp ->
                            val isSelected = selectedDay == dp.dayNumber
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (isSelected) TerracottaPrimary else MaterialTheme.colorScheme.surfaceVariant)
                                    .clickable { selectedDay = dp.dayNumber }
                                    .padding(horizontal = 16.dp, vertical = 9.dp)
                            ) {
                                Text(
                                    "Day ${dp.dayNumber}", fontFamily = JetBrainsMono, fontSize = 12.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                    color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            if (plan.dayPlans.isNotEmpty()) {
                item(key = "itinerary_day_content") {
                    SwipeTabAnimatedContent(
                        targetIndex = selectedDayIndex,
                        label = "itinerary_day_transition"
                    ) { dayIdx ->
                        val day = plan.dayPlans.getOrNull(dayIdx) ?: return@SwipeTabAnimatedContent
                        val dayImages = resolvedImagesByDay[day.dayNumber].orEmpty()
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                "Day ${day.dayNumber}: ${day.theme}",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.fillMaxWidth()
                            )

                            day.activities.forEachIndexed { actIdx, act ->
                                androidx.compose.runtime.key("${day.dayNumber}_${actIdx}_${act.placeName}") {
                                    val imagePair = dayImages[act.placeName]
                                    val actStyle = remember(act, destinationData) { resolveActivityStyle(act, destinationData) }

                                    Row(modifier = Modifier.fillMaxWidth()) {
                                        Box(
                                            modifier = Modifier
                                                .size(36.dp)
                                                .clip(CircleShape)
                                                .background(actStyle.tint.copy(alpha = 0.14f))
                                                .border(1.dp, actStyle.tint.copy(alpha = 0.35f), CircleShape),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(actStyle.icon, contentDescription = null, tint = actStyle.tint, modifier = Modifier.size(18.dp))
                                        }
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Card(
                                            shape = RoundedCornerShape(16.dp),
                                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)),
                                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)),
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Column {
                                                if (imagePair != null) {
                                                    SmartNetworkImage(
                                                        url = imagePair.first,
                                                        fallbackUrl = imagePair.second,
                                                        query = act.placeName,
                                                        category = act.activity.ifBlank { null },
                                                        contentScale = ContentScale.Crop,
                                                        modifier = Modifier
                                                            .fillMaxWidth()
                                                            .height(136.dp)
                                                            .clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp))
                                                            .background(MaterialTheme.colorScheme.surfaceVariant)
                                                    )
                                                }
                                                Column(modifier = Modifier.padding(12.dp)) {
                                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                                            Icon(Icons.Default.Schedule, contentDescription = null, tint = TerracottaPrimary, modifier = Modifier.size(14.dp))
                                                            Spacer(modifier = Modifier.width(4.dp))
                                                            Text(act.timeSlot, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = TerracottaPrimary)
                                                        }
                                                        Text(act.cost, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = ForestGreen)
                                                    }
                                                    Spacer(modifier = Modifier.height(4.dp))
                                                    Text(act.placeName, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                                    Text(act.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                                    if (act.insiderTip.isNotEmpty()) {
                                                        Spacer(modifier = Modifier.height(4.dp))
                                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                                            Icon(Icons.Default.Lightbulb, contentDescription = null, tint = HeritageGold, modifier = Modifier.size(12.dp))
                                                            Spacer(modifier = Modifier.width(4.dp))
                                                            Text(act.insiderTip, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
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
                }
            }

            item {
                Button(
                    onClick = { onViewDestination(plan.destinationId) },
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = TerracottaPrimary),
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) {
                    Text("Explore ${plan.destinationName} Full Guide", color = Color.White, fontWeight = FontWeight.Bold)
                }
            }

            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp)
                        .clip(RoundedCornerShape(50))
                        .background(TerracottaPrimary)
                        .clickable {
                            destinationData?.let { dest ->
                                onViewOnMap(dest.id, dest.id, dest.coordinates.lat, dest.coordinates.lng)
                            }
                        }
                        .padding(vertical = 14.dp)
                        .testTag("btn_view_itinerary_map"),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Map, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                    Text("  View on Map", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                }
            }

        }
    }
}

private fun itineraryCategoryAccent(category: String): Color = when (category.trim().lowercase()) {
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

private fun matchesName(a: String, b: String, town: String = ""): Boolean {
    val an = a.trim().lowercase()
    val bn = b.trim().lowercase()
    if (an == bn) return true
    if (town.isNotEmpty()) {
        if (an == town && bn != town) return false
        if (bn == town && an != town) return false
    }
    val stopWords = setOf("the", "of", "and", "in", "at", "to", "a", "an", "is", town)
    val aWords = an.split(Regex("[\\s,.-]+")).filter { it.length > 2 && it !in stopWords }
    val bWords = bn.split(Regex("[\\s,.-]+")).filter { it.length > 2 && it !in stopWords }
    if (aWords.isEmpty() || bWords.isEmpty()) return an == bn
    val intersection = aWords.intersect(bWords.toSet())
    return intersection.size >= minOf(aWords.size, bWords.size) || (intersection.isNotEmpty() && intersection.size >= 2)
}

@Composable
private fun TripParamTile(
    label: String,
    value: String,
    icon: ImageVector,
    accent: Color,
    isDark: Boolean,
    modifier: Modifier = Modifier
) {
    val tileShape = RoundedCornerShape(16.dp)
    Row(
        modifier = modifier
            .clip(tileShape)
            .background(if (isDark) Color(0xFF101526) else Color(0xFFF1F4FE))
            .border(
                width = 0.8.dp,
                color = if (isDark) accent.copy(alpha = 0.24f) else Color(0xFFD2DAF4),
                shape = tileShape
            )
            .padding(horizontal = 10.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(9.dp)
    ) {
        Box(
            modifier = Modifier
                .size(30.dp)
                .clip(CircleShape)
                .background(accent.copy(alpha = if (isDark) 0.18f else 0.13f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(15.dp)
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = label,
                fontFamily = JetBrainsMono,
                fontSize = 8.5.sp,
                letterSpacing = 0.6.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.85f),
                maxLines = 1
            )
            Text(
                text = value,
                fontFamily = Inter,
                fontWeight = FontWeight.SemiBold,
                fontSize = 12.sp,
                color = if (isDark) Color(0xFFF0F3FF) else MaterialTheme.colorScheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                lineHeight = 15.sp
            )
        }
    }
}

