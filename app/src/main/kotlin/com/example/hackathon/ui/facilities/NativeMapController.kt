package com.example.hackathon.ui.facilities

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.PointF
import com.example.hackathon.data.model.FacilityLocationValidation
import org.maplibre.android.camera.CameraUpdateFactory
import org.maplibre.android.geometry.LatLng
import org.maplibre.android.geometry.LatLngBounds
import org.maplibre.android.maps.MapLibreMap
import org.maplibre.android.maps.Style
import org.maplibre.android.offline.OfflineManager
import org.maplibre.android.offline.OfflineRegion
import org.maplibre.android.offline.OfflineTilePyramidRegionDefinition
import org.maplibre.android.style.expressions.Expression
import org.maplibre.android.style.layers.PropertyFactory
import org.maplibre.android.style.sources.GeoJsonSource
import org.maplibre.geojson.Point
import org.json.JSONArray
import org.json.JSONObject
import kotlin.math.roundToInt

/** Kotlin/MapLibre replacement for the map engine in the HTML page. */
internal class NativeMapController(private val context: Context) {
  var map: MapLibreMap? = null
  var style: Style? = null
    private set

  var onFacilityClick: (String) -> Unit = {}
  var onDistrictClick: (String) -> Unit = {}
  var onMapTap: (Double, Double) -> Unit = { _, _ -> }
  var onCameraMoved: (Double, Double, Double) -> Unit = { _, _, _ -> }
  var onStyleReady: () -> Unit = {}
  var onStyleError: (String) -> Unit = {}

  private var facilityFeatures = buildFacilityFeatures(emptyList())
  private var routeFeatures = "{\"type\":\"FeatureCollection\",\"features\":[]}"
  private var darkTheme = false
<<<<<<< HEAD
  private var satellite = true
=======
  private var satellite = false
>>>>>>> origin/main
  private var suggestMode = false
  private var lastCameraToast = 0L

  fun attach(mapLibreMap: MapLibreMap) {
    if (map === mapLibreMap) return
    map = mapLibreMap
<<<<<<< HEAD
    mapLibreMap.setMinZoomPreference(4.0)
=======
    mapLibreMap.setMinZoomPreference(6.0)
>>>>>>> origin/main
    mapLibreMap.setMaxZoomPreference(19.0)
    mapLibreMap.uiSettings.isCompassEnabled = false
    mapLibreMap.uiSettings.isRotateGesturesEnabled = false
    mapLibreMap.uiSettings.isTiltGesturesEnabled = false
    mapLibreMap.uiSettings.isAttributionEnabled = false
    mapLibreMap.uiSettings.isLogoEnabled = false
    mapLibreMap.moveCamera(
      CameraUpdateFactory.newLatLngZoom(
        LatLng(MANIPUR_CENTER_LATITUDE, MANIPUR_CENTER_LONGITUDE),
        DEFAULT_MAP_ZOOM
      )
    )
    mapLibreMap.addOnMapClickListener(::handleMapClick)
    mapLibreMap.addOnMapLongClickListener(::handleMapLongClick)
    mapLibreMap.addOnCameraMoveListener {
      val now = System.currentTimeMillis()
      if (now - lastCameraToast < 120L) return@addOnCameraMoveListener
      lastCameraToast = now
      val target = mapLibreMap.cameraPosition.target
      onCameraMoved(target?.latitude ?: MANIPUR_CENTER_LATITUDE, target?.longitude ?: MANIPUR_CENTER_LONGITUDE, mapLibreMap.cameraPosition.zoom)
    }
    loadStyle()
  }

  fun retryStyle() = loadStyle()

  private fun loadStyle() {
    val mapLibreMap = map ?: return
    val styleJson = runCatching {
      context.assets.open("native_map_style.json").bufferedReader().use { it.readText() }
    }.getOrElse { error ->
      onStyleError(error.message ?: "Map style is unavailable")
      return
    }
    runCatching {
      mapLibreMap.setStyle(Style.Builder().fromJson(styleJson)) { loadedStyle ->
        style = loadedStyle
        ensureMapImages(loadedStyle)
        loadedStyle.getSourceAs<GeoJsonSource>("facilities")?.setGeoJson(facilityFeatures)
        loadedStyle.getSourceAs<GeoJsonSource>("route")?.setGeoJson(routeFeatures)
        applyBasemap(satellite)
        applyTheme(darkTheme)
        applyDistrictHighlight()
        onStyleReady()
      }
    }.onFailure { error ->
      onStyleError(error.message ?: "Map style could not be loaded")
    }
  }

