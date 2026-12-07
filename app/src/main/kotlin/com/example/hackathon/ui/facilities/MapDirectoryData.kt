package com.example.hackathon.ui.facilities

import android.content.Context
import com.example.hackathon.BuildConfig
import com.example.hackathon.data.model.FacilityLocationValidation
import com.example.hackathon.data.model.HealthcareFacility
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt

internal val MANIPUR_DISTRICTS = listOf(
  "Imphal West", "Imphal East", "Thoubal", "Bishnupur", "Churachandpur", "Ukhrul",
  "Senapati", "Tamenglong", "Chandel", "Kakching", "Kangpokpi", "Tengnoupal",
  "Kamjong", "Noney", "Pherzawl", "Jiribam"
)

internal const val MANIPUR_CENTER_LATITUDE = 24.8170
internal const val MANIPUR_CENTER_LONGITUDE = 93.9368
/** Default framing: the full state fits a phone viewport with comfortable margins. */
<<<<<<< HEAD
internal const val DEFAULT_MAP_ZOOM = 7.0
=======
internal const val DEFAULT_MAP_ZOOM = 8.0
>>>>>>> origin/main
internal const val MANIPUR_MIN_LATITUDE = 23.55
internal const val MANIPUR_MAX_LATITUDE = 25.90
internal const val MANIPUR_MIN_LONGITUDE = 92.75
internal const val MANIPUR_MAX_LONGITUDE = 95.15

internal enum class MapLanguage(val code: String) { ENGLISH("en"), MEITEILON("mni") }

internal data class MapPhoto(
  val url: String,
  val title: String,
  val sourceLabel: String = "Wikimedia Commons"
)

internal data class SearchedPlace(val name: String, val latitude: Double, val longitude: Double, val displayName: String)

internal data class SearchSuggestion(
  val kind: String,
  val label: String,
  val meta: String,
  val facilityId: String = "",
  val latitude: Double = Double.NaN,
  val longitude: Double = Double.NaN
)

internal enum class FacilityTier(val key: String) {
  EMERGENCY("emergency"),
  TERTIARY("tertiary"),
  DISTRICT("district"),
  CHC("chc"),
  PHC("phc"),
  PRIVATE("private"),
  GENERAL("general")
}

internal fun tierOf(facility: HealthcareFacility): FacilityTier {
  val type = facility.facilityType.ifBlank { facility.type }.lowercase()
  val districtName = facility.name.lowercase()
  return when {
    facility.emergency24x7 || facility.emergencyServiceListed -> FacilityTier.EMERGENCY
    type.contains("district_hospital") || districtName.contains("district hospital") -> FacilityTier.DISTRICT
    type.contains("medical_college") || type.contains("multispecialty") ||
      type.contains("specialty_hospital") || facility.bedCount >= 200 -> FacilityTier.TERTIARY
    type == "chc" || type.contains("community health") -> FacilityTier.CHC
    type == "phc" || type == "uphc" || type == "aam" ||
      type.contains("primary health") || type.contains("health centre") -> FacilityTier.PHC
    facility.ownership.equals("private", ignoreCase = true) ||
      type.contains("clinic") || type.contains("nursing") || type.contains("diagnostic") -> FacilityTier.PRIVATE
    else -> FacilityTier.GENERAL
  }
}

internal fun normalizeMapText(value: String): String =
  value.lowercase()
    .replace('&', ' ')
    .replace(Regex("[^a-z0-9]+"), " ")
    .trim()

internal fun matchesService(facility: HealthcareFacility, service: String): Boolean {
  if (service == "any") return true
  val haystack = (facility.services + facility.specialties + facility.knownServices)
    .joinToString(" ") { normalizeMapText(it) }
  return when (service) {
    "trauma" -> haystack.contains("trauma") || haystack.contains("casualty") || haystack.contains("emergency")
    "icu" -> haystack.contains("icu") || haystack.contains("nicu") || haystack.contains("intensive")
    "dialysis" -> haystack.contains("dialysis")
    "blood" -> haystack.contains("blood bank") || haystack.contains("blood")
    "maternity" -> haystack.contains("maternity") || haystack.contains("maternal") ||
      haystack.contains("obstetric") || haystack.contains("delivery")
    "diagnostic" -> haystack.contains("mri") || haystack.contains("ct scan") ||
      haystack.contains("diagnostic") || haystack.contains("pathology")
    else -> true
  }
}

