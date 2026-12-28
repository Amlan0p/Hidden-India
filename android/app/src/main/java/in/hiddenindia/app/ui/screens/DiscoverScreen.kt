package `in`.hiddenindia.app.ui.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ExploreOff
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.OfflinePin
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import `in`.hiddenindia.app.ui.components.SmartNetworkImage
import `in`.hiddenindia.app.ui.theme.GlassTeal
import `in`.hiddenindia.app.ui.theme.Gold
import `in`.hiddenindia.app.ui.theme.Inter
import `in`.hiddenindia.app.ui.theme.JetBrainsMono
import `in`.hiddenindia.app.ui.theme.LocalHiddenIndiaIsDark
import `in`.hiddenindia.app.ui.theme.accentGradientBrush
import `in`.hiddenindia.app.ui.theme.glassPanel
import `in`.hiddenindia.app.ui.theme.glassShape
import `in`.hiddenindia.app.ui.viewmodel.AuthViewModel
import `in`.hiddenindia.app.ui.viewmodel.MainViewModel

/**
 * Redesigned Explore / Search screen:
 * - Clean single-row category pill rail (compact, sleek glass styling)
 * - Compact utility filter bar: searchable State Picker modal + Offline toggle + Reset chip
 *   (replaces the tall clunky stacked pill rows)
 * - Fixes duplicate "/day/day" budget text and adds bottom clearance for floating AI buttons
 */