  private fun handleMapClick(latLng: LatLng): Boolean {
    val mapLibreMap = map ?: return false
    val point = mapLibreMap.projection.toScreenLocation(latLng)
    val clusterFeatures = mapLibreMap.queryRenderedFeatures(
      point, "facility-clusters", "facility-cluster-count"
    )
    clusterFeatures.firstOrNull()?.let { cluster ->
      val expansion = runCatching { getClusterSource()?.getClusterExpansionZoom(cluster) }.getOrNull()
      val geometry = cluster.geometry() as? Point
      if (geometry != null && expansion != null) {
        mapLibreMap.easeCamera(
          CameraUpdateFactory.newLatLngZoom(LatLng(geometry.latitude(), geometry.longitude()), expansion.toDouble()),
          400
        )
        return true
      }
    }
    val facilityFeaturesFound = mapLibreMap.queryRenderedFeatures(
      point, "facility-points", "facility-selected-halo", "facility-emergency-halo"
    )
    val facilityId = facilityFeaturesFound.firstNotNullOfOrNull { feature ->
      feature.properties()?.get("id")?.asString?.takeIf { it.isNotBlank() }
    }
    if (facilityId != null) {
      onFacilityClick(facilityId)
      return true
    }
    val districtFeatures = mapLibreMap.queryRenderedFeatures(
      point,
      "district-fill",
      "district-base-line",
      "district-highlight-fill",
      "district-highlight-line",
      "district-labels"
    )
    val district = districtFeatures.firstNotNullOfOrNull { feature ->
      val properties = feature.properties() ?: return@firstNotNullOfOrNull null
      listOf("dtname", "District", "district", "name")
        .firstNotNullOfOrNull { key -> properties.get(key)?.asString?.takeIf { it.isNotBlank() } }
    }
    if (district != null) {
      onDistrictClick(district)
      return true
    }
    if (suggestMode && FacilityLocationValidation.isPlausibleFacilityCoordinates(latLng.latitude, latLng.longitude)) {
      onMapTap(latLng.latitude, latLng.longitude)
      return true
    }
    return false
  }

  private fun handleMapLongClick(latLng: LatLng): Boolean {
    if (!FacilityLocationValidation.isPlausibleFacilityCoordinates(latLng.latitude, latLng.longitude)) return false
    onMapTap(latLng.latitude, latLng.longitude)
    return true
  }

  private fun getClusterSource(): GeoJsonSource? = style?.getSourceAs("facilities")

  private var selectedDistrict: String? = null

  fun setFacilities(features: String) {
    facilityFeatures = features
    style?.getSourceAs<GeoJsonSource>("facilities")?.setGeoJson(features)
  }

  fun setSelectedDistrict(district: String?) {
    selectedDistrict = district?.takeIf { it.isNotBlank() }
    applyDistrictHighlight()
  }

  fun setRoute(points: List<Pair<Double, Double>>) {
    val features = JSONArray()
    if (points.size >= 2) {
      val coordinates = JSONArray()
      points.forEach { (lng, lat) -> coordinates.put(JSONArray().put(lng).put(lat)) }
      val geometry = JSONObject().put("type", "LineString").put("coordinates", coordinates)
      features.put(JSONObject().put("type", "Feature").put("properties", JSONObject()).put("geometry", geometry))
    }
    routeFeatures = JSONObject().put("type", "FeatureCollection").put("features", features).toString()
    style?.getSourceAs<GeoJsonSource>("route")?.setGeoJson(routeFeatures)
  }

  fun setUserLocation(latitude: Double, longitude: Double, accuracyMeters: Float) {
    val radius = (accuracyMeters.coerceAtMost(500f) / 5f).coerceAtLeast(10f).roundToInt().toDouble()
    val feature = JSONObject()
      .put("type", "Feature")
      .put("properties", JSONObject().put("accuracyRadius", radius))
      .put(
        "geometry",
        JSONObject()
          .put("type", "Point")
          .put("coordinates", JSONArray().put(longitude).put(latitude))
      )
    val collection = JSONObject()
      .put("type", "FeatureCollection")
      .put("features", JSONArray().put(feature))
      .toString()
    style?.getSourceAs<GeoJsonSource>("user-location")?.setGeoJson(collection)
  }