internal fun matchesTierFilter(facility: HealthcareFacility, filter: String, savedIds: Set<String>): Boolean =
  when (filter) {
    "all" -> true
    "emergency" -> facility.emergency24x7 || facility.emergencyServiceListed
    "tertiary" -> tierOf(facility) == FacilityTier.TERTIARY
    "district" -> tierOf(facility) == FacilityTier.DISTRICT
    "chc" -> tierOf(facility) == FacilityTier.CHC || tierOf(facility) == FacilityTier.PHC
    "pharmacies" -> normalizeMapText(facility.name + " " + facility.services.joinToString(" ")).contains("pharmac") ||
      facility.facilityType.contains("pharmacy", ignoreCase = true)
    "cmht" -> (facility.services + facility.specialties + facility.knownServices)
      .any { it.contains("cmht", ignoreCase = true) || it.contains("mental health", ignoreCase = true) }
    "pmjay" -> facility.abPmjayListed == true ||
      (facility.services + facility.specialties + facility.knownServices)
        .any { it.contains("pm jay", ignoreCase = true) || it.contains("pmjay", ignoreCase = true) }
    "saved" -> savedIds.contains(facility.id)
    else -> true
  }

internal fun filterFacilities(
  facilities: List<HealthcareFacility>,
  query: String,
  district: String?,
  tierFilter: String,
  serviceFilter: String,
  savedIds: Set<String>
): List<HealthcareFacility> {
  val q = normalizeMapText(query)
  return facilities.filter { facility ->
    val searchable = normalizeMapText(
      listOf(facility.name, facility.id, facility.district, facility.address, facility.pincode)
        .plus(facility.aliases)
        .joinToString(" ")
    )
    (q.isBlank() || searchable.contains(q)) &&
      (district == null || facility.district.equals(district, ignoreCase = true)) &&
      matchesTierFilter(facility, tierFilter, savedIds) &&
      matchesService(facility, serviceFilter)
  }
}

internal fun buildFacilityFeatures(
  facilities: List<HealthcareFacility>,
  selectedFacilityId: String? = null
): String {
  val collection = JSONObject()
    .put("type", "FeatureCollection")
  val features = JSONArray()
  facilities.forEach { facility ->
    if (!facility.hasUsableMapPin ||
      !FacilityLocationValidation.isPlausibleFacilityCoordinates(facility.latitude, facility.longitude)
    ) return@forEach
    val properties = JSONObject()
      .put("id", facility.id)
      .put("name", facility.name)
      .put("district", facility.district)
      .put("tier", tierOf(facility).key)
      .put("emergency", facility.emergency24x7 || facility.emergencyServiceListed)
      .put("selected", facility.id == selectedFacilityId)
    val geometry = JSONObject()
      .put("type", "Point")
      .put("coordinates", JSONArray().put(facility.longitude).put(facility.latitude))
    features.put(JSONObject().put("type", "Feature").put("id", facility.id).put("properties", properties).put("geometry", geometry))
  }
  return collection.put("features", features).toString()
}

internal fun buildPointFeature(id: String, latitude: Double, longitude: Double): String {
  val properties = JSONObject().put("id", id)
  val geometry = JSONObject()
    .put("type", "Point")
    .put("coordinates", JSONArray().put(longitude).put(latitude))
  return JSONObject()
    .put("type", "FeatureCollection")
    .put("features", JSONArray().put(JSONObject().put("type", "Feature").put("properties", properties).put("geometry", geometry)))
    .toString()
}

