package `in`.hiddenindia.app.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.LocationOff
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.NearMe
import androidx.compose.material.icons.filled.OfflinePin
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Remove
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
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.core.content.ContextCompat
import coil.compose.AsyncImage
import coil.request.ImageRequest
import `in`.hiddenindia.app.data.Destination
import `in`.hiddenindia.app.data.FreshLocationProvider
import `in`.hiddenindia.app.data.GeoUtils
import `in`.hiddenindia.app.ui.components.MapMarker
import `in`.hiddenindia.app.ui.components.MapViewer
import `in`.hiddenindia.app.ui.components.MapViewerController
import `in`.hiddenindia.app.ui.components.SmartNetworkImage
import `in`.hiddenindia.app.ui.components.WikiVerifiedImage
import `in`.hiddenindia.app.ui.components.rememberResolvedImages
import `in`.hiddenindia.app.ui.theme.GlassAmber
import `in`.hiddenindia.app.ui.theme.GlassBlue
import `in`.hiddenindia.app.ui.theme.GlassIconCircle
import `in`.hiddenindia.app.ui.theme.GlassSegmentedTabs
import `in`.hiddenindia.app.ui.theme.GlassTeal
import `in`.hiddenindia.app.ui.theme.GlassViolet
import `in`.hiddenindia.app.ui.theme.Gold
import `in`.hiddenindia.app.ui.theme.Inter
import `in`.hiddenindia.app.ui.theme.JetBrainsMono
import `in`.hiddenindia.app.ui.theme.LocalHiddenIndiaIsDark
import `in`.hiddenindia.app.ui.theme.accentGradientBrush
import `in`.hiddenindia.app.ui.theme.glassPanel
import `in`.hiddenindia.app.ui.theme.glassShape
import `in`.hiddenindia.app.ui.viewmodel.MainViewModel
import kotlinx.coroutines.launch

private enum class MapSection(val label: String) {
    ALL("All"),
    PLACES("Places"),
    FOOD("Food"),
    EXPERIENCES("Experiences")
}

/**
 * Full-bleed Midnight AMOLED Glass Map Tab modeled directly after the inspiration design:
 * - Edge-to-edge Leaflet map filling the screen behind floating frosted chrome
 * - Floating top controls: Region Search button + "Nearby | Map" pill toggle + Region/Offline indicator
 * - Compact floating marker filter pills (All, Places, Food, Experiences)
 * - Right-side circular floating GPS & Guide/Location glass buttons
 * - Bottom floating glass destination preview card (thumbnail, name, state/distance, chevron button)
 * - Switching to "Nearby" reveals a sleek AMOLED glass list of every spot, food & experience
 */
