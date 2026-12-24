package `in`.hiddenindia.app.data

import android.content.Context
import coil.Coil
import `in`.hiddenindia.app.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import kotlinx.coroutines.withContext
import okhttp3.ConnectionPool
import okhttp3.Dispatcher
import okhttp3.Dns
import okhttp3.OkHttpClient
import okhttp3.Protocol
import okhttp3.Request
import java.io.File
import java.net.Inet4Address
import java.net.InetAddress
import java.net.URLEncoder
import java.security.MessageDigest
import java.util.concurrent.TimeUnit

/**
 * Manages caching and offline persistence of destination imagery (cover images,
 * places of interest, authentic local food dishes, and local experiences).
 *
 * Optimised for fast offline bundle downloads:
 * - Reuses images already present in Coil's disk cache in 0 ms (zero network bytes).
 * - Continuous Semaphore(6) worker pool (no head-of-line barrier batches or artificial sleep).
 * - HTTP/2 + keep-alive ConnectionPool + IPv4-first DNS + tight connect/read timeouts.
 * - Falls back to the backend /api/image-proxy on HTTP 429 rate-limit bursts.
 */
object OfflineImageCache {

    private const val CONCURRENCY = 6
    private const val DEFAULT_RATE_LIMIT_COOLDOWN_MS = 10_000L
    private const val MAX_RATE_LIMIT_COOLDOWN_MS = 15_000L
    private val ALLOWED_PROXY_HOSTS = setOf("upload.wikimedia.org", "images.unsplash.com")
    @Volatile private var directCooldownUntilMs = 0L

    private val client: OkHttpClient = OkHttpClient.Builder()
        .dispatcher(Dispatcher().apply {
            maxRequests = 16
            maxRequestsPerHost = 8
        })
        .dns(object : Dns {
            override fun lookup(hostname: String): List<InetAddress> {
                val addresses = Dns.SYSTEM.lookup(hostname)
                val v4 = addresses.filterIsInstance<Inet4Address>()
                val others = addresses.filter { it !is Inet4Address }
                return v4 + others
            }
        })
        .connectionPool(ConnectionPool(16, 5, TimeUnit.MINUTES))
        .protocols(listOf(Protocol.HTTP_2, Protocol.HTTP_1_1))
        .retryOnConnectionFailure(true)
        .connectTimeout(5, TimeUnit.SECONDS)
        .readTimeout(10, TimeUnit.SECONDS)
        .followRedirects(true)
        .build()

    fun imageDir(context: Context): File =
        File(context.filesDir, "offline_images").apply { if (!exists()) mkdirs() }

    private fun urlToFilename(url: String): String {
        val md = MessageDigest.getInstance("MD5")
        val digest = md.digest(url.toByteArray(Charsets.UTF_8))
        val hex = digest.joinToString("") { "%02x".format(it) }
        val ext = url.substringBefore("?").substringAfterLast(".", "").lowercase()
        val safeExt = if (ext in listOf("jpg", "jpeg", "png", "webp", "gif", "svg")) ".$ext" else ".jpg"
        return "$hex$safeExt"
    }

    fun getImageFile(context: Context, url: String): File =
        File(imageDir(context), urlToFilename(url))

    fun isImageCached(context: Context, url: String): Boolean {
        if (url.isBlank() || (!url.startsWith("http://") && !url.startsWith("https://"))) return false
        val file = getImageFile(context, url)
        return file.exists() && file.length() > 0
    }

    /**
     * Extracts sized thumbnail URLs for a destination (500px listImage + 960px hero cover),
     * avoiding redundant multi-megabyte full-resolution originals.
     */
    fun getAllImageUrlsForDestination(destination: Destination): List<String> {
        val urls = linkedSetOf<String>()
        destination.listImage.takeIf { it.isNotBlank() && it.startsWith("http") }?.let { urls.add(it) }
        ImageRepository.heroUrlFor(destination.coverImage)
            ?.takeIf { it.isNotBlank() && it.startsWith("http") }
            ?.let { urls.add(it) }

        destination.places.forEach { place ->
            place.listImage.takeIf { it.isNotBlank() && it.startsWith("http") }?.let { urls.add(it) }
        }
        destination.localFoods.forEach { food ->
            food.listImage?.takeIf { it.isNotBlank() && it.startsWith("http") }?.let { urls.add(it) }
        }
        destination.localExperiences.forEach { exp ->
            exp.listImage?.takeIf { it.isNotBlank() && it.startsWith("http") }?.let { urls.add(it) }
        }
        return urls.toList()
    }

