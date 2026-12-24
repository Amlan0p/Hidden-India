package `in`.hiddenindia.app.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DirectionsRun
import androidx.compose.material.icons.filled.Fort
import androidx.compose.material.icons.filled.Landscape
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.TempleHindu
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.CachePolicy
import coil.request.ImageRequest
import `in`.hiddenindia.app.SmartImageFetchInterceptor
import `in`.hiddenindia.app.data.ImageRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import `in`.hiddenindia.app.ui.theme.JetBrainsMono

/**
 * Verified image loader for Indian places, foods, and experiences.
 * The image URL comes from the verified image database (see ImageRepository); there is no
 * runtime web search.
 *
 * Shows a loading spinner while fetching (including automatic delayed retries on transient
 * failures). Only displays the Retry button if all attempts fail.
 */
@Composable
fun WikiVerifiedImage(
    query: String,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop,
    offlineOnly: Boolean = false,
    area: String? = null,
    category: String? = null,
    recordId: String? = null,
    isThumbnail: Boolean = true
) {
    val context = LocalContext.current
    val instantUrl = remember(recordId, isThumbnail) {
        if (recordId.isNullOrBlank()) null
        else if (isThumbnail) ImageRepository.cachedListUrlFor(recordId) ?: ImageRepository.cachedDetailUrlFor(recordId)
        else ImageRepository.cachedDetailUrlFor(recordId)
    }
    var isResolving by remember(recordId, isThumbnail, offlineOnly) {
        mutableStateOf(!recordId.isNullOrBlank() && instantUrl == null)
    }
    var tryFullResFallback by remember(recordId) { mutableStateOf(false) }
    var retryTrigger by remember(recordId) { mutableIntStateOf(0) }
    var autoRetryCount by remember(recordId) { mutableIntStateOf(0) }
    var isPendingAutoRetry by remember(recordId) { mutableStateOf(false) }
    var isLoadingImage by remember(recordId) { mutableStateOf(false) }

    val imageResult by produceState<String?>(initialValue = instantUrl, recordId, isThumbnail, tryFullResFallback, offlineOnly, retryTrigger) {
        if (recordId.isNullOrBlank()) {
            isResolving = false
            value = null
        } else {
            if (isThumbnail && !tryFullResFallback && instantUrl != null && retryTrigger == 0) {
                isResolving = false
                value = instantUrl
                return@produceState
            }
            isResolving = true
            value = withContext(Dispatchers.IO) {
                if (isThumbnail && !tryFullResFallback) {
                    ImageRepository.listUrlFor(context, recordId) ?: ImageRepository.imageUrlFor(context, recordId)
                } else {
                    ImageRepository.imageUrlFor(context, recordId)
                }
            }
            isResolving = false
        }
    }

    var hasLoadError by remember(imageResult, retryTrigger) { mutableStateOf(false) }

    // Generous auto-retry grace window (2.0s, 3.5s, 5.0s) so cold/rate-limited images recover
    // smoothly with the loading spinner instead of prematurely flashing Retry.
    LaunchedEffect(isPendingAutoRetry, autoRetryCount) {
        if (isPendingAutoRetry) {
            val waitMs = when (autoRetryCount) {
                1 -> 2000L
                2 -> 3500L
                else -> 5000L
            }
            delay(waitMs)
            imageResult?.let { ImageRepository.clearFailure(it) }
            // Keep active rate-limit cooldown intact on auto-retry; only manual Retry resets it
            isPendingAutoRetry = false
            hasLoadError = false
            retryTrigger++
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
    ) {
        val currentImage = imageResult

        if (!currentImage.isNullOrEmpty() && !hasLoadError) {
            val request = remember(currentImage, offlineOnly, retryTrigger) {
                val builder = ImageRequest.Builder(context)
                    .data(currentImage)
                    .crossfade(120)
                if (retryTrigger > 0) {
                    builder
                        .setParameter("retry_nonce", retryTrigger)
                        .memoryCachePolicy(CachePolicy.WRITE_ONLY)
                }
                if (offlineOnly) {
                    builder.networkCachePolicy(CachePolicy.DISABLED)
                }
                builder.build()
            }
            AsyncImage(
                model = request,
                contentDescription = query,
                contentScale = contentScale,
                modifier = Modifier.fillMaxSize(),
                onLoading = { isLoadingImage = true },
                onSuccess = {
                    isLoadingImage = false
                    isPendingAutoRetry = false
                },
                onError = {
                    isLoadingImage = false
                    if (!offlineOnly && autoRetryCount < 3 && !ImageRepository.isPermanentlyBroken(currentImage)) {
                        autoRetryCount++
                        isPendingAutoRetry = true
                        hasLoadError = true
                    } else if (isThumbnail && !tryFullResFallback && !recordId.isNullOrBlank() && ImageRepository.isPermanentlyBroken(currentImage)) {
                        tryFullResFallback = true
                    } else {
                        hasLoadError = true
                    }
                }
            )
            if (isLoadingImage) {
                ThemedImagePlaceholder(
                    query = query,
                    category = category,
                    isShimmering = false,
                    isLoading = true,
                    modifier = Modifier.fillMaxSize()
                )
            }
        } else {
            val showSpinner = isResolving || isPendingAutoRetry
            ThemedImagePlaceholder(
                query = query,
                category = category,
                isShimmering = false,
                isLoading = showSpinner,
                onRetry = if (!showSpinner && hasLoadError && !currentImage.isNullOrEmpty()) {
                    {
                        ImageRepository.clearFailure(currentImage)
                        if (!recordId.isNullOrBlank()) {
                            ImageRepository.listUrlFor(context, recordId)?.let { ImageRepository.clearFailure(it) }
                            ImageRepository.imageUrlFor(context, recordId)?.let { ImageRepository.clearFailure(it) }
                        }
                        SmartImageFetchInterceptor.resetProxyCooldown()
                        autoRetryCount = 0
                        isPendingAutoRetry = false
                        tryFullResFallback = false
                        hasLoadError = false
                        retryTrigger++
                    }
                } else null,
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}

/**
 * Reusable resilient image loader for Discover, Home, Favorites, Welcome, and Hero cards.
 * Shows a loading spinner while fetching and automatically retries up to 3 times with
 * increasing delays (2.0s, 3.5s, 5.0s) before revealing the manual Retry button.
 */
@Composable
fun SmartNetworkImage(
    url: String?,
    query: String,
    category: String?,
    modifier: Modifier = Modifier,
    fallbackUrl: String? = null,
    previewUrl: String? = null,
    contentScale: ContentScale = ContentScale.Crop,
    offlineOnly: Boolean = false,
    allowRetry: Boolean = true
) {
    val context = LocalContext.current
    var useFallback by remember(url, fallbackUrl) { mutableStateOf(false) }
    var isLoading by remember(url, fallbackUrl) { mutableStateOf(!url.isNullOrBlank()) }
    var loadFailed by remember(url, fallbackUrl) { mutableStateOf(false) }
    var autoRetryCount by remember(url, fallbackUrl) { mutableIntStateOf(0) }
    var isPendingAutoRetry by remember(url, fallbackUrl) { mutableStateOf(false) }
    var retryNonce by remember(url, fallbackUrl) { mutableIntStateOf(0) }
    var previewLoaded by remember(previewUrl) { mutableStateOf(false) }

    val activeUrl = if (useFallback && !fallbackUrl.isNullOrBlank()) fallbackUrl else url
    val hasPreview = !previewUrl.isNullOrBlank() && previewUrl != activeUrl

    LaunchedEffect(isPendingAutoRetry, autoRetryCount) {
        if (isPendingAutoRetry) {
            val waitMs = when (autoRetryCount) {
                1 -> 2000L
                2 -> 3500L
                else -> 5000L
            }
            delay(waitMs)
            activeUrl?.let { ImageRepository.clearFailure(it) }
            // Do NOT reset global cooldown on auto-retry so 429 proxy offload stays active
            isPendingAutoRetry = false
            loadFailed = false
            isLoading = true
            retryNonce++
        }
    }

    Box(modifier = modifier) {
        if (hasPreview) {
            val previewRequest = remember(previewUrl, offlineOnly) {
                ImageRequest.Builder(context)
                    .data(previewUrl)
                    .crossfade(false)
                    .apply {
                        if (offlineOnly) networkCachePolicy(CachePolicy.DISABLED)
                    }
                    .build()
            }
            AsyncImage(
                model = previewRequest,
                contentDescription = null,
                contentScale = contentScale,
                modifier = Modifier.fillMaxSize(),
                onSuccess = { previewLoaded = true }
            )
        }
        if (!activeUrl.isNullOrBlank() && !loadFailed) {
            val request = remember(activeUrl, offlineOnly, retryNonce) {
                ImageRequest.Builder(context)
                    .data(activeUrl)
                    .crossfade(120)
                    .apply {
                        if (retryNonce > 0) {
                            setParameter("retry_nonce", retryNonce)
                            memoryCachePolicy(CachePolicy.WRITE_ONLY)
                        }
                        if (offlineOnly) {
                            networkCachePolicy(CachePolicy.DISABLED)
                        }
                    }
                    .build()
            }
            AsyncImage(
                model = request,
                contentDescription = query,
                contentScale = contentScale,
                modifier = Modifier.fillMaxSize(),
                onLoading = { isLoading = true },
                onSuccess = {
                    isLoading = false
                    isPendingAutoRetry = false
                },
                onError = {
                    isLoading = false
                    if (!offlineOnly && autoRetryCount < 3 && !ImageRepository.isPermanentlyBroken(activeUrl)) {
                        autoRetryCount++
                        isPendingAutoRetry = true
                        loadFailed = true
                    } else if (!useFallback &&
                        !fallbackUrl.isNullOrBlank() &&
                        fallbackUrl != url &&
                        url != null &&
                        ImageRepository.isPermanentlyBroken(url)
                    ) {
                        useFallback = true
                        isLoading = true
                    } else {
                        loadFailed = true
                    }
                }
            )
            if (isLoading && !previewLoaded) {
                ThemedImagePlaceholder(
                    query = query,
                    category = category,
                    isShimmering = false,
                    isLoading = true,
                    modifier = Modifier.fillMaxSize()
                )
            }
        } else if (!previewLoaded) {
            val stillTrying = isPendingAutoRetry
            ThemedImagePlaceholder(
                query = query,
                category = category,
                isShimmering = false,
                isLoading = stillTrying,
                onRetry = if (!stillTrying && allowRetry && (!url.isNullOrBlank() || !fallbackUrl.isNullOrBlank())) {
                    {
                        url?.let { ImageRepository.clearFailure(it) }
                        fallbackUrl?.let { ImageRepository.clearFailure(it) }
                        SmartImageFetchInterceptor.resetProxyCooldown()
                        autoRetryCount = 0
                        isPendingAutoRetry = false
                        useFallback = false
                        loadFailed = false
                        isLoading = true
                        retryNonce++
                    }
                } else null,
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}

@Composable
fun ThemedImagePlaceholder(
    query: String,
    category: String?,
    modifier: Modifier = Modifier,
    isShimmering: Boolean = true,
    isLoading: Boolean = false,
    onRetry: (() -> Unit)? = null
) {
    val alpha = if (isShimmering) {
        val transition = rememberInfiniteTransition(label = "shimmer")
        val animatedAlpha by transition.animateFloat(
            initialValue = 0.4f,
            targetValue = 0.8f,
            animationSpec = infiniteRepeatable(
                animation = tween(1200, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "alpha"
        )
        animatedAlpha
    } else {
        0.7f
    }

    val icon: ImageVector = remember(category, query) {
        val cat = (category ?: "").lowercase()
        val q = query.lowercase()
        when {
            cat.contains("food") || cat.contains("culinary") || q.contains("thali") ||
                    q.contains("curry") || q.contains("dish") || q.contains("biryani") ||
                    q.contains("fish") || q.contains("snack") || q.contains("coffee") || q.contains("tea") ->
                Icons.Default.Restaurant
            cat.contains("spiritual") || q.contains("temple") || q.contains("darshan") || q.contains("shrine") ->
                Icons.Default.TempleHindu
            cat.contains("heritage") || q.contains("fort") || q.contains("palace") || q.contains("caves") ->
                Icons.Default.Fort
            cat.contains("adventure") || q.contains("trek") || q.contains("safari") ->
                Icons.Default.DirectionsRun
            cat.contains("nature") || q.contains("falls") || q.contains("valley") || q.contains("lake") ->
                Icons.Default.Landscape
            cat.contains("culture") || q.contains("art") || q.contains("craft") ->
                Icons.Default.Palette
            else ->
                Icons.Default.Place
        }
    }

    val compactTextStyle = TextStyle(platformStyle = PlatformTextStyle(includeFontPadding = false))

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(
                        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = alpha),
                        MaterialTheme.colorScheme.surfaceVariant
                    )
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        if (isLoading) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
            ) {
                CircularProgressIndicator(
                    modifier = Modifier.size(22.dp),
                    strokeWidth = 2.5.dp,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Loading image…",
                    style = compactTextStyle.copy(
                        fontSize = 11.sp,
                        lineHeight = 14.sp,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.85f)
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        } else {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.8f),
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = (category ?: "DISCOVER").uppercase(),
                    style = compactTextStyle.copy(
                        fontFamily = JetBrainsMono,
                        fontSize = 9.5.sp,
                        lineHeight = 12.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.8.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.9f)
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = query,
                    style = compactTextStyle.copy(
                        fontSize = 11.sp,
                        lineHeight = 14.sp,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.72f)
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center
                )
                if (onRetry != null) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier
                            .height(28.dp)
                            .clip(RoundedCornerShape(50))
                            .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.94f))
                            .border(
                                BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.65f)),
                                RoundedCornerShape(50)
                            )
                            .clickable { onRetry() }
                            .padding(horizontal = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Retry loading image",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = "Retry",
                            style = compactTextStyle.copy(
                                fontSize = 11.5.sp,
                                lineHeight = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.primary
                            ),
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }
            }
        }
    }
}