internal fun haversineKm(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
  val earthRadiusKm = 6371.0
  val dLat = Math.toRadians(lat2 - lat1)
  val dLon = Math.toRadians(lon2 - lon1)
  val a = sin(dLat / 2) * sin(dLat / 2) +
    cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) * sin(dLon / 2) * sin(dLon / 2)
  return earthRadiusKm * 2 * atan2(sqrt(a), sqrt(1 - a))
}

internal fun formatDistance(km: Double): String = when {
  km < 1.0 -> "${(km * 1000).roundToInt()} m"
  km < 10.0 -> String.format("%.1f km", km)
  else -> "${km.roundToInt()} km"
}

internal fun nearestEmergencyFacility(
  facilities: List<HealthcareFacility>,
  latitude: Double,
  longitude: Double
): Pair<HealthcareFacility, Double>? = facilities
  .filter { it.hasUsableMapPin && (it.emergency24x7 || it.emergencyServiceListed) }
  .map { it to haversineKm(latitude, longitude, it.latitude, it.longitude) }
  .minByOrNull { it.second }

/** Full 10-digit Open Location Code. Same algorithm as the HTML map, implemented offline in Kotlin. */
internal object OpenLocationCode {
  private const val ALPHABET = "23456789CFGHJMPQRVWX"
  private val RESOLUTIONS = doubleArrayOf(20.0, 1.0, 0.05, 0.0025, 0.000125, 0.00000625)

  fun encode(latitude: Double, longitude: Double, codeLength: Int = 10): String {
    if (!latitude.isFinite() || !longitude.isFinite()) return ""
    val lat = max(-90.0, min(90.0, latitude))
    val lng = ((longitude + 180.0) % 360.0 + 360.0) % 360.0
    var latAcc = lat + 90.0
    var lngAcc = if (lng == 360.0) 0.0 else lng
    val output = StringBuilder()
    for (index in 0 until codeLength / 2) {
      val resolution = RESOLUTIONS[index]
      val latDigit = (latAcc / resolution).toInt()
      val lngDigit = (lngAcc / resolution).toInt()
      output.append(ALPHABET[latDigit]).append(ALPHABET[lngDigit])
      latAcc -= latDigit * resolution
      lngAcc -= lngDigit * resolution
    }
    val full = output.toString()
    return full.take(8) + "+" + full.drop(8)
  }
}

internal object NativeMapGeometry {
  fun districtCentres(context: Context): Map<String, Pair<Double, Double>> {
    val result = mutableMapOf<String, Pair<Double, Double>>()
    runCatching {
      val text = context.assets.open("manipur_districts.geojson").bufferedReader().use { it.readText() }
      val features = JSONObject(text).optJSONArray("features") ?: return result
      for (index in 0 until features.length()) {
        val feature = features.optJSONObject(index) ?: continue
        val properties = feature.optJSONObject("properties") ?: continue
        val name = properties.optString("dtname").ifBlank { properties.optString("District") }.ifBlank { continue }
        val coordinates = mutableListOf<Pair<Double, Double>>()
        collectCoordinates(feature.optJSONObject("geometry")?.optJSONArray("coordinates"), coordinates)
        if (coordinates.isEmpty()) continue
        val lat = coordinates.map { it.second }.average()
        val lng = coordinates.map { it.first }.average()
        if (FacilityLocationValidation.isPlausibleFacilityCoordinates(lat, lng)) {
          result[name] = lat to lng
        }
      }
    }
    return result
  }

  fun boundaryCount(context: Context): Int = runCatching {
    val text = context.assets.open("manipur_districts.geojson").bufferedReader().use { it.readText() }
    JSONObject(text).optJSONArray("features")?.length() ?: 0
  }.getOrDefault(0)

  private fun collectCoordinates(array: JSONArray?, output: MutableList<Pair<Double, Double>>) {
    if (array == null || array.length() < 2) return
    val first = array.opt(0)
    if (first is Number || first is String) {
      val lng = runCatching { array.getDouble(0) }.getOrDefault(Double.NaN)
      val lat = runCatching { array.getDouble(1) }.getOrDefault(Double.NaN)
      if (lat.isFinite() && lng.isFinite()) output.add(lng to lat)
      return
    }
    for (index in 0 until array.length()) {
      collectCoordinates(array.optJSONArray(index), output)
    }
  }
}

