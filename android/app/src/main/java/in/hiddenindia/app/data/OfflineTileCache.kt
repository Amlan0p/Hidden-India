package `in`.hiddenindia.app.data

import android.content.Context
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
import java.util.concurrent.TimeUnit
import kotlin.math.ln
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.tan

/**
 * Downloads real OSM raster tiles covering a destination to local storage so MapViewer's
 * WebView serves them offline via shouldInterceptRequest.
 *
 * Optimised for speed while staying polite to OpenStreetMap tile servers:
 * - Full bbox at zoom 11..13 (~153 tiles) + street-level zoom 14 core around destination
 *   center & key place pins (~11 extra tiles) = ~164 tiles avg vs ~551 previously (3.4× fewer).
 * - Continuous Semaphore(6) worker pool (removes 138 blocking batch barriers + 13.8s sleep).
 * - HTTP/2 + ConnectionPool + IPv4-first DNS + tight connect/read timeouts.
 */
object OfflineTileCache {

    const val MIN_TILE_ZOOM = 11
    const val MAX_TILE_ZOOM = 14
    const val OVERVIEW_MAX_ZOOM = 13
    private const val CONCURRENCY = 6
    private const val ESTIMATED_BYTES_PER_TILE = 18_000L

    private val subdomains = listOf("a", "b", "c")
    private val client = OkHttpClient.Builder()
        .dispatcher(Dispatcher().apply {
            maxRequests = 12
            maxRequestsPerHost = 6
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
        .build()

    data class TileCoord(val z: Int, val x: Int, val y: Int)

    private fun lonToTileX(lon: Double, z: Int): Int =
        Math.floor((lon + 180.0) / 360.0 * 2.0.pow(z)).toInt()

    private fun latToTileY(lat: Double, z: Int): Int {
        val latRad = Math.toRadians(lat)
        return Math.floor((1.0 - ln(tan(latRad) + 1.0 / Math.cos(latRad)) / Math.PI) / 2.0 * 2.0.pow(z)).toInt()
    }

    /** All tiles needed to cover a [minLat, minLng, maxLat, maxLng] box across a zoom range. */
    fun computeTileList(bbox: List<Double>, minZoom: Int = MIN_TILE_ZOOM, maxZoom: Int = MAX_TILE_ZOOM): List<TileCoord> {
        if (bbox.size < 4) return emptyList()
        val (minLat, minLng, maxLat, maxLng) = listOf(bbox[0], bbox[1], bbox[2], bbox[3])
        val tiles = mutableListOf<TileCoord>()
        for (z in minZoom..maxZoom) {
            val xMin = lonToTileX(minLng, z)
            val xMax = lonToTileX(maxLng, z)
            val yMin = latToTileY(maxLat, z)
            val yMax = latToTileY(minLat, z)
            for (x in min(xMin, xMax)..max(xMin, xMax)) {
                for (y in min(yMin, yMax)..max(yMin, yMax)) {
                    tiles.add(TileCoord(z, x, y))
                }
            }
        }
        return tiles
    }

    /**
     * Fast, black-screen-free offline tile set for a destination:
     * - z8..10 overview covering the union of osmBoundingBox + all place/food/experience pins
     *   (+0.04° padding) so wide destinations (Kutch, Pangong, Nubra, etc.) never open blank
     *   when fitBounds zooms out past z11.
     * - z11..13 covering osmBoundingBox, plus 3×3 tiles at z11..12 around every pin.
     * - z14 street-level tiles (3×3 around center + every place/food/experience pin).
     * ~182 tiles avg vs ~551 previously (still 3× fewer tiles with full initial visibility).
     */
    fun computeOptimizedTileList(destination: Destination): List<TileCoord> {
        val bbox = destination.osmBoundingBox ?: return emptyList()
        if (bbox.size < 4) return emptyList()

        val points = mutableListOf(destination.coordinates)
        destination.places.forEach { it.coordinates?.let { c -> points.add(c) } }
        destination.localFoods.forEach { it.coordinates?.let { c -> points.add(c) } }
        destination.localExperiences.forEach { it.coordinates?.let { c -> points.add(c) } }

        val minLat = min(bbox[0], points.minOf { it.lat })
        val maxLat = max(bbox[2], points.maxOf { it.lat })
        val minLng = min(bbox[1], points.minOf { it.lng })
        val maxLng = max(bbox[3], points.maxOf { it.lng })
        val pad = 0.04

        val result = linkedSetOf<TileCoord>()
        // Wide overview zoom levels so fitBounds never lands on missing tiles
        val overviewBox = listOf(minLat - pad, minLng - pad, maxLat + pad, maxLng + pad)
        result.addAll(computeTileList(overviewBox, 8, 10))

        // Full core bounding box at z11..13
        result.addAll(computeTileList(bbox, MIN_TILE_ZOOM, OVERVIEW_MAX_ZOOM))

        // Surrounding context for any pins located outside the center osmBoundingBox
        points.forEach { pc ->
            for (z in 11..12) {
                val px = lonToTileX(pc.lng, z)
                val py = latToTileY(pc.lat, z)
                for (dx in -1..1) {
                    for (dy in -1..1) {
                        result.add(TileCoord(z, px + dx, py + dy))
                    }
                }
            }
            result.add(TileCoord(MAX_TILE_ZOOM, lonToTileX(pc.lng, MAX_TILE_ZOOM), latToTileY(pc.lat, MAX_TILE_ZOOM)))
        }

        // Street-level z14 3×3 core around destination center
        val cx = lonToTileX(destination.coordinates.lng, MAX_TILE_ZOOM)
        val cy = latToTileY(destination.coordinates.lat, MAX_TILE_ZOOM)
        for (dx in -1..1) {
            for (dy in -1..1) {
                result.add(TileCoord(MAX_TILE_ZOOM, cx + dx, cy + dy))
            }
        }
        return result.toList()
    }

    private fun tileDir(context: Context): File =
        File(context.filesDir, "offline_tiles").apply { if (!exists()) mkdirs() }

    fun tileFile(context: Context, z: Int, x: Int, y: Int): File =
        File(tileDir(context), "${z}_${x}_${y}.png")

    fun isTileCached(context: Context, z: Int, x: Int, y: Int): Boolean {
        val f = tileFile(context, z, x, y)
        return f.exists() && f.length() > 0
    }

    private fun tileNetworkUrl(z: Int, x: Int, y: Int): String {
        val s = subdomains[(x + y).mod(subdomains.size)]
        return "https://$s.tile.openstreetmap.org/$z/$x/$y.png"
    }

    private suspend fun fetchAndCacheTile(context: Context, tile: TileCoord): Boolean = withContext(Dispatchers.IO) {
        val dest = tileFile(context, tile.z, tile.x, tile.y)
        if (dest.exists() && dest.length() > 0) return@withContext true
        val temp = File(dest.parentFile, "${dest.name}.${System.nanoTime()}.tmp")
        try {
            val request = Request.Builder()
                .url(tileNetworkUrl(tile.z, tile.x, tile.y))
                .header("User-Agent", "HiddenIndia-Android/2.0 (contact@hiddenindia.app)")
                .build()
            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) return@withContext false
                val body = response.body ?: return@withContext false
                body.byteStream().use { input ->
                    temp.outputStream().use { output -> input.copyTo(output) }
                }
            }
            if (temp.exists() && temp.length() > 0) {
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
        } catch (_: Exception) {
            try { temp.delete() } catch (_: Exception) { }
            false
        }
    }

    /** Downloads all given tiles using a continuous Semaphore worker pool, reporting progress. */
    suspend fun downloadTiles(
        context: Context,
        tiles: List<TileCoord>,
        onProgress: ((done: Int, total: Int) -> Unit)? = null
    ): Pair<Int, Int> = withContext(Dispatchers.IO) {
        if (tiles.isEmpty()) return@withContext 0 to 0

        val semaphore = Semaphore(CONCURRENCY)
        val succeeded = java.util.concurrent.atomic.AtomicInteger(0)
        val failed = java.util.concurrent.atomic.AtomicInteger(0)
        val done = java.util.concurrent.atomic.AtomicInteger(0)

        coroutineScope {
            tiles.map { tile ->
                async {
                    val ok = semaphore.withPermit { fetchAndCacheTile(context, tile) }
                    if (ok) succeeded.incrementAndGet() else failed.incrementAndGet()
                    onProgress?.invoke(done.incrementAndGet(), tiles.size)
                }
            }.awaitAll()
        }

        succeeded.get() to failed.get()
    }

    fun deleteCachedTiles(context: Context, tiles: List<TileCoord>) {
        tiles.forEach {
            try {
                val f = tileFile(context, it.z, it.x, it.y)
                if (f.exists()) f.delete()
            } catch (_: Exception) { }
        }
    }

    fun estimateTileDownloadBytes(tileCount: Int): Long = tileCount * ESTIMATED_BYTES_PER_TILE

    fun getTotalCachedTilesSize(context: Context): Long {
        val dir = tileDir(context)
        return dir.listFiles()?.filter { it.isFile && !it.name.endsWith(".tmp") }?.sumOf { it.length() } ?: 0L
    }
}
