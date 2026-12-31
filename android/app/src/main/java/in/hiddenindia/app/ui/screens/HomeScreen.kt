package `in`.hiddenindia.app.ui.screens

import android.widget.Toast
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BeachAccess
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Emergency
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Forest
import androidx.compose.material.icons.filled.Hiking
import androidx.compose.material.icons.filled.Landscape
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Palette
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.imageLoader
import coil.request.ImageRequest
import coil.size.Precision
import `in`.hiddenindia.app.ui.components.AvatarSize
import `in`.hiddenindia.app.ui.components.DestinationCard
import `in`.hiddenindia.app.ui.components.SmartNetworkImage
import `in`.hiddenindia.app.ui.components.UserAvatar
import `in`.hiddenindia.app.ui.theme.GlassAmber
import `in`.hiddenindia.app.ui.theme.GlassBlue
import `in`.hiddenindia.app.ui.theme.GlassCategoryTile
import `in`.hiddenindia.app.ui.theme.GlassGradientButton
import `in`.hiddenindia.app.ui.theme.GlassIconCircle
import `in`.hiddenindia.app.ui.theme.GlassSky
import `in`.hiddenindia.app.ui.theme.GlassTeal
import `in`.hiddenindia.app.ui.theme.GlassViolet
import `in`.hiddenindia.app.ui.theme.Gold
import `in`.hiddenindia.app.ui.theme.Inter
import `in`.hiddenindia.app.ui.theme.JetBrainsMono
import `in`.hiddenindia.app.ui.theme.LocalHiddenIndiaIsDark
import `in`.hiddenindia.app.ui.theme.PlayfairDisplay
import `in`.hiddenindia.app.ui.theme.RubberEaseOut
import `in`.hiddenindia.app.ui.theme.SosCrimson
import `in`.hiddenindia.app.ui.theme.ThemeController
import `in`.hiddenindia.app.ui.theme.accentDiagonalBrush
import `in`.hiddenindia.app.ui.theme.accentGradientBrush
import `in`.hiddenindia.app.ui.theme.glassBorderBrush
import `in`.hiddenindia.app.ui.theme.glassPanel
import `in`.hiddenindia.app.ui.theme.glassShape
import `in`.hiddenindia.app.ui.viewmodel.AuthViewModel
import `in`.hiddenindia.app.ui.viewmodel.MainViewModel

private val HomePillShape = RoundedCornerShape(50)
private val FeaturedCardShape = RoundedCornerShape(24.dp)
private val PopularCardShape = RoundedCornerShape(18.dp)
private val FeaturedScrimBrush = Brush.verticalGradient(
    0f to Color(0x33090D1F),
    0.45f to Color.Transparent,
    1f to Color(0xE6090D1F)
)
private val PopularScrimBrush = Brush.verticalGradient(
    0.35f to Color.Transparent,
    1f to Color(0xE0090D1F)
)
private val GreetingShimmerBrush = Brush.linearGradient(
    colors = listOf(
        GlassBlue,
        Color(0xFF60A5FA),
        Color(0xFFA5B4FC),
        Color(0xFF8156FF),
        GlassBlue
    ),
    start = Offset(0f, 0f),
    end = Offset(210f, 0f),
    tileMode = TileMode.Mirror
)

private val RobotVisorColor = Color(0xFF0E1326)
private val RobotEyeGlow = Color(0xFF7CE8FF)
private val RobotAntennaGlow = Color(0xFFB8F3FF)
private val RobotMutedWhite = Color(0xFFDDE7FF)