internal object MapSearch {
  fun suggestions(facilities: List<HealthcareFacility>, query: String, savedIds: Set<String>): List<SearchSuggestion> {
    val q = normalizeMapText(query)
    if (q.isBlank()) return emptyList()
    val result = mutableListOf<SearchSuggestion>()
    MANIPUR_DISTRICTS.filter { normalizeMapText(it).contains(q) }.take(5).forEach { district ->
      result.add(SearchSuggestion("district", district, "District · Manipur"))
    }
    facilities.asSequence()
      .filter { facility ->
        normalizeMapText(listOf(facility.name, facility.id).joinToString(" ")).contains(q)
      }
      .take(8)
      .forEach { facility ->
        result.add(
          SearchSuggestion(
            kind = "facility",
            label = facility.name,
            meta = "${facility.district} · ${facility.type}${if (savedIds.contains(facility.id)) " · Saved" else ""}",
            facilityId = facility.id
          )
        )
      }
    facilities.asSequence()
      .map { facility -> facility.address to facility }
      .filter { (address, _) -> normalizeMapText(address).contains(q) }
      .distinctBy { it.first }
      .take(4)
      .forEach { (address, facility) ->
        result.add(
          SearchSuggestion(
            kind = "place",
            label = address,
            meta = "Landmark · ${facility.district}",
            latitude = facility.latitude,
            longitude = facility.longitude
          )
        )
      }
    return result.take(12)
  }

  fun geocodePlace(query: String): SearchedPlace? {
    val url = "https://nominatim.openstreetmap.org/search?format=json&limit=1&bounded=1" +
      "&viewbox=${MANIPUR_MIN_LONGITUDE}%2C${MANIPUR_MAX_LATITUDE}%2C${MANIPUR_MAX_LONGITUDE}%2C${MANIPUR_MIN_LATITUDE}" +
      "&q=${URLEncoder.encode(query, "UTF-8")}"
    val body = getJson(url) ?: return null
    val first = runCatching { JSONArray(body).optJSONObject(0) }.getOrNull() ?: return null
    val lat = runCatching { first.getDouble("lat") }.getOrDefault(Double.NaN)
    val lng = runCatching { first.getDouble("lon") }.getOrDefault(Double.NaN)
    if (!FacilityLocationValidation.isPlausibleFacilityCoordinates(lat, lng)) return null
    val display = first.optString("display_name", query)
    return SearchedPlace(display.split(',').first().trim().ifBlank { query }, lat, lng, display)
  }
}

internal data class RouteResult(
  val points: List<Pair<Double, Double>>,
  val distanceKm: Double,
  val etaMinutes: Int,
  val isFallback: Boolean
)

internal object RoutePlanner {
  fun route(
    mode: String,
    fromLatitude: Double,
    fromLongitude: Double,
    toLatitude: Double,
    toLongitude: Double
  ): RouteResult {
    val profile = when (mode) {
      "walk" -> "foot"
      "cycle" -> "bike"
      else -> "driving"
    }
    val url = "https://router.project-osrm.org/route/v1/$profile/" +
      "$fromLongitude,$fromLatitude;$toLongitude,$toLatitude?overview=full&geometries=geojson"
    val body = getJson(url)
    val route = runCatching {
      JSONArray(JSONObject(body ?: "{}").optString("routes", "[]")).optJSONObject(0)
    }.getOrNull()
    val coordinates = route?.optJSONObject("geometry")?.optJSONArray("coordinates")
    if (coordinates != null && coordinates.length() >= 2) {
      val points = (0 until coordinates.length()).mapNotNull { index ->
        val point = coordinates.optJSONArray(index) ?: return@mapNotNull null
        val lng = runCatching { point.getDouble(0) }.getOrDefault(Double.NaN)
        val lat = runCatching { point.getDouble(1) }.getOrDefault(Double.NaN)
        if (lat.isFinite() && lng.isFinite()) lng to lat else null
      }
      if (points.size >= 2) {
        val distance = runCatching { route.getDouble("distance") }.getOrDefault(Double.NaN) / 1000.0
        val duration = runCatching { route.getDouble("duration") }.getOrDefault(Double.NaN) / 60.0
        return RouteResult(
          points = points,
          distanceKm = if (distance.isFinite() && distance > 0) distance
          else haversineKm(fromLatitude, fromLongitude, toLatitude, toLongitude),
          etaMinutes = if (duration.isFinite() && duration >= 0) duration.roundToInt() else 0,
          isFallback = false
        )
      }
    }
    return RouteResult(
      points = listOf(fromLongitude to fromLatitude, toLongitude to toLatitude),
      distanceKm = haversineKm(fromLatitude, fromLongitude, toLatitude, toLongitude),
      etaMinutes = 0,
      isFallback = true
    )
  }
}

