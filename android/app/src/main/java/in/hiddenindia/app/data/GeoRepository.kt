package `in`.hiddenindia.app.data

import android.content.Context
import android.util.Log
import `in`.hiddenindia.app.BuildConfig
import com.google.gson.Gson
import `in`.hiddenindia.app.network.ApiClient
import `in`.hiddenindia.app.network.ApiError
import `in`.hiddenindia.app.network.ApiResult
import `in`.hiddenindia.app.network.ApiService
import `in`.hiddenindia.app.network.NearestEmergencyResponse
import `in`.hiddenindia.app.network.safeApiCall
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.util.Locale

/**
 * Talks to GET /api/geo/nearest-emergency (backend/server.ts) — the real,
 * OpenStreetMap/Geoapify-backed nearest hospital/police lookup used by
 * EmergencySOSScreen and DestinationDetailScreen, with persistent on-device
 * caching so downloaded offline packs include real hospital & police station details.
 */
class GeoRepository(context: Context) {

    private val appContext: Context = context.applicationContext
    private val api: ApiService = ApiClient.create(appContext)
    private val directOsmService = DirectOsmEmergencyService()
    private val gson = Gson()

    private val cache = java.util.concurrent.ConcurrentHashMap<String, NearestEmergencyResponse>()

    private fun emergencyDir(): File =
        File(appContext.filesDir, "offline_emergency").apply { if (!exists()) mkdirs() }

    private fun destCacheFile(destinationId: String): File {
        val safe = destinationId.replace(Regex("[^a-zA-Z0-9._-]"), "_")
        return File(emergencyDir(), "dest_${safe}.json")
    }

    private fun coordCacheKey(lat: Double, lng: Double): String =
        String.format(Locale.US, "%.2f,%.2f", lat, lng)

    private fun coordCacheFile(lat: Double, lng: Double): File =
        File(emergencyDir(), "coord_${coordCacheKey(lat, lng).replace(',', '_')}.json")

    private fun serializeResponse(data: NearestEmergencyResponse): String {
        val hospitals = if (data.hospitalList.isNotEmpty()) data.hospitalList else listOfNotNull(data.hospital)
        val police = if (data.policeList.isNotEmpty()) data.policeList else listOfNotNull(data.police)
        return gson.toJson(mapOf("hospital" to hospitals, "police" to police))
    }

    private fun readCachedFile(file: File): NearestEmergencyResponse? {
        return try {
            if (!file.exists() || file.length() == 0L) return null
            val parsed = gson.fromJson(file.readText(), NearestEmergencyResponse::class.java)
            if (parsed != null && (parsed.hospital != null || parsed.police != null)) parsed else null
        } catch (e: Exception) {
            Log.w("EmergencySOS", "Failed reading offline emergency cache ${file.name}: ${e.message}")
            null
        }
    }

    private fun writeCachedFile(file: File, data: NearestEmergencyResponse) {
        try {
            file.writeText(serializeResponse(data))
        } catch (e: Exception) {
            Log.w("EmergencySOS", "Failed writing offline emergency cache ${file.name}: ${e.message}")
        }
    }

    fun saveEmergencyForDestination(destinationId: String, lat: Double, lng: Double, data: NearestEmergencyResponse) {
        if (data.hospital == null && data.police == null) return
        writeCachedFile(destCacheFile(destinationId), data)
        if (isValidCoordinate(lat, lng)) {
            cache[coordCacheKey(lat, lng)] = data
            writeCachedFile(coordCacheFile(lat, lng), data)
        }
    }

    fun getCachedEmergencyForDestination(destinationId: String): NearestEmergencyResponse? =
        readCachedFile(destCacheFile(destinationId))

    fun getCachedEmergencyForCoords(lat: Double, lng: Double): NearestEmergencyResponse? {
        if (!isValidCoordinate(lat, lng)) return null
        val key = coordCacheKey(lat, lng)
        cache[key]?.let { return it }
        return readCachedFile(coordCacheFile(lat, lng))?.also { cache[key] = it }
    }

    fun deleteCachedEmergencyForDestination(destinationId: String, lat: Double, lng: Double, keepCoordCache: Boolean = false) {
        try {
            val f = destCacheFile(destinationId)
            if (f.exists()) f.delete()
            if (!keepCoordCache && isValidCoordinate(lat, lng)) {
                val key = coordCacheKey(lat, lng)
                cache.remove(key)
                val cf = coordCacheFile(lat, lng)
                if (cf.exists()) cf.delete()
            }
        } catch (_: Exception) { }
    }

    suspend fun getNearestEmergencyFacilities(lat: Double, lng: Double): ApiResult<NearestEmergencyResponse> =
        withContext(Dispatchers.IO) {
            if (!isValidCoordinate(lat, lng)) {
                Log.w("EmergencySOS", "SOS OSM: rejected invalid coordinates")
                return@withContext ApiResult.Failure(ApiError.Unexpected("Invalid coordinates for emergency lookup"))
            }

            val cacheKey = coordCacheKey(lat, lng)
            val cached = cache[cacheKey]
            if (cached != null) {
                Log.d("EmergencySOS", "Returning cached emergency facilities for $cacheKey")
                return@withContext ApiResult.Success(cached)
            }

            // 1. Call the existing Render backend endpoint first: GET /api/geo/nearest-emergency
            // The backend uses Geoapify Places API as its primary provider (<200ms speed).
            val apiResult = safeApiCall { api.getNearestEmergencyFacilities(lat, lng) }
            if (apiResult is ApiResult.Success && (apiResult.data.hospital != null || apiResult.data.police != null)) {
                cache[cacheKey] = apiResult.data
                writeCachedFile(coordCacheFile(lat, lng), apiResult.data)
                Log.d("EmergencySOS", "Backend Geoapify emergency lookup succeeded")
                return@withContext apiResult
            }

            // 2. Fallback to on-device direct Overpass lookup ONLY if backend server is unreachable
            Log.w("EmergencySOS", "Backend unavailable, falling back to direct on-device emergency lookup")
            try {
                val directResult = directOsmService.findNearestEmergency(lat, lng)
                if (directResult != null) {
                    cache[cacheKey] = directResult
                    writeCachedFile(coordCacheFile(lat, lng), directResult)
                    return@withContext ApiResult.Success(directResult)
                }
            } catch (e: Exception) {
                Log.w("EmergencySOS", "Direct fallback exception: ${e.message}")
            }

            // 3. Offline fallback: return persisted disk cache if available
            readCachedFile(coordCacheFile(lat, lng))?.let { diskCached ->
                cache[cacheKey] = diskCached
                Log.d("EmergencySOS", "Returning offline disk-cached emergency facilities for $cacheKey")
                return@withContext ApiResult.Success(diskCached)
            }

            apiResult
        }

    private fun isValidCoordinate(lat: Double, lng: Double): Boolean {
        if (lat.isNaN() || lng.isNaN() || lat.isInfinite() || lng.isInfinite()) return false
        if (lat < -90.0 || lat > 90.0 || lng < -180.0 || lng > 180.0) return false
        if (kotlin.math.abs(lat) < 1e-6 && kotlin.math.abs(lng) < 1e-6) return false
        return true
    }

    private fun rounded(value: Double): String = String.format(Locale.US, "%.3f", value)
}
