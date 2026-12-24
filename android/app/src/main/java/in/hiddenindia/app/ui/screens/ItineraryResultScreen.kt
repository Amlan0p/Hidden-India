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
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.BeachAccess
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Castle
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LocalCafe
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
import androidx.compose.ui.window.Dialog
import `in`.hiddenindia.app.data.Destination
import `in`.hiddenindia.app.data.ItineraryActivity
import `in`.hiddenindia.app.ui.components.MapMarker
import `in`.hiddenindia.app.ui.components.MapViewer
import `in`.hiddenindia.app.ui.components.SmartNetworkImage
import `in`.hiddenindia.app.ui.components.SwipeTabAnimatedContent
import `in`.hiddenindia.app.ui.components.horizontalTabSwipe
import `in`.hiddenindia.app.ui.theme.ForestGreen
import `in`.hiddenindia.app.ui.theme.HeritageGold
import `in`.hiddenindia.app.ui.theme.JetBrainsMono
import `in`.hiddenindia.app.ui.theme.PlayfairDisplay
import `in`.hiddenindia.app.ui.theme.TerracottaPrimary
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
    var showMapModal by remember { mutableStateOf(false) }
    val activeDayPlan = plan.dayPlans.find { it.dayNumber == selectedDay } ?: plan.dayPlans.firstOrNull()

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
    val resolvedImages = resolvedImagesByDay[activeDayPlan?.dayNumber].orEmpty()

    Column(modifier = modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        Surface(color = MaterialTheme.colorScheme.surface, tonalElevation = 3.dp, modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("btn_itinerary_back")) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = TerracottaPrimary)
                    }
                    Spacer(modifier = Modifier.width(4.dp))
                    Column {
                        Text("${plan.destinationName}, ${plan.state}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text("${plan.days}-Day Curated Journey • ${plan.budgetStyle}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = { authViewModel.saveItineraryToAccount(plan) },
                        enabled = !isSaving && !isSaved,
                        modifier = Modifier.testTag("btn_itinerary_save")
                    ) {
                        if (isSaving) {
                            androidx.compose.material3.CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp, color = TerracottaPrimary)
                        } else {
                            Icon(
                                imageVector = if (isSaved) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                                contentDescription = if (isSaved) "Saved to your trips" else "Save to your trips",
                                tint = if (isSaved) HeritageGold else TerracottaPrimary
                            )
                        }
                    }
                    IconButton(
                        onClick = { viewModel.toggleDownloadPack(plan.destinationId) },
                        enabled = !isDownloaded,
                        modifier = Modifier.testTag("btn_itinerary_offline")
                    ) {
                        Icon(
                            if (isDownloaded) Icons.Default.Check else Icons.Default.OfflinePin,
                            contentDescription = if (isDownloaded) "Saved to Offline Vault" else "Save to Offline Vault",
                            tint = if (isDownloaded) ForestGreen else TerracottaPrimary
                        )
                    }
                    IconButton(onClick = {
                        val shareText = "Hidden India Itinerary for ${plan.destinationName} (${plan.days} Days):\n\n${plan.summary}\n\nTotal Estimated Cost: ${plan.totalCost}"
                        val sendIntent = Intent().apply {
                            action = Intent.ACTION_SEND
                            putExtra(Intent.EXTRA_TEXT, shareText)
                            type = "text/plain"
                        }
                        context.startActivity(Intent.createChooser(sendIntent, "Share Itinerary"))
                    }) {
                        Icon(Icons.Default.Share, contentDescription = "Share", tint = TerracottaPrimary)
                    }
                }
            }
        }

        val actualDays = plan.dayPlans.size
        val requestedDays = plan.requestedDays
        val selectedDayIndex = plan.dayPlans.indexOfFirst { it.dayNumber == selectedDay }.let { if (it >= 0) it else 0 }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp)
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
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Destination Hero Cover with key location details
            if (destinationData != null) {
                item {
                    val heroThumbUrl = remember(destinationData.coverImage, destinationData.listImage) {
                        `in`.hiddenindia.app.data.ImageRepository.heroUrlFor(destinationData.coverImage)
                            ?.takeIf { it.isNotBlank() }
                            ?: destinationData.listImage
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 12.dp)
                            .height(210.dp)
                            .clip(RoundedCornerShape(20.dp))
                            .border(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f), RoundedCornerShape(20.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                            .clickable { onViewDestination(plan.destinationId) }
                    ) {
                        SmartNetworkImage(
                            url = heroThumbUrl,
                            fallbackUrl = destinationData.coverImage.takeIf { it.isNotBlank() && it != heroThumbUrl },
                            previewUrl = destinationData.listImage.takeIf { it.isNotBlank() && it != heroThumbUrl },
                            query = destinationData.name,
                            category = destinationData.category,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(
                                            Color.Black.copy(alpha = 0.25f),
                                            Color.Transparent,
                                            Color.Black.copy(alpha = 0.85f)
                                        )
                                    )
                                )
                        )
                        Row(
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            if (destinationData.state.isNotBlank()) {
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = Color.Black.copy(alpha = 0.55f)
                                ) {
                                    Text(
                                        text = destinationData.state.uppercase(),
                                        fontFamily = JetBrainsMono,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 10.sp,
                                        color = Color.White,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }
                            if (destinationData.category.isNotBlank()) {
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = TerracottaPrimary.copy(alpha = 0.92f)
                                ) {
                                    Text(
                                        text = destinationData.category.uppercase(),
                                        fontFamily = JetBrainsMono,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 10.sp,
                                        color = Color.White,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }
                        Column(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .fillMaxWidth()
                                .padding(14.dp)
                        ) {
                            Text(
                                text = destinationData.name,
                                fontFamily = PlayfairDisplay,
                                fontWeight = FontWeight.Bold,
                                fontSize = 26.sp,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (destinationData.tagline.isNotBlank()) {
                                Text(
                                    text = destinationData.tagline,
                                    fontSize = 12.sp,
                                    color = Color.White.copy(alpha = 0.9f),
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.padding(top = 2.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                val bestTime = destinationData.bestTimeToVisit.substringBefore("(").trim()
                                if (bestTime.isNotBlank()) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = Icons.Default.Schedule,
                                            contentDescription = null,
                                            tint = HeritageGold,
                                            modifier = Modifier.size(12.dp)
                                        )
                                        Spacer(modifier = Modifier.width(3.dp))
                                        Text(
                                            text = bestTime,
                                            fontFamily = JetBrainsMono,
                                            fontSize = 10.sp,
                                            color = Color.White.copy(alpha = 0.92f),
                                            maxLines = 1
                                        )
                                    }
                                }
                                if (destinationData.estimatedBudgetPerDay.isNotBlank()) {
                                    Text(
                                        text = destinationData.estimatedBudgetPerDay,
                                        fontFamily = JetBrainsMono,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = HeritageGold,
                                        maxLines = 1
                                    )
                                }
                                if (destinationData.places.isNotEmpty()) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = Icons.Default.Place,
                                            contentDescription = null,
                                            tint = TerracottaPrimary,
                                            modifier = Modifier.size(12.dp)
                                        )
                                        Spacer(modifier = Modifier.width(2.dp))
                                        Text(
                                            text = "${destinationData.places.size} Spots",
                                            fontFamily = JetBrainsMono,
                                            fontSize = 10.sp,
                                            color = Color.White.copy(alpha = 0.92f),
                                            maxLines = 1
                                        )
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
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.tertiary.copy(alpha = 0.12f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.tertiary.copy(alpha = 0.4f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Filled.Info, contentDescription = null, tint = MaterialTheme.colorScheme.tertiary, modifier = Modifier.size(20.dp))
                            Spacer(Modifier.width(10.dp))
                            Text(
                                text = "${plan.destinationName} has content for nearly $actualDays day${if (actualDays > 1) "s" else ""}, so this screen shows content for only $actualDays day${if (actualDays > 1) "s" else ""}.",
                                fontFamily = JetBrainsMono,
                                fontSize = 11.5.sp,
                                color = MaterialTheme.colorScheme.onSurface,
                                lineHeight = 16.sp
                            )
                        }
                    }
                }
            }

            // Trip Parameters card (port of web's "Trip Parameters" grid — missing natively before)
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Schedule, contentDescription = null, tint = TerracottaPrimary, modifier = Modifier.size(18.dp))
                            Text("  Trip Parameters", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            TripParam("DESTINATION", "${plan.destinationName}, ${plan.state}", Modifier.weight(1f))
                            TripParam("DURATION", "$actualDays Days, ${if (actualDays > 1) actualDays - 1 else 0} Nights", Modifier.weight(1f))
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            TripParam("BUDGET", plan.budgetStyle, Modifier.weight(1f))
                            TripParam("INTERESTS", plan.interests.joinToString(", "), Modifier.weight(1f))
                        }
                    }
                }
            }

            // Summary Card
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Surface(shape = RoundedCornerShape(8.dp), color = HeritageGold.copy(alpha = 0.2f)) {
                            Text("AI GENERATED PLAN", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = TerracottaPrimary, modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp))
                        }
                        if (plan.totalCost.isNotBlank()) {
                            Spacer(modifier = Modifier.height(6.dp))
                            Text("Est: ${plan.totalCost}", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = ForestGreen)
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(plan.summary, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, lineHeight = 20.sp)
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
                        .clickable { showMapModal = true }
                        .padding(vertical = 14.dp)
                        .testTag("btn_view_itinerary_map"),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Map, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                    Text("  View on Map", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                }
            }

            item { Spacer(modifier = Modifier.height(80.dp)) }
        }
    }

    if (showMapModal && destinationData != null && activeDayPlan != null) {
        val markers = remember(activeDayPlan, destinationData, resolvedImages) {
            val town = destinationData.name.trim().lowercase()
            activeDayPlan.activities.mapIndexedNotNull { idx, act ->
                val coords = destinationData.places.find { matchesName(it.name, act.placeName, town) }?.coordinates
                    ?: destinationData.localFoods.find { matchesName(it.name, act.placeName, town) }?.coordinates
                    ?: destinationData.localExperiences.find { matchesName(it.title, act.placeName, town) }?.coordinates
                    ?: destinationData.coordinates
                val style = resolveActivityStyle(act, destinationData)
                val img = resolvedImages[act.placeName]?.first
                MapMarker(
                    id = "act_$idx",
                    lat = coords.lat,
                    lng = coords.lng,
                    name = act.placeName,
                    kind = style.mapKind,
                    image = img,
                    description = act.description.ifBlank { null },
                    insiderTip = act.insiderTip.ifBlank { null },
                    bestTimeOfDay = act.timeSlot.ifBlank { null },
                    estimatedCost = act.cost.ifBlank { null }
                )
            }
        }
        Dialog(onDismissRequest = { showMapModal = false }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(MaterialTheme.colorScheme.surface)
                    .padding(16.dp)
            ) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("${plan.destinationName} Route Map", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Icon(Icons.Default.Close, contentDescription = "Close", tint = MaterialTheme.colorScheme.onSurface, modifier = Modifier.clickable { showMapModal = false })
                }
                Spacer(modifier = Modifier.height(10.dp))
                MapViewer(markers = markers, userLocation = null, onMarkerClick = {}, height = 360.dp)
            }
        }
    }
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
private fun TripParam(label: String, value: String, modifier: Modifier = Modifier) {
    Column(modifier = modifier) {
        Text(label, fontFamily = JetBrainsMono, fontSize = 9.sp, color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f), letterSpacing = 0.5.sp)
        Text(value, fontFamily = JetBrainsMono, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, color = MaterialTheme.colorScheme.tertiary, maxLines = 1)
    }
}
