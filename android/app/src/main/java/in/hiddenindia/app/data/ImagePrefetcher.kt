package `in`.hiddenindia.app.data

import android.content.Context
import coil.Coil
import coil.request.CachePolicy
import coil.request.ImageRequest
import coil.size.Precision
import java.util.concurrent.ConcurrentHashMap

/**
 * Lightweight, deduplicated background image prefetcher using Coil's ImageLoader.enqueue.
 * Warms the 250 MB disk cache and memory cache ahead of time so Discover, Detail tabs,
 * Map popups, and generated itineraries render images instantaneously.
 */
object ImagePrefetcher {
    private val enqueued = ConcurrentHashMap.newKeySet<String>()

    private fun enqueueUrl(context: Context, url: String?, isHero: Boolean = false) {
        if (url.isNullOrBlank() || !url.startsWith("http")) return
        if (ImageRepository.isPermanentlyBroken(url)) return
        if (!enqueued.add(url)) return

        val appContext = context.applicationContext
        val request = ImageRequest.Builder(appContext)
            .data(url)
            .allowRgb565(true)
            .precision(Precision.INEXACT)
            .memoryCachePolicy(CachePolicy.ENABLED)
            .diskCachePolicy(CachePolicy.ENABLED)
            .apply {
                if (isHero) size(960, 640) else size(500, 360)
            }
            .build()
        Coil.imageLoader(appContext).enqueue(request)
    }

    /** Prefetch cover thumbnails for the first visible batch of destinations. */
    fun prefetchCovers(context: Context, destinations: List<Destination>, limit: Int = 16) {
        destinations.take(limit).forEach { dest ->
            enqueueUrl(context, dest.listImage, isHero = false)
        }
    }

    /** Prefetch a destination's 960px hero plus all place, food, and experience thumbnails. */
    fun prefetchDestination(context: Context, destination: Destination, offlineOnly: Boolean = false) {
        if (offlineOnly) return
        enqueueUrl(context, destination.listImage, isHero = false)
        val heroUrl = ImageRepository.heroUrlFor(destination.coverImage)
        if (!heroUrl.isNullOrBlank()) {
            enqueueUrl(context, heroUrl, isHero = true)
        }
        destination.places.forEach { enqueueUrl(context, it.listImage, isHero = false) }
        destination.localFoods.forEach { enqueueUrl(context, it.listImage, isHero = false) }
        destination.localExperiences.forEach { enqueueUrl(context, it.listImage, isHero = false) }
    }

    fun clearSession() {
        enqueued.clear()
    }
}
