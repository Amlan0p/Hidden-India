package `in`.hiddenindia.app

import android.app.Application
import coil.Coil
import coil.EventListener
import coil.ImageLoader
import coil.ImageLoaderFactory
import coil.decode.SvgDecoder
import coil.disk.DiskCache
import coil.memory.MemoryCache
import coil.network.HttpException
import coil.request.ErrorResult
import coil.request.ImageRequest
import coil.request.SuccessResult
import `in`.hiddenindia.app.data.BrokenImageInterceptor
import `in`.hiddenindia.app.data.ImageDiagnostics
import `in`.hiddenindia.app.data.ImageRepository
import `in`.hiddenindia.app.data.OfflineImageInterceptor
import okhttp3.ConnectionPool
import okhttp3.Dispatcher
import okhttp3.Dns
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.Protocol
import okhttp3.Response
import java.io.IOException
import java.net.Inet4Address
import java.net.InetAddress
import java.net.SocketTimeoutException
import java.net.URLEncoder
import java.util.concurrent.TimeUnit

/**
 * Global application class configuring Coil 2.7.0 image loading pipeline for Hidden India:
 * - HTTP/2 multiplexing + warm ConnectionPool to avoid repeated TLS handshakes on mobile networks
 * - IPv4-first DNS sorting to avoid broken IPv6 carrier stalls on upload.wikimedia.org
 * - RGB_565 decoding for half memory & faster bitmap decode on opaque photos
 * - 250 MB persistent disk cache + memory cache with stable original URL keys
 * - Direct-CDN-first fetch with circuit-broken backend image proxy fallback
 * - Offline image interception for downloaded packs
 * - Real-time non-intrusive diagnostics tracking
 */
class HiddenIndiaApplication : Application(), ImageLoaderFactory {

    override fun onCreate() {
        super.onCreate()
        Coil.setImageLoader(this)
    }

    override fun newImageLoader(): ImageLoader {
        val dispatcher = Dispatcher().apply {
            maxRequests = 32
            // Higher limit lets proxy-offloaded calls bypass the original Wikimedia host queue
            maxRequestsPerHost = 8
        }

        // Prefer IPv4 addresses first while keeping IPv6 as fallback (avoids Indian carrier IPv6 stalls)
        val ipv4FirstDns = object : Dns {
            override fun lookup(hostname: String): List<InetAddress> {
                val addresses = Dns.SYSTEM.lookup(hostname)
                val v4 = addresses.filterIsInstance<Inet4Address>()
                val others = addresses.filter { it !is Inet4Address }
                return v4 + others
            }
        }

        val okHttpClient = OkHttpClient.Builder()
            .dispatcher(dispatcher)
            .dns(ipv4FirstDns)
            .connectionPool(ConnectionPool(16, 5, TimeUnit.MINUTES))
            .protocols(listOf(Protocol.HTTP_2, Protocol.HTTP_1_1))
            .retryOnConnectionFailure(true)
            // 1. Wikimedia-compliant User-Agent and image format negotiation
            .addInterceptor { chain ->
                val originalRequest = chain.request()
                val requestWithHeaders = originalRequest.newBuilder()
                    .header("User-Agent", "HiddenIndiaAndroid/2.0 (https://hiddenindia.in; contact@hiddenindia.in) Coil/2.7.0")
                    .header("Accept", "image/avif,image/webp,image/apng,image/svg+xml,image/*,*/*;q=0.8")
                    .build()
                chain.proceed(requestWithHeaders)
            }
            // 2. Direct-CDN-first fetch with HTTP 429 cooldown offload to backend proxy
            .addInterceptor(SmartImageFetchInterceptor(BuildConfig.API_BASE_URL))
            .connectTimeout(5, TimeUnit.SECONDS)
            .readTimeout(10, TimeUnit.SECONDS)
            .writeTimeout(8, TimeUnit.SECONDS)
            .build()

        return ImageLoader.Builder(this)
            .okHttpClient(okHttpClient)
            .allowRgb565(true)
            .crossfade(120)
            .respectCacheHeaders(false) // aggressively cache Wikimedia thumbnails on disk to avoid re-downloading
            .memoryCache {
                MemoryCache.Builder(this)
                    .maxSizePercent(0.25)
                    .strongReferencesEnabled(true)
                    .build()
            }
            .diskCache {
                DiskCache.Builder()
                    .directory(cacheDir.resolve("coil_disk_cache"))
                    .maxSizeBytes(250L * 1024 * 1024) // 250 MB persistent cache
                    .build()
            }
            .eventListener(object : EventListener {
                override fun onSuccess(request: ImageRequest, result: SuccessResult) {
                    val url = request.data as? String ?: return
                    ImageDiagnostics.recordSuccess(url, result.dataSource)
                }

                override fun onError(request: ImageRequest, result: ErrorResult) {
                    val url = request.data as? String ?: return
                    val throwable = result.throwable
                    val statusCode = if (throwable is HttpException) throwable.response.code else -1
                    val errorMsg = throwable.message

                    // Record failure in diagnostics and classify permanency
                    ImageRepository.markFailure(url, statusCode, errorMsg)
                    ImageRepository.reportLoadFailure(this@HiddenIndiaApplication, url)
                }
            })
            .components {
                add(BrokenImageInterceptor())
                add(OfflineImageInterceptor(this@HiddenIndiaApplication))
                add(SvgDecoder.Factory())
            }
            .build()
    }
}

/**
 * Fetches Wikimedia/Unsplash images directly from the CDN edge first for lowest latency.
 *
 * Wikimedia Commons enforces per-IP rate limits (HTTP 429 + Retry-After ~11s) on cold
 * thumbnail requests. Direct Wikimedia calls are gated by a Semaphore(4) while the
 * OkHttp Dispatcher allows 8 per host so requests offloaded to /api/image-proxy during
 * a 429 cooldown run immediately without waiting behind the original Wikimedia host queue.
 */