/**
 * Midnight Glass Home Screen modeled directly after the reference mockup:
 * Greeting header + Avatar + SOS/Theme circles, frosted Search pill, Featured Hero
 * carousel with gold badge & dots, 4-tile Category icon grid, Popular Destinations
 * strip, and full filterable DestinationCard feed.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    viewModel: MainViewModel,
    authViewModel: AuthViewModel,
    themeController: ThemeController,
    onDestinationClick: (String) -> Unit,
    onOpenAiPlanner: () -> Unit,
    onOpenAiChat: () -> Unit,
    onOpenSos: () -> Unit,
    onOpenTranslator: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isDark = LocalHiddenIndiaIsDark.current
    val allDestinations by viewModel.allDestinations.collectAsState()
    val favoriteIds by authViewModel.favoriteIds.collectAsState()
    val pendingFavoriteIds by authViewModel.pendingFavoriteIds.collectAsState()
    val downloadedPackIds by viewModel.downloadedPackIds.collectAsState()
    val downloadingPackIds by viewModel.downloadingPackIds.collectAsState()
    val currentUser by authViewModel.currentUser.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val context = LocalContext.current

    var searchQuery by rememberSaveable { mutableStateOf("") }
    var selectedCategory by rememberSaveable { mutableStateOf("All") }
    var selectedState by rememberSaveable { mutableStateOf("All") }
    var offlineOnly by rememberSaveable { mutableStateOf(false) }
    var filterSheetOpen by remember { mutableStateOf(false) }
    var reopenFilterSheet by remember { mutableStateOf(false) }
    var visibleLimit by remember { mutableStateOf(12) }
    var stateMenuExpanded by remember { mutableStateOf(false) }

    LaunchedEffect(searchQuery, selectedCategory, selectedState, offlineOnly) {
        visibleLimit = 12
    }

    val firstName = remember(currentUser?.name) {
        currentUser?.name?.trim()?.substringBefore(" ")?.takeIf { it.isNotBlank() } ?: "Traveler"
    }

    val spotlightIds = remember {
        listOf("loc_0011", "loc_0117", "loc_0166", "loc_0047", "loc_0033")
    }
    val featuredList = remember(allDestinations) {
        val picked = spotlightIds.mapNotNull { id -> allDestinations.find { it.id == id } }
        if (picked.size >= 3) picked else allDestinations.take(5)
    }
    val popularList = remember(allDestinations) {
        allDestinations.drop(5).take(8).ifEmpty { allDestinations.take(6) }
    }

    val states = remember(allDestinations) {
        listOf("All") + allDestinations.map { it.state }.filter { it.isNotBlank() }.distinct().sorted()
    }
    val stateCounts = remember(allDestinations) {
        val counts = mutableMapOf<String, Int>()
        allDestinations.forEach { d ->
            if (d.state.isNotBlank()) counts[d.state] = (counts[d.state] ?: 0) + 1
        }
        counts["All"] = allDestinations.size
        counts
    }

    val filteredDestinations = remember(allDestinations, searchQuery, selectedCategory, selectedState, offlineOnly, downloadedPackIds) {
        val query = searchQuery.trim()
        allDestinations.filter { d ->
            val matchesCategory = selectedCategory == "All" ||
                d.category.equals(selectedCategory, ignoreCase = true) ||
                d.secondaryCategories.any { it.equals(selectedCategory, ignoreCase = true) }
            val matchesState = selectedState == "All" || d.state.equals(selectedState, ignoreCase = true)
            val matchesQuery = query.isEmpty() ||
                d.name.contains(query, ignoreCase = true) ||
                d.state.contains(query, ignoreCase = true) ||
                d.places.any { it.name.contains(query, ignoreCase = true) }
            matchesCategory && matchesState && matchesQuery &&
                (!offlineOnly || d.id in downloadedPackIds)
        }
    }
    val categories = remember(allDestinations) {
        listOf("All") + allDestinations.map { it.category }.filter { it.isNotBlank() }.distinct().sorted()
    }
    val activeFilters = remember(selectedCategory, selectedState, offlineOnly) {
        buildList<Pair<String, () -> Unit>> {
            if (selectedCategory != "All") add(selectedCategory to { selectedCategory = "All" })
            if (selectedState != "All") add(selectedState to { selectedState = "All" })
            if (offlineOnly) add("Saved offline" to { offlineOnly = false })
        }
    }
    val isFiltering = searchQuery.isNotBlank() || activeFilters.isNotEmpty()
    val resetAll = remember {
        {
            searchQuery = ""
            selectedCategory = "All"
            selectedState = "All"
            offlineOnly = false
        }
    }
    val displayedDestinations = remember(filteredDestinations, visibleLimit) {
        filteredDestinations.take(visibleLimit)
    }
    val hasMore = filteredDestinations.size > visibleLimit

    // Proactively prefetch top visible destination thumbnails without competing with first-frame scroll
    val prefetchUrls = remember(featuredList, popularList, displayedDestinations) {
        (featuredList.take(3).map { it.listImage.ifBlank { it.coverImage } } +
            popularList.take(4).map { it.listImage.ifBlank { it.coverImage } } +
            displayedDestinations.take(7).map { it.listImage.ifBlank { it.coverImage } })
            .filter { it.startsWith("http") }
            .distinct()
            .take(14)
    }
    LaunchedEffect(prefetchUrls) {
        val loader = context.imageLoader
        prefetchUrls.forEach { url ->
            loader.enqueue(
                ImageRequest.Builder(context)
                    .data(url)
                    .size(560, 420)
                    .precision(Precision.INEXACT)
                    .allowHardware(true)
                    .build()
            )
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.statusBars),
        contentPadding = PaddingValues(bottom = 168.dp)
    ) {
        // 1. Greeting Header (isolated composable so shimmer never recomposes the LazyColumn!)
        item(key = "header", contentType = "header") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 18.dp, end = 18.dp, top = 14.dp, bottom = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                AnimatedGradientGreeting(
                    firstName = firstName,
                    modifier = Modifier.weight(1f)
                )

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    GlassIconCircle(
                        icon = if (themeController.isDark) Icons.Filled.LightMode else Icons.Filled.DarkMode,
                        contentDescription = "Toggle theme",
                        onClick = { themeController.toggle() },
                        size = 38.dp,
                        iconSize = 18.dp,
                        tint = if (themeController.isDark) Gold else GlassBlue,
                        isDark = isDark
                    )
                    GlassIconCircle(
                        icon = Icons.Filled.Emergency,
                        contentDescription = "Emergency SOS",
                        onClick = onOpenSos,
                        size = 38.dp,
                        iconSize = 18.dp,
                        tint = Color.White,
                        overrideFill = SosCrimson.copy(alpha = 0.85f),
                        isDark = isDark
                    )
                    GlassIconCircle(
                        icon = Icons.Filled.Translate,
                        contentDescription = "Translator",
                        onClick = onOpenTranslator,
                        size = 38.dp,
                        iconSize = 18.dp,
                        tint = MaterialTheme.colorScheme.tertiary,
                        isDark = isDark
                    )
                }
            }
        }

        // 2. Frosted Search Pill
        item(key = "search_bar", contentType = "search_bar") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp)
                    .height(50.dp)
                    .glassShape(shape = HomePillShape, elevated = false, isDark = isDark)
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(modifier = Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Filled.Search,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.tertiary,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.width(10.dp))
                    val searchTextStyle = TextStyle(
                        fontFamily = Inter,
                        fontSize = 14.sp,
                        lineHeight = 20.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    BasicTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        singleLine = true,
                        textStyle = searchTextStyle,
                        cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                        modifier = Modifier.weight(1f),
                        decorationBox = { innerTextField ->
                            Box(contentAlignment = Alignment.CenterStart) {
                                if (searchQuery.isEmpty()) {
                                    Text(
                                        text = "Search destinations...",
                                        style = searchTextStyle.copy(
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        ),
                                        maxLines = 1
                                    )
                                }
                                innerTextField()
                            }
                        }
                    )
                }
                if (searchQuery.isNotEmpty()) {
                    Icon(
                        androidx.compose.material.icons.Icons.Filled.Close,
                        contentDescription = "Clear search",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier
                            .padding(end = 10.dp)
                            .size(20.dp)
                            .clickable { searchQuery = "" }
                    )
                }
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary.copy(alpha = if (activeFilters.isEmpty()) 0.16f else 0.40f))
                        .clickable { filterSheetOpen = true },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Filled.Tune,
                        contentDescription = "Filters",
                        tint = MaterialTheme.colorScheme.tertiary,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
            Box(modifier = Modifier.animateContentSize()) {
                if (activeFilters.isNotEmpty()) ActiveFilterChips(activeFilters)
            }
        }

        // 3. Featured Hero Carousel
        if (!isFiltering && featuredList.isNotEmpty()) {
            item(key = "featured_carousel", contentType = "featured_carousel") {
                val pagerState = rememberPagerState(pageCount = { featuredList.size })
                Column(modifier = Modifier.padding(top = 18.dp)) {
                    HorizontalPager(
                        state = pagerState,
                        contentPadding = PaddingValues(horizontal = 18.dp),
                        pageSpacing = 12.dp,
                        key = { featuredList[it].id },
                        modifier = Modifier.fillMaxWidth()
                    ) { page ->
                        val dest = featuredList[page]
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(216.dp)
                                .graphicsLayer {
                                    // Read pager offset only in the layer phase so swiping never recomposes pages
                                    val pageOffset = kotlin.math.abs(
                                        (pagerState.currentPage - page) + pagerState.currentPageOffsetFraction
                                    ).coerceIn(0f, 1f)
                                    val cardScale = 1f - (0.06f * pageOffset)
                                    scaleX = cardScale
                                    scaleY = cardScale
                                    alpha = 1f - (0.24f * pageOffset)
                                }
                                .clip(FeaturedCardShape)
                                .border(1.dp, Color.White.copy(alpha = 0.20f), FeaturedCardShape)
                                .clickable { onDestinationClick(dest.id) }
                        ) {
                            SmartNetworkImage(
                                url = dest.listImage.ifBlank { dest.coverImage },
                                fallbackUrl = dest.coverImage.takeIf { it.isNotBlank() && it != dest.listImage },
                                query = dest.name,
                                category = dest.category.ifBlank { "Destination" },
                                highRes = true,
                                placeholderAlignment = Alignment.TopCenter,
                                placeholderTopPadding = 44.dp,
                                modifier = Modifier.fillMaxSize()
                            )
                            Spacer(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(FeaturedScrimBrush)
                            )

                            // Gold Star "Featured" glass badge
                            Row(
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(14.dp)
                                    .clip(HomePillShape)
                                    .background(Color(0xB30E142C))
                                    .border(0.8.dp, Color.White.copy(alpha = 0.25f), HomePillShape)
                                    .padding(horizontal = 12.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Icon(Icons.Filled.Star, contentDescription = null, tint = Gold, modifier = Modifier.size(13.dp))
                                Text("Featured", fontFamily = Inter, fontWeight = FontWeight.SemiBold, fontSize = 11.sp, color = Color.White)
                            }

                            // Bottom overlay title + arrow button
                            Row(
                                modifier = Modifier
                                    .align(Alignment.BottomStart)
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.Bottom
                            ) {
                                Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                                    Text(
                                        text = dest.name,
                                        fontFamily = PlayfairDisplay,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 23.sp,
                                        color = Color.White,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = dest.tagline.ifBlank { dest.state },
                                        fontFamily = Inter,
                                        fontSize = 12.sp,
                                        color = Color.White.copy(alpha = 0.86f),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.padding(top = 2.dp)
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(CircleShape)
                                        .background(Color.White)
                                        .clickable { onDestinationClick(dest.id) },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        Icons.Filled.ArrowForward,
                                        contentDescription = "Open",
                                        tint = Color(0xFF0B1026),
                                        modifier = Modifier.size(19.dp)
                                    )
                                }
                            }
                        }
                    }

                    // Carousel pill indicators
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 10.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        repeat(featuredList.size) { index ->
                            val active = pagerState.currentPage == index
                            val dotWidth by animateDpAsState(
                                targetValue = if (active) 22.dp else 6.dp,
                                animationSpec = tween(durationMillis = 180, easing = FastOutSlowInEasing),
                                label = "carousel_dot_w_$index"
                            )
                            val dotColor by animateColorAsState(
                                targetValue = if (active) Color(0xFF7B93FF)
                                else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f),
                                animationSpec = tween(durationMillis = 170),
                                label = "carousel_dot_c_$index"
                            )
                            Box(
                                modifier = Modifier
                                    .padding(horizontal = 3.dp)
                                    .height(6.dp)
                                    .width(dotWidth)
                                    .clip(HomePillShape)
                                    .background(dotColor)
                            )
                        }
                    }
                }
            }
        }

        // 4. Explore by Category — slidable glass strip with ALL categories
        if (searchQuery.isBlank()) {
            item(key = "category_tiles", contentType = "category_tiles") {
                val categoryItems = remember {
                    listOf(
                        Triple("Heritage", Icons.Filled.AccountBalance, Gold),
                        Triple("Nature", Icons.Filled.Forest, GlassSky),
                        Triple("Spiritual", Icons.Filled.SelfImprovement, GlassAmber),
                        Triple("Food", Icons.Filled.Restaurant, GlassTeal),
                        Triple("Beaches", Icons.Filled.BeachAccess, Color(0xFF38BDF8)),
                        Triple("Mountains", Icons.Filled.Landscape, Color(0xFF818CF8)),
                        Triple("Adventure", Icons.Filled.Hiking, Color(0xFFFB7185)),
                        Triple("Culture", Icons.Filled.Palette, Color(0xFFA78BFA)),
                        Triple("Offbeat", Icons.Filled.Explore, Color(0xFF34D399)),
                        Triple("Wildlife", Icons.Filled.Pets, Color(0xFFA3E635))
                    )
                }
                Column(modifier = Modifier.padding(top = 20.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 18.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "Explore by Category",
                            fontFamily = Inter,
                            fontWeight = FontWeight.Bold,
                            fontSize = 17.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        if (selectedCategory != "All") Text(
                            text = "Reset",
                            fontFamily = Inter,
                            fontWeight = FontWeight.Medium,
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.tertiary,
                            modifier = Modifier.clickable { selectedCategory = "All" }
                        )
                    }

                    Spacer(Modifier.height(12.dp))

                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 18.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(categoryItems, key = { it.first }) { (label, icon, tint) ->
                            GlassCategoryTile(
                                label = label,
                                icon = icon,
                                tint = tint,
                                selected = selectedCategory == label,
                                onClick = { selectedCategory = if (selectedCategory == label) "All" else label },
                                modifier = Modifier.width(84.dp),
                                isDark = isDark
                            )
                        }
                    }
                }
            }
        }

        // 5. Popular Destinations Horizontal Strip
        if (!isFiltering && popularList.isNotEmpty()) {
            item(key = "popular_strip", contentType = "popular_strip") {
                Column(modifier = Modifier.padding(top = 22.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 18.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "Popular Destinations",
                            fontFamily = Inter,
                            fontWeight = FontWeight.Bold,
                            fontSize = 17.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    Spacer(Modifier.height(12.dp))

                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 18.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(popularList, key = { "pop_${it.id}" }, contentType = { "popular_card" }) { dest ->
                            Box(
                                modifier = Modifier
                                    .width(156.dp)
                                    .height(122.dp)
                                    .clip(PopularCardShape)
                                    .border(0.9.dp, Color.White.copy(alpha = 0.16f), PopularCardShape)
                                    .clickable { onDestinationClick(dest.id) }
                            ) {
                                SmartNetworkImage(
                                    url = dest.listImage,
                                    fallbackUrl = dest.coverImage.takeIf { it.isNotBlank() },
                                    query = dest.name,
                                    category = dest.category,
                                    placeholderAlignment = Alignment.TopCenter,
                                    placeholderTopPadding = 16.dp,
                                    compactPlaceholder = true,
                                    targetWidthPx = 360,
                                    targetHeightPx = 280,
                                    modifier = Modifier.fillMaxSize()
                                )
                                Spacer(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(PopularScrimBrush)
                                )
                                Column(
                                    modifier = Modifier
                                        .align(Alignment.BottomStart)
                                        .padding(10.dp)
                                ) {
                                    Text(
                                        dest.name,
                                        fontFamily = Inter,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 13.sp,
                                        color = Color.White,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        dest.state,
                                        fontFamily = Inter,
                                        fontSize = 10.sp,
                                        color = Color(0xFFB5C7FF),
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // 6. State Filter + Section Heading
        item(key = "section_heading", contentType = "section_heading") {
            Spacer(Modifier.height(22.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = if (selectedCategory == "All") "All Hidden Gems" else "$selectedCategory Gems",
                        fontFamily = Inter,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "${filteredDestinations.size} verified destinations",
                        fontFamily = JetBrainsMono,
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                val isFilteredState = selectedState != "All"
                Row(
                    modifier = Modifier
                        .clip(HomePillShape)
                        .background(
                            if (isFilteredState) GlassBlue.copy(alpha = if (isDark) 0.22f else 0.14f)
                            else if (isDark) Color(0xD90E1220) else Color(0xD9FFFFFF)
                        )
                        .border(
                            width = if (isFilteredState) 1.dp else 0.9.dp,
                            brush = if (isFilteredState) accentDiagonalBrush() else glassBorderBrush(isDark, 0.95f),
                            shape = HomePillShape
                        )
                        .clickable { stateMenuExpanded = true }
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.LocationOn,
                        contentDescription = null,
                        tint = if (isFilteredState) Color(0xFF93B8FF) else MaterialTheme.colorScheme.tertiary,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = if (isFilteredState) selectedState else "All States",
                        fontFamily = Inter,
                        fontSize = 12.sp,
                        fontWeight = if (isFilteredState) FontWeight.SemiBold else FontWeight.Medium,
                        color = if (isFilteredState && isDark) Color.White else MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Icon(
                        imageVector = Icons.Filled.ChevronRight,
                        contentDescription = null,
                        tint = if (isFilteredState && isDark) Color.White.copy(alpha = 0.85f) else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
            Spacer(Modifier.height(10.dp))
        }

        if (isLoading && displayedDestinations.isEmpty()) {
            item(key = "loading_state", contentType = "loading_state") {
                Box(modifier = Modifier.fillMaxWidth().padding(48.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                }
            }
        } else {
            if (displayedDestinations.isEmpty()) {
                item(key = "empty_state", contentType = "empty_state") {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("No places match", color = MaterialTheme.colorScheme.onSurface)
                        androidx.compose.material3.TextButton(onClick = resetAll) {
                            Text("Clear search and filters")
                        }
                    }
                }
            }
            items(
                items = displayedDestinations,
                key = { it.id },
                contentType = { "destination_card" }
            ) { destination ->
                Box(
                    modifier = Modifier
                        .animateItem()
                        .padding(horizontal = 18.dp, vertical = 7.dp)
                ) {
                    DestinationCard(
                        destination = destination,
                        isFavorite = favoriteIds.contains(destination.id),
                        isDownloaded = downloadedPackIds.contains(destination.id),
                        isFavoritePending = pendingFavoriteIds.contains(destination.id),
                        isDownloading = downloadingPackIds.contains(destination.id),
                        onCardClick = { onDestinationClick(destination.id) },
                        onToggleFavorite = { authViewModel.toggleFavorite(destination.id) },
                        onToggleDownload = {
                            viewModel.toggleDownloadPack(destination.id)
                            Toast.makeText(
                                context,
                                if (downloadedPackIds.contains(destination.id)) "Removed ${destination.name} from offline vault"
                                else "Saving ${destination.name} offline…",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    )
                }
            }

            if (hasMore) {
                item(key = "load_more_button", contentType = "load_more_button") {
                    Box(modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 14.dp)) {
                        LoadMoreDestinationsButton(
                            remainingCount = filteredDestinations.size - visibleLimit,
                            isDark = isDark,
                            onClick = { visibleLimit += 12 },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }
    }

    AnimatedAiChatFab(
        onClick = onOpenAiChat,
        modifier = Modifier
            .align(Alignment.BottomEnd)
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(end = 16.dp, bottom = 96.dp)
    )
    }

    if (stateMenuExpanded) {
        StatePickerBottomSheet(
            states = states,
            stateCounts = stateCounts,
            selectedState = selectedState,
            isDark = isDark,
            onDismiss = {
                stateMenuExpanded = false
                filterSheetOpen = reopenFilterSheet
                reopenFilterSheet = false
            },
            onSelect = { chosen ->
                selectedState = chosen
                stateMenuExpanded = false
                filterSheetOpen = reopenFilterSheet
                reopenFilterSheet = false
            }
        )
    }

    if (filterSheetOpen) {
        HomeFilterSheet(
            categories = categories,
            selectedCategory = selectedCategory,
            selectedState = selectedState,
            offlineOnly = offlineOnly,
            resultCount = filteredDestinations.size,
            onCategoryChange = { selectedCategory = it },
            onChooseState = {
                filterSheetOpen = false
                reopenFilterSheet = true
                stateMenuExpanded = true
            },
            onOfflineOnlyChange = { offlineOnly = it },
            onReset = resetAll,
            onDismiss = { filterSheetOpen = false }
        )
    }
}

/**
 * Isolated floating AI Chat button for the Discover page featuring a cute
 * waving robot drawn on Canvas. All infinite animations stay scoped here so
 * they never trigger LazyColumn recompositions.
 */
