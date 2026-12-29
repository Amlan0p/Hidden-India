package `in`.hiddenindia.app.ui.components

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.webkit.ConsoleMessage
import android.webkit.JavascriptInterface
import android.webkit.RenderProcessGoneDetail
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.input.pointer.RequestDisallowInterceptTouchEvent
import androidx.compose.ui.input.pointer.pointerInteropFilter
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import `in`.hiddenindia.app.data.OfflineTileCache
import `in`.hiddenindia.app.ui.theme.JetBrainsMono
import org.json.JSONArray
import org.json.JSONObject
import java.io.FileInputStream
import java.lang.ref.WeakReference

/**
 * Direct imperative bridge to the embedded Leaflet WebView so zoom buttons
 * execute immediately without waiting on Compose recomposition or nonce diffing.
 */
class MapViewerController {
    private var webViewRef: WeakReference<WebView>? = null
    private var isPageLoaded: Boolean = false
    private var pendingZoomDelta: Int = 0

    internal fun attach(webView: WebView) {
        webViewRef = WeakReference(webView)
        isPageLoaded = false
    }

    internal fun onPageReady(webView: WebView) {
        if (webViewRef?.get() !== webView) return
        isPageLoaded = true
        val pending = pendingZoomDelta
        if (pending != 0) {
            pendingZoomDelta = 0
            dispatchZoom(webView, pending)
        }
    }

    internal fun detach(webView: WebView) {
        if (webViewRef?.get() === webView) {
            webViewRef = null
            isPageLoaded = false
            pendingZoomDelta = 0
        }
    }

    fun zoomBy(delta: Int) {
        if (delta == 0) return
        val wv = webViewRef?.get() ?: return
        wv.post {
            if (webViewRef?.get() !== wv) return@post
            if (isPageLoaded) {
                dispatchZoom(wv, delta)
            } else {
                pendingZoomDelta += delta
            }
        }
    }

    private fun dispatchZoom(webView: WebView, delta: Int) {
        try {
            webView.evaluateJavascript(
                "if (window.zoomMap) { window.zoomMap($delta); } else if (window.map) { window.map.setZoom(window.map.getZoom() + ($delta)); }",
                null
            )
        } catch (e: Exception) {
            android.util.Log.e("MapViewer", "zoomBy($delta) failed: ${e.message}")
        }
    }
}

data class MapMarker(
    val id: String,
    val lat: Double,
    val lng: Double,
    val name: String,
    val kind: String, // "place" | "gem" | "food" | "experience"
    val isCenter: Boolean = false,
    val image: String? = null,
    val description: String? = null,
    val category: String? = null,
    val insiderTip: String? = null,
    val bestTimeOfDay: String? = null,
    val estimatedCost: String? = null
)

private var cachedLeafletTemplate: String? = null

private fun getLeafletHtml(context: Context, isDark: Boolean): String {
    if (cachedLeafletTemplate == null) {
        val css = context.assets.open("leaflet.css").bufferedReader().use { it.readText() }
        val js = context.assets.open("leaflet.js").bufferedReader().use { it.readText() }
        val baseHtml = context.assets.open("leaflet_map.html").bufferedReader().use { it.readText() }
        cachedLeafletTemplate = baseHtml
            .replace("/*LEAFLET_CSS*/", css)
            .replace("/*LEAFLET_JS*/", js)
    }
    return cachedLeafletTemplate!!.replace("%%IS_DARK%%", if (isDark) "true" else "false")
}

/**
 * Custom WebView that prevents parent scrollable containers (like Compose LazyColumn or ScrollView)
 * from stealing touch events while the user is interacting with the map.
 */
@SuppressLint("ClickableViewAccessibility")
private class MapWebView(context: Context) : WebView(context) {

    private fun disallowParentIntercept(disallow: Boolean) {
        var p = parent
        while (p != null) {
            p.requestDisallowInterceptTouchEvent(disallow)
            p = p.parent
        }
    }