  fun clearUserLocation() {
    style?.getSourceAs<GeoJsonSource>("user-location")
      ?.setGeoJson("{\"type\":\"FeatureCollection\",\"features\":[]}")
  }

  fun setDroppedPin(latitude: Double?, longitude: Double?) {
    val features = JSONArray()
    if (latitude != null && longitude != null) {
      features.put(
        JSONObject()
          .put("type", "Feature")
          .put("properties", JSONObject())
          .put(
            "geometry",
            JSONObject()
              .put("type", "Point")
              .put("coordinates", JSONArray().put(longitude).put(latitude))
          )
      )
    }
    style?.getSourceAs<GeoJsonSource>("dropped-pin")?.setGeoJson(
      JSONObject().put("type", "FeatureCollection").put("features", features).toString()
    )
  }

  fun setSuggestMode(enabled: Boolean) {
    suggestMode = enabled
  }

  fun flyTo(latitude: Double, longitude: Double, zoom: Double = 12.5) {
<<<<<<< HEAD
    map?.animateCamera(CameraUpdateFactory.newLatLngZoom(LatLng(latitude, longitude), zoom), 900)
=======
    map?.easeCamera(CameraUpdateFactory.newLatLngZoom(LatLng(latitude, longitude), zoom), 600)
>>>>>>> origin/main
  }

  fun showAllManipur() {
    map?.animateCamera(
      CameraUpdateFactory.newLatLngZoom(
        LatLng(MANIPUR_CENTER_LATITUDE, MANIPUR_CENTER_LONGITUDE),
        DEFAULT_MAP_ZOOM
      ),
      700
    )
  }

  fun zoomIn() = map?.easeCamera(CameraUpdateFactory.zoomIn(), 220)

  fun zoomOut() = map?.easeCamera(CameraUpdateFactory.zoomOut(), 220)

  fun visibleBounds(): LatLngBounds? = runCatching { map?.projection?.visibleRegion?.latLngBounds }.getOrNull()

  fun applyBasemap(useSatellite: Boolean) {
    satellite = useSatellite
    val loadedStyle = style ?: return
    loadedStyle.getLayer("carto-light-layer")?.setProperties(
      PropertyFactory.visibility(if (useSatellite) "none" else "visible")
    )
    loadedStyle.getLayer("satellite-layer")?.setProperties(
      PropertyFactory.visibility(if (useSatellite) "visible" else "none")
    )
    applyDistrictHighlight()
  }

  fun applyTheme(isDark: Boolean) {
    darkTheme = isDark
    val loadedStyle = style ?: return
    val outside = "#0a0e14"
    loadedStyle.getLayer("background")?.setProperties(PropertyFactory.backgroundColor(outside))
    loadedStyle.getLayer("manipur-outside-fill")?.setProperties(PropertyFactory.fillColor(outside))
    loadedStyle.getLayer("manipur-outside-fill-top")?.setProperties(PropertyFactory.fillColor(outside))
    loadedStyle.getLayer("state-line")?.setProperties(
      PropertyFactory.lineColor(if (satellite) "#38bdf8" else if (isDark) "#38bdf8" else "#0284c7")
    )
    loadedStyle.getLayer("district-base-line")?.setProperties(
      PropertyFactory.lineColor(if (satellite) "#7dd3fc" else if (isDark) "#8aa6bc" else "#54819a")
    )
    loadedStyle.getLayer("district-labels")?.setProperties(
      PropertyFactory.textColor(if (satellite) "#ffffff" else if (isDark) "#d9e8f4" else "#29465c"),
      PropertyFactory.textHaloColor(if (satellite) "#0b1016" else if (isDark) "#071321" else "#f4f8fc"),
      PropertyFactory.textHaloWidth(if (satellite) 1.8f else 1.4f)
    )
    loadedStyle.getLayer("facility-points")?.setProperties(
      PropertyFactory.textColor(if (satellite) "#ffffff" else if (isDark) "#e8f1ee" else "#18342f"),
      PropertyFactory.textHaloColor(if (satellite) "#0b1016" else if (isDark) "#101820" else "#ffffff")
    )
    loadedStyle.getLayer("route-casing")?.setProperties(
      PropertyFactory.lineColor(if (satellite) "#0b1016" else "#ffffff")
    )
    loadedStyle.getLayer("route-line")?.setProperties(
      PropertyFactory.lineColor(if (satellite) "#60a5fa" else "#1a73e8")
    )
    loadedStyle.getLayer("user-location-glow")?.setProperties(
      PropertyFactory.circleColor(if (isDark || satellite) "#7cc4ff" else "#4aa3ff"),
      PropertyFactory.circleOpacity(if (isDark || satellite) 0.28f else 0.24f)
    )
    loadedStyle.getLayer("user-location-point")?.setProperties(PropertyFactory.iconOpacity(1f))
    loadedStyle.getLayer("user-accuracy")?.setProperties(
      PropertyFactory.circleColor(if (isDark || satellite) "#7cc4ff" else "#2f7cf6"),
      PropertyFactory.circleStrokeColor(if (isDark || satellite) "#7cc4ff" else "#2f7cf6")
    )
    loadedStyle.getLayer("carto-light-layer")?.setProperties(
      PropertyFactory.rasterOpacity(if (isDark) 0.56f else 0.96f)
    )
    applyDistrictHighlight()
  }