@Composable
private fun AnimatedAiChatFab(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "ai_chat_fab")

    val bobOffsetState = infiniteTransition.animateFloat(
        initialValue = -0.9f,
        targetValue = 0.9f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "robot_bob"
    )
    val glowPulseState = infiniteTransition.animateFloat(
        initialValue = 0.22f,
        targetValue = 0.62f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "ai_glow_alpha"
    )
    val antennaPulseState = infiniteTransition.animateFloat(
        initialValue = 0.85f,
        targetValue = 1.22f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "robot_antenna_pulse"
    )
    val waveAngleState = infiniteTransition.animateFloat(
        initialValue = 24f,
        targetValue = 24f,
        animationSpec = infiniteRepeatable(
            animation = keyframes {
                durationMillis = 2800
                24f at 0 using FastOutSlowInEasing
                -44f at 320 using FastOutSlowInEasing
                -8f at 560 using FastOutSlowInEasing
                -48f at 800 using FastOutSlowInEasing
                -10f at 1040 using FastOutSlowInEasing
                -44f at 1280 using FastOutSlowInEasing
                24f at 1650 using FastOutSlowInEasing
                24f at 2800
            },
            repeatMode = RepeatMode.Restart
        ),
        label = "robot_wave_angle"
    )
    val eyeScaleYState = infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = keyframes {
                durationMillis = 3400
                1f at 0
                1f at 2920
                0.14f at 3030
                1f at 3150
                1f at 3400
            },
            repeatMode = RepeatMode.Restart
        ),
        label = "robot_eye_blink"
    )

    val bgBrush = remember { accentDiagonalBrush() }
    val staticBorderColor = remember { Color.White.copy(alpha = 0.28f) }

    Row(
        modifier = modifier
            // Static shadow avoids rebuilding the RenderNode shadow raster every frame at 120Hz
            .shadow(
                elevation = 12.dp,
                shape = HomePillShape,
                ambientColor = GlassBlue.copy(alpha = 0.45f),
                spotColor = GlassViolet.copy(alpha = 0.55f)
            )
            .clip(HomePillShape)
            .background(bgBrush)
            .drawBehind {
                // Pulsing luminous sheen purely in draw phase (zero recomposition)
                drawRect(color = Color.White.copy(alpha = glowPulseState.value * 0.14f))
            }
            .border(
                width = 1.dp,
                color = staticBorderColor,
                shape = HomePillShape
            )
            .clickable(onClick = onClick)
            .padding(start = 11.dp, end = 16.dp, top = 7.dp, bottom = 7.dp)
            .testTag("btn_home_ai_chat"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(7.dp)
    ) {
        WavingRobotIcon(
            bobOffsetState = bobOffsetState,
            waveAngleState = waveAngleState,
            eyeScaleYState = eyeScaleYState,
            antennaPulseState = antennaPulseState,
            modifier = Modifier.size(30.dp)
        )
        Text(
            text = "Ask AI",
            fontFamily = Inter,
            fontWeight = FontWeight.SemiBold,
            fontSize = 13.5.sp,
            color = Color.White,
            maxLines = 1
        )
    }
}