internal object PlacePhotos {
  private val cache = mutableMapOf<String, List<MapPhoto>>()

  fun fetch(query: String): List<MapPhoto> {
    val key = normalizeMapText(query)
    if (key.isBlank()) return emptyList()
    cache[key]?.let { return it }

    val fromGoogle = fetchGoogleMapsPhotos(query)
    if (fromGoogle.isNotEmpty()) {
      cache[key] = fromGoogle
      return fromGoogle
    }

    val fromCommons = fetchCommonsPhotos(query)
    cache[key] = fromCommons
    return fromCommons
  }

  /** Google Places (New) photos. Needs a Google Maps Platform key supplied at build time. */
  private fun fetchGoogleMapsPhotos(query: String): List<MapPhoto> {
    val apiKey = BuildConfig.GOOGLE_MAPS_API_KEY.trim()
    if (apiKey.isBlank()) return emptyList()

    val requestBody = "{\"textQuery\":\"${jsonEscape("$query, Manipur, India")}\"}"
    val response = postJson(
      urlText = "https://places.googleapis.com/v1/places:searchText",
      body = requestBody,
      headers = mapOf(
        "Content-Type" to "application/json",
        "X-Goog-Api-Key" to apiKey,
        "X-Goog-FieldMask" to "places.displayName,places.photos"
      )
    ) ?: return emptyList()

    val places = runCatching { JSONObject(response).optJSONArray("places") }.getOrNull()
      ?: return emptyList()

    val photos = mutableListOf<MapPhoto>()
    for (placeIndex in 0 until minOf(places.length(), 3)) {
      val place = places.optJSONObject(placeIndex) ?: continue
      val placeName = place.optJSONObject("displayName")?.optString("text", "").orEmpty()
        .takeIf(String::isNotBlank) ?: query
      val placePhotos = place.optJSONArray("photos") ?: continue
      for (photoIndex in 0 until minOf(placePhotos.length(), 4)) {
        val photoName = placePhotos.optJSONObject(photoIndex)?.optString("name", "").orEmpty()
        if (photoName.isBlank()) continue
        val photoUrl = "https://places.googleapis.com/v1/$photoName/media" +
          "?maxWidthPx=420&key=${URLEncoder.encode(apiKey, "UTF-8")}"
        photos.add(MapPhoto(photoUrl, placeName, "Google Maps"))
        if (photos.size >= 7) break
      }
      if (photos.size >= 7) break
    }
    return photos.take(7)
  }

  private fun fetchCommonsPhotos(query: String): List<MapPhoto> {
    val url = "https://commons.wikimedia.org/w/api.php?action=query&generator=search" +
      "&gsrsearch=${URLEncoder.encode("$query Manipur", "UTF-8")}" +
      "&gsrnamespace=6&gsrlimit=7&prop=imageinfo&iiprop=url&iiurlwidth=420&format=json"
    val body = getJson(url) ?: return emptyList()
    val pages = runCatching { JSONObject(body).optJSONObject("query")?.optJSONObject("pages") }.getOrNull()
      ?: return emptyList()
    val photos = mutableListOf<MapPhoto>()
    val keys = pages.keys()
    while (keys.hasNext()) {
      val page = pages.optJSONObject(keys.next()) ?: continue
      val thumbnail = page.optJSONArray("imageinfo")?.optJSONObject(0)?.optString("thumburl", "") ?: continue
      if (!thumbnail.startsWith("https://")) continue
      photos.add(MapPhoto(thumbnail, page.optString("title", "Photo").removePrefix("File:")))
    }
    return photos.take(7)
  }
}