  private fun applyDistrictHighlight() {
    val loadedStyle = style ?: return
    val selected = selectedDistrict ?: "__none__"
    val filter = if (selected == "__none__") {
      org.maplibre.android.style.expressions.Expression.eq(
        org.maplibre.android.style.expressions.Expression.coalesce(
          org.maplibre.android.style.expressions.Expression.get("dtname"),
          org.maplibre.android.style.expressions.Expression.get("District")
        ),
        org.maplibre.android.style.expressions.Expression.literal("__none__")
      )
    } else {
      org.maplibre.android.style.expressions.Expression.eq(
        org.maplibre.android.style.expressions.Expression.coalesce(
          org.maplibre.android.style.expressions.Expression.get("dtname"),
          org.maplibre.android.style.expressions.Expression.get("District")
        ),
        org.maplibre.android.style.expressions.Expression.literal(selected)
      )
    }
    (loadedStyle.getLayer("district-highlight-fill") as? org.maplibre.android.style.layers.FillLayer)?.setFilter(filter)
    (loadedStyle.getLayer("district-highlight-halo") as? org.maplibre.android.style.layers.LineLayer)?.setFilter(filter)
    (loadedStyle.getLayer("district-highlight-line") as? org.maplibre.android.style.layers.LineLayer)?.setFilter(filter)
    loadedStyle.getLayer("district-base-line")?.setProperties(
      PropertyFactory.lineOpacity(if (selectedDistrict == null) 0.72f else 0.22f)
    )
    loadedStyle.getLayer("district-labels")?.setProperties(
      PropertyFactory.textOpacity(
        if (selectedDistrict == null) 1f else {
          // leave labels visible; selected district still readable over highlight
          0.35f
        }
      )
    )
  }

  private fun ensureMapImages(loadedStyle: Style) {
    if (loadedStyle.getImage("facility-pin") == null) {
      loadedStyle.addImage("facility-pin", createFacilityPinBitmap())
    }
    if (loadedStyle.getImage("user-pin") == null) {
      loadedStyle.addImage("user-pin", createUserPinBitmap())
    }
  }

<<<<<<< HEAD
  private fun createFacilityPinBitmap(): Bitmap = createPinBitmap("#D64545")

  private fun createUserPinBitmap(): Bitmap = createPinBitmap("#1F6FEB")