class SmartImageFetchInterceptor(private val baseUrl: String) : Interceptor {
    companion object {
        private val ALLOWED_PROXY_HOSTS = setOf("upload.wikimedia.org", "images.unsplash.com")
        private const val PROXY_COOLDOWN_MS = 60_000L
        private const val DEFAULT_RATE_LIMIT_COOLDOWN_MS = 10_000L
        private const val MAX_RATE_LIMIT_COOLDOWN_MS = 15_000L
        private val directLimiter = java.util.concurrent.Semaphore(4, true)
        @Volatile private var proxyDisabledUntilMs = 0L
        @Volatile private var directCooldownUntilMs = 0L

        fun resetProxyCooldown() {
            proxyDisabledUntilMs = 0L
            directCooldownUntilMs = 0L
        }
    }

    private fun parseRetryAfterMs(response: Response): Long {
        val header = response.header("Retry-After")?.trim() ?: return DEFAULT_RATE_LIMIT_COOLDOWN_MS
        val seconds = header.toLongOrNull() ?: return DEFAULT_RATE_LIMIT_COOLDOWN_MS
        return (seconds * 1000L).coerceIn(2_000L, MAX_RATE_LIMIT_COOLDOWN_MS)
    }

    override fun intercept(chain: Interceptor.Chain): Response {
        val originalRequest = chain.request()
        val originalUrl = originalRequest.url.toString()
        val host = originalRequest.url.host
        val isProxyEligible = host in ALLOWED_PROXY_HOSTS &&
            !originalUrl.contains("/api/image-proxy") &&
            baseUrl.isNotBlank()

        val now = System.currentTimeMillis()
        val proxyAvailable = isProxyEligible && now >= proxyDisabledUntilMs
        val directRateLimited = isProxyEligible && now < directCooldownUntilMs

        // Helper to attempt a single fetch via the backend image proxy
        fun tryProxy(): Response? {
            if (!proxyAvailable || chain.call().isCanceled()) return null
            val encodedTarget = try {
                URLEncoder.encode(originalUrl, "UTF-8")
            } catch (_: Exception) {
                null
            } ?: return null
            val proxyUrl = "${baseUrl.trimEnd('/')}/api/image-proxy?url=$encodedTarget"
            val proxyRequest = originalRequest.newBuilder()
                .url(proxyUrl)
                .header("X-Target-Image-Host", host)
                .build()
            return try {
                val proxyResponse = chain.proceed(proxyRequest)
                if (proxyResponse.isSuccessful) {
                    ImageDiagnostics.recordProxySuccess(originalUrl)
                    proxyResponse
                } else {
                    ImageDiagnostics.recordProxyFallback(originalUrl, proxyResponse.code, "Proxy returned ${proxyResponse.code}")
                    // Only disable proxy when the proxy itself is down/sleeping (5xx), not on upstream 429
                    if (proxyResponse.code >= 500) {
                        proxyDisabledUntilMs = System.currentTimeMillis() + PROXY_COOLDOWN_MS
                    }
                    proxyResponse.close()
                    null
                }
            } catch (e: Exception) {
                proxyDisabledUntilMs = System.currentTimeMillis() + PROXY_COOLDOWN_MS
                ImageDiagnostics.recordProxyFallback(originalUrl, -1, e.message)
                null
            }
        }

        // If Wikimedia recently rate-limited this device IP, go straight to proxy first
        if (directRateLimited && proxyAvailable) {
            tryProxy()?.let { return it }
        }

        // 1. Direct CDN fetch (fast path), gated to 4 concurrent calls to avoid 429 bursts
        var directResponse: Response? = null
        var directError: IOException? = null
        var acquired = false
        try {
            if (isProxyEligible) {
                directLimiter.acquire()
                acquired = true
            }
            directResponse = chain.proceed(originalRequest)
            if (directResponse.isSuccessful) {
                return directResponse
            }
            // Permanent 404/410: return immediately without wasting time on retry or proxy
            if (directResponse.code == 404 || directResponse.code == 410) {
                return directResponse
            }
            if (directResponse.code == 429 && isProxyEligible) {
                // Record per-IP rate-limit cooldown so sibling requests immediately use the proxy IP
                val cooldownMs = parseRetryAfterMs(directResponse)
                directCooldownUntilMs = System.currentTimeMillis() + cooldownMs
                ImageDiagnostics.recordRetry(originalUrl, 1, false)
            }
        } catch (e: SocketTimeoutException) {
            directError = e
        } catch (e: IOException) {
            directError = e
            if (chain.call().isCanceled()) throw e
        } finally {
            if (acquired) directLimiter.release()
        }

        // 2. Fallback to backend image proxy (separate IP + server cache)
        if (proxyAvailable && !directRateLimited) {
            tryProxy()?.let { proxyResp ->
                directResponse?.close()
                return proxyResp
            }
        }

        // 3. Final short retry on direct if it was a transient 502-504 (not long-blocked 429)
        if (directResponse != null && directResponse.code in 502..504 && !chain.call().isCanceled()) {
            try {
                Thread.sleep(300L)
                directResponse.close()
                val retryResp = chain.proceed(originalRequest)
                if (retryResp.isSuccessful) ImageDiagnostics.recordRetry(originalUrl, 1, true)
                return retryResp
            } catch (e: IOException) {
                directError = e
            }
        }

        if (directResponse != null) return directResponse
        throw directError ?: IOException("Failed to load image: $originalUrl")
    }
}
