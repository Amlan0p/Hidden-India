package `in`.hiddenindia.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import `in`.hiddenindia.app.data.Destination
import `in`.hiddenindia.app.ui.theme.Inter
import `in`.hiddenindia.app.ui.theme.JetBrainsMono
import `in`.hiddenindia.app.ui.theme.PlayfairDisplay

/**
 * Port of the destination dropdown popover in web src/pages/TripPlannerPage.tsx. A
 * dropdown-anchored popover doesn't translate to a phone, so this uses a bottom sheet —
 * same search box + state/category quick-filter row + scrollable option list content.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DestinationPickerSheet(
    destinations: List<Destination>,
    selectedId: String?,
    states: List<String>,
    categories: List<String>,
    sheetState: SheetState,
    onDismiss: () -> Unit,
    onSelect: (Destination) -> Unit
) {
    var query by remember { mutableStateOf("") }
    var stateFilter by remember { mutableStateOf("All") }
    var categoryFilter by remember { mutableStateOf("All") }

    val filtered = remember(destinations, query, stateFilter, categoryFilter) {
        destinations.filter { d ->
            val q = query.trim().lowercase()
            val matchesQuery = q.isEmpty() ||
                d.name.lowercase().contains(q) ||
                d.state.lowercase().contains(q) ||
                d.region.lowercase().contains(q) ||
                d.category.lowercase().contains(q)
            val matchesState = stateFilter == "All" || d.state == stateFilter
            val matchesCategory = categoryFilter == "All" || d.category == categoryFilter
            matchesQuery && matchesState && matchesCategory
        }
    }

    val isDark = `in`.hiddenindia.app.ui.theme.LocalHiddenIndiaIsDark.current
    val sheetBg = if (isDark) androidx.compose.ui.graphics.Color(0xFF0B0F1E) else androidx.compose.ui.graphics.Color(0xFFFFFFFF)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = sheetBg,
        contentColor = MaterialTheme.colorScheme.onSurface
    ) {
        Column(modifier = Modifier.padding(horizontal = 16.dp).padding(bottom = 16.dp)) {
            // Search box
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (isDark) androidx.compose.ui.graphics.Color(0xFF151C34) else MaterialTheme.colorScheme.surfaceVariant)
                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f), RoundedCornerShape(12.dp))
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Filled.Search, contentDescription = null, tint = MaterialTheme.colorScheme.tertiary, modifier = Modifier.size(18.dp))
                Box(
                    modifier = Modifier.weight(1f).padding(start = 8.dp),
                    contentAlignment = Alignment.CenterStart
                ) {
                    val searchStyle = TextStyle(
                        fontFamily = Inter,
                        fontSize = 13.sp,
                        lineHeight = 18.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    BasicTextField(
                        value = query,
                        onValueChange = { query = it },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        cursorBrush = androidx.compose.ui.graphics.SolidColor(MaterialTheme.colorScheme.primary),
                        textStyle = searchStyle
                    )
                    if (query.isEmpty()) {
                        Text(
                            "Type destination, state, or region…",
                            style = searchStyle.copy(color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            Row(modifier = Modifier.padding(top = 10.dp, bottom = 4.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                QuickFilterDropdown(
                    label = "State",
                    sheetTitle = "Filter by State",
                    sheetSubtitle = "${(states.size - 1).coerceAtLeast(0)} states & union territories",
                    value = stateFilter,
                    options = states,
                    searchPlaceholder = "Search states…",
                    optionIcon = Icons.Filled.Place,
                    onSelect = { stateFilter = it },
                    modifier = Modifier.weight(1f)
                )
                QuickFilterDropdown(
                    label = "Theme",
                    sheetTitle = "Filter by Theme",
                    sheetSubtitle = "${(categories.size - 1).coerceAtLeast(0)} travel themes",
                    value = categoryFilter,
                    options = categories,
                    searchPlaceholder = "Search themes…",
                    optionIcon = Icons.Filled.Palette,
                    onSelect = { categoryFilter = it },
                    modifier = Modifier.weight(1f)
                )
            }

            Text(
                "${filtered.size} found",
                fontFamily = JetBrainsMono,
                fontSize = 10.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f),
                modifier = Modifier.padding(bottom = 8.dp)
            )

            LazyColumn(modifier = Modifier.heightIn(max = 420.dp)) {
                items(filtered, key = { it.id }) { dest ->
                    val isSelected = dest.id == selectedId
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(
                                if (isSelected) MaterialTheme.colorScheme.primary.copy(alpha = 0.18f)
                                else androidx.compose.ui.graphics.Color.Transparent
                            )
                            .clickable { onSelect(dest) }
                            .padding(horizontal = 8.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            DestinationPickerThumbnail(
                                destinationId = dest.id,
                                fallbackUrl = dest.listImage,
                                contentDescription = dest.name,
                                modifier = Modifier.size(44.dp).clip(RoundedCornerShape(10.dp))
                            )
                            Column(modifier = Modifier.padding(start = 10.dp)) {
                                Text(dest.name, fontFamily = PlayfairDisplay, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurface)
                                Text("${dest.state} • ${dest.region}", fontFamily = JetBrainsMono, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                        if (isSelected) {
                            Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun DestinationPickerThumbnail(
    destinationId: String?,
    fallbackUrl: String?,
    contentDescription: String?,
    modifier: Modifier = Modifier
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val assetUri = remember(destinationId) {
        if (!destinationId.isNullOrBlank()) "file:///android_asset/cover_thumbs/$destinationId.webp" else null
    }
    var assetFailed by remember(destinationId) { mutableStateOf(assetUri == null) }
    var isLoading by remember(destinationId, fallbackUrl) { mutableStateOf(false) }
    var hasError by remember(destinationId, fallbackUrl) { mutableStateOf(false) }
    var autoRetryCount by remember(destinationId, fallbackUrl) { mutableStateOf(0) }
    var retryNonce by remember(destinationId, fallbackUrl) { mutableStateOf(0) }
    var isPendingRetry by remember(destinationId, fallbackUrl) { mutableStateOf(false) }

    androidx.compose.runtime.LaunchedEffect(isPendingRetry, autoRetryCount) {
        if (isPendingRetry) {
            kotlinx.coroutines.delay(if (autoRetryCount == 1) 1500L else 3000L)
            fallbackUrl?.let { `in`.hiddenindia.app.data.ImageRepository.clearFailure(it) }
            // Do NOT reset directCooldownUntilMs on auto-retry so 429 offload stays active
            isPendingRetry = false
            hasError = false
            isLoading = true
            retryNonce++
        }
    }

    Box(
        modifier = modifier.background(MaterialTheme.colorScheme.surfaceVariant),
        contentAlignment = Alignment.Center
    ) {
        if (!assetFailed && assetUri != null) {
            // Instant 0ms local WebP thumbnail bundled in assets/cover_thumbs/
            AsyncImage(
                model = remember(assetUri) {
                    coil.request.ImageRequest.Builder(context)
                        .data(assetUri)
                        .crossfade(false)
                        .build()
                },
                contentDescription = contentDescription,
                contentScale = ContentScale.Crop,
                modifier = Modifier.matchParentSize(),
                onError = {
                    assetFailed = true
                    isLoading = !fallbackUrl.isNullOrBlank()
                }
            )
        } else if (!fallbackUrl.isNullOrBlank() && !hasError) {
            val request = remember(fallbackUrl, retryNonce) {
                coil.request.ImageRequest.Builder(context)
                    .data(fallbackUrl)
                    .size(160, 160)
                    .allowRgb565(true)
                    .crossfade(120)
                    .apply {
                        if (retryNonce > 0) {
                            setParameter("retry_nonce", retryNonce)
                            memoryCachePolicy(coil.request.CachePolicy.WRITE_ONLY)
                        }
                    }
                    .build()
            }
            AsyncImage(
                model = request,
                contentDescription = contentDescription,
                contentScale = ContentScale.Crop,
                modifier = Modifier.matchParentSize(),
                onLoading = { isLoading = true },
                onSuccess = {
                    isLoading = false
                    isPendingRetry = false
                },
                onError = {
                    isLoading = false
                    if (autoRetryCount < 2 && !`in`.hiddenindia.app.data.ImageRepository.isPermanentlyBroken(fallbackUrl)) {
                        autoRetryCount++
                        isPendingRetry = true
                        hasError = true
                    } else {
                        hasError = true
                    }
                }
            )
        }
        if (assetFailed && (isLoading || isPendingRetry)) {
            androidx.compose.material3.CircularProgressIndicator(
                modifier = Modifier.size(16.dp),
                strokeWidth = 2.dp,
                color = MaterialTheme.colorScheme.primary
            )
        } else if (assetFailed && (fallbackUrl.isNullOrBlank() || hasError)) {
            Icon(
                imageVector = androidx.compose.material.icons.Icons.Filled.Place,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.55f),
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
private fun QuickFilterDropdown(
    label: String,
    sheetTitle: String,
    sheetSubtitle: String,
    value: String,
    options: List<String>,
    searchPlaceholder: String,
    optionIcon: androidx.compose.ui.graphics.vector.ImageVector,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }
    val isDark = `in`.hiddenindia.app.ui.theme.LocalHiddenIndiaIsDark.current
    val isFiltered = value != "All"

    Row(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(
                if (isFiltered) MaterialTheme.colorScheme.primary.copy(alpha = if (isDark) 0.22f else 0.14f)
                else if (isDark) androidx.compose.ui.graphics.Color(0xFF151C34)
                else MaterialTheme.colorScheme.surfaceVariant
            )
            .border(
                width = 0.8.dp,
                color = if (isFiltered) MaterialTheme.colorScheme.primary.copy(alpha = 0.55f)
                else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f),
                shape = RoundedCornerShape(10.dp)
            )
            .clickable { expanded = true }
            .padding(horizontal = 10.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "$label: $value",
            fontFamily = Inter,
            fontSize = 11.5.sp,
            fontWeight = if (isFiltered) FontWeight.SemiBold else FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
        Icon(
            imageVector = Icons.Filled.KeyboardArrowDown,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(16.dp)
        )
    }

    if (expanded) {
        val selectorOptions = remember(options) {
            options.map { opt ->
                val isAll = opt == "All"
                GlassSelectorOption(
                    key = opt,
                    title = if (isAll) "All ${label}s" else opt,
                    isAllOption = isAll
                )
            }
        }
        GlassSelectorSheet(
            title = sheetTitle,
            subtitle = sheetSubtitle,
            options = selectorOptions,
            selectedKey = value,
            searchPlaceholder = searchPlaceholder,
            optionIcon = optionIcon,
            isDark = isDark,
            onDismiss = { expanded = false },
            onSelect = { chosen ->
                onSelect(chosen.key)
                expanded = false
            }
        )
    }
}