    private fun copyFromCoilDiskCache(context: Context, url: String, dest: File): Boolean {
        val temp = File(dest.parentFile, "${dest.name}.${Thread.currentThread().id}.coil.tmp")
        return try {
            val diskCache = Coil.imageLoader(context).diskCache ?: return false
            val copied = diskCache.openSnapshot(url)?.use { snapshot ->
                val dataFile = snapshot.data.toFile()
                if (!dataFile.exists() || dataFile.length() == 0L) return@use false
                dataFile.inputStream().use { input ->
                    temp.outputStream().use { output -> input.copyTo(output) }
                }
                temp.exists() && temp.length() > 0L
            } ?: false
            if (copied) {
                commitTempFile(temp, dest)
            } else {
                temp.delete()
                false
            }
        } catch (_: Exception) {
            try { temp.delete() } catch (_: Exception) { }
            false
        }
    }

    private fun commitTempFile(temp: File, dest: File): Boolean {
        return if (temp.exists() && temp.length() > 0) {
            if (dest.exists()) dest.delete()
            val renamed = temp.renameTo(dest)
            if (!renamed) {
                temp.copyTo(dest, overwrite = true)
                temp.delete()
            }
            true
        } else {
            temp.delete()
            false
        }
    }

    private fun parseRetryAfterMs(header: String?): Long {
        val seconds = header?.trim()?.toLongOrNull() ?: return DEFAULT_RATE_LIMIT_COOLDOWN_MS
        return (seconds * 1000L).coerceIn(2_000L, MAX_RATE_LIMIT_COOLDOWN_MS)
    }

    private fun downloadUrlToFile(url: String, temp: File): Int {
        val request = Request.Builder()
            .url(url)
            .header("User-Agent", "HiddenIndiaAndroid/2.0 (https://hiddenindia.in; contact@hiddenindia.in)")
            .header("Accept", "image/webp,image/png,image/jpeg,image/*;q=0.8")
            .build()
        client.newCall(request).execute().use { response ->
            if (!response.isSuccessful) {
                if (response.code == 429) {
                    directCooldownUntilMs = System.currentTimeMillis() + parseRetryAfterMs(response.header("Retry-After"))
                }
                return response.code
            }
            val body = response.body ?: return -1
            body.byteStream().use { input ->
                temp.outputStream().use { output -> input.copyTo(output) }
            }
            return response.code
        }
    }

    /**
     * Downloads an individual image to disk atomically via a temporary file.
     * Checks OfflineImageCache first, then Coil's disk cache, then direct CDN,
     * falling back to /api/image-proxy if Wikimedia rate-limits (HTTP 429).
     */
    suspend fun fetchAndCacheImage(context: Context, url: String): Boolean = withContext(Dispatchers.IO) {
        if (url.isBlank() || (!url.startsWith("http://") && !url.startsWith("https://"))) return@withContext false
        val dest = getImageFile(context, url)
        if (dest.exists() && dest.length() > 0) return@withContext true

        // Fast path: reuse image already downloaded by Coil while browsing
        if (copyFromCoilDiskCache(context, url, dest)) return@withContext true

        val temp = File(dest.parentFile, "${dest.name}.${System.nanoTime()}.tmp")
        try {
            val host = try { java.net.URI(url).host.orEmpty() } catch (_: Exception) { "" }
            val canProxy = host in ALLOWED_PROXY_HOSTS && BuildConfig.API_BASE_URL.isNotBlank()
            val proxyUrl = if (canProxy) {
                try {
                    "${BuildConfig.API_BASE_URL.trimEnd('/')}/api/image-proxy?url=${URLEncoder.encode(url, "UTF-8")}"
                } catch (_: Exception) { null }
            } else null

            val tryProxyFirst = canProxy && proxyUrl != null && System.currentTimeMillis() < directCooldownUntilMs
            if (tryProxyFirst) {
                val proxyCode = downloadUrlToFile(proxyUrl!!, temp)
                if (proxyCode in 200..299 && commitTempFile(temp, dest)) return@withContext true
                temp.delete()
            }

            val code = downloadUrlToFile(url, temp)
            if (code in 200..299) {
                return@withContext commitTempFile(temp, dest)
            }
            temp.delete()

            // Fallback to proxy on HTTP 429 or transient 5xx
            if (!tryProxyFirst && proxyUrl != null && (code == 429 || code in 500..504)) {
                val proxyCode = downloadUrlToFile(proxyUrl, temp)
                if (proxyCode in 200..299) {
                    return@withContext commitTempFile(temp, dest)
                }
                temp.delete()
            }
            false
        } catch (_: Exception) {
            try { temp.delete() } catch (_: Exception) { }
            false
        }
    }