    override fun dispatchTouchEvent(ev: MotionEvent): Boolean {
        when (ev.actionMasked) {
            MotionEvent.ACTION_DOWN, MotionEvent.ACTION_MOVE -> {
                SwipeGestureGuard.blockTabSwipe = true
                disallowParentIntercept(true)
            }
            MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                SwipeGestureGuard.blockTabSwipe = false
                disallowParentIntercept(false)
            }
        }
        return super.dispatchTouchEvent(ev)
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN, MotionEvent.ACTION_MOVE -> {
                SwipeGestureGuard.blockTabSwipe = true
                disallowParentIntercept(true)
            }
            MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                SwipeGestureGuard.blockTabSwipe = false
                disallowParentIntercept(false)
            }
        }
        return super.onTouchEvent(event)
    }

    override fun onDetachedFromWindow() {
        SwipeGestureGuard.blockTabSwipe = false
        super.onDetachedFromWindow()
    }

    override fun overScrollBy(
        deltaX: Int, deltaY: Int,
        scrollX: Int, scrollY: Int,
        scrollRangeX: Int, scrollRangeY: Int,
        maxOverScrollX: Int, maxOverScrollY: Int,
        isTouchEvent: Boolean
    ): Boolean {
        return false
    }
}

/**
 * Port of web src/components/common/MapViewer.tsx. Wraps a WebView around Leaflet + OSM tiles.
 * Assets (leaflet.css and leaflet.js) are inlined directly into the document so there is
 * zero network delay or missing script issues.
 *
 * Implements robust software rendering guards and renderer process crash recovery to prevent
 * aw_browser_terminator watchdog terminates on Mesa emulator devices lacking rendernodes.
 */
