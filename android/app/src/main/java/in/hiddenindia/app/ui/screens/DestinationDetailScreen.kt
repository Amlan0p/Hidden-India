package `in`.hiddenindia.app.ui.screens

import android.content.Intent
import android.net.Uri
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import kotlinx.coroutines.launch
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Directions
import androidx.compose.material.icons.filled.DownloadDone
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.FileDownload
import androidx.compose.material.icons.filled.Hotel
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.LocalPolice
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Paid
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import `in`.hiddenindia.app.data.Destination
import `in`.hiddenindia.app.network.ApiResult
import `in`.hiddenindia.app.network.NearestEmergencyResponse
import `in`.hiddenindia.app.ui.components.SmartNetworkImage
import `in`.hiddenindia.app.ui.components.SwipeTabAnimatedContent
import `in`.hiddenindia.app.ui.components.ThemedImagePlaceholder
import `in`.hiddenindia.app.ui.components.WikiVerifiedImage
import `in`.hiddenindia.app.ui.components.horizontalTabSwipe
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.statusBars
import androidx.compose.material.icons.filled.Route
import androidx.compose.ui.draw.shadow
import `in`.hiddenindia.app.ui.theme.ForestGreen
import `in`.hiddenindia.app.ui.theme.GlassBlue
import `in`.hiddenindia.app.ui.theme.GlassTeal
import `in`.hiddenindia.app.ui.theme.GlassViolet
import `in`.hiddenindia.app.ui.theme.HeritageGold
import `in`.hiddenindia.app.ui.theme.Inter
import `in`.hiddenindia.app.ui.theme.JetBrainsMono
import `in`.hiddenindia.app.ui.theme.LocalHiddenIndiaIsDark
import `in`.hiddenindia.app.ui.theme.PlayfairDisplay
import `in`.hiddenindia.app.ui.theme.TerracottaPrimary
import `in`.hiddenindia.app.ui.theme.accentGradientBrush
import `in`.hiddenindia.app.ui.theme.glassBorderBrush
import `in`.hiddenindia.app.ui.theme.glassShape
import `in`.hiddenindia.app.ui.viewmodel.AuthViewModel
import `in`.hiddenindia.app.ui.viewmodel.MainViewModel

// Position of the map in the page's list: after the hero and the two sections below it
private const val MAP_ITEM_INDEX = 3