@Composable
private fun WavingRobotIcon(
    bobOffsetState: State<Float>,
    waveAngleState: State<Float>,
    eyeScaleYState: State<Float>,
    antennaPulseState: State<Float>,
    modifier: Modifier = Modifier
) {
    // Reuse Path across frames to avoid per-frame allocations inside Canvas
    val smilePath = remember { Path() }
    val chestOuterColor = remember { GlassBlue.copy(alpha = 0.85f) }
    val palmDotColor = remember { RobotEyeGlow.copy(alpha = 0.85f) }
    val smileColor = remember { RobotEyeGlow.copy(alpha = 0.9f) }

    Canvas(modifier = modifier) {
        val u = size.minDimension / 34f
        val yBob = (bobOffsetState.value + 1.6f) * u
        val waveAngle = waveAngleState.value
        val eyeScaleY = eyeScaleYState.value
        val antennaPulse = antennaPulseState.value
        val cx = 17.0f * u

        // Subtle shadow glow around antenna tip
        drawCircle(
            color = RobotAntennaGlow.copy(alpha = 0.35f),
            radius = 2.6f * u * antennaPulse,
            center = Offset(cx, 3.8f * u + yBob)
        )
        // Antenna stem
        drawLine(
            color = Color.White,
            start = Offset(cx, 8.6f * u + yBob),
            end = Offset(cx, 4.4f * u + yBob),
            strokeWidth = 1.5f * u,
            cap = StrokeCap.Round
        )
        // Antenna bulb
        drawCircle(
            color = Color.White,
            radius = 1.75f * u,
            center = Offset(cx, 3.8f * u + yBob)
        )

        // Left & right ear nubs
        drawRoundRect(
            color = RobotMutedWhite,
            topLeft = Offset(cx - 9.4f * u, 12.2f * u + yBob),
            size = Size(2.2f * u, 4.4f * u),
            cornerRadius = CornerRadius(1.2f * u, 1.2f * u)
        )
        drawRoundRect(
            color = RobotMutedWhite,
            topLeft = Offset(cx + 7.2f * u, 12.2f * u + yBob),
            size = Size(2.2f * u, 4.4f * u),
            cornerRadius = CornerRadius(1.2f * u, 1.2f * u)
        )

        // Robot head
        drawRoundRect(
            color = Color.White,
            topLeft = Offset(cx - 7.8f * u, 8.2f * u + yBob),
            size = Size(15.6f * u, 11.4f * u),
            cornerRadius = CornerRadius(4.6f * u, 4.6f * u)
        )

        // Dark visor screen
        drawRoundRect(
            color = RobotVisorColor,
            topLeft = Offset(cx - 5.9f * u, 10.4f * u + yBob),
            size = Size(11.8f * u, 7.0f * u),
            cornerRadius = CornerRadius(3.0f * u, 3.0f * u)
        )

        // Blinking cyan eyes
        val eyeH = (2.7f * eyeScaleY).coerceAtLeast(0.45f) * u
        val eyeY = 13.3f * u + yBob - eyeH / 2f
        drawRoundRect(
            color = RobotEyeGlow,
            topLeft = Offset(cx - 4.0f * u, eyeY),
            size = Size(2.4f * u, eyeH),
            cornerRadius = CornerRadius(1.2f * u, 1.2f * u)
        )
        drawRoundRect(
            color = RobotEyeGlow,
            topLeft = Offset(cx + 1.6f * u, eyeY),
            size = Size(2.4f * u, eyeH),
            cornerRadius = CornerRadius(1.2f * u, 1.2f * u)
        )

        // Cute happy smile
        smilePath.reset()
        smilePath.moveTo(cx - 2.0f * u, 15.55f * u + yBob)
        smilePath.quadraticTo(cx, 16.9f * u + yBob, cx + 2.0f * u, 15.55f * u + yBob)
        drawPath(
            path = smilePath,
            color = smileColor,
            style = Stroke(width = 1.0f * u, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )

        // Compact neck connector
        drawRoundRect(
            color = RobotMutedWhite,
            topLeft = Offset(cx - 2.0f * u, 19.3f * u + yBob),
            size = Size(4.0f * u, 1.8f * u),
            cornerRadius = CornerRadius(0.8f * u, 0.8f * u)
        )

        // Left waving arm pivoting cleanly from the shoulder joint (waves on the outer left side)
        val leftShoulder = Offset(cx - 5.6f * u, 22.8f * u + yBob)
        rotate(degrees = -waveAngle, pivot = leftShoulder) {
            drawLine(
                color = Color.White,
                start = leftShoulder,
                end = Offset(leftShoulder.x - 5.6f * u, leftShoulder.y),
                strokeWidth = 2.7f * u,
                cap = StrokeCap.Round
            )
            drawCircle(
                color = Color.White,
                radius = 1.85f * u,
                center = Offset(leftShoulder.x - 6.4f * u, leftShoulder.y)
            )
            drawCircle(
                color = palmDotColor,
                radius = 0.65f * u,
                center = Offset(leftShoulder.x - 6.4f * u, leftShoulder.y)
            )
        }

        // Right resting arm (mirrors the left arm's length, thickness, and palm)
        val shoulder = Offset(cx + 5.6f * u, 22.8f * u + yBob)
        rotate(degrees = 24f, pivot = shoulder) {
            // Arm segment
            drawLine(
                color = Color.White,
                start = shoulder,
                end = Offset(shoulder.x + 5.6f * u, shoulder.y),
                strokeWidth = 2.7f * u,
                cap = StrokeCap.Round
            )
            // Little palm + glowing dot
            drawCircle(
                color = Color.White,
                radius = 1.85f * u,
                center = Offset(shoulder.x + 6.4f * u, shoulder.y)
            )
            drawCircle(
                color = palmDotColor,
                radius = 0.65f * u,
                center = Offset(shoulder.x + 6.4f * u, shoulder.y)
            )
        }

        // Cute rounded body
        drawRoundRect(
            color = Color.White,
            topLeft = Offset(cx - 5.4f * u, 20.8f * u + yBob),
            size = Size(10.8f * u, 7.6f * u),
            cornerRadius = CornerRadius(3.4f * u, 3.4f * u)
        )

        // Glowing chest core dot
        drawCircle(
            color = chestOuterColor,
            radius = 1.9f * u,
            center = Offset(cx, 24.6f * u + yBob)
        )
        drawCircle(
            color = RobotEyeGlow,
            radius = 1.05f * u,
            center = Offset(cx, 24.6f * u + yBob)
        )
    }
}

/**
 * Isolated greeting header so the flowing bluish gradient shimmer animates purely in the draw
 * phase via Offscreen BlendMode.SrcIn — zero recompositions and zero per-frame text re-layout.
 */
@Composable
private fun AnimatedGradientGreeting(
    firstName: String,
    modifier: Modifier = Modifier
) {
    val nameShimmer = rememberInfiniteTransition(label = "greeting_name_gradient")
    val shimmerOffset = nameShimmer.animateFloat(
        initialValue = 0f,
        targetValue = 420f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "greeting_shimmer_x"
    )

    Column(modifier = modifier) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = "Hello ",
                fontFamily = Inter,
                fontWeight = FontWeight.Bold,
                fontSize = 21.sp,
                lineHeight = 25.sp,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1
            )
            Text(
                text = firstName,
                fontFamily = Inter,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 21.sp,
                lineHeight = 25.sp,
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
                    .drawWithContent {
                        drawContent()
                        translate(left = shimmerOffset.value) {
                            drawRect(
                                brush = GreetingShimmerBrush,
                                topLeft = Offset(-420f, 0f),
                                size = Size(size.width + 840f, size.height),
                                blendMode = BlendMode.SrcIn
                            )
                        }
                    }
            )
        }
        Text(
            text = "Ready to Explore ?",
            fontFamily = Inter,
            fontWeight = FontWeight.Medium,
            fontSize = 13.sp,
            lineHeight = 17.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1
        )
    }
}