private fun jsonEscape(value: String): String = value
  .replace("\\", "\\\\")
  .replace("\"", "\\\"")
  .replace("\n", "\\n")

private fun postJson(
  urlText: String,
  body: String,
  headers: Map<String, String>
): String? = runCatching {
  val connection = URL(urlText).openConnection() as HttpURLConnection
  connection.requestMethod = "POST"
  connection.connectTimeout = 6_000
  connection.readTimeout = 9_000
  connection.doOutput = true
  headers.forEach { (name, value) -> connection.setRequestProperty(name, value) }
  connection.outputStream.use { it.write(body.toByteArray(Charsets.UTF_8)) }
  connection.inputStream.use { it.bufferedReader().readText() }
}.getOrNull()

private fun getJson(urlText: String): String? = runCatching {
  val connection = URL(urlText).openConnection() as HttpURLConnection
  connection.connectTimeout = 6_000
  connection.readTimeout = 9_000
  connection.setRequestProperty("User-Agent", "HealthPulseManipur/1.0 (native map)")
  connection.setRequestProperty("Accept", "application/json")
  connection.inputStream.use { it.bufferedReader().readText() }
}.getOrNull()

private val MAP_LABELS = mapOf(
  "all" to "All", "emergency" to "24/7 Emergency", "tertiary" to "Tertiary",
  "district" to "District Hosp.", "chc" to "CHC/PHC", "pharmacies" to "Pharmacies",
  "cmht" to "CMHT", "pmjay" to "PM-JAY", "saved" to "Saved", "anyService" to "Any service",
  "openNow" to "Open now · OPD", "closedNow" to "Closed now · OPD",
  "open247" to "Open 24/7 · Emergency",
  "addressOnly" to "Address only — no verified map pin. Call to confirm.",
  "navigate" to "Navigate", "call" to "Call Facility", "ambulance" to "Ambulance",
  "openMaps" to "Open in Maps", "sos" to "SOS · Nearest",
  "search" to "Search facilities", "allManipur" to "All Manipur",
  "healthcare" to "Healthcare facilities", "hideUI" to "Hide UI (clean map)", "showUI" to "Show UI",
  "approxBadge" to "Approximate location — call to confirm exact landmark",
  "suggestPin" to "Suggest Exact Pin", "cache" to "Cache Current View Offline",
  "language" to "Meiteilon", "sosTools" to "SOS & Emergency", "sendLocation" to "Send my location",
  "sendSms" to "SMS", "sendWhatsapp" to "WhatsApp", "shareNative" to "Share",
  "plusCode" to "Plus Code", "copy" to "Copy", "iNeedHelp" to "I need help.",
  "helplines" to "Helpline directory",
  "privacySos" to "Your location is used only on this device unless you choose to send it.",
  "locationOff" to "Turn on location to share your position.", "nearest" to "Nearest 24/7 facility",
  "callNow" to "Call", "back" to "Back", "verifyNote" to "Verify all numbers before release.",
  "ambulanceCard" to "Ambulance help card", "bookOnline" to "Book appointment online"
)