    /** Record IDs of this destination's items that carry no stored image URL. */
    private fun recordIdsWithoutStoredImage(destination: Destination): List<String> {
        val ids = mutableListOf<String>()
        if (destination.coverImage.isBlank()) ids.add(destination.id)
        destination.places.forEach { if (it.image.isBlank()) ids.add(it.id) }
        destination.localFoods.forEach { f -> val id = f.id; if (f.image.isNullOrBlank() && !id.isNullOrBlank()) ids.add(id) }
        destination.localExperiences.forEach { if (it.image.isNullOrBlank()) ids.add(it.id) }
        return ids
    }

    /**
     * Stored image URLs plus, for any record without one, the verified URL from the image
     * database looked up by the EXACT record ID (null = no verified image = nothing to download).
     */
    fun getAllImageUrlsForDestination(context: Context, destination: Destination): List<String> {
        val urls = getAllImageUrlsForDestination(destination).toMutableList()
        for (id in recordIdsWithoutStoredImage(destination)) {
            val url = ImageRepository.imageUrlFor(context, id)
            if (!url.isNullOrBlank() && url.startsWith("http") && !urls.contains(url)) urls.add(url)
        }
        return urls
    }

    /**
     * Downloads all verified images for a destination using a continuous Semaphore pool
     * (no batch barriers or artificial pauses), reporting progress as each finishes.
     */
    suspend fun downloadImagesForDestination(
        context: Context,
        destination: Destination,
        onProgress: ((done: Int, total: Int) -> Unit)? = null
    ): Pair<Int, Int> = withContext(Dispatchers.IO) {
        val urls = getAllImageUrlsForDestination(context, destination)
        if (urls.isEmpty()) return@withContext 0 to 0

        val semaphore = Semaphore(CONCURRENCY)
        val succeeded = java.util.concurrent.atomic.AtomicInteger(0)
        val failed = java.util.concurrent.atomic.AtomicInteger(0)
        val done = java.util.concurrent.atomic.AtomicInteger(0)

        coroutineScope {
            urls.map { url ->
                async {
                    val ok = semaphore.withPermit { fetchAndCacheImage(context, url) }
                    if (ok) succeeded.incrementAndGet() else failed.incrementAndGet()
                    onProgress?.invoke(done.incrementAndGet(), urls.size)
                }
            }.awaitAll()
        }

        succeeded.get() to failed.get()
    }

    /**
     * Deletes cached images for this destination that are not in use by other downloaded destinations.
     */
    fun deleteCachedImagesForDestination(
        context: Context,
        destination: Destination,
        remainingDownloadedDestinations: List<Destination>
    ) {
        val thisUrls = getAllImageUrlsForDestination(context, destination).toSet()
        val otherUrls = remainingDownloadedDestinations.flatMap { getAllImageUrlsForDestination(context, it) }.toSet()

        for (url in thisUrls) {
            if (!otherUrls.contains(url)) {
                try {
                    val file = getImageFile(context, url)
                    if (file.exists()) file.delete()
                } catch (_: Exception) { }
            }
        }
    }

    /**
     * Calculates the total storage size of all cached offline images in bytes.
     */
    fun getTotalCachedImagesSize(context: Context): Long {
        val dir = imageDir(context)
        return dir.listFiles()?.filter { it.isFile && !it.name.endsWith(".tmp") }?.sumOf { it.length() } ?: 0L
    }
}