/**
 * Squircle "Load More Destinations" button matching AppBottomNavigation dimensions
 * (72.dp tall, 26.dp corner radius, 14.dp outer horizontal margin) while preserving
 * the original app gradient colors (`accentGradientBrush()` + white ink) and vector icons.
 */
@Composable
private fun LoadMoreDestinationsButton(
    remainingCount: Int,
    isDark: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = remember { RoundedCornerShape(26.dp) }
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val pressScale = animateFloatAsState(
        targetValue = if (pressed) 0.975f else 1f,
        animationSpec = tween(durationMillis = 100, easing = RubberEaseOut),
        label = "load_more_press"
    )
    val bgBrush = remember { accentGradientBrush() }
    val borderBrush = remember(isDark) {
        Brush.verticalGradient(
            listOf(
                Color.White.copy(alpha = if (isDark) 0.34f else 0.45f),
                Color.White.copy(alpha = if (isDark) 0.12f else 0.18f)
            )
        )
    }
    val iconColor = Color.White
    val titleColor = Color.White
    val subtitleColor = Color.White.copy(alpha = 0.88f)
    val remainingLabel = if (remainingCount == 1) "1 destination remaining" else "$remainingCount destinations remaining"

    Column(
        modifier = modifier
            .height(72.dp)
            .graphicsLayer {
                val scale = pressScale.value
                scaleX = scale
                scaleY = scale
            }
            .clip(shape)
            .background(bgBrush)
            .border(width = 1.dp, brush = borderBrush, shape = shape)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(3.dp, Alignment.CenterVertically)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Custom outlined 4-point sparkle icon with accent dot (zero emoji)
            Canvas(modifier = Modifier.size(16.dp)) {
                val w = size.width
                val h = size.height
                val star = Path().apply {
                    moveTo(w * 0.44f, h * 0.14f)
                    quadraticBezierTo(w * 0.44f, h * 0.52f, w * 0.80f, h * 0.52f)
                    quadraticBezierTo(w * 0.44f, h * 0.52f, w * 0.44f, h * 0.90f)
                    quadraticBezierTo(w * 0.44f, h * 0.52f, w * 0.08f, h * 0.52f)
                    quadraticBezierTo(w * 0.44f, h * 0.52f, w * 0.44f, h * 0.14f)
                    close()
                }
                val stroke = Stroke(width = w * 0.085f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                drawPath(path = star, color = iconColor, style = stroke)
                drawCircle(
                    color = iconColor,
                    radius = w * 0.105f,
                    center = Offset(w * 0.78f, h * 0.22f),
                    style = Stroke(width = w * 0.075f)
                )
            }
            Text(
                text = "Load More Destinations",
                fontFamily = PlayfairDisplay,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                lineHeight = 20.sp,
                color = titleColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            // Custom sleek downward arrow vector icon
            Canvas(modifier = Modifier.size(14.dp)) {
                val w = size.width
                val h = size.height
                val stroke = Stroke(width = w * 0.125f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                drawLine(
                    color = iconColor,
                    start = Offset(w * 0.50f, h * 0.16f),
                    end = Offset(w * 0.50f, h * 0.82f),
                    strokeWidth = stroke.width,
                    cap = StrokeCap.Round
                )
                val chevron = Path().apply {
                    moveTo(w * 0.22f, h * 0.56f)
                    lineTo(w * 0.50f, h * 0.84f)
                    lineTo(w * 0.78f, h * 0.56f)
                }
                drawPath(path = chevron, color = iconColor, style = stroke)
            }
        }
        Text(
            text = remainingLabel,
            fontFamily = Inter,
            fontWeight = FontWeight.Medium,
            fontSize = 12.sp,
            lineHeight = 16.sp,
            letterSpacing = 0.1.sp,
            color = subtitleColor,
            maxLines = 1
        )
    }
}

/**
 * Sleek Midnight Glass searchable State & UT picker bottom sheet for the Discover feed.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun StatePickerBottomSheet(
    states: List<String>,
    stateCounts: Map<String, Int>,
    selectedState: String,
    isDark: Boolean,
    onDismiss: () -> Unit,
    onSelect: (String) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var query by remember { mutableStateOf("") }

    val filtered = remember(states, query) {
        val q = query.trim()
        if (q.isEmpty()) states
        else states.filter { s ->
            val label = if (s == "All") "All States" else s
            label.contains(q, ignoreCase = true)
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        containerColor = if (isDark) Color(0xFF0A0D18) else Color(0xFFFFFFFF),
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(top = 12.dp, bottom = 6.dp)
                    .width(40.dp)
                    .height(4.dp)
                    .clip(RoundedCornerShape(50))
                    .background(if (isDark) Color.White.copy(alpha = 0.22f) else Color(0xFFCBD4F2))
            )
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(horizontal = 18.dp)
                .padding(bottom = 18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Header row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Filter by State",
                        fontFamily = PlayfairDisplay,
                        fontWeight = FontWeight.Bold,
                        fontSize = 22.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "${(states.size - 1).coerceAtLeast(0)} states & union territories",
                        fontFamily = Inter,
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(if (isDark) Color.White.copy(alpha = 0.08f) else Color(0xFFEEF2FD))
                        .border(0.8.dp, if (isDark) Color.White.copy(alpha = 0.14f) else Color(0xFFD0D9F2), CircleShape)
                        .clickable(onClick = onDismiss),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = "Close",
                        tint = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            // Frosted search bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(46.dp)
                    .clip(RoundedCornerShape(50))
                    .background(if (isDark) Color(0xFF13182B) else Color(0xFFF1F4FE))
                    .border(0.9.dp, glassBorderBrush(isDark, 0.90f), RoundedCornerShape(50))
                    .padding(horizontal = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(9.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.Search,
                    contentDescription = null,
                    tint = if (isDark) Color(0xFF93B8FF) else GlassBlue,
                    modifier = Modifier.size(18.dp)
                )
                Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                    val stateSearchStyle = TextStyle(
                        fontFamily = Inter,
                        fontSize = 13.5.sp,
                        lineHeight = 19.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    BasicTextField(
                        value = query,
                        onValueChange = { query = it },
                        singleLine = true,
                        cursorBrush = SolidColor(GlassBlue),
                        textStyle = stateSearchStyle,
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (query.isEmpty()) {
                        Text(
                            text = "Search states or regions…",
                            style = stateSearchStyle.copy(
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f)
                            ),
                            maxLines = 1
                        )
                    }
                }
                if (query.isNotEmpty()) {
                    Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = "Clear search",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier
                            .size(16.dp)
                            .clickable { query = "" }
                    )
                }
            }

            // Scrollable state rows
            if (filtered.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No matching states found",
                        fontFamily = Inter,
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 420.dp),
                    verticalArrangement = Arrangement.spacedBy(7.dp),
                    contentPadding = PaddingValues(bottom = 8.dp)
                ) {
                    items(filtered, key = { it }) { stateKey ->
                        val isAll = stateKey == "All"
                        val isSelected = selectedState == stateKey
                        val count = stateCounts[stateKey] ?: 0
                        val rowShape = RoundedCornerShape(16.dp)

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(rowShape)
                                .background(
                                    if (isSelected) GlassBlue.copy(alpha = if (isDark) 0.18f else 0.12f)
                                    else if (isDark) Color(0xFF101526)
                                    else Color(0xFFF5F7FE)
                                )
                                .border(
                                    width = if (isSelected) 1.dp else 0.7.dp,
                                    brush = if (isSelected) accentDiagonalBrush() else glassBorderBrush(isDark, 0.55f),
                                    shape = rowShape
                                )
                                .clickable { onSelect(stateKey) }
                                .padding(horizontal = 12.dp, vertical = 11.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                modifier = Modifier.weight(1f),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(11.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(CircleShape)
                                        .background(
                                            if (isAll) accentDiagonalBrush()
                                            else Brush.linearGradient(
                                                listOf(
                                                    GlassBlue.copy(alpha = if (isSelected) 0.34f else 0.18f),
                                                    GlassViolet.copy(alpha = if (isSelected) 0.28f else 0.14f)
                                                )
                                            )
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = if (isAll) Icons.Filled.Map else Icons.Filled.LocationOn,
                                        contentDescription = null,
                                        tint = if (isAll) Color.White else if (isSelected && isDark) Color.White else Color(0xFF93B8FF),
                                        modifier = Modifier.size(16.dp)
                                    )
                                }

                                Text(
                                    text = if (isAll) "All States" else stateKey,
                                    fontFamily = Inter,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    fontSize = 14.sp,
                                    color = if (isSelected && isDark) Color.White else MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(50))
                                        .background(
                                            if (isSelected) GlassBlue.copy(alpha = 0.28f)
                                            else if (isDark) Color.White.copy(alpha = 0.06f)
                                            else Color(0xFFE5ECFA)
                                        )
                                        .padding(horizontal = 9.dp, vertical = 3.dp)
                                ) {
                                    Text(
                                        text = if (isAll) "$count gems" else "$count",
                                        fontFamily = JetBrainsMono,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = if (isSelected && isDark) Color(0xFFD6E2FF) else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }

                                if (isSelected) {
                                    Box(
                                        modifier = Modifier
                                            .size(20.dp)
                                            .clip(CircleShape)
                                            .background(accentDiagonalBrush()),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Check,
                                            contentDescription = "Selected",
                                            tint = Color.White,
                                            modifier = Modifier.size(12.dp)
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