@Composable
fun DiscoverScreen(
    viewModel: MainViewModel,
    authViewModel: AuthViewModel,
    onDestinationClick: (String) -> Unit,
    onOpenAiPlanner: () -> Unit,
    onOpenAskAi: () -> Unit,
    onOpenTranslator: () -> Unit,
    onOpenMap: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isDark = LocalHiddenIndiaIsDark.current
    val destinations by viewModel.filteredDestinations.collectAsState()
    val allDestinations by viewModel.allDestinations.collectAsState()
    val downloadedPackIds by viewModel.downloadedPackIds.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val selectedCategory by viewModel.selectedCategory.collectAsState()
    val selectedState by viewModel.selectedState.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val context = LocalContext.current

    var showOfflineOnly by remember { mutableStateOf(false) }
    var showStatePicker by remember { mutableStateOf(false) }

    val categories = remember(allDestinations) {
        listOf("All") + allDestinations.map { it.category }.distinct().sorted()
    }
    val states = remember(allDestinations) {
        listOf("All") + allDestinations.map { it.state }.distinct().sorted()
    }

    val filteredResults = remember(destinations, downloadedPackIds, showOfflineOnly) {
        if (showOfflineOnly) destinations.filter { downloadedPackIds.contains(it.id) }
        else destinations
    }

    var visibleLimit by remember { mutableStateOf(20) }
    LaunchedEffect(searchQuery, selectedState, selectedCategory, showOfflineOnly) { visibleLimit = 20 }

    val favoriteError by authViewModel.favoriteError.collectAsState()
    LaunchedEffect(favoriteError) {
        favoriteError?.let { Toast.makeText(context, it, Toast.LENGTH_SHORT).show() }
    }

    val displayedDestinations = filteredResults.take(visibleLimit)
    val hasMore = filteredResults.size > visibleLimit
    val filtersActive = searchQuery.isNotBlank() || selectedState != "All" || selectedCategory != "All" || showOfflineOnly

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(top = 12.dp, bottom = 196.dp)
    ) {
        item {
            // Compact title row + Map pill
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Explore",
                        fontFamily = Inter,
                        fontWeight = FontWeight.Bold,
                        fontSize = 26.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "${filteredResults.size} verified ${if (filteredResults.size == 1) "place" else "places"} across India",
                        fontFamily = Inter,
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(accentGradientBrush())
                        .border(0.8.dp, Color.White.copy(alpha = 0.25f), RoundedCornerShape(50))
                        .clickable(onClick = onOpenMap)
                        .padding(horizontal = 14.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(Icons.Filled.Map, contentDescription = null, tint = Color.White, modifier = Modifier.size(15.dp))
                    Text("Map", fontFamily = Inter, fontWeight = FontWeight.SemiBold, fontSize = 12.sp, color = Color.White)
                }
            }

            Spacer(Modifier.height(14.dp))

            // Single sleek glass Category chip rail
            LazyRow(
                contentPadding = PaddingValues(horizontal = 18.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(categories, key = { "cat_$it" }) { cat ->
                    val isSelected = selectedCategory.equals(cat, ignoreCase = true)
                    Box(
                        modifier = Modifier
                            .then(
                                if (isSelected) Modifier
                                    .clip(RoundedCornerShape(50))
                                    .background(accentGradientBrush())
                                    .border(0.8.dp, Color.White.copy(alpha = 0.28f), RoundedCornerShape(50))
                                else Modifier.glassShape(shape = RoundedCornerShape(50), elevated = false, isDark = isDark)
                            )
                            .clickable { viewModel.selectedCategory.value = cat }
                            .padding(horizontal = 15.dp, vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = cat,
                            fontFamily = Inter,
                            fontSize = 12.sp,
                            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                            color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Spacer(Modifier.height(10.dp))

            // Compact filter control bar: State Picker dropdown + Offline Only toggle + Reset
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                val stateSelected = selectedState != "All"
                Row(
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .glassShape(
                            shape = RoundedCornerShape(50),
                            elevated = stateSelected,
                            overrideFill = if (stateSelected) MaterialTheme.colorScheme.primary.copy(alpha = 0.20f) else null,
                            isDark = isDark
                        )
                        .clickable { showStatePicker = true }
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(
                        Icons.Filled.LocationOn,
                        contentDescription = null,
                        tint = if (stateSelected) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = if (stateSelected) selectedState else "All States",
                        fontFamily = Inter,
                        fontSize = 12.sp,
                        fontWeight = if (stateSelected) FontWeight.SemiBold else FontWeight.Medium,
                        color = if (stateSelected) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    Icon(
                        Icons.Filled.KeyboardArrowDown,
                        contentDescription = "Choose state",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(16.dp)
                    )
                }

                // Offline Only pill
                Row(
                    modifier = Modifier
                        .glassShape(
                            shape = RoundedCornerShape(50),
                            overrideFill = if (showOfflineOnly) GlassTeal.copy(alpha = 0.20f) else null,
                            isDark = isDark
                        )
                        .clickable { showOfflineOnly = !showOfflineOnly }
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(
                        Icons.Filled.OfflinePin,
                        contentDescription = null,
                        tint = if (showOfflineOnly) GlassTeal else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = "Offline",
                        fontFamily = Inter,
                        fontSize = 12.sp,
                        fontWeight = if (showOfflineOnly) FontWeight.SemiBold else FontWeight.Medium,
                        color = if (showOfflineOnly) GlassTeal else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                if (filtersActive) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .glassShape(shape = CircleShape, elevated = false, isDark = isDark)
                            .clickable {
                                viewModel.searchQuery.value = ""
                                viewModel.selectedState.value = "All"
                                viewModel.selectedCategory.value = "All"
                                showOfflineOnly = false
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Filled.Refresh,
                            contentDescription = "Reset filters",
                            tint = MaterialTheme.colorScheme.tertiary,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            Spacer(Modifier.height(10.dp))
        }

        if (isLoading) {
            item {
                Box(Modifier.fillMaxWidth().padding(48.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                }
            }
        } else if (filteredResults.isEmpty()) {
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp, vertical = 12.dp)
                        .glassPanel(cornerRadius = 24.dp, isDark = isDark)
                        .padding(32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(Icons.Filled.ExploreOff, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(34.dp))
                    Spacer(Modifier.height(10.dp))
                    Text("No matching destinations", fontFamily = Inter, fontWeight = FontWeight.SemiBold, fontSize = 16.sp, color = MaterialTheme.colorScheme.onSurface)
                    Text(
                        if (showOfflineOnly) "Download packs from Offline Vault or turn off the Offline filter."
                        else "Try another place name, state, landmark, or cuisine.",
                        fontFamily = Inter, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 6.dp)
                    )
                }
            }
        } else {
            items(displayedDestinations, key = { it.id }) { dest ->
                val budgetLabel = dest.estimatedBudgetPerDay.trim().let {
                    if (it.contains("/")) it else "$it / day"
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp, vertical = 5.dp)
                        .glassPanel(cornerRadius = 18.dp, isDark = isDark)
                        .clickable { onDestinationClick(dest.id) }
                        .padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(width = 84.dp, height = 66.dp)
                            .clip(RoundedCornerShape(14.dp))
                    ) {
                        SmartNetworkImage(
                            url = dest.listImage,
                            fallbackUrl = dest.coverImage.takeIf { it.isNotBlank() },
                            previewUrl = "file:///android_asset/cover_thumbs/${dest.id}.webp",
                            query = dest.name,
                            category = dest.category,
                            compactPlaceholder = true,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = dest.name,
                            fontFamily = Inter,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 15.sp,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${dest.state} • ${dest.category}",
                            fontFamily = Inter,
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(top = 2.dp)
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier.padding(top = 4.dp)
                        ) {
                            Icon(Icons.Filled.Star, contentDescription = null, tint = Gold, modifier = Modifier.size(12.dp))
                            Text(
                                text = "${dest.places.size} spots • $budgetLabel",
                                fontFamily = JetBrainsMono,
                                fontSize = 10.sp,
                                color = MaterialTheme.colorScheme.tertiary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (downloadedPackIds.contains(dest.id)) {
                                Text(
                                    text = " • Saved",
                                    fontFamily = JetBrainsMono,
                                    fontSize = 10.sp,
                                    color = GlassTeal
                                )
                            }
                        }
                    }
                    Icon(
                        Icons.Filled.ChevronRight,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            if (hasMore) {
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 18.dp, vertical = 14.dp)
                            .glassShape(shape = RoundedCornerShape(50), elevated = true, isDark = isDark)
                            .clickable { visibleLimit += 20 }
                            .padding(vertical = 13.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Filled.ExpandMore, contentDescription = null, tint = MaterialTheme.colorScheme.tertiary, modifier = Modifier.padding(end = 6.dp))
                        Text(
                            "Show More (${displayedDestinations.size} of ${filteredResults.size})",
                            fontFamily = Inter,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }
    }

    // Searchable Glass State Picker Modal
    if (showStatePicker) {
        StatePickerDialog(
            states = states,
            selectedState = selectedState,
            isDark = isDark,
            onSelect = { chosen ->
                viewModel.selectedState.value = chosen
                showStatePicker = false
            },
            onDismiss = { showStatePicker = false }
        )
    }
}

@Composable
private fun StatePickerDialog(
    states: List<String>,
    selectedState: String,
    isDark: Boolean,
    onSelect: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var query by remember { mutableStateOf("") }
    val visibleStates = remember(states, query) {
        val q = query.trim()
        if (q.isEmpty()) states
        else states.filter { it == "All" || it.contains(q, ignoreCase = true) }
    }

    Dialog(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 460.dp)
                .glassPanel(cornerRadius = 24.dp, elevated = true, isDark = isDark)
                .padding(18.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "Filter by State",
                    fontFamily = Inter,
                    fontWeight = FontWeight.Bold,
                    fontSize = 17.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .glassShape(shape = CircleShape, isDark = isDark)
                        .clickable(onClick = onDismiss),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Filled.Close, contentDescription = "Close", tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(16.dp))
                }
            }

            Spacer(Modifier.height(12.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(42.dp)
                    .glassShape(shape = RoundedCornerShape(50), elevated = false, isDark = isDark)
                    .padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Filled.Search, contentDescription = null, tint = MaterialTheme.colorScheme.tertiary, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(8.dp))
                BasicTextField(
                    value = query,
                    onValueChange = { query = it },
                    singleLine = true,
                    cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                    textStyle = TextStyle(fontFamily = Inter, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurface),
                    modifier = Modifier.weight(1f),
                    decorationBox = { inner ->
                        if (query.isEmpty()) {
                            Text("Search state or UT...", fontFamily = Inter, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f))
                        }
                        inner()
                    }
                )
                if (query.isNotEmpty()) {
                    Icon(
                        Icons.Filled.Close,
                        contentDescription = "Clear",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(15.dp).clickable { query = "" }
                    )
                }
            }

            Spacer(Modifier.height(10.dp))

            LazyColumn(modifier = Modifier.fillMaxWidth().weight(1f, fill = false)) {
                items(visibleStates, key = { "st_$it" }) { stateName ->
                    val selected = stateName.equals(selectedState, ignoreCase = true)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .then(
                                if (selected) Modifier.background(MaterialTheme.colorScheme.primary.copy(alpha = 0.20f))
                                else Modifier
                            )
                            .clickable { onSelect(stateName) }
                            .padding(horizontal = 12.dp, vertical = 11.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (stateName == "All") "All States & UTs" else stateName,
                            fontFamily = Inter,
                            fontSize = 14.sp,
                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                            color = if (selected) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (selected) {
                            Icon(Icons.Filled.Check, contentDescription = null, tint = MaterialTheme.colorScheme.tertiary, modifier = Modifier.size(17.dp))
                        }
                    }
                }
            }
        }
    }
}