  private fun createPinBitmap(fillColor: String): Bitmap {
    val width = 80
    val height = 104
=======
  private fun createFacilityPinBitmap(): Bitmap {
    val width = 72
    val height = 96
>>>>>>> origin/main
    val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)
    val cx = width / 2f
    val topCy = 30f
    val r = 24f
<<<<<<< HEAD
    val tipY = height - 2f
    val pinPath = Path().apply {
      moveTo(cx, tipY)
      cubicTo(cx - 8f, height - 24f, cx - r, topCy + 20f, cx - r, topCy)
      arcTo(cx - r, topCy - r, cx + r, topCy + r, 180f, 180f, false)
      cubicTo(cx + r, topCy + 20f, cx + 8f, height - 24f, cx, tipY)
      close()
    }
    val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
      style = Paint.Style.FILL
      strokeJoin = Paint.Join.ROUND
    }
    fillPaint.color = Color.parseColor("#33000000")
    canvas.drawPath(pinPath, fillPaint)
    fillPaint.color = Color.parseColor(fillColor)
    canvas.drawPath(pinPath, fillPaint)
=======
    val pinPath = Path().apply {
      moveTo(cx, height - 8f)
      cubicTo(cx - 22f, 58f, cx - 30f, 42f, cx - 30f, topCy)
      arcTo(cx - r, topCy - r, cx + r, topCy + r, 180f, 180f, false)
      cubicTo(cx + 30f, 42f, cx + 22f, 58f, cx, height - 8f)
      close()
    }
    canvas.drawPath(pinPath, Paint(Paint.ANTI_ALIAS_FLAG).apply {
      color = Color.parseColor("#33000000")
      style = Paint.Style.FILL
    })
    canvas.drawPath(pinPath, Paint(Paint.ANTI_ALIAS_FLAG).apply {
      color = Color.parseColor("#D64545")
      style = Paint.Style.FILL
    })
>>>>>>> origin/main
    canvas.drawPath(pinPath, Paint(Paint.ANTI_ALIAS_FLAG).apply {
      color = Color.WHITE
      style = Paint.Style.STROKE
      strokeWidth = 4f
<<<<<<< HEAD
      strokeJoin = Paint.Join.ROUND
    })
    canvas.drawCircle(cx, topCy, 10f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE })
    canvas.drawCircle(cx, topCy, 4.5f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor(fillColor) })
=======
    })
    canvas.drawCircle(cx, topCy, 10f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE })
    canvas.drawCircle(cx, topCy, 4.5f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#D64545") })
    return bitmap
  }

  private fun createUserPinBitmap(): Bitmap {
    val width = 72
    val height = 96
    val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)
    val cx = width / 2f
    val topCy = 30f
    val r = 24f
    val pinPath = Path().apply {
      moveTo(cx, height - 8f)
      cubicTo(cx - 22f, 58f, cx - 30f, 42f, cx - 30f, topCy)
      arcTo(cx - r, topCy - r, cx + r, topCy + r, 180f, 180f, false)
      cubicTo(cx + 30f, 42f, cx + 22f, 58f, cx, height - 8f)
      close()
    }
    canvas.drawPath(pinPath, Paint(Paint.ANTI_ALIAS_FLAG).apply {
      color = Color.parseColor("#2A000000")
      style = Paint.Style.FILL
    })
    canvas.drawPath(pinPath, Paint(Paint.ANTI_ALIAS_FLAG).apply {
      color = Color.parseColor("#1F6FEB")
      style = Paint.Style.FILL
    })
    canvas.drawPath(pinPath, Paint(Paint.ANTI_ALIAS_FLAG).apply {
      color = Color.WHITE
      style = Paint.Style.STROKE
      strokeWidth = 4f
    })
    canvas.drawCircle(cx, topCy, 10f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE })
    canvas.drawCircle(cx, topCy, 4.5f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#1F6FEB") })
>>>>>>> origin/main
    return bitmap
  }

  fun cacheCurrentView(onResult: (String) -> Unit) {
    val bounds = visibleBounds()
    if (bounds == null) {
      onResult("Map is not ready yet. Try again in a moment.")
      return
    }
    val definition = runCatching {
      OfflineTilePyramidRegionDefinition(
        "asset://native_map_style.json",
        bounds,
        6.0,
        16.0,
        context.resources.displayMetrics.density
      )
    }.getOrElse { error ->
      onResult("Could not prepare offline cache: ${error.message ?: "unknown error"}")
      return
    }
    val metadata = "HealthPulse Manipur offline map".toByteArray()
    OfflineManager.getInstance(context).createOfflineRegion(
      definition,
      metadata,
      object : OfflineManager.CreateOfflineRegionCallback {
        override fun onCreate(region: OfflineRegion) {
          region.setObserver(object : OfflineRegion.OfflineRegionObserver {
            override fun onStatusChanged(status: org.maplibre.android.offline.OfflineRegionStatus) {
              if (status.isComplete) onResult("Offline map saved for this view.")
            }

            override fun onError(error: org.maplibre.android.offline.OfflineRegionError) {
              onResult("Offline cache stopped: ${error.message}")
            }

            override fun mapboxTileCountLimitExceeded(limit: Long) {
              onResult("Offline cache limit reached ($limit tiles).")
            }
          })
          region.setDownloadState(OfflineRegion.STATE_ACTIVE)
          onResult("Offline map download started.")
        }

        override fun onError(error: String) {
          onResult("Could not cache this view: $error")
        }
      }
    )
  }
}