@Composable
fun DestinationDetailScreen(
    destination: Destination,
    viewModel: MainViewModel,
    authViewModel: AuthViewModel,
    onBack: () -> Unit,
    onPlanTrip: (Destination) -> Unit,
    onAskAi: (Destination) -> Unit,
    modifier: Modifier = Modifier,
    isOfflineOnly: Boolean = false
) {
    val context = LocalContext.current
    val favoriteIds by authViewModel.favoriteIds.collectAsState()
    val pendingFavoriteIds by authViewModel.pendingFavoriteIds.collectAsState()
    val favoriteError by authViewModel.favoriteError.collectAsState()
    val downloadedPackIds by viewModel.downloadedPackIds.collectAsState()
    val downloadingPackIds by viewModel.downloadingPackIds.collectAsState()
    val isFavorite = favoriteIds.contains(destination.id)
    val isFavoritePending = pendingFavoriteIds.contains(destination.id)
    val isDownloaded = downloadedPackIds.contains(destination.id)
    val isDownloading = downloadingPackIds.contains(destination.id)

    androidx.compose.runtime.LaunchedEffect(favoriteError) {
        favoriteError?.let {
            android.widget.Toast.makeText(context, it, android.widget.Toast.LENGTH_SHORT).show()
        }
    }

    androidx.compose.runtime.LaunchedEffect(destination.id, isOfflineOnly) {
        `in`.hiddenindia.app.data.ImagePrefetcher.prefetchDestination(context, destination, isOfflineOnly)
    }

    var selectedTabIndex by remember { mutableIntStateOf(0) }
    var mapFocusTarget by remember(destination.id) { mutableStateOf<Pair<Double, Double>?>(null) }
    var mapFocusMarkerId by remember(destination.id) { mutableStateOf<String?>(null) }
    var mapFocusNonce by remember(destination.id) { mutableIntStateOf(0) }
    val listState = androidx.compose.foundation.lazy.rememberLazyListState()
    val scope = androidx.compose.runtime.rememberCoroutineScope()

    // Scrolls up to this page's map and opens the popup for the tapped marker
    fun showOnMap(markerId: String, lat: Double, lng: Double) {
        mapFocusTarget = lat to lng
        mapFocusMarkerId = markerId
        mapFocusNonce++ // lets the same place be tapped again
        scope.launch { listState.animateScrollToItem(MAP_ITEM_INDEX) }
    }
    var emergencyFacilities by remember(destination.id) {
        mutableStateOf<NearestEmergencyResponse?>(viewModel.getCachedEmergencyForDestination(destination.id))
    }
    var isEmergencyLoading by remember(destination.id) { mutableStateOf(false) }
    var emergencyLookupFailed by remember(destination.id) { mutableStateOf(false) }
    var emergencyRetryNonce by remember(destination.id) { mutableIntStateOf(0) }
    val tabs = listOf("Lore & Heritage", "Key Places", "Local Food", "Experiences", "Hotels", "Emergency")

    androidx.compose.runtime.LaunchedEffect(destination.id, selectedTabIndex, isOfflineOnly, emergencyRetryNonce) {
        if (selectedTabIndex == 5) {
            if (emergencyFacilities == null) {
                viewModel.getCachedEmergencyForDestination(destination.id)?.let { cached ->
                    emergencyFacilities = cached
                }
            }
            if (!isOfflineOnly && (emergencyFacilities == null || emergencyRetryNonce > 0)) {
                isEmergencyLoading = true
                emergencyLookupFailed = false
                when (val result = viewModel.getNearestEmergencyFacilities(destination.coordinates.lat, destination.coordinates.lng)) {
                    is ApiResult.Success -> {
                        emergencyFacilities = result.data
                        emergencyLookupFailed = false
                        if (isDownloaded) {
                            viewModel.saveEmergencyForDestination(destination.id, destination.coordinates.lat, destination.coordinates.lng, result.data)
                        }
                    }
                    is ApiResult.Failure -> {
                        emergencyLookupFailed = emergencyFacilities == null
                    }
                }
                isEmergencyLoading = false
            }
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
    ) {
        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .horizontalTabSwipe(
                    canSwipeLeft = selectedTabIndex < tabs.lastIndex,
                    canSwipeRight = selectedTabIndex > 0,
                    onSwipeLeft = { selectedTabIndex = (selectedTabIndex + 1).coerceAtMost(tabs.lastIndex) },
                    onSwipeRight = { selectedTabIndex = (selectedTabIndex - 1).coerceAtLeast(0) }
                ),
            contentPadding = PaddingValues(bottom = 210.dp)
        ) {
            // Hero Image Header — curved bottom corners so the dark faded edge bends cleanly where image ends
            item {
                val heroBottomShape = RoundedCornerShape(bottomStart = 32.dp, bottomEnd = 32.dp)
                val isDarkHero = LocalHiddenIndiaIsDark.current
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(316.dp)
                        .clip(heroBottomShape)
                        .background(if (isDarkHero) Color(0xFF060811) else Color(0xFF0E1326))
                        .border(
                            width = 0.9.dp,
                            color = if (isDarkHero) Color.White.copy(alpha = 0.14f) else Color(0x33FFFFFF),
                            shape = heroBottomShape
                        )
                ) {
                    val heroThumbUrl = remember(destination.coverImage, destination.listImage) {
                        `in`.hiddenindia.app.data.ImageRepository.heroUrlFor(destination.coverImage)
                            ?.takeIf { it.isNotBlank() }
                            ?: destination.listImage
                    }
                    SmartNetworkImage(
                        url = heroThumbUrl,
                        fallbackUrl = destination.coverImage.takeIf { it.isNotBlank() && it != heroThumbUrl },
                        query = destination.name,
                        category = destination.category,
                        contentScale = ContentScale.Crop,
                        offlineOnly = isOfflineOnly,
                        highRes = true,
                        placeholderAlignment = Alignment.TopCenter,
                        placeholderTopPadding = 100.dp,
                        modifier = Modifier.fillMaxSize()
                    )

                    // Smooth dark bottom fade following the exact rounded bottom contour
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    0.0f to Color(0x8804060D),
                                    0.28f to Color.Transparent,
                                    0.58f to Color(0x8505070F),
                                    0.82f to Color(0xDC05070F),
                                    1.0f to Color(0xF504050B)
                                )
                            )
                    )

                    // Top Action Bar
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .windowInsetsPadding(WindowInsets.statusBars)
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = Color(0x990E142C),
                            modifier = Modifier.size(40.dp).border(0.8.dp, Color.White.copy(alpha = 0.25f), CircleShape)
                        ) {
                            IconButton(onClick = onBack, modifier = Modifier.testTag("btn_detail_back")) {
                                Icon(
                                    imageVector = Icons.Default.ArrowBack,
                                    contentDescription = "Back",
                                    tint = Color.White
                                )
                            }
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Surface(
                                shape = CircleShape,
                                color = Color.Black.copy(alpha = 0.5f),
                                modifier = Modifier.size(40.dp)
                            ) {
                                IconButton(
                                    onClick = {
                                        val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                            type = "text/plain"
                                            putExtra(Intent.EXTRA_SUBJECT, "Hidden India: ${destination.name}")
                                            putExtra(Intent.EXTRA_TEXT, "${destination.name} — ${destination.tagline}")
                                        }
                                        context.startActivity(Intent.createChooser(shareIntent, "Share Destination"))
                                    },
                                    modifier = Modifier.testTag("btn_detail_share")
                                ) {
                                    Icon(Icons.Default.Share, contentDescription = "Share Destination", tint = Color.White)
                                }
                            }

                            Spacer(modifier = Modifier.width(8.dp))

                            Surface(
                                shape = CircleShape,
                                color = if (isDownloaded) ForestGreen else Color.Black.copy(alpha = 0.5f),
                                modifier = Modifier.size(40.dp)
                            ) {
                                IconButton(
                                    onClick = { viewModel.toggleDownloadPack(destination.id) },
                                    enabled = !isDownloading,
                                    modifier = Modifier.testTag("btn_detail_download")
                                ) {
                                    if (isDownloading) {
                                        androidx.compose.material3.CircularProgressIndicator(
                                            modifier = Modifier.size(18.dp),
                                            strokeWidth = 2.dp,
                                            color = Color.White
                                        )
                                    } else {
                                        Icon(
                                            imageVector = if (isDownloaded) Icons.Default.DownloadDone else Icons.Default.FileDownload,
                                            contentDescription = "Download",
                                            tint = Color.White
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.width(8.dp))

                            Surface(
                                shape = CircleShape,
                                color = if (isFavorite) HeritageGold else Color.Black.copy(alpha = 0.5f),
                                modifier = Modifier.size(40.dp)
                            ) {
                                IconButton(
                                    onClick = { authViewModel.toggleFavorite(destination.id) },
                                    enabled = !isFavoritePending,
                                    modifier = Modifier.testTag("btn_detail_fav")
                                ) {
                                    if (isFavoritePending) {
                                        androidx.compose.material3.CircularProgressIndicator(
                                            modifier = Modifier.size(18.dp),
                                            strokeWidth = 2.dp,
                                            color = Color.White
                                        )
                                    } else {
                                        Icon(
                                            imageVector = if (isFavorite) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                                            contentDescription = "Favorite",
                                            tint = if (isFavorite) Color(0xFF3E2723) else Color.White
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Bottom Destination Info
                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(start = 20.dp, end = 20.dp, bottom = 22.dp, top = 16.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = TerracottaPrimary
                        ) {
                            Text(
                                text = destination.category,
                                color = Color.White,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        Text(
                            text = destination.name,
                            style = MaterialTheme.typography.displayMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.LocationOn,
                                contentDescription = null,
                                tint = HeritageGold,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "${destination.state} • ${destination.region}",
                                color = Color.White.copy(alpha = 0.9f),
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
            }

            // Quick Stats Row — curved pill-capsule matching the rounded hero contour above
            item {
                val isDarkStats = LocalHiddenIndiaIsDark.current
                val statsShape = RoundedCornerShape(32.dp)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp)
                        .clip(statsShape)
                        .background(if (isDarkStats) Color(0xE80C1020) else Color(0xF5FFFFFF))
                        .border(1.dp, glassBorderBrush(isDarkStats, 0.95f), statsShape)
                        .padding(horizontal = 14.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            "Best Season",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1
                        )
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = destination.bestTimeToVisit.substringBefore("(").trim(),
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Bold,
                            color = TerracottaPrimary,
                            maxLines = 1
                        )
                    }
                    Box(
                        modifier = Modifier
                            .width(0.8.dp)
                            .height(26.dp)
                            .background(if (isDarkStats) Color.White.copy(alpha = 0.12f) else Color(0xFFD0D9F2))
                    )
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .weight(1.1f)
                            .padding(horizontal = 6.dp)
                    ) {
                        Text(
                            "Budget / Day",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1
                        )
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = destination.estimatedBudgetPerDay,
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Bold,
                            color = ForestGreen,
                            maxLines = 1
                        )
                    }
                    Box(
                        modifier = Modifier
                            .width(0.8.dp)
                            .height(26.dp)
                            .background(if (isDarkStats) Color.White.copy(alpha = 0.12f) else Color(0xFFD0D9F2))
                    )
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .weight(0.85f)
                            .clickable(enabled = !isDownloading) { viewModel.toggleDownloadPack(destination.id) }
                    ) {
                        Text(
                            "Offline Pack",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1
                        )
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = if (isDownloading) "Syncing..." else if (isDownloaded) "Saved (${destination.formattedDownloadSizeMB} MB)" else "${destination.formattedDownloadSizeMB} MB",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Bold,
                            color = if (isDownloaded) GlassTeal else MaterialTheme.colorScheme.onSurface,
                            maxLines = 1
                        )
                    }
                }
            }

            // Tagline & Description
            item {
                Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                    if (destination.tagline.isNotEmpty()) {
                        Text(
                            text = "\"${destination.tagline}\"",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Medium,
                            color = TerracottaPrimary
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                    }
                    Text(
                        text = destination.description,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        lineHeight = 22.sp
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                }
            }

            // Persistent Interactive Map above tabs (visible on every tab)
            item(key = "destination_persistent_map") {
                Column(modifier = Modifier.fillMaxWidth()) {
                    val resolvedSnap = `in`.hiddenindia.app.ui.components.rememberResolvedImages(destination, isOfflineOnly).toMap()
                    val placeMarkers = remember(destination, resolvedSnap) {
                        val list = mutableListOf<`in`.hiddenindia.app.ui.components.MapMarker>()
                        list.add(
                            `in`.hiddenindia.app.ui.components.MapMarker(
                                id = destination.id,
                                lat = destination.coordinates.lat,
                                lng = destination.coordinates.lng,
                                name = destination.name,
                                kind = "center",
                                isCenter = true,
                                image = destination.coverImage.ifBlank { null },
                                description = destination.description.ifBlank { destination.tagline }.ifBlank { null },
                                category = "${destination.state} • Center"
                            )
                        )
                        destination.places.forEach { p ->
                            p.coordinates?.let { c ->
                                list.add(
                                    `in`.hiddenindia.app.ui.components.MapMarker(
                                        id = p.id,
                                        lat = c.lat,
                                        lng = c.lng,
                                        name = p.name,
                                        kind = if (p.isSecretGem) "gem" else "place",
                                        image = p.listImage.ifBlank { resolvedSnap[p.id] ?: "" }.ifBlank { null },
                                        description = p.description.ifBlank { null },
                                        category = p.category.ifBlank { null },
                                        insiderTip = p.insiderTip.ifBlank { null },
                                        bestTimeOfDay = p.bestTimeOfDay.ifBlank { null },
                                        estimatedCost = p.estimatedCost.ifBlank { null }
                                    )
                                )
                            }
                        }
                        destination.localFoods.forEachIndexed { i, f ->
                            val c = f.coordinates ?: destination.coordinates
                            list.add(
                                `in`.hiddenindia.app.ui.components.MapMarker(
                                    id = f.id ?: "food_$i",
                                    lat = c.lat,
                                    lng = c.lng,
                                    name = f.name,
                                    kind = "food",
                                    image = f.listImage?.ifBlank { null } ?: resolvedSnap[f.id ?: "food_$i"],
                                    description = f.description.ifBlank { null },
                                    category = null,
                                    insiderTip = f.whereToTry.ifBlank { null }?.let { "Try it at: $it" },
                                    estimatedCost = null
                                )
                            )
                        }
                        destination.localExperiences.forEach { e ->
                            val c = e.coordinates ?: destination.coordinates
                            list.add(
                                `in`.hiddenindia.app.ui.components.MapMarker(
                                    id = e.id,
                                    lat = c.lat,
                                    lng = c.lng,
                                    name = e.title,
                                    kind = "experience",
                                    image = e.listImage?.ifBlank { null } ?: resolvedSnap[e.id],
                                    description = e.description.ifBlank { null },
                                    category = e.category.ifBlank { null },
                                    insiderTip = e.communityHost.ifBlank { null }?.let { "Hosted by: $it" },
                                    bestTimeOfDay = e.duration.ifBlank { null },
                                    estimatedCost = e.cost.ifBlank { null }
                                )
                            )
                        }
                        list
                    }
                    if (placeMarkers.isNotEmpty()) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp)
                                .padding(top = 4.dp, bottom = 6.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.LocationOn,
                                    contentDescription = null,
                                    tint = TerracottaPrimary,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "INTERACTIVE MAP",
                                    fontFamily = JetBrainsMono,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 10.sp,
                                    letterSpacing = 1.sp,
                                    color = TerracottaPrimary
                                )
                            }
                            Text(
                                text = "Explore ${destination.name} on Map",
                                fontFamily = PlayfairDisplay,
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(top = 2.dp)
                            )
                            Text(
                                text = "${destination.places.size} places • ${destination.localFoods.size} local foods • ${destination.localExperiences.size} experiences",
                                fontFamily = JetBrainsMono,
                                fontSize = 10.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(top = 2.dp)
                            )
                        }
                        `in`.hiddenindia.app.ui.components.MapViewer(
                            markers = placeMarkers,
                            userLocation = null,
                            onMarkerClick = {},
                            height = 340.dp,
                            focusTarget = mapFocusTarget,
                            selectedMarkerId = mapFocusMarkerId,
                            focusNonce = mapFocusNonce,
                            offlineOnly = isOfflineOnly,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 8.dp)
                                .testTag("destination_interactive_map")
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                }
            }

            // Section Tabs
            item {
                ScrollableTabRow(
                    selectedTabIndex = selectedTabIndex,
                    containerColor = MaterialTheme.colorScheme.surface,
                    contentColor = TerracottaPrimary,
                    edgePadding = 16.dp,
                    indicator = { tabPositions ->
                        TabRowDefaults.Indicator(
                            Modifier.tabIndicatorOffset(tabPositions[selectedTabIndex]),
                            color = TerracottaPrimary
                        )
                    }
                ) {
                    tabs.forEachIndexed { index, title ->
                        Tab(
                            selected = selectedTabIndex == index,
                            onClick = { selectedTabIndex = index },
                            text = {
                                Text(
                                    text = title,
                                    fontWeight = if (selectedTabIndex == index) FontWeight.Bold else FontWeight.Normal,
                                    fontSize = 13.sp
                                )
                            }
                        )
                    }
                }
            }

            // Tab Content
            item(key = "detail_tab_content") {
                SwipeTabAnimatedContent(
                    targetIndex = selectedTabIndex,
                    label = "detail_tab_transition"
                ) { tabIdx ->
                    Column(modifier = Modifier.fillMaxWidth()) {
                        when (tabIdx) {
                0 -> { // Lore & Heritage
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            if (!destination.loreTitle.isNullOrEmpty()) {
                                Card(
                                    shape = RoundedCornerShape(16.dp),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(16.dp)) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(Icons.Default.MenuBook, contentDescription = null, tint = TerracottaPrimary)
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text(
                                                text = destination.loreTitle,
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                        if (!destination.ancientLegend.isNullOrEmpty()) {
                                            Spacer(modifier = Modifier.height(8.dp))
                                            Text("Sacred Legend:", fontWeight = FontWeight.SemiBold, fontSize = 13.sp, color = TerracottaPrimary)
                                            Text(destination.ancientLegend, style = MaterialTheme.typography.bodySmall, lineHeight = 20.sp)
                                        }
                                        if (!destination.historicalChronicle.isNullOrEmpty()) {
                                            Spacer(modifier = Modifier.height(8.dp))
                                            Text("Historical Chronicle:", fontWeight = FontWeight.SemiBold, fontSize = 13.sp, color = TerracottaPrimary)
                                            Text(destination.historicalChronicle, style = MaterialTheme.typography.bodySmall, lineHeight = 20.sp)
                                        }
                                    }
                                }
                            }

                            if (destination.folkloreTales.isNotEmpty()) {
                                Spacer(modifier = Modifier.height(16.dp))
                                Text(
                                    "Oral Folklore & Tales",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                destination.folkloreTales.forEach { tale ->
                                    Card(
                                        shape = RoundedCornerShape(12.dp),
                                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                                    ) {
                                        Text(
                                            text = "• $tale",
                                            style = MaterialTheme.typography.bodySmall,
                                            lineHeight = 18.sp,
                                            modifier = Modifier.padding(12.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
                1 -> { // Key Places
                    destination.places.forEach { place ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 6.dp),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                        ) {
                            Column {
                                val placeImg = place.listImage
                                if (placeImg.isNotEmpty()) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(180.dp)
                                            .clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp))
                                    ) {
                                        var placeLoadFailed by remember(placeImg) { mutableStateOf(false) }
                                        if (!placeLoadFailed) {
                                            AsyncImage(
                                                model = ImageRequest.Builder(context)
                                                    .data(placeImg)
                                                    .crossfade(true)
                                                    .build(),
                                                contentDescription = place.name,
                                                contentScale = ContentScale.Crop,
                                                modifier = Modifier.fillMaxSize(),
                                                onError = { placeLoadFailed = true }
                                            )
                                        } else {
                                            // Stored URL is broken: look for a verified image instead.
                                            WikiVerifiedImage(
                                                query = place.name,
                                                category = place.category,
                                                area = "${destination.name}, ${destination.state}",
                                                offlineOnly = isOfflineOnly,
                                                recordId = place.id,
                                                modifier = Modifier.fillMaxSize()
                                            )
                                        }
                                        if (place.isSecretGem) {
                                            Surface(
                                                shape = RoundedCornerShape(8.dp),
                                                color = HeritageGold,
                                                modifier = Modifier
                                                    .align(Alignment.TopEnd)
                                                    .padding(10.dp)
                                            ) {
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                                ) {
                                                    Icon(Icons.Default.Star, contentDescription = null, tint = Color(0xFF3E2723), modifier = Modifier.size(12.dp))
                                                    Spacer(modifier = Modifier.width(3.dp))
                                                    Text("Secret Gem", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFF3E2723))
                                                }
                                            }
                                        }
                                        if (place.category.isNotEmpty()) {
                                            Surface(
                                                shape = RoundedCornerShape(8.dp),
                                                color = Color.Black.copy(alpha = 0.65f),
                                                modifier = Modifier
                                                    .align(Alignment.BottomStart)
                                                    .padding(10.dp)
                                            ) {
                                                Text(
                                                    text = place.category,
                                                    color = Color.White,
                                                    fontSize = 10.sp,
                                                    fontWeight = FontWeight.SemiBold,
                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                                )
                                            }
                                        }
                                    }
                                } else {
                                    // No hardcoded image for this specific place — try a
                                    // real, verified Wikipedia photo instead of falling
                                    // back to the destination's own cover image (that
                                    // fallback was the actual cause of places within a
                                    // destination visibly repeating the same picture).
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp))
                                    ) {
                                        WikiVerifiedImage(
                                            query = place.name,
                                            category = place.category,
                                            area = "${destination.name}, ${destination.state}",
                                            offlineOnly = isOfflineOnly,
                                            recordId = place.id,
                                            modifier = Modifier.fillMaxWidth().height(180.dp)
                                        )
                                    }
                                }

                                Column(modifier = Modifier.padding(14.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = place.name,
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.weight(1f)
                                        )
                                    }

                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(place.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)

                                    if (place.insiderTip.isNotEmpty()) {
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(Icons.Default.Lightbulb, contentDescription = null, tint = TerracottaPrimary, modifier = Modifier.size(14.dp))
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text("Tip: ${place.insiderTip}", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Medium, color = TerracottaPrimary)
                                        }
                                    }

                                    place.coordinates?.let { coords ->
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier.testTag("btn_view_on_map_${place.id}").clickable {
                                                showOnMap(place.id, coords.lat, coords.lng)
                                            }
                                        ) {
                                            Icon(Icons.Default.Place, contentDescription = null, tint = ForestGreen, modifier = Modifier.size(14.dp))
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text("View on Map", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, color = ForestGreen)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                2 -> { // Local Food
                    destination.localFoods.forEachIndexed { foodIdx, food ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 6.dp),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                        ) {
                            Column {
                                val foodImg = food.listImage
                                if (!foodImg.isNullOrEmpty()) {
                                    var foodLoadFailed by remember(foodImg) { mutableStateOf(false) }
                                    if (!foodLoadFailed) {
                                        AsyncImage(
                                            model = ImageRequest.Builder(context)
                                                .data(foodImg)
                                                .crossfade(true)
                                                .build(),
                                            contentDescription = food.name,
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(150.dp)
                                                .clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp)),
                                            onError = { foodLoadFailed = true }
                                        )
                                    } else {
                                        // Stored URL is broken: look for a verified image instead.
                                        WikiVerifiedImage(
                                            query = food.name,
                                            category = "Food",
                                            area = "${destination.name}, ${destination.state}",
                                            offlineOnly = isOfflineOnly,
                                            recordId = food.id,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(150.dp)
                                                .clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp))
                                        )
                                    }
                                } else {
                                    WikiVerifiedImage(
                                        query = food.name,
                                        category = "Food",
                                        area = "${destination.name}, ${destination.state}",
                                        offlineOnly = isOfflineOnly,
                                        recordId = food.id,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(150.dp)
                                            .clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp))
                                    )
                                }
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Text(food.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(food.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    if (food.whereToTry.isNotBlank()) {
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Text("Try at: ${food.whereToTry}", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Medium)
                                    }
                                    val foodCoords = food.coordinates ?: destination.coordinates
                                    val foodMarkerId = food.id ?: "food_$foodIdx"
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier
                                            .testTag("btn_view_on_map_$foodMarkerId")
                                            .clickable {
                                                showOnMap(foodMarkerId, foodCoords.lat, foodCoords.lng)
                                            }
                                    ) {
                                        Icon(Icons.Default.Place, contentDescription = null, tint = ForestGreen, modifier = Modifier.size(14.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("View on Map", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, color = ForestGreen)
                                    }
                                }
                            }
                        }
                    }
                }
                3 -> { // Experiences & Guidelines
                    destination.localExperiences.forEach { exp ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 6.dp),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                        ) {
                            Column {
                                val expImg = exp.listImage
                                if (!expImg.isNullOrEmpty()) {
                                    var expLoadFailed by remember(expImg) { mutableStateOf(false) }
                                    if (!expLoadFailed) {
                                        AsyncImage(
                                            model = ImageRequest.Builder(context)
                                                .data(expImg)
                                                .crossfade(true)
                                                .build(),
                                            contentDescription = exp.title,
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(150.dp)
                                                .clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp)),
                                            onError = { expLoadFailed = true }
                                        )
                                    } else {
                                        // Stored URL is broken: look for a verified image instead.
                                        WikiVerifiedImage(
                                            query = exp.title,
                                            category = exp.category,
                                            area = "${destination.name}, ${destination.state}",
                                            offlineOnly = isOfflineOnly,
                                            recordId = exp.id,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(150.dp)
                                                .clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp))
                                        )
                                    }
                                } else {
                                    WikiVerifiedImage(
                                        query = exp.title,
                                        category = exp.category,
                                        area = "${destination.name}, ${destination.state}",
                                        offlineOnly = isOfflineOnly,
                                        recordId = exp.id,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(150.dp)
                                            .clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp))
                                    )
                                }
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(exp.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                                        if (exp.category.isNotBlank()) {
                                            Surface(shape = RoundedCornerShape(6.dp), color = TerracottaPrimary.copy(alpha = 0.15f)) {
                                                Text(exp.category, color = TerracottaPrimary, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                                            }
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(exp.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Spacer(modifier = Modifier.height(8.dp))
                                    if (exp.communityHost.isNotBlank()) {
                                        Text("Host: ${exp.communityHost}", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Medium)
                                        Spacer(modifier = Modifier.height(4.dp))
                                    }
                                    val durationAndCost = listOf(exp.duration, exp.cost).filter { it.isNotBlank() }.joinToString(" • ")
                                    if (durationAndCost.isNotBlank()) {
                                        Text(durationAndCost, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = ForestGreen)
                                    }
                                    val expCoords = exp.coordinates ?: destination.coordinates
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier
                                            .testTag("btn_view_on_map_${exp.id}")
                                            .clickable {
                                                showOnMap(exp.id, expCoords.lat, expCoords.lng)
                                            }
                                    ) {
                                        Icon(Icons.Default.Place, contentDescription = null, tint = ForestGreen, modifier = Modifier.size(14.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("View on Map", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, color = ForestGreen)
                                    }
                                }
                            }
                        }
                    }
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text("Cultural Etiquette", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(8.dp))
                            destination.culturalGuidelines.forEach { guide ->
                                Card(
                                    shape = RoundedCornerShape(12.dp),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                                ) {
                                    Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Default.Eco, contentDescription = null, tint = ForestGreen, modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(guide, style = MaterialTheme.typography.bodySmall)
                                    }
                                }
                            }
                        }
                    }
                }
                4 -> { // Hotels
                    destination.hotels.forEach { hotel ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 6.dp),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(verticalAlignment = Alignment.Top) {
                                    Box(
                                        modifier = Modifier
                                            .size(40.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(Icons.Default.Hotel, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                                    }
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Text(
                                        text = hotel.name,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                                Spacer(modifier = Modifier.height(12.dp))
                                Row(verticalAlignment = Alignment.Top) {
                                    Icon(Icons.Default.Place, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(16.dp).padding(top = 2.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = hotel.address,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Spacer(modifier = Modifier.height(10.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f))
                                            .clickable {
                                                try {
                                                    context.startActivity(
                                                        Intent(Intent.ACTION_DIAL, Uri.parse("tel:${hotel.phone}"))
                                                    )
                                                } catch (e: Exception) { /* no dialer app */ }
                                            }
                                            .padding(vertical = 10.dp),
                                        horizontalArrangement = Arrangement.Center,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(Icons.Default.Call, contentDescription = "Call", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(hotel.phone, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.primary)
                                    }
                                    Row(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(MaterialTheme.colorScheme.secondary.copy(alpha = 0.1f))
                                            .clickable {
                                                try {
                                                    context.startActivity(
                                                        Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:${hotel.email}"))
                                                    )
                                                } catch (e: Exception) { /* no email app */ }
                                            }
                                            .padding(vertical = 10.dp),
                                        horizontalArrangement = Arrangement.Center,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(Icons.Default.Email, contentDescription = "Email", tint = MaterialTheme.colorScheme.onSurface, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Email", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
                                    }
                                }
                            }
                        }
                    }
                    if (destination.hotels.isEmpty()) {
                        Text(
                            text = "No verified hotel listings yet for this destination.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(24.dp)
                        )
                    }
                }
                5 -> { // Emergency
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        fun dial(number: String) {
                            if (number.isBlank()) return
                            try {
                                context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:$number")))
                            } catch (_: Exception) {
                                android.widget.Toast.makeText(context, "Phone dialer unavailable", android.widget.Toast.LENGTH_SHORT).show()
                            }
                        }

                        fun openDirections(lat: Double?, lng: Double?, name: String, address: String) {
                            try {
                                val uri = if (lat != null && lng != null) {
                                    Uri.parse("geo:$lat,$lng?q=$lat,$lng(${Uri.encode(name)})")
                                } else {
                                    Uri.parse("geo:0,0?q=${Uri.encode("$name, $address")}")
                                }
                                context.startActivity(Intent(Intent.ACTION_VIEW, uri))
                            } catch (_: Exception) {
                                android.widget.Toast.makeText(context, "Directions map app unavailable", android.widget.Toast.LENGTH_SHORT).show()
                            }
                        }

                        // Section Header + Refresh
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                Icon(Icons.Default.Security, contentDescription = null, tint = Color(0xFFDC2626), modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Column {
                                    Text(
                                        "RESPONDERS FOR ${destination.name.uppercase()}",
                                        fontFamily = JetBrainsMono,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 10.sp,
                                        letterSpacing = 0.5.sp,
                                        color = Color(0xFFDC2626)
                                    )
                                    Text(
                                        if (isOfflineOnly) "Offline mode — national hotlines available"
                                        else "Nearest verified hospital & police station",
                                        fontSize = 11.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            if (!isOfflineOnly) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(MaterialTheme.colorScheme.surfaceVariant)
                                        .clickable(enabled = !isEmergencyLoading) { emergencyRetryNonce++ },
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (isEmergencyLoading) {
                                        CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp, color = TerracottaPrimary)
                                    } else {
                                        Icon(Icons.Default.Refresh, contentDescription = "Refresh emergency contacts", tint = MaterialTheme.colorScheme.onSurface, modifier = Modifier.size(18.dp))
                                    }
                                }
                            }
                        }

                        val hospital = emergencyFacilities?.hospital
                        val police = emergencyFacilities?.police

                        val hospName = when {
                            hospital != null -> "${hospital.name} (~${hospital.distanceKm} km away)"
                            isEmergencyLoading -> "Looking up the nearest hospital…"
                            isOfflineOnly -> "Offline — dial 108 for ambulance dispatch"
                            emergencyLookupFailed -> "Couldn't load nearby hospitals — dial 108"
                            emergencyFacilities != null -> "No named hospital found nearby — dial 108"
                            else -> "Nearest hospital (${destination.name})"
                        }
                        val hospAddr = when {
                            hospital != null -> hospital.address?.ifBlank { null } ?: "Address not available for this facility"
                            isEmergencyLoading -> "Fetching live address & phone number…"
                            emergencyLookupFailed -> "Check your connection or tap refresh to retry"
                            else -> "Ambulance dispatch is free and works nationwide"
                        }
                        val hospPhone = hospital?.phone?.ifBlank { null } ?: destination.emergencyInfo.hospitalNumber.ifBlank { "108" }

                        val polName = when {
                            police != null -> "${police.name} (~${police.distanceKm} km away)"
                            isEmergencyLoading -> "Looking up the nearest police station…"
                            isOfflineOnly -> "Offline — dial 112 for police dispatch"
                            emergencyLookupFailed -> "Couldn't load nearby police stations — dial 112"
                            emergencyFacilities != null -> "No named police station found nearby — dial 112"
                            else -> "Nearest police station (${destination.name})"
                        }
                        val polAddr = when {
                            police != null -> police.address?.ifBlank { null } ?: "Address not available for this facility"
                            isEmergencyLoading -> "Fetching live address & phone number…"
                            emergencyLookupFailed -> "Check your connection or tap refresh to retry"
                            else -> "National emergency number works nationwide"
                        }
                        val polPhone = police?.phone?.ifBlank { null } ?: destination.emergencyInfo.policeNumber.ifBlank { "112" }

                        DetailEmergencyCard(
                            icon = Icons.Default.LocalHospital,
                            accent = Color(0xFFDC2626),
                            label = "HOSPITAL / EMERGENCY HEALTHCARE",
                            name = hospName,
                            address = hospAddr,
                            contactNumber = hospPhone,
                            onCall = { dial(hospPhone) },
                            onDirections = if (hospital != null) {
                                { openDirections(hospital.lat, hospital.lng, hospital.name, hospital.address ?: "") }
                            } else null
                        )

                        DetailEmergencyCard(
                            icon = Icons.Default.LocalPolice,
                            accent = MaterialTheme.colorScheme.tertiary,
                            label = "POLICE STATION / CONTROL ROOM",
                            name = polName,
                            address = polAddr,
                            contactNumber = polPhone,
                            onCall = { dial(polPhone) },
                            onDirections = if (police != null) {
                                { openDirections(police.lat, police.lng, police.name, police.address ?: "") }
                            } else null
                        )

                        if (emergencyLookupFailed && !isOfflineOnly && !isEmergencyLoading) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Color(0xFFF59E0B).copy(alpha = 0.12f))
                                    .clickable { emergencyRetryNonce++ }
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.Refresh, contentDescription = null, tint = Color(0xFFB45309), modifier = Modifier.size(15.dp))
                                Text(
                                    "  Tap to retry loading nearby hospital & police details",
                                    fontFamily = JetBrainsMono,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color(0xFFB45309)
                                )
                            }
                        }

                        // National Hotline Tiles (same style as SOS page)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            DetailHotlineTile("National SOS", "112", "All Emergency", Modifier.weight(1f)) { dial("112") }
                            DetailHotlineTile("Ambulance", destination.emergencyInfo.ambulanceNumber.ifBlank { "108" }, "24x7 Medical", Modifier.weight(1f)) {
                                dial(destination.emergencyInfo.ambulanceNumber.ifBlank { "108" })
                            }
                            DetailHotlineTile("Tourist Help", destination.emergencyInfo.touristHelpline.ifBlank { "1363" }, "India Tourism", Modifier.weight(1f)) {
                                dial(destination.emergencyInfo.touristHelpline.ifBlank { "1363" })
                            }
                        }
                    }
                }
                        }
                    }
                }
            }
        }

        // Floating Glass Bubbles aligned on the right, cleanly above the floating pill dock
        val isDark = LocalHiddenIndiaIsDark.current
        Column(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(end = 16.dp, bottom = 92.dp),
            horizontalAlignment = Alignment.End,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // High-contrast frosted "Ask AI" bubble
            Row(
                modifier = Modifier
                    .shadow(12.dp, RoundedCornerShape(50), spotColor = GlassBlue.copy(alpha = 0.40f))
                    .glassShape(
                        shape = RoundedCornerShape(50),
                        elevated = true,
                        overrideFill = if (isDark) Color(0xEB0E1222) else Color(0xF5FFFFFF),
                        isDark = isDark
                    )
                    .clickable { onAskAi(destination) }
                    .padding(horizontal = 16.dp, vertical = 10.dp)
                    .testTag("btn_ask_ai_destination"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                Icon(
                    Icons.Default.AutoAwesome,
                    contentDescription = null,
                    tint = if (isDark) Color(0xFFB5C7FF) else GlassBlue,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    "Ask AI",
                    fontFamily = Inter,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            // Electric blue->violet gradient "Plan AI Trip" bubble
            Row(
                modifier = Modifier
                    .shadow(14.dp, RoundedCornerShape(50), spotColor = GlassViolet.copy(alpha = 0.55f))
                    .clip(RoundedCornerShape(50))
                    .background(accentGradientBrush())
                    .border(0.8.dp, Color.White.copy(alpha = 0.30f), RoundedCornerShape(50))
                    .clickable { onPlanTrip(destination) }
                    .padding(horizontal = 18.dp, vertical = 11.dp)
                    .testTag("btn_plan_trip_destination"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                Icon(
                    Icons.Default.Route,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    "Plan AI Trip",
                    fontFamily = Inter,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White
                )
            }
        }
    }
}

@Composable
private fun DetailEmergencyCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    accent: Color,
    label: String,
    name: String,
    address: String,
    contactNumber: String,
    onCall: () -> Unit,
    onDirections: (() -> Unit)? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f), RoundedCornerShape(16.dp))
            .padding(16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(13.dp))
                Text(
                    "  $label",
                    fontFamily = JetBrainsMono,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.5.sp,
                    color = accent
                )
            }
            Text(
                name,
                fontFamily = PlayfairDisplay,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(top = 2.dp)
            )
            Text(
                address,
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 2.dp)
            )
            if (contactNumber.isNotBlank()) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(top = 5.dp)
                ) {
                    Icon(Icons.Default.Call, contentDescription = null, tint = accent, modifier = Modifier.size(12.dp))
                    Text(
                        "  $contactNumber",
                        fontFamily = JetBrainsMono,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = accent
                    )
                }
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            if (onDirections != null) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.15f))
                        .clickable(onClick = onDirections),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Directions, contentDescription = "Directions", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                }
            }
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(accent.copy(alpha = 0.15f))
                    .clickable(onClick = onCall),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.Call, contentDescription = "Call", tint = accent, modifier = Modifier.size(20.dp))
            }
        }
    }
}

@Composable
private fun DetailHotlineTile(
    label: String,
    number: String,
    subtitle: String,
    modifier: Modifier = Modifier,
    onCall: () -> Unit
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f), RoundedCornerShape(16.dp))
            .clickable(onClick = onCall)
            .padding(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            label,
            fontFamily = JetBrainsMono,
            fontSize = 9.sp,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center
        )
        Text(
            number,
            fontFamily = JetBrainsMono,
            fontWeight = FontWeight.Bold,
            fontSize = 16.sp,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.padding(top = 2.dp)
        )
        Text(
            subtitle,
            fontSize = 9.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
        )
    }
}

