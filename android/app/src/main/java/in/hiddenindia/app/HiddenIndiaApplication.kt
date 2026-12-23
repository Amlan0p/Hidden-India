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
import okhttp3.Dispatcher
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.Response
import java.io.IOException
import java.net.SocketTimeoutException
import java.net.URLEncoder
import java.util.concurrent.TimeUnit

/**
 * Global application class configuring Coil 2.7.0 image loading pipeline for Hidden India:
 * - 250 MB persistent disk cache + memory cache with stable original URL keys
 * - Backend image proxy interceptor with seamless Wikimedia direct fallback
 * - Transient failure retry with exponential backoff (handles 429 rate limits, 5xx server issues, timeouts)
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
            maxRequests = 48
            maxRequestsPerHost = 12
        }

        val okHttpClient = OkHttpClient.Builder()
            .dispatcher(dispatcher)
            // 1. Wikimedia-compliant User-Agent and image format negotiation
            .addInterceptor { chain ->
                val originalRequest = chain.request()
                val requestWithHeaders = originalRequest.newBuilder()
                    .header("User-Agent", "HiddenIndiaAndroid/2.0 (https://hiddenindia.in; contact@hiddenindia.in) Coil/2.7.0")
                    .header("Accept", "image/avif,image/webp,image/apng,image/svg+xml,image/*,*/*;q=0.8")
                    .build()
                chain.proceed(requestWithHeaders)
            }
            // 2. Direct-CDN-first fetch with single transient retry and circuit-broken proxy fallback
            .addInterceptor(SmartImageFetchInterceptor(BuildConfig.API_BASE_URL))
            .connectTimeout(6, TimeUnit.SECONDS)
            .readTimeout(10, TimeUnit.SECONDS)
            .writeTimeout(10, TimeUnit.SECONDS)
            .build()

        return ImageLoader.Builder(this)
            .okHttpClient(okHttpClient)
            .crossfade(true)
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
 * Fetches Wikimedia/Unsplash images directly from the CDN edge first for lowest latency
 * (avoiding cold-start delays on Render free-tier proxy). Falls back once to the backend
 * /api/image-proxy if direct access fails (e.g. 403/429/5xx/network error), guarded by a
 * 60-second circuit breaker so a sleeping/unavailable proxy never stalls image loading.
 */
class SmartImageFetchInterceptor(private val baseUrl: String) : Interceptor {
    companion object {
        private val ALLOWED_PROXY_HOSTS = setOf("upload.wikimedia.org", "images.unsplash.com")
        private const val PROXY_COOLDOWN_MS = 60_000L
        @Volatile private var proxyDisabledUntilMs = 0L

        fun resetProxyCooldown() {
            proxyDisabledUntilMs = 0L
        }
    }

    override fun intercept(chain: Interceptor.Chain): Response {
        val originalRequest = chain.request()
        val originalUrl = originalRequest.url.toString()
        val host = originalRequest.url.host

        // 1. Direct CDN fetch (fast path) with at most 1 short retry on transient rate-limit/5xx
        var directResponse: Response? = null
        var directError: IOException? = null
        for (attempt in 0..1) {
            try {
                directResponse?.close()
                directResponse = chain.proceed(originalRequest)
                if (directResponse.isSuccessful) {
                    if (attempt > 0) ImageDiagnostics.recordRetry(originalUrl, attempt, true)
                    return directResponse
                }
                // Permanent 404/410: return immediately without wasting time on retry or proxy
                if (directResponse.code == 404 || directResponse.code == 410) {
                    return directResponse
                }
                if (attempt == 0 && (directResponse.code == 429 || directResponse.code in 502..504)) {
                    Thread.sleep(250L)
                    ImageDiagnostics.recordRetry(originalUrl, 1, false)
                    continue
                }
                break
            } catch (e: SocketTimeoutException) {
                directError = e
                break
            } catch (e: IOException) {
                directError = e
                if (chain.call().isCanceled()) throw e
                break
            }
        }

        val shouldTryProxy = host in ALLOWED_PROXY_HOSTS &&
            !originalUrl.contains("/api/image-proxy") &&
            baseUrl.isNotBlank() &&
            System.currentTimeMillis() >= proxyDisabledUntilMs &&
            !chain.call().isCanceled()

        // 2. Circuit-broken fallback to backend image proxy when direct CDN was blocked/failed
        if (shouldTryProxy) {
            val encodedTarget = try {
                URLEncoder.encode(originalUrl, "UTF-8")
            } catch (_: Exception) {
                null
            }
            if (encodedTarget != null) {
                val proxyUrl = "${baseUrl.trimEnd('/')}/api/image-proxy?url=$encodedTarget"
                val proxyRequest = originalRequest.newBuilder()
                    .url(proxyUrl)
                    .header("X-Target-Image-Host", host)
                    .build()
                try {
                    val proxyResponse = chain.proceed(proxyRequest)
                    if (proxyResponse.isSuccessful) {
                        directResponse?.close()
                        ImageDiagnostics.recordProxySuccess(originalUrl)
                        return proxyResponse
                    }
                    ImageDiagnostics.recordProxyFallback(originalUrl, proxyResponse.code, "Proxy returned ${proxyResponse.code}")
                    if (proxyResponse.code >= 500 || proxyResponse.code == 429) {
                        proxyDisabledUntilMs = System.currentTimeMillis() + PROXY_COOLDOWN_MS
                    }
                    proxyResponse.close()
                } catch (e: Exception) {
                    proxyDisabledUntilMs = System.currentTimeMillis() + PROXY_COOLDOWN_MS
                    ImageDiagnostics.recordProxyFallback(originalUrl, -1, e.message)
                }
            }
        }

        if (directResponse != null) return directResponse
        throw directError ?: IOException("Failed to load image: $originalUrl")
    }
}