private val MEITEILON_LABELS = mapOf(
  "all" to "ꯑꯁꯨꯞ (All)", "emergency" to "24/7 ꯑꯃꯥꯞꯕ (Emergency)",
  "tertiary" to "ꯃꯤꯑꯣꯢ (Tertiary)", "district" to "ꯃꯁꯛ (District)", "chc" to "CHC/PHC",
  "pharmacies" to "ꯆꯥꯟꯕ (Pharmacy)", "cmht" to "CMHT", "pmjay" to "PM-JAY",
  "saved" to "ꯃꯤꯁꯩ (Saved)", "anyService" to "ꯁꯔꯤ (Any)", "openNow" to "ꯃꯦꯠ (Open now)",
  "closedNow" to "ꯈꯪ (Closed now)", "open247" to "24/7 ꯃꯦꯠ (Open)",
  "addressOnly" to "ꯆꯠꯅꯤꯡꯒꯤ ꯆꯥꯟꯕ (Address only) — ꯃꯦꯠꯁꯤꯟ ꯈꯪꯗꯦ. ꯁꯣꯢꯁꯤꯟꯒ ꯁꯤꯟꯅꯒꯗꯦ.",
  "navigate" to "ꯃꯦꯠꯁꯤꯟ (Navigate)", "call" to "ꯁꯣꯢꯁꯤꯟ (Call)",
  "ambulance" to "ꯃꯔꯥꯟ (Ambulance)", "openMaps" to "ꯃꯦꯞ (Open in Maps)",
  "sos" to "ꯃꯔꯥꯟ (SOS Nearest)", "search" to "ꯆꯥꯟꯕ/ꯃꯁꯛ/꯳ꯤꯟꯕꯤ…",
  "allManipur" to "ꯃꯅꯤꯄꯨꯞ (All Manipur)", "healthcare" to "ꯆꯥꯟꯕ ꯃꯔꯤ (Facilities)",
  "hideUI" to "ꯉꯥꯛꯁꯤꯟ (Hide UI)", "showUI" to "ꯉꯥꯛꯁꯤꯟ (Show UI)",
  "approxBadge" to "ꯃꯍꯤꯡ (Approximate) — ꯁꯣꯢꯁꯤꯟ",
  "suggestPin" to "ꯃꯦꯠꯁꯤꯟ (Suggest Pin)", "cache" to "ꯃꯦꯠꯁꯤꯟ (Cache Offline)",
  "language" to "English", "sosTools" to "ꯃꯔꯥꯟ (SOS)",
  "sendLocation" to "ꯃꯤꯁꯩ ꯃꯦꯠꯁꯤꯟ (Send location)", "sendSms" to "SMS",
  "sendWhatsapp" to "WhatsApp", "shareNative" to "ꯁꯣꯢꯁꯤꯟ (Share)",
  "plusCode" to "Plus Code", "copy" to "ꯀꯣꞗ (Copy)",
  "iNeedHelp" to "ꯃꯤ ꯃꯦꯠꯁꯤꯟ (I need help.)", "helplines" to "ꯁꯣꯢꯁꯤꯟ ꯃꯇꯨ (Helplines)",
  "privacySos" to "ꯃꯃꯤ ꯃꯦꯠ (Location) ꯑꯃꯥꯞꯕ ꯁꯣꯢꯁꯤꯟꯅ (only) ꯃꯤꯁꯩ ꯃꯦꯠꯁꯤꯟ (send)",
  "locationOff" to "ꯃꯦꯠ (Location) ꯑꯣꯟ (on) ꯁꯣꯢꯁꯤꯟ (share)",
  "nearest" to "ꯃꯔꯥꯟ 24/7 (Nearest)", "callNow" to "ꯁꯣꯢꯁꯤꯟ (Call)",
  "back" to "ꯅꯥꯛ (Back)", "verifyNote" to "ꯃꯇꯨ (Numbers) ꯁꯣꯢꯁꯤꯟ (verify)",
  "ambulanceCard" to "ꯃꯔꯥꯟ ꯃꯦꯠ (Ambulance card)",
  "bookOnline" to "ꯑꯣꯟꯂꯥꯢꯟ ꯑꯥꯞꯟꯃꯦꯟꯠ (Book online)"
)

internal fun mapText(language: MapLanguage, key: String): String =
  if (language == MapLanguage.MEITEILON) MEITEILON_LABELS[key] ?: MAP_LABELS[key] ?: key
  else MAP_LABELS[key] ?: key