@OptIn(ExperimentalComposeUiApi::class)
@SuppressLint("SetJavaScriptEnabled")
@Composable
fun MapViewer(
    markers: List<MapMarker>,
    userLocation: Pair<Double, Double>?,
    onMarkerClick: (String) -> Unit,
    height: Dp,
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(12.dp),
    focusTarget: Pair<Double, Double>? = null,
    selectedMarkerId: String? = null,
    focusNonce: Int = 0,
    offlineOnly: Boolean = false,
    fillParent: Boolean = false,
    showZoomControls: Boolean = true,
    zoomDelta: Int = 0,
    zoomNonce: Int = 0,
    controller: MapViewerController? = null
) {
    val context = LocalContext.current
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    val disallowIntercept = remember { RequestDisallowInterceptTouchEvent() }

    var isRendererCrashed by remember { mutableStateOf(false) }
    var refreshKey by remember { mutableIntStateOf(0) }

    val sizeModifier = if (fillParent) modifier.fillMaxSize() else modifier.fillMaxWidth().height(height)

    if (isRendererCrashed) {
        // Fallback UI when WebView renderer process is terminated by the OS emulator watchdog
        Box(
            modifier = sizeModifier
                .clip(shape)
                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier.padding(16.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Map,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(36.dp)
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Interactive Cartography",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "${markers.size} points of interest mapped for this region",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(12.dp))
                Button(
                    onClick = {
                        isRendererCrashed = false
                        refreshKey++
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Reload Map", fontSize = 12.sp)
                }
            }
        }
    } else {
        key(refreshKey) {
            AndroidView(
                modifier = sizeModifier
                    .clip(shape)
                    .pointerInteropFilter(requestDisallowInterceptTouchEvent = disallowIntercept) { motionEvent ->
                        when (motionEvent.actionMasked) {
                            MotionEvent.ACTION_DOWN, MotionEvent.ACTION_MOVE -> {
                                SwipeGestureGuard.blockTabSwipe = true
                                disallowIntercept(true)
                            }
                            MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                                SwipeGestureGuard.blockTabSwipe = false
                                disallowIntercept(false)
                            }
                        }
                        false
                    },
                factory = {
                    MapWebView(context).apply {
                        layoutParams = ViewGroup.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.MATCH_PARENT
                        )

                        // Use GPU hardware compositing on real devices for silky 60Hz+ panning/zooming;
                        // keep software layer only on generic software emulators lacking DRM rendernodes.
                        val isEmulator = (
                            android.os.Build.FINGERPRINT.startsWith("generic") ||
                            android.os.Build.FINGERPRINT.startsWith("unknown") ||
                            android.os.Build.MODEL.contains("Emulator") ||
                            android.os.Build.MODEL.contains("Android SDK built for") ||
                            android.os.Build.HARDWARE.contains("goldfish") ||
                            android.os.Build.HARDWARE.contains("ranchu")
                        )
                        setLayerType(
                            if (isEmulator) View.LAYER_TYPE_SOFTWARE else View.LAYER_TYPE_HARDWARE,
                            null
                        )

                        settings.apply {
                            javaScriptEnabled = true
                            domStorageEnabled = true
                            databaseEnabled = false
                            allowFileAccess = true
                            allowContentAccess = true
                            loadWithOverviewMode = true
                            useWideViewPort = true
                            mixedContentMode = WebSettings.MIXED_CONTENT_ALWAYS_ALLOW
                            userAgentString = "HiddenIndiaAndroid/1.0 (contact@hiddenindia.in) " + userAgentString
                        }

                        setTag(tagIsPageLoaded, false)
                        setTag(tagOfflineOnly, offlineOnly)
                        controller?.attach(this)

                        webChromeClient = object : WebChromeClient() {
                            override fun onConsoleMessage(consoleMessage: ConsoleMessage?): Boolean {
                                android.util.Log.d("MapViewer", "[Leaflet JS] ${consoleMessage?.message()} (${consoleMessage?.lineNumber()})")
                                return true
                            }
                        }

                        webViewClient = object : WebViewClient() {
                            private val tileUrlRegex = Regex("""/(\d+)/(-?\d+)/(-?\d+)(?:@[0-9a-zA-Z]+)?\.png""")

                            override fun onRenderProcessGone(
                                view: WebView?,
                                detail: RenderProcessGoneDetail?
                            ): Boolean {
                                android.util.Log.w(
                                    "MapViewer",
                                    "WebView render process gone (crashed: ${detail?.didCrash()}). Handled safely."
                                )
                                isRendererCrashed = true
                                view?.let { wv ->
                                    controller?.detach(wv)
                                    try {
                                        (wv.parent as? ViewGroup)?.removeView(wv)
                                        wv.destroy()
                                    } catch (_: Exception) {}
                                }
                                return true
                            }

                            override fun shouldOverrideUrlLoading(
                                view: WebView?,
                                request: WebResourceRequest?
                            ): Boolean {
                                val uri = request?.url
                                if (uri != null && (uri.scheme == "http" || uri.scheme == "https")) {
                                    try {
                                        val intent = Intent(Intent.ACTION_VIEW, uri).apply {
                                            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                        }
                                        context.startActivity(intent)
                                    } catch (_: Exception) { }
                                }
                                return true
                            }

                            @Deprecated("Deprecated in Java")
                            override fun shouldOverrideUrlLoading(view: WebView?, url: String?): Boolean {
                                if (url != null && (url.startsWith("http://") || url.startsWith("https://"))) {
                                    try {
                                        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
                                            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                        }
                                        context.startActivity(intent)
                                    } catch (_: Exception) { }
                                }
                                return true
                            }

                            override fun shouldInterceptRequest(
                                view: WebView,
                                request: WebResourceRequest
                            ): WebResourceResponse? {
                                val url = request.url.toString()
                                val match = tileUrlRegex.find(url)
                                if (match != null) {
                                    val (z, x, y) = match.destructured
                                    val file = OfflineTileCache.tileFile(context, z.toInt(), x.toInt(), y.toInt())
                                    if (file.exists() && file.length() > 0) {
                                        return WebResourceResponse("image/png", null, FileInputStream(file))
                                    }
                                }
                                // Intercept cached destination images for map popups
                                if (url.startsWith("http://") || url.startsWith("https://")) {
                                    val imgFile = `in`.hiddenindia.app.data.OfflineImageCache.getImageFile(context, url)
                                    if (imgFile.exists() && imgFile.length() > 0) {
                                        val mimeType = when {
                                            url.contains(".png", ignoreCase = true) -> "image/png"
                                            url.contains(".webp", ignoreCase = true) -> "image/webp"
                                            url.contains(".svg", ignoreCase = true) -> "image/svg+xml"
                                            else -> "image/jpeg"
                                        }
                                        return WebResourceResponse(mimeType, null, FileInputStream(imgFile))
                                    }
                                }
                                val isOffline = (view.getTag(tagOfflineOnly) as? Boolean) == true
                                if (isOffline) {
                                    // When in offline mode, block all non-cached network requests
                                    return WebResourceResponse("text/plain", "UTF-8", java.io.ByteArrayInputStream(ByteArray(0)))
                                }
                                return super.shouldInterceptRequest(view, request)
                            }

                            override fun onPageFinished(view: WebView?, url: String?) {
                                super.onPageFinished(view, url)
                                if (url == "about:blank") return
                                if (url != null && !url.startsWith(MAP_BASE_URL)) {
                                    val html = getLeafletHtml(context, isDark)
                                    view?.loadDataWithBaseURL(MAP_BASE_URL, html, "text/html", "UTF-8", MAP_BASE_URL)
                                    return
                                }
                                setTag(tagIsPageLoaded, true)
                                view?.evaluateJavascript("resizeMap()", null)
                                val showZoom = (getTag(tagShowZoomControls) as? Boolean) ?: true
                                view?.evaluateJavascript("if (window.setZoomControlsVisible) { setZoomControlsVisible($showZoom); }", null)
                                val centerMode = (getTag(tagPopupCenterKey) as? String) ?: "false,16,16"
                                view?.evaluateJavascript("if (window.setPopupCenterMode) { setPopupCenterMode($centerMode); }", null)
                                setTag(tagLastSentPopupCenterKey, centerMode)
                                controller?.onPageReady(this@apply)
                                val markersJson = getTag(tagMarkersJson) as? String
                                val geometryKey = getTag(tagMarkerGeometryKey) as? String
                                val target = getTag(tagFocusTarget) as? Pair<*, *>
                                val targetMarkerId = getTag(tagSelectedMarkerId) as? String
                                val targetNonce = getTag(tagFocusNonce) as? Int ?: 0
                                val skipFit = target != null && target.first is Double && target.second is Double
                                if (!markersJson.isNullOrEmpty()) {
                                    view?.evaluateJavascript("setMarkers($markersJson, $skipFit)", null)
                                    setTag(tagLastSentMarkersJson, markersJson)
                                    setTag(tagLastSentGeometryKey, geometryKey)
                                }
                                val loc = getTag(tagUserLoc) as? Pair<*, *>
                                if (loc != null && loc.first is Double && loc.second is Double) {
                                    val shouldCenter = target == null && targetMarkerId == null
                                    view?.evaluateJavascript("setUserLocation(${loc.first}, ${loc.second}, null, $shouldCenter)", null)
                                    // Remember it was sent, so the next tap doesn't re-center the map
                                    setTag(tagLastSentUserLoc, loc)
                                }
                                if (target != null && target.first is Double && target.second is Double) {
                                    val idArg = if (targetMarkerId != null) JSONObject.quote(targetMarkerId) else "null"
                                    view?.evaluateJavascript("focusOn(${target.first}, ${target.second}, 15, $idArg)", null)
                                    setTag(tagLastFocusKey, "${target.first},${target.second},${targetMarkerId ?: ""},$targetNonce")
                                    setTag(tagLastSentSelectedMarkerId, targetMarkerId)
                                }
                            }
                        }

                        addJavascriptInterface(object {
                            @JavascriptInterface
                            fun onMarkerClick(id: String) {
                                android.os.Handler(android.os.Looper.getMainLooper()).post {
                                    val normalized = id.ifBlank { null }
                                    // Record JS-originated selection so Compose recomposition doesn't bounce
                                    // clearActivePopup() back into the WebView.
                                    setTag(tagLastSentSelectedMarkerId, normalized)
                                    onMarkerClick(id)
                                }
                            }
                        }, "Android")

                        val html = getLeafletHtml(context, isDark)
                        loadDataWithBaseURL(MAP_BASE_URL, html, "text/html", "UTF-8", MAP_BASE_URL)
                    }
                },
                update = { webView ->
                    if (isRendererCrashed) return@AndroidView

                    try {
                        val currentUrl = webView.url
                        // loadDataWithBaseURL historically reports "about:blank" on Android WebView
                        // when historyUrl is null; never treat it as having navigated away from the map.
                        val isExternalUrl = currentUrl != null &&
                            !currentUrl.startsWith(MAP_BASE_URL) &&
                            currentUrl != "about:blank"
                        if (isExternalUrl) {
                            webView.setTag(tagIsPageLoaded, false)
                            val html = getLeafletHtml(context, isDark)
                            webView.loadDataWithBaseURL(MAP_BASE_URL, html, "text/html", "UTF-8", MAP_BASE_URL)
                        }

                        val lastDark = webView.getTag(tagIsDark) as? Boolean
                        if (lastDark != null && lastDark != isDark) {
                            webView.setTag(tagIsDark, isDark)
                            webView.evaluateJavascript("if (window.setTheme) { setTheme($isDark); }", null)
                        } else if (lastDark == null) {
                            webView.setTag(tagIsDark, isDark)
                        }

                        val json = JSONArray().apply {
                            markers.forEach { m ->
                                put(JSONObject().apply {
                                    put("id", m.id); put("lat", m.lat); put("lng", m.lng)
                                    put("name", m.name); put("kind", m.kind); put("isCenter", m.isCenter)
                                    put("image", m.image ?: JSONObject.NULL)
                                    put("description", m.description ?: JSONObject.NULL)
                                    put("category", m.category ?: JSONObject.NULL)
                                    put("insiderTip", m.insiderTip ?: JSONObject.NULL)
                                    put("bestTimeOfDay", m.bestTimeOfDay ?: JSONObject.NULL)
                                    put("estimatedCost", m.estimatedCost ?: JSONObject.NULL)
                                })
                            }
                        }.toString()
                        val geometryKey = markers.joinToString("|") {
                            "${it.id}:${it.lat}:${it.lng}:${it.kind}:${it.isCenter}"
                        }

                        val popupCenterKey = if (fillParent) {
                            val bottomInset = if (offlineOnly) 236 else 216
                            "true,120,$bottomInset"
                        } else {
                            "false,16,16"
                        }
                        webView.setTag(tagMarkersJson, json)
                        webView.setTag(tagMarkerGeometryKey, geometryKey)
                        webView.setTag(tagUserLoc, userLocation)
                        webView.setTag(tagFocusTarget, focusTarget)
                        webView.setTag(tagSelectedMarkerId, selectedMarkerId)
                        webView.setTag(tagFocusNonce, focusNonce)
                        webView.setTag(tagOfflineOnly, offlineOnly)
                        webView.setTag(tagShowZoomControls, showZoomControls)
                        webView.setTag(tagPopupCenterKey, popupCenterKey)

                        val isPageLoaded = webView.getTag(tagIsPageLoaded) as? Boolean ?: false
                        if (isPageLoaded && !isExternalUrl) {
                            val lastShowZoom = webView.getTag(tagLastSentShowZoom) as? Boolean
                            if (lastShowZoom != showZoomControls) {
                                webView.evaluateJavascript("if (window.setZoomControlsVisible) { setZoomControlsVisible($showZoomControls); }", null)
                                webView.setTag(tagLastSentShowZoom, showZoomControls)
                            }
                            val lastPopupCenterKey = webView.getTag(tagLastSentPopupCenterKey) as? String
                            if (lastPopupCenterKey != popupCenterKey) {
                                webView.evaluateJavascript("if (window.setPopupCenterMode) { setPopupCenterMode($popupCenterKey); }", null)
                                webView.setTag(tagLastSentPopupCenterKey, popupCenterKey)
                            }
                            if (controller == null) {
                                val lastZoomNonce = webView.getTag(tagLastZoomNonce) as? Int ?: 0
                                if (zoomNonce != lastZoomNonce) {
                                    if (zoomDelta != 0) {
                                        webView.evaluateJavascript("if (window.zoomMap) { zoomMap($zoomDelta); }", null)
                                    }
                                    webView.setTag(tagLastZoomNonce, zoomNonce)
                                }
                            }

                            val lastSentMarkers = webView.getTag(tagLastSentMarkersJson) as? String
                            val lastSentGeometryKey = webView.getTag(tagLastSentGeometryKey) as? String
                            val lastSentSelected = webView.getTag(tagLastSentSelectedMarkerId) as? String
                            val focusKey = focusTarget?.let { (lat, lng) -> "$lat,$lng,${selectedMarkerId ?: ""},$focusNonce" }
                            val lastFocusKey = webView.getTag(tagLastFocusKey) as? String

                            if (geometryKey != lastSentGeometryKey) {
                                val skipFit = focusTarget != null
                                if (selectedMarkerId == null && focusTarget == null) {
                                    webView.evaluateJavascript("if (window.clearActivePopup) { clearActivePopup(); }", null)
                                    webView.setTag(tagLastSentSelectedMarkerId, null)
                                    webView.setTag(tagLastFocusKey, null)
                                }
                                webView.evaluateJavascript("setMarkers($json, $skipFit)", null)
                                webView.setTag(tagLastSentMarkersJson, json)
                                webView.setTag(tagLastSentGeometryKey, geometryKey)
                            } else if (json != lastSentMarkers) {
                                // Only popup metadata/images changed — update in place without closing popups or moving the map.
                                webView.evaluateJavascript("if (window.updateMarkerPopups) { updateMarkerPopups($json); }", null)
                                webView.setTag(tagLastSentMarkersJson, json)
                            } else if (selectedMarkerId == null && focusTarget == null && lastSentSelected != null) {
                                // Kotlin explicitly cleared the selected marker (e.g. filter/region reset).
                                webView.evaluateJavascript("if (window.clearActivePopup) { clearActivePopup(); }", null)
                                webView.setTag(tagLastSentSelectedMarkerId, null)
                                webView.setTag(tagLastFocusKey, null)
                            }

                            val lastLoc = webView.getTag(tagLastSentUserLoc) as? Pair<*, *>
                            if (userLocation != null && userLocation != lastLoc) {
                                val (lat, lng) = userLocation
                                val shouldCenter = focusTarget == null && selectedMarkerId == null
                                webView.evaluateJavascript("setUserLocation($lat, $lng, null, $shouldCenter)", null)
                                webView.setTag(tagLastSentUserLoc, userLocation)
                            } else if (userLocation == null && lastLoc != null) {
                                webView.evaluateJavascript("if (window.clearUserLocation) { clearUserLocation(); }", null)
                                webView.setTag(tagLastSentUserLoc, null)
                            }

                            if (focusTarget != null && focusKey != lastFocusKey) {
                                val (lat, lng) = focusTarget
                                val idArg = if (selectedMarkerId != null) JSONObject.quote(selectedMarkerId) else "null"
                                webView.evaluateJavascript("focusOn($lat, $lng, 15, $idArg)", null)
                                webView.setTag(tagLastFocusKey, focusKey)
                                webView.setTag(tagLastSentSelectedMarkerId, selectedMarkerId)
                            }
                        }
                    } catch (e: Exception) {
                        android.util.Log.e("MapViewer", "Error updating map view: ${e.message}")
                    }
                },
                onRelease = { webView ->
                    controller?.detach(webView)
                }
            )
        }
    }
}

private const val MAP_BASE_URL = "https://hiddenindia.app/"

private const val tagIsPageLoaded = 0x7f090001
private const val tagMarkersJson = 0x7f090002
private const val tagUserLoc = 0x7f090003
private const val tagFocusTarget = 0x7f090004
private const val tagIsDark = 0x7f090005
private const val tagOfflineOnly = 0x7f090006
private const val tagSelectedMarkerId = 0x7f090007
private const val tagFocusNonce = 0x7f090008
private const val tagLastSentMarkersJson = 0x7f090009
private const val tagLastFocusKey = 0x7f09000a
private const val tagLastSentUserLoc = 0x7f09000b
private const val tagShowZoomControls = 0x7f09000c
private const val tagLastSentShowZoom = 0x7f09000d
private const val tagLastZoomNonce = 0x7f09000e
private const val tagMarkerGeometryKey = 0x7f09000f
private const val tagLastSentGeometryKey = 0x7f090010
private const val tagLastSentSelectedMarkerId = 0x7f090011
private const val tagPopupCenterKey = 0x7f090012
private const val tagLastSentPopupCenterKey = 0x7f090013