@Composable
fun InteractiveMapScreen(
    viewModel: MainViewModel,
    onDestinationSelected: (String) -> Unit,
    modifier: Modifier = Modifier,
    offlineOnly: Boolean = false
) {
    val isDark = LocalHiddenIndiaIsDark.current
    val allDestinations by viewModel.allDestinations.collectAsState()
    val downloadedPackIds by viewModel.downloadedPackIds.collectAsState()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val initialFocus = remember { viewModel.pendingMapFocus.value }
    val pendingMapFocus by viewModel.pendingMapFocus.collectAsState()

    // 0 = Nearby list, 1 = Full-bleed Map (default to Map for instant visual impact!)
    var viewMode by remember { mutableStateOf(1) }
    var selectedDestId by remember { mutableStateOf(initialFocus?.destinationId ?: "MY_LOCATION") }
    var showRegionPicker by remember { mutableStateOf(false) }
    var section by remember {
        mutableStateOf(
            when (initialFocus?.section) {
                "FOOD" -> MapSection.FOOD
                "EXPERIENCES" -> MapSection.EXPERIENCES
                "PLACES" -> MapSection.PLACES
                else -> MapSection.ALL
            }
        )
    }
    var focusTarget by remember { mutableStateOf<Pair<Double, Double>?>(initialFocus?.let { it.lat to it.lng }) }
    var selectedMarkerId by remember { mutableStateOf<String?>(initialFocus?.markerId) }
    var focusNonce by remember { mutableStateOf(0) }
    val mapController = remember { MapViewerController() }

    var userCoords by remember { mutableStateOf<Pair<Double, Double>?>(null) }
    var isLocating by remember { mutableStateOf(false) }
    var locationError by remember { mutableStateOf<String?>(null) }
    var nearest by remember { mutableStateOf<Pair<Destination, Double>?>(null) }

    fun locate() {
        val fineGranted = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
        val coarseGranted = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
        if (!fineGranted && !coarseGranted) {
            locationError = "Location permission needed"
            isLocating = false
            return
        }
        isLocating = true
        locationError = null
        scope.launch {
            try {
                val fix = FreshLocationProvider.getFreshLocation(context, timeoutMs = 8_000L)
                if (fix != null) {
                    userCoords = fix.latitude to fix.longitude
                    if (allDestinations.isNotEmpty()) {
                        nearest = GeoUtils.findNearestDestination(fix.latitude, fix.longitude, allDestinations)
                    }
                } else {
                    locationError = "GPS unavailable — pick a region"
                }
            } catch (e: SecurityException) {
                locationError = "Location permission needed"
            } catch (e: Exception) {
                locationError = "Location error"
            } finally {
                isLocating = false
            }
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { locate() }

    LaunchedEffect(pendingMapFocus) {
        pendingMapFocus?.let { req ->
            selectedDestId = req.destinationId
            section = when (req.section) {
                "FOOD" -> MapSection.FOOD
                "EXPERIENCES" -> MapSection.EXPERIENCES
                "PLACES" -> MapSection.PLACES
                else -> MapSection.ALL
            }
            focusTarget = req.lat to req.lng
            selectedMarkerId = req.markerId
            focusNonce++
            viewMode = 1
            viewModel.pendingMapFocus.value = null
        }
    }

    LaunchedEffect(Unit) {
        if (initialFocus == null && selectedDestId == "MY_LOCATION") {
            permissionLauncher.launch(arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION))
        }
    }

    val isMyLocation = selectedDestId == "MY_LOCATION"
    val currentDest: Destination? = if (isMyLocation) {
        if (userCoords != null) nearest?.first else allDestinations.firstOrNull()
    } else {
        allDestinations.find { it.id == selectedDestId } ?: allDestinations.firstOrNull()
    }

    val resolvedImages = rememberResolvedImages(currentDest, offlineOnly)
    val resolvedSnapshot = resolvedImages.toMap()
    val areaLabel = currentDest?.let { "${it.name}, ${it.state}" }

    val markers = remember(currentDest, section, resolvedSnapshot) {
        val list = mutableListOf<MapMarker>()
        currentDest?.let { dest ->
            list.add(
                MapMarker(
                    id = dest.id,
                    lat = dest.coordinates.lat,
                    lng = dest.coordinates.lng,
                    name = dest.name,
                    kind = "center",
                    isCenter = true,
                    image = dest.coverImage.ifBlank { null },
                    description = dest.description.ifBlank { dest.tagline }.ifBlank { null },
                    category = "${dest.state} • Center",
                    insiderTip = dest.tagline.ifBlank { null },
                    bestTimeOfDay = dest.bestTimeToVisit.ifBlank { null },
                    estimatedCost = dest.estimatedBudgetPerDay.ifBlank { null }
                )
            )
            val addPlaces = {
                dest.places.forEach { p ->
                    p.coordinates?.let {
                        list.add(
                            MapMarker(
                                id = p.id, lat = it.lat, lng = it.lng, name = p.name,
                                kind = if (p.isSecretGem) "gem" else "place",
                                image = p.listImage.ifBlank { resolvedSnapshot[p.id] ?: "" }.ifBlank { null },
                                description = p.description.ifBlank { p.insiderTip }.ifBlank { dest.tagline }.ifBlank { null },
                                category = p.category,
                                insiderTip = p.insiderTip.ifBlank { null },
                                bestTimeOfDay = p.bestTimeOfDay.ifBlank { null },
                                estimatedCost = p.estimatedCost.ifBlank { null }
                            )
                        )
                    }
                }
            }
            val addFoods = {
                dest.localFoods.forEachIndexed { i, f ->
                    val c = f.coordinates ?: dest.coordinates
                    list.add(
                        MapMarker(
                            id = f.id ?: "food_$i", lat = c.lat, lng = c.lng, name = f.name, kind = "food",
                            image = (f.listImage?.ifBlank { null } ?: resolvedSnapshot[f.id ?: "food_$i"]),
                            description = f.description.ifBlank { f.whereToTry?.let { "Famous culinary specialty. Best enjoyed at $it." } ?: "Traditional regional delicacy in ${dest.name}." },
                            category = null,
                            insiderTip = f.whereToTry.ifBlank { null }?.let { "Try it at: $it" },
                            estimatedCost = null
                        )
                    )
                }
            }
            val addExperiences = {
                dest.localExperiences.forEach { e ->
                    val c = e.coordinates ?: dest.coordinates
                    list.add(
                        MapMarker(
                            id = e.id, lat = c.lat, lng = c.lng, name = e.title, kind = "experience",
                            image = (e.listImage?.ifBlank { null } ?: resolvedSnapshot[e.id]),
                            description = e.description.ifBlank { "Authentic cultural experience in ${dest.name}." },
                            category = e.category.ifBlank { "Cultural Experience" },
                            insiderTip = e.communityHost.ifBlank { null }?.let { "Hosted by: $it" },
                            bestTimeOfDay = e.duration.ifBlank { null },
                            estimatedCost = e.cost.ifBlank { null }
                        )
                    )
                }
            }
            when (section) {
                MapSection.ALL -> {
                    addPlaces()
                    addFoods()
                    addExperiences()
                }
                MapSection.PLACES -> addPlaces()
                MapSection.FOOD -> addFoods()
                MapSection.EXPERIENCES -> addExperiences()
            }
        }
        list
    }

    val previewMarker = remember(markers, selectedMarkerId) {
        markers.find { it.id == selectedMarkerId } ?: markers.firstOrNull()
    }

    val isDestDownloaded = currentDest != null && downloadedPackIds.contains(currentDest.id)

    Box(modifier = modifier.fillMaxSize()) {
        if (viewMode == 1) {
            // ================= FULL-BLEED MAP MODE =================
            MapViewer(
                markers = markers,
                userLocation = if (isMyLocation) userCoords else null,
                onMarkerClick = { markerId ->
                    val normalized = markerId.ifBlank { null }
                    // Drop any earlier "focus here" request so it can't pull the map away
                    if (focusTarget != null) {
                        focusTarget = null
                    }
                    if (selectedMarkerId != normalized) {
                        selectedMarkerId = normalized
                    }
                },
                height = 600.dp,
                shape = RoundedCornerShape(0.dp),
                focusTarget = focusTarget,
                selectedMarkerId = selectedMarkerId,
                focusNonce = focusNonce,
                offlineOnly = offlineOnly,
                fillParent = true,
                showZoomControls = false,
                controller = mapController
            )

            // Subtle top atmospheric vignette so floating glass pills pop cleanly over map tiles
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(148.dp)
                    .align(Alignment.TopCenter)
                    .background(
                        Brush.verticalGradient(
                            0f to if (isDark) Color(0xCC000000) else Color(0xB8F0F4FE),
                            0.65f to if (isDark) Color(0x66000000) else Color(0x55F0F4FE),
                            1f to Color.Transparent
                        )
                    )
            )

            // Bottom floating black translucent glass Destination Preview Card (exact concentric radii)
            currentDest?.let { dest ->
                val activeMarker = previewMarker
                val titleText = activeMarker?.name?.takeIf { it.isNotBlank() } ?: dest.name
                val subtitleText = when {
                    isMyLocation && nearest?.first?.id == dest.id ->
                        "~${nearest!!.second.toInt()} km • ${dest.state}"
                    activeMarker != null && !activeMarker.isCenter && !activeMarker.category.isNullOrBlank() ->
                        "${activeMarker.category} • ${dest.name}"
                    else -> "${dest.state} • ${dest.category}"
                }
                val isCenterPreview = activeMarker == null || activeMarker.isCenter
                val cardShape = RoundedCornerShape(28.dp)
                val thumbShape = RoundedCornerShape(16.dp)
                val arrowShape = RoundedCornerShape(16.dp)

                Column(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .windowInsetsPadding(WindowInsets.navigationBars)
                        .padding(start = 14.dp, end = 14.dp, top = 12.dp, bottom = 94.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (offlineOnly) {
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(if (isDestDownloaded) Color(0xD906281F) else Color(0xD92B1B05))
                                .border(0.8.dp, if (isDestDownloaded) GlassTeal.copy(alpha = 0.6f) else GlassAmber.copy(alpha = 0.6f), RoundedCornerShape(50))
                                .padding(horizontal = 12.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                if (isDestDownloaded) Icons.Filled.OfflinePin else Icons.Filled.LocationOff,
                                contentDescription = null,
                                tint = if (isDestDownloaded) GlassTeal else GlassAmber,
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                if (isDestDownloaded) "Cached Offline Tiles Ready" else "Download Pack for Offline Tiles",
                                fontFamily = Inter,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium,
                                color = Color.White
                            )
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .shadow(18.dp, cardShape, spotColor = Color(0xAA000000))
                            .clip(cardShape)
                            .background(Color(0xE0000000))
                            .border(
                                1.dp,
                                Brush.verticalGradient(
                                    listOf(Color.White.copy(alpha = 0.24f), Color.White.copy(alpha = 0.08f))
                                ),
                                cardShape
                            )
                            .clickable { onDestinationSelected(dest.id) }
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(68.dp)
                                .clip(thumbShape)
                                .border(0.6.dp, Color.White.copy(alpha = 0.14f), thumbShape)
                        ) {
                            if (isCenterPreview) {
                                // Instant 0ms local bundled WebP cover thumbnail!
                                `in`.hiddenindia.app.ui.components.DestinationPickerThumbnail(
                                    destinationId = dest.id,
                                    fallbackUrl = dest.listImage,
                                    contentDescription = titleText,
                                    modifier = Modifier.fillMaxSize()
                                )
                            } else {
                                SmartNetworkImage(
                                    url = activeMarker?.image ?: dest.listImage,
                                    fallbackUrl = dest.listImage.takeIf { it.isNotBlank() },
                                    query = titleText,
                                    category = dest.category,
                                    compactPlaceholder = true,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = titleText,
                                fontFamily = Inter,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.5.sp,
                                lineHeight = 19.sp,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = subtitleText,
                                fontFamily = Inter,
                                fontSize = 12.sp,
                                lineHeight = 16.sp,
                                color = Color(0xFFD0D5E6),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Place,
                                    contentDescription = null,
                                    tint = Color(0xFF93B8FF),
                                    modifier = Modifier.size(12.dp)
                                )
                                Text(
                                    text = "${dest.places.size} places • ${dest.localFoods.size} food",
                                    fontFamily = JetBrainsMono,
                                    fontSize = 10.sp,
                                    lineHeight = 14.sp,
                                    color = Color(0xFF9FB5FF),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        Spacer(Modifier.width(12.dp))
                        Box(
                            modifier = Modifier
                                .size(width = 48.dp, height = 68.dp)
                                .clip(arrowShape)
                                .background(accentGradientBrush())
                                .border(0.8.dp, Color.White.copy(alpha = 0.28f), arrowShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Filled.ChevronRight, contentDescription = "Open guide", tint = Color.White, modifier = Modifier.size(22.dp))
                        }
                    }
                }
            }
        } else {
            // ================= NEARBY LIST MODE =================
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.statusBars),
                contentPadding = PaddingValues(top = 116.dp, bottom = 116.dp, start = 16.dp, end = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                currentDest?.let { dest ->
                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    dest.name,
                                    fontFamily = Inter,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 20.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    "${dest.state} • ${markers.size - 1} spots around here",
                                    fontFamily = Inter,
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .background(accentGradientBrush())
                                    .clickable { onDestinationSelected(dest.id) }
                                    .padding(horizontal = 13.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text("Full Guide", fontFamily = Inter, fontWeight = FontWeight.SemiBold, fontSize = 11.sp, color = Color.White)
                                Icon(Icons.Filled.ArrowForward, contentDescription = null, tint = Color.White, modifier = Modifier.size(13.dp))
                            }
                        }
                    }

                    val showPlaces = section == MapSection.ALL || section == MapSection.PLACES
                    val showFoods = section == MapSection.ALL || section == MapSection.FOOD
                    val showExp = section == MapSection.ALL || section == MapSection.EXPERIENCES

                    if (showPlaces) {
                        items(dest.places, key = { "nb_p_${it.id}" }) { p ->
                            NearbySpotCard(
                                area = areaLabel,
                                name = p.name,
                                subtitle = p.description,
                                badge = if (p.isSecretGem) "Gem" else p.category,
                                accent = GlassBlue,
                                imageUrl = p.listImage,
                                recordId = p.id,
                                isDark = isDark,
                                onClick = {
                                    p.coordinates?.let { c ->
                                        focusTarget = c.lat to c.lng
                                        selectedMarkerId = p.id
                                        focusNonce++
                                        viewMode = 1
                                    }
                                }
                            )
                        }
                    }
                    if (showFoods) {
                        itemsIndexed(dest.localFoods, key = { i, f -> "nb_f_${f.id ?: f.name}_$i" }) { i, f ->
                            NearbySpotCard(
                                area = areaLabel,
                                name = f.name,
                                subtitle = f.description,
                                badge = "Local Food",
                                accent = GlassAmber,
                                imageUrl = f.listImage,
                                recordId = f.id,
                                isDark = isDark,
                                onClick = {
                                    val c = f.coordinates ?: dest.coordinates
                                    focusTarget = c.lat to c.lng
                                    selectedMarkerId = f.id ?: "food_$i"
                                    focusNonce++
                                    viewMode = 1
                                }
                            )
                        }
                    }
                    if (showExp) {
                        items(dest.localExperiences, key = { "nb_e_${it.id}" }) { e ->
                            NearbySpotCard(
                                area = areaLabel,
                                name = e.title,
                                subtitle = e.description,
                                badge = e.category.ifBlank { "Experience" },
                                accent = GlassViolet,
                                imageUrl = e.listImage,
                                recordId = e.id,
                                isDark = isDark,
                                onClick = {
                                    val c = e.coordinates ?: dest.coordinates
                                    focusTarget = c.lat to c.lng
                                    selectedMarkerId = e.id
                                    focusNonce++
                                    viewMode = 1
                                }
                            )
                        }
                    }
                }
            }
        }

        // ================= FLOATING TOP GLASS HEADER (Always visible on both Nearby & Map) =================
        Column(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .then(
                    if (viewMode == 0) Modifier.background(
                        Brush.verticalGradient(
                            0.0f to if (isDark) Color(0xF5000000) else Color(0xF5EDF1FC),
                            0.78f to if (isDark) Color(0xE0000000) else Color(0xE0EDF1FC),
                            1.0f to Color.Transparent
                        )
                    ) else Modifier
                )
                .windowInsetsPadding(WindowInsets.statusBars)
                .padding(top = 10.dp, bottom = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (viewMode == 1) {
                    GlassIconCircle(
                        icon = Icons.Filled.Add,
                        contentDescription = "Zoom in",
                        onClick = { mapController.zoomBy(1) },
                        size = 42.dp,
                        iconSize = 20.dp,
                        tint = Color.White,
                        overrideFill = Color(0xD90A0E1E),
                        isDark = true
                    )
                } else {
                    Spacer(modifier = Modifier.size(42.dp))
                }

                // Centered "Nearby | Map" floating pill switcher
                GlassSegmentedTabs(
                    tabs = listOf("Nearby", "Map"),
                    selectedIndex = viewMode,
                    onSelect = { mode ->
                        viewMode = mode
                        if (mode == 1) {
                            selectedMarkerId = null
                            focusTarget = null
                        }
                    },
                    modifier = Modifier.width(196.dp),
                    isDark = true
                )

                if (viewMode == 1) {
                    GlassIconCircle(
                        icon = Icons.Filled.Remove,
                        contentDescription = "Zoom out",
                        onClick = { mapController.zoomBy(-1) },
                        size = 42.dp,
                        iconSize = 20.dp,
                        tint = Color.White,
                        overrideFill = Color(0xD90A0E1E),
                        isDark = true
                    )
                } else {
                    Spacer(modifier = Modifier.size(42.dp))
                }
            }

            // Compact floating filter pill strip (All, Places, Food, Experiences) + Region pill
            LazyRow(
                contentPadding = PaddingValues(horizontal = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(7.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                item {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(Color(0xD90A0E1E))
                            .border(0.8.dp, Color.White.copy(alpha = 0.22f), RoundedCornerShape(50))
                            .clickable { showRegionPicker = true }
                            .padding(horizontal = 11.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        if (isLocating) {
                            CircularProgressIndicator(modifier = Modifier.size(11.dp), strokeWidth = 1.6.dp, color = GlassTeal)
                        } else {
                            Icon(Icons.Filled.LocationOn, contentDescription = null, tint = GlassTeal, modifier = Modifier.size(12.dp))
                        }
                        Text(
                            text = if (isMyLocation && locationError != null) "Select region" else (currentDest?.name ?: "India"),
                            fontFamily = Inter,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 11.sp,
                            color = Color.White,
                            maxLines = 1
                        )
                    }
                }
                items(MapSection.entries) { tab ->
                    val active = section == tab
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .then(
                                if (active) Modifier
                                    .background(accentGradientBrush())
                                    .border(0.8.dp, Color.White.copy(alpha = 0.28f), RoundedCornerShape(50))
                                else Modifier
                                    .background(Color(0xCC0A0E1E))
                                    .border(0.8.dp, Color.White.copy(alpha = 0.16f), RoundedCornerShape(50))
                            )
                            .clickable {
                                section = tab
                                // Always reset selected pin/popup when switching filter options
                                selectedMarkerId = null
                                focusTarget = null
                            }
                            .padding(horizontal = 13.dp, vertical = 6.dp)
                    ) {
                        Text(
                            tab.label,
                            fontFamily = Inter,
                            fontSize = 11.sp,
                            fontWeight = if (active) FontWeight.SemiBold else FontWeight.Medium,
                            color = if (active) Color.White else Color(0xFFC6CFF0)
                        )
                    }
                }
            }
        }
    }

    if (showRegionPicker) {
        MapRegionPickerDialog(
            destinations = allDestinations,
            selectedDestId = selectedDestId,
            isDark = isDark,
            onSelectMyLocation = {
                selectedDestId = "MY_LOCATION"
                selectedMarkerId = null
                focusTarget = null
                showRegionPicker = false
                locate()
            },
            onSelectDestination = { dest ->
                selectedDestId = dest.id
                // Do NOT auto-select or auto-popup a pin when switching region — user clicks a pin
                selectedMarkerId = null
                focusTarget = null
                showRegionPicker = false
            },
            onDismiss = { showRegionPicker = false }
        )
    }
}

@Composable
private fun NearbySpotCard(
    area: String?,
    name: String,
    subtitle: String,
    badge: String,
    accent: Color,
    imageUrl: String?,
    recordId: String?,
    isDark: Boolean,
    onClick: () -> Unit
) {
    val context = LocalContext.current
    val thumbShape = RoundedCornerShape(14.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .glassPanel(cornerRadius = 24.dp, isDark = isDark)
            .clickable(onClick = onClick)
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(76.dp)
                .clip(thumbShape)
                .border(0.6.dp, Color.White.copy(alpha = if (isDark) 0.14f else 0.28f), thumbShape)
        ) {
            if (!imageUrl.isNullOrEmpty()) {
                var loadFailed by remember(imageUrl) { mutableStateOf(false) }
                if (!loadFailed) {
                    AsyncImage(
                        model = ImageRequest.Builder(context)
                            .data(imageUrl)
                            .size(240, 240)
                            .precision(coil.size.Precision.INEXACT)
                            .allowHardware(true)
                            .crossfade(100)
                            .build(),
                        contentDescription = name,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                        onError = { loadFailed = true }
                    )
                } else {
                    WikiVerifiedImage(query = name, category = badge, area = area, recordId = recordId, compactPlaceholder = true, modifier = Modifier.fillMaxSize())
                }
            } else {
                WikiVerifiedImage(query = name, category = badge, area = area, recordId = recordId, compactPlaceholder = true, modifier = Modifier.fillMaxSize())
            }
        }
        Spacer(Modifier.width(12.dp))
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = badge.uppercase(),
                fontFamily = JetBrainsMono,
                fontWeight = FontWeight.Bold,
                fontSize = 9.sp,
                lineHeight = 12.sp,
                letterSpacing = 0.7.sp,
                color = accent,
                maxLines = 1
            )
            Text(
                text = name,
                fontFamily = Inter,
                fontWeight = FontWeight.SemiBold,
                fontSize = 15.sp,
                lineHeight = 19.sp,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = subtitle,
                fontFamily = Inter,
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                lineHeight = 15.5.sp
            )
        }
        Spacer(Modifier.width(8.dp))
        Icon(Icons.Filled.ChevronRight, contentDescription = "View on map", tint = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun MapRegionPickerDialog(
    destinations: List<Destination>,
    selectedDestId: String,
    isDark: Boolean,
    onSelectMyLocation: () -> Unit,
    onSelectDestination: (Destination) -> Unit,
    onDismiss: () -> Unit
) {
    var query by remember { mutableStateOf("") }
    val filtered = remember(destinations, query) {
        val q = query.trim()
        if (q.isEmpty()) destinations
        else destinations.filter { it.name.contains(q, true) || it.state.contains(q, true) }
    }

    Dialog(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 480.dp)
                .glassPanel(cornerRadius = 24.dp, elevated = true, isDark = isDark)
                .padding(18.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Explore Region", fontFamily = Inter, fontWeight = FontWeight.Bold, fontSize = 17.sp, color = MaterialTheme.colorScheme.onSurface)
                Box(
                    modifier = Modifier.size(32.dp).glassShape(shape = CircleShape, isDark = isDark).clickable(onClick = onDismiss),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Filled.Close, contentDescription = "Close", tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(16.dp))
                }
            }
            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth().height(42.dp).glassShape(shape = RoundedCornerShape(50), isDark = isDark).padding(horizontal = 12.dp),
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
                        if (query.isEmpty()) Text("Search destination or state...", fontFamily = Inter, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f))
                        inner()
                    }
                )
            }
            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(if (selectedDestId == "MY_LOCATION") GlassTeal.copy(alpha = 0.18f) else Color.Transparent)
                    .clickable(onClick = onSelectMyLocation)
                    .padding(horizontal = 12.dp, vertical = 11.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Filled.MyLocation, contentDescription = null, tint = GlassTeal, modifier = Modifier.size(17.dp))
                Text("Use My Current GPS Location", fontFamily = Inter, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurface)
            }
            Spacer(Modifier.height(4.dp))
            LazyColumn(modifier = Modifier.fillMaxWidth().weight(1f, fill = false)) {
                items(filtered, key = { "mp_${it.id}" }) { dest ->
                    val active = dest.id == selectedDestId
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (active) MaterialTheme.colorScheme.primary.copy(alpha = 0.18f) else Color.Transparent)
                            .clickable { onSelectDestination(dest) }
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(dest.name, fontFamily = Inter, fontWeight = if (active) FontWeight.SemiBold else FontWeight.Medium, fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurface)
                            Text(dest.state, fontFamily = Inter, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        if (active) Icon(Icons.Filled.Check, contentDescription = null, tint = MaterialTheme.colorScheme.tertiary, modifier = Modifier.size(16.dp))
                    }
                }
            }
        }
    }
}
