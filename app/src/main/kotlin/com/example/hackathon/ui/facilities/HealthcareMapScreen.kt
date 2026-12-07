package com.example.hackathon.ui.facilities

import android.Manifest
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
<<<<<<< HEAD
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
=======
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
>>>>>>> origin/main
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
<<<<<<< HEAD
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
=======
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
>>>>>>> origin/main
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
<<<<<<< HEAD
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
=======
>>>>>>> origin/main
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.FilterList
<<<<<<< HEAD
=======
import androidx.compose.material.icons.filled.HelpOutline
>>>>>>> origin/main
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.LocalPhone
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Navigation
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
<<<<<<< HEAD
=======
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
>>>>>>> origin/main
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.layout.ContentScale
<<<<<<< HEAD
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.zIndex
import androidx.compose.ui.res.stringResource
=======
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
>>>>>>> origin/main
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
<<<<<<< HEAD
import coil.ImageLoader
import coil.compose.AsyncImage
import coil.decode.GifDecoder
import com.example.hackathon.R
=======
import coil.compose.AsyncImage
>>>>>>> origin/main
import com.example.hackathon.data.emergency.LiveLocationManager
import com.example.hackathon.data.model.FacilityLocationValidation
import com.example.hackathon.data.model.FacilityOpenStatus
import com.example.hackathon.data.model.HealthcareFacility
import com.example.hackathon.data.permission.PermissionManager
import com.example.hackathon.data.repository.FacilitiesRepository
import com.example.hackathon.ui.shared.ModernScreenHeader
import com.example.hackathon.ui.theme.AppMotion
import com.example.hackathon.ui.theme.AppRadius
import com.example.hackathon.ui.theme.AppSpacing
import com.example.hackathon.ui.theme.AppTouchTarget
import com.example.hackathon.ui.theme.LocalAppThemeIsDark
import com.example.hackathon.ui.theme.ModernDisplayFontFamily
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import org.maplibre.android.MapLibre
import org.maplibre.android.maps.MapView
import kotlin.math.cos
import kotlin.math.roundToInt

private const val SAVED_FACILITIES_KEY = "manipur-care-saved-v1"
<<<<<<< HEAD
=======
private const val HELP_SEEN_KEY = "manipur-help-seen-v1"
>>>>>>> origin/main

/**
 * Fully native map screen. MapLibre renders Manipur boundaries and published facility pins;
 * Compose owns search, filters, detail, routing, SOS, saving and the booking handoff.
 * Address-only facilities remain searchable but never receive a guessed pin.
 */
@Composable
fun HealthcareMapScreen(
  modifier: Modifier = Modifier,
  onBackClick: () -> Unit = {},
  onBookAppointment: (String, String, String) -> Unit = { _, _, _ -> }
) {
  val context = LocalContext.current
  val lifecycleOwner = LocalLifecycleOwner.current
<<<<<<< HEAD
  val density = LocalDensity.current
  val scope = rememberCoroutineScope()
  val focusRequester = remember { FocusRequester() }
  val gifImageLoader = remember(context) {
    ImageLoader.Builder(context)
      .components { add(GifDecoder.Factory()) }
      .build()
  }
=======
  val scope = rememberCoroutineScope()
  val focusRequester = remember { FocusRequester() }
>>>>>>> origin/main

  val facilities = remember { FacilitiesRepository.getFacilities(context) }
  val districtCentres = remember { NativeMapGeometry.districtCentres(context) }
  val prefs = remember { context.getSharedPreferences("healthpulse-map", Context.MODE_PRIVATE) }

  val darkMap = LocalAppThemeIsDark.current
  var language by remember { mutableStateOf(MapLanguage.ENGLISH) }
<<<<<<< HEAD
  var satellite by remember { mutableStateOf(true) }
=======
  var satellite by remember { mutableStateOf(false) }
>>>>>>> origin/main
  var query by remember { mutableStateOf("") }
  var searchFocused by remember { mutableStateOf(false) }
  var suggestionIndex by remember { mutableIntStateOf(-1) }
  var tierFilter by remember { mutableStateOf("all") }
  var serviceFilter by remember { mutableStateOf("any") }
  var selectedDistrict by remember { mutableStateOf<String?>(null) }
  var selectedPlace by remember { mutableStateOf<SearchedPlace?>(null) }
  var selectedFacilityId by remember { mutableStateOf<String?>(null) }
  var savedIds by remember { mutableStateOf(loadSavedFacilities(context)) }
  var panelExpanded by remember { mutableStateOf(false) }
<<<<<<< HEAD
  var inlineSearch by remember { mutableStateOf(false) }
  var hideUi by remember { mutableStateOf(false) }
=======
  var hideUi by remember { mutableStateOf(false) }
  var helpVisible by remember { mutableStateOf(!prefs.getBoolean(HELP_SEEN_KEY, false)) }
>>>>>>> origin/main
  var sosVisible by remember { mutableStateOf(false) }
  var suggestMode by remember { mutableStateOf(false) }
  var suggestedPin by remember { mutableStateOf<Pair<Double, Double>?>(null) }
  var routingOriginPin by remember { mutableStateOf<Pair<Double, Double>?>(null) }
  var onSiteAttested by remember { mutableStateOf(false) }
  var routeMode by remember { mutableStateOf("drive") }
  var routeResult by remember { mutableStateOf<RouteResult?>(null) }
  var routeLoading by remember { mutableStateOf(false) }
  var photos by remember { mutableStateOf<List<MapPhoto>>(emptyList()) }
  var mapReady by remember { mutableStateOf(false) }
  var mapError by remember { mutableStateOf<String?>(null) }
  var cameraInfo by remember {
    mutableStateOf(Triple(MANIPUR_CENTER_LATITUDE, MANIPUR_CENTER_LONGITUDE, DEFAULT_MAP_ZOOM))
  }
  var toast by remember { mutableStateOf<String?>(null) }
  var locationRequestedByUser by remember { mutableStateOf(false) }
  var mapViewRef by remember { mutableStateOf<MapView?>(null) }
<<<<<<< HEAD
  var headerHeight by remember { mutableStateOf(0.dp) }

  val liveLocation by LiveLocationManager.liveLocation.collectAsState()
  val controller = remember { NativeMapController(context) }
  LaunchedEffect(controller) { controller.applyBasemap(true) }
=======

  val liveLocation by LiveLocationManager.liveLocation.collectAsState()
  val controller = remember { NativeMapController(context) }
>>>>>>> origin/main

  val locationPermissionLauncher = rememberLauncherForActivityResult(
    ActivityResultContracts.RequestMultiplePermissions()
  ) { results ->
    if (results.values.any { it }) {
      LiveLocationManager.requestExactLocation(context)
      locationRequestedByUser = true
    } else {
      toast = "Location is off. You can still search the directory or drop a pin."
    }
  }

  val requestLocation = {
    if (PermissionManager.hasLocationPermission(context)) {
      locationRequestedByUser = true
      LiveLocationManager.requestExactLocation(context)
    } else {
      locationRequestedByUser = true
      locationPermissionLauncher.launch(
        arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION)
      )
    }
  }

  val selectedFacility = remember(selectedFacilityId, facilities) {
    facilities.firstOrNull { it.id == selectedFacilityId }
  }
  val filteredFacilities = remember(query, selectedDistrict, tierFilter, serviceFilter, savedIds, facilities) {
    filterFacilities(facilities, query, selectedDistrict, tierFilter, serviceFilter, savedIds)
  }
  var suggestions by remember { mutableStateOf<List<SearchSuggestion>>(emptyList()) }

  fun showToast(message: String) {
    toast = message
  }

<<<<<<< HEAD
=======
  fun markHelpSeen() {
    helpVisible = false
    prefs.edit().putBoolean(HELP_SEEN_KEY, true).apply()
  }

>>>>>>> origin/main
  fun clearSelectedFacility() {
    selectedFacilityId = null
    routeResult = null
    suggestMode = false
    suggestedPin = null
    onSiteAttested = false
    controller.setRoute(emptyList())
    controller.setSuggestMode(false)
  }

  fun openExternal(uriText: String) {
    val uri = runCatching { Uri.parse(uriText) }.getOrNull() ?: return
    runCatching {
      context.startActivity(Intent(Intent.ACTION_VIEW, uri).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    }.onFailure { showToast("No app is available to open this link.") }
  }

  fun dial(number: String) {
    if (number.isBlank()) {
      showToast("No phone number is published for this facility.")
      return
    }
    runCatching {
      context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:$number")))
    }.onFailure { showToast("Could not open the dialer.") }
  }

  fun copyText(label: String, value: String) {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
    if (clipboard == null) {
      showToast("Clipboard is unavailable.")
      return
    }
    clipboard.setPrimaryClip(ClipData.newPlainText(label, value))
    showToast("$label copied.")
  }

  fun shareText(text: String) {
    val intent = Intent(Intent.ACTION_SEND).apply {
      type = "text/plain"
      putExtra(Intent.EXTRA_TEXT, text)
    }
    runCatching {
      context.startActivity(Intent.createChooser(intent, "Share location"))
    }.onFailure { showToast("No sharing app is available.") }
  }

  fun flyToDistrict(district: String) {
    val centre = districtCentres[district]
    if (centre != null) controller.flyTo(centre.first, centre.second, 10.5)
    else showToast("District boundary centre is unavailable.")
  }

  fun submitSuggestion(suggestion: SearchSuggestion) {
    when (suggestion.kind) {
      "district" -> {
        selectedDistrict = suggestion.label
        selectedPlace = null
        clearSelectedFacility()
        panelExpanded = true
        flyToDistrict(suggestion.label)
      }
      "facility" -> {
        val facility = facilities.firstOrNull { it.id == suggestion.facilityId }
        if (facility != null) {
          selectedFacilityId = facility.id
          selectedDistrict = facility.district
          selectedPlace = null
          panelExpanded = false
          if (facility.hasUsableMapPin) controller.flyTo(facility.latitude, facility.longitude, 14.0)
        }
      }
      "place" -> {
        selectedPlace = SearchedPlace(suggestion.label, suggestion.latitude, suggestion.longitude, suggestion.meta)
        selectedDistrict = null
        clearSelectedFacility()
        panelExpanded = true
        controller.flyTo(suggestion.latitude, suggestion.longitude, 13.5)
      }
    }
<<<<<<< HEAD
    inlineSearch = false
=======
>>>>>>> origin/main
    searchFocused = false
    suggestionIndex = -1
  }

  fun submitSearch() {
    val match = suggestions.getOrNull(suggestionIndex.coerceAtLeast(0)) ?: suggestions.firstOrNull()
    if (match != null) {
      submitSuggestion(match)
      return
    }
    if (query.isBlank()) return
    scope.launch {
      val place = withContext(Dispatchers.IO) { MapSearch.geocodePlace(query) }
      if (place != null) {
        selectedPlace = place
        selectedDistrict = null
        clearSelectedFacility()
        panelExpanded = true
<<<<<<< HEAD
        inlineSearch = false
        searchFocused = false
=======
>>>>>>> origin/main
        controller.flyTo(place.latitude, place.longitude, 13.5)
      } else {
        showToast("No Manipur place matched that search.")
      }
    }
  }

  controller.onFacilityClick = { id ->
    selectedFacilityId = id
    panelExpanded = false
    val facility = facilities.firstOrNull { it.id == id }
    if (facility != null && facility.hasUsableMapPin) {
      controller.flyTo(facility.latitude, facility.longitude, maxOf(controller.map?.cameraPosition?.zoom ?: 13.0, 13.0))
    }
  }
  controller.onDistrictClick = { district ->
    val canonical = MANIPUR_DISTRICTS.firstOrNull { it.equals(district, ignoreCase = true) }
    if (canonical != null) {
      selectedDistrict = canonical
      panelExpanded = true
      flyToDistrict(canonical)
    }
  }
  controller.onMapTap = { latitude, longitude ->
    if (suggestMode) {
      suggestedPin = latitude to longitude
      controller.setDroppedPin(latitude, longitude)
    } else {
      routingOriginPin = latitude to longitude
      controller.setDroppedPin(latitude, longitude)
      routeResult = null
      showToast("Dropped pin set as route origin.")
    }
  }
  controller.onCameraMoved = { latitude, longitude, zoom ->
    cameraInfo = Triple(latitude, longitude, zoom)
  }
  controller.onStyleReady = {
    mapReady = true
    mapError = null
  }
  controller.onStyleError = { message ->
    mapReady = false
    mapError = message
  }

  LaunchedEffect(Unit) {
    if (PermissionManager.hasLocationPermission(context)) LiveLocationManager.requestExactLocation(context)
  }

  LaunchedEffect(darkMap) {
    controller.applyTheme(darkMap)
  }

  LaunchedEffect(query, savedIds, facilities) {
    suggestions = withContext(Dispatchers.Default) { MapSearch.suggestions(facilities, query, savedIds) }
    suggestionIndex = -1
  }

  LaunchedEffect(savedIds) {
    prefs.edit().putStringSet(SAVED_FACILITIES_KEY, savedIds).apply()
  }

  LaunchedEffect(searchFocused) {
    if (searchFocused) runCatching { focusRequester.requestFocus() }
  }

  LaunchedEffect(filteredFacilities, selectedFacilityId) {
    controller.setFacilities(buildFacilityFeatures(filteredFacilities, selectedFacilityId))
  }

  LaunchedEffect(suggestMode) {
    controller.setSuggestMode(suggestMode)
  }

  LaunchedEffect(selectedDistrict, selectedPlace) {
    controller.setSelectedDistrict(selectedDistrict)
    val subject = selectedPlace?.name ?: selectedDistrict
    photos = if (subject.isNullOrBlank()) emptyList()
    else withContext(Dispatchers.IO) { PlacePhotos.fetch(subject) }
  }

  val locationAvailable = FacilityLocationValidation.isPlausibleFacilityCoordinates(
    liveLocation.latitude,
    liveLocation.longitude
  )
  LaunchedEffect(locationAvailable, liveLocation.latitude, liveLocation.longitude, liveLocation.accuracyMeters) {
    if (!locationAvailable) return@LaunchedEffect
    controller.setUserLocation(liveLocation.latitude, liveLocation.longitude, liveLocation.accuracyMeters)
    if (locationRequestedByUser) {
      locationRequestedByUser = false
      controller.flyTo(liveLocation.latitude, liveLocation.longitude, 13.0)
      showToast("Location shown on the map.")
    }
  }

  val routeOrigin = routingOriginPin ?: if (locationAvailable) liveLocation.latitude to liveLocation.longitude else null
  LaunchedEffect(selectedFacilityId, routeMode, routeOrigin?.first, routeOrigin?.second) {
    val destination = facilities.firstOrNull { it.id == selectedFacilityId }
    if (destination == null || !destination.hasUsableMapPin || routeOrigin == null) {
      routeResult = null
      controller.setRoute(emptyList())
      return@LaunchedEffect
    }
    routeLoading = true
    val result = withContext(Dispatchers.IO) {
      RoutePlanner.route(routeMode, routeOrigin.first, routeOrigin.second, destination.latitude, destination.longitude)
    }
    routeResult = result
    routeLoading = false
    controller.setRoute(result.points)
  }

  LaunchedEffect(toast) {
    if (toast != null) {
      delay(2_800)
      toast = null
    }
  }

  DisposableEffect(lifecycleOwner) {
    val observer = LifecycleEventObserver { _, event ->
      when (event) {
        Lifecycle.Event.ON_START -> mapViewRef?.onStart()
        Lifecycle.Event.ON_RESUME -> mapViewRef?.onResume()
        Lifecycle.Event.ON_PAUSE -> mapViewRef?.onPause()
        Lifecycle.Event.ON_STOP -> mapViewRef?.onStop()
        else -> Unit
      }
    }
    lifecycleOwner.lifecycle.addObserver(observer)
    onDispose {
      lifecycleOwner.lifecycle.removeObserver(observer)
      mapViewRef?.onDestroy()
      controller.map = null
    }
  }

  BackHandler(enabled = true) {
    when {
      sosVisible -> sosVisible = false
<<<<<<< HEAD
=======
      helpVisible -> markHelpSeen()
>>>>>>> origin/main
      hideUi -> hideUi = false
      suggestMode -> {
        suggestMode = false
        suggestedPin = null
        onSiteAttested = false
        controller.setDroppedPin(null, null)
      }
<<<<<<< HEAD
      selectedFacilityId != null -> {
        clearSelectedFacility()
        panelExpanded = true
      }
=======
      selectedFacilityId != null -> clearSelectedFacility()
>>>>>>> origin/main
      selectedPlace != null || selectedDistrict != null -> {
        selectedPlace = null
        selectedDistrict = null
      }
<<<<<<< HEAD
      inlineSearch -> {
        inlineSearch = false
        query = ""
        searchFocused = false
        suggestions = emptyList()
      }
=======
>>>>>>> origin/main
      searchFocused || query.isNotBlank() -> {
        query = ""
        searchFocused = false
        suggestions = emptyList()
      }
      panelExpanded -> panelExpanded = false
      else -> onBackClick()
    }
  }

<<<<<<< HEAD
  Box(
=======
  Column(
>>>>>>> origin/main
    modifier = modifier
      .fillMaxSize()
      .background(MaterialTheme.colorScheme.background)
  ) {
<<<<<<< HEAD
    AndroidView(
=======
    ModernScreenHeader(
      title = "Facility map",
      subtitle = "Native map · published pins only · verify before travel",
      onBack = onBackClick,
      actions = {
        MapLanguageToggle(
          language = language,
          onToggle = {
            language = if (language == MapLanguage.ENGLISH) {
              MapLanguage.MEITEILON
            } else {
              MapLanguage.ENGLISH
            }
          }
        )
      }
    )

    Box(modifier = Modifier.fillMaxSize()) {
      AndroidView(
>>>>>>> origin/main
        modifier = Modifier.fillMaxSize(),
        factory = { factoryContext ->
          runCatching<android.view.View> {
            // MapView throws without this call; initialize before it is constructed.
            MapLibre.getInstance(factoryContext.applicationContext)
            MapView(factoryContext).also { mapView ->
              mapViewRef = mapView
              mapView.onCreate(null)
              mapView.onStart()
              mapView.onResume()
              mapView.getMapAsync { mapLibreMap -> controller.attach(mapLibreMap) }
            }
          }.getOrElse { error ->
            mapError = "Map engine could not start: ${error.message ?: "unknown error"}"
            android.view.View(factoryContext)
          }
        }
      )

      if (!hideUi) {
        Column(
          modifier = Modifier
            .align(Alignment.TopEnd)
<<<<<<< HEAD
            .padding(start = 12.dp, top = headerHeight + 12.dp, end = 12.dp, bottom = 12.dp),
=======
            .padding(12.dp),
>>>>>>> origin/main
          verticalArrangement = Arrangement.spacedBy(8.dp),
          horizontalAlignment = Alignment.End
        ) {
          MapControlButton(
            icon = Icons.Filled.Layers,
<<<<<<< HEAD
            label = if (satellite) "Satellite" else "Terrain",
=======
            label = if (satellite) "Satellite" else "Roadmap",
>>>>>>> origin/main
            contentDescription = "Toggle basemap"
          ) {
            satellite = !satellite
            controller.applyBasemap(satellite)
          }
          MapControlButton(Icons.Filled.MyLocation, "Locate", "Show my location") { requestLocation() }
<<<<<<< HEAD
          MapControlButton(
            icon = Icons.Filled.Warning,
            label = stringResource(R.string.sos_send),
            contentDescription = stringResource(R.string.sos_send),
            gifModel = "file:///android_asset/sos.gif",
            imageLoader = gifImageLoader
          ) { sosVisible = true }
=======
          MapControlButton(Icons.Filled.Warning, "SOS", "Emergency help") { sosVisible = true }
          MapControlButton(Icons.Filled.HelpOutline, "Help", "Map legend") { helpVisible = true }
>>>>>>> origin/main
          MapControlButton(Icons.Filled.Download, "Offline", "Cache current view offline") {
            controller.cacheCurrentView { message -> showToast(message) }
          }
          MapControlButton(Icons.Filled.VisibilityOff, "Clean", "Hide map controls") { hideUi = true }
        }
      } else {
        MapControlButton(
          modifier = Modifier
            .align(Alignment.TopEnd)
<<<<<<< HEAD
            .padding(start = 12.dp, top = headerHeight + 12.dp, end = 12.dp, bottom = 12.dp),
=======
            .padding(12.dp),
>>>>>>> origin/main
          icon = Icons.Filled.Layers,
          label = mapText(language, "showUI"),
          contentDescription = "Show map controls"
        ) { hideUi = false }
      }

      if (mapError != null) {
        Surface(
          modifier = Modifier
            .align(Alignment.Center)
            .padding(24.dp),
          shape = RoundedCornerShape(20.dp),
          color = MaterialTheme.colorScheme.errorContainer
        ) {
          Column(
            modifier = Modifier.padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
          ) {
            Text("Map could not start", style = MaterialTheme.typography.titleMedium)
            Text(mapError ?: "", style = MaterialTheme.typography.bodySmall)
            Button(onClick = { controller.retryStyle() }) { Text("Retry map loading") }
          }
        }
      }

<<<<<<< HEAD
=======
      Surface(
        modifier = Modifier
          .align(Alignment.BottomCenter)
          .padding(bottom = if (panelExpanded || selectedFacility != null) 0.dp else 12.dp),
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f)
      ) {
        Text(
          text = String.format(
            "%.4f, %.4f · z%.1f · ~%d m",
            cameraInfo.first,
            cameraInfo.second,
            cameraInfo.third,
            mapScaleMeters(cameraInfo.first, cameraInfo.third)
          ),
          modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant
        )
      }

>>>>>>> origin/main
      if (!hideUi && selectedFacility == null && !suggestMode) {
        DirectoryPanel(
          expanded = panelExpanded,
          onToggle = { panelExpanded = !panelExpanded },
          query = query,
          onQueryChange = { query = it },
          searchFocused = searchFocused,
          onFocusChange = { searchFocused = it },
<<<<<<< HEAD
          inlineSearch = inlineSearch,
          onInlineSearchChange = { inlineSearch = it },
=======
>>>>>>> origin/main
          focusRequester = focusRequester,
          suggestionIndex = suggestionIndex,
          onSuggestionIndexChange = { suggestionIndex = it },
          suggestions = suggestions,
          onSuggestionClick = ::submitSuggestion,
          onSubmitSearch = ::submitSearch,
          tierFilter = tierFilter,
          onTierFilterChange = { tierFilter = it },
          serviceFilter = serviceFilter,
          onServiceFilterChange = { serviceFilter = it },
          district = selectedDistrict,
          place = selectedPlace,
          photos = photos,
          facilities = filteredFacilities,
          savedIds = savedIds,
          language = language,
<<<<<<< HEAD
=======
          onReset = {
            query = ""
            selectedDistrict = null
            selectedPlace = null
            tierFilter = "all"
            serviceFilter = "any"
            clearSelectedFacility()
            controller.setDroppedPin(null, null)
            routingOriginPin = null
            controller.showAllManipur()
          },
>>>>>>> origin/main
          onDistrictClick = { selectedDistrict = it; panelExpanded = true; flyToDistrict(it) },
          onFacilityClick = { selectedFacilityId = it; panelExpanded = false },
          onToggleSaved = { id ->
            savedIds = if (savedIds.contains(id)) savedIds - id else savedIds + id
<<<<<<< HEAD
          },
          mapReady = mapReady
=======
          }
>>>>>>> origin/main
        )
      }

      selectedFacility?.let { facility ->
        FacilityDetailPanel(
          facility = facility,
          language = language,
          isSaved = savedIds.contains(facility.id),
          routeResult = routeResult,
          routeMode = routeMode,
          routeLoading = routeLoading,
          routeOrigin = routeOrigin,
          onRouteModeChange = { routeMode = it },
<<<<<<< HEAD
          onBackToList = {
            clearSelectedFacility()
            panelExpanded = true
          },
=======
>>>>>>> origin/main
          onClose = ::clearSelectedFacility,
          onToggleSaved = {
            savedIds = if (savedIds.contains(facility.id)) savedIds - facility.id else savedIds + facility.id
          },
          onNavigate = {
            val mapsUrl = "https://www.google.com/maps/dir/?api=1&destination=${facility.latitude},${facility.longitude}"
            openExternal(mapsUrl)
          },
          onCall = { dial(facility.phone.ifBlank { facility.phoneNumber }) },
          onAmbulance = { dial("108") },
          onAmbulance102 = { dial("102") },
          onCopyCoordinates = {
            copyText("Coordinates", String.format("%.6f, %.6f", facility.latitude, facility.longitude))
          },
          onShare = {
            shareText("${facility.name}\n${facility.address}\n${facility.phone}")
          },
          onBook = {
            onBookAppointment(facility.name, facility.district, facility.id)
          },
          onSuggestPin = {
            suggestMode = true
            suggestedPin = null
            onSiteAttested = false
            controller.setSuggestMode(true)
            showToast("Tap the map to place the proposed pin.")
          }
        )
      }

      if (suggestMode && selectedFacility != null) {
        SuggestPinDialog(
          facility = selectedFacility!!,
          pin = suggestedPin,
          attested = onSiteAttested,
          onAttestedChange = { onSiteAttested = it },
          onClose = {
            suggestMode = false
            suggestedPin = null
            onSiteAttested = false
            controller.setSuggestMode(false)
            controller.setDroppedPin(null, null)
          },
          onCopy = { json -> copyText("Suggested pin JSON", json) },
          onShare = { json -> shareText(json) }
        )
      }

<<<<<<< HEAD
      AnimatedVisibility(
        visible = sosVisible,
        modifier = Modifier.zIndex(3f),
        enter = fadeIn(animationSpec = tween(AppMotion.State)) +
          slideInVertically(
            animationSpec = tween(AppMotion.State),
            initialOffsetY = { it / 14 }
          ),
        exit = fadeOut(animationSpec = tween(AppMotion.Press)) +
          slideOutVertically(
            animationSpec = tween(AppMotion.Press),
            targetOffsetY = { it / 14 }
          )
      ) {
=======
      if (sosVisible) {
>>>>>>> origin/main
        val sosLatitude = if (locationAvailable) liveLocation.latitude else cameraInfo.first
        val sosLongitude = if (locationAvailable) liveLocation.longitude else cameraInfo.second
        EmergencyHelpOverlay(
          language = language,
          latitude = sosLatitude,
          longitude = sosLongitude,
          isCurrentLocation = locationAvailable,
          liveAvailable = locationAvailable,
          nearest = if (locationAvailable) {
            nearestEmergencyFacility(facilities, liveLocation.latitude, liveLocation.longitude)
          } else null,
          onClose = { sosVisible = false },
          onCall = ::dial,
          onCopy = ::copyText,
          onShare = ::shareText,
          onRequestLocation = {
            requestLocation()
            sosVisible = false
          }
        )
      }

<<<<<<< HEAD
=======
      if (helpVisible) {
        HelpOverlay(language = language, onClose = ::markHelpSeen)
      }

>>>>>>> origin/main
      toast?.let { message ->
        Surface(
          modifier = Modifier
            .align(Alignment.BottomCenter)
            .padding(bottom = 96.dp, start = 24.dp, end = 24.dp),
          shape = RoundedCornerShape(14.dp),
          color = MaterialTheme.colorScheme.inverseSurface
        ) {
          Text(
            text = message,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.inverseOnSurface
          )
        }
      }
<<<<<<< HEAD

      ModernScreenHeader(
        modifier = Modifier
          .align(Alignment.TopCenter)
          .zIndex(2f)
          .onSizeChanged { headerHeight = with(density) { it.height.toDp() } },
        title = "Facility map",
        onBack = onBackClick,
        actions = {
          MapLanguageToggle(
            language = language,
            onToggle = {
              language = if (language == MapLanguage.ENGLISH) {
                MapLanguage.MEITEILON
              } else {
                MapLanguage.ENGLISH
              }
            }
          )
        }
      )
    }
=======
    }
  }
>>>>>>> origin/main
}

@Composable
private fun MapLanguageToggle(
  language: MapLanguage,
  onToggle: () -> Unit,
  modifier: Modifier = Modifier
) {
  val isEnglish = language == MapLanguage.ENGLISH
  Surface(
    modifier = modifier
      .heightIn(min = AppTouchTarget.dp)
      .clip(RoundedCornerShape(AppRadius.control))
      .clickable(
        role = Role.Button,
        onClickLabel = if (isEnglish) "Switch to Meiteilon" else "Switch to English",
        onClick = onToggle
      )
      .semantics {
        stateDescription = if (isEnglish) "English selected" else "Meiteilon selected"
      },
    shape = RoundedCornerShape(AppRadius.control),
    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
    border = BorderStroke(
      1.dp,
      MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)
    ),
    tonalElevation = 0.dp
  ) {
    Box(
      modifier = Modifier.padding(horizontal = AppSpacing.md, vertical = AppSpacing.sm),
      contentAlignment = Alignment.Center
    ) {
      Text(
        text = if (isEnglish) "ENG" else "ꯃꯩꯇꯩ",
        style = MaterialTheme.typography.labelMedium,
        fontWeight = FontWeight.Bold,
        maxLines = 1,
        softWrap = false,
        overflow = TextOverflow.Ellipsis
      )
    }
  }
}

@Composable
private fun MapControlButton(
  icon: ImageVector,
  label: String?,
  contentDescription: String,
  modifier: Modifier = Modifier,
<<<<<<< HEAD
  gifModel: Any? = null,
  imageLoader: ImageLoader? = null,
=======
>>>>>>> origin/main
  onClick: () -> Unit
) {
  Surface(
    modifier = modifier,
    shape = RoundedCornerShape(14.dp),
    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
    tonalElevation = 2.dp,
    shadowElevation = 2.dp
  ) {
    Row(
      modifier = Modifier
        .clickable(onClick = onClick)
        .padding(horizontal = if (label == null) 10.dp else 12.dp, vertical = 9.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
<<<<<<< HEAD
      if (gifModel != null && imageLoader != null) {
        AsyncImage(
          model = gifModel,
          contentDescription = contentDescription,
          imageLoader = imageLoader,
          contentScale = ContentScale.Fit,
          modifier = Modifier
            .size(18.dp)
            .clip(RoundedCornerShape(6.dp))
        )
      } else {
        Icon(icon, contentDescription = contentDescription, modifier = Modifier.size(18.dp))
      }
=======
      Icon(icon, contentDescription = contentDescription, modifier = Modifier.size(18.dp))
>>>>>>> origin/main
      if (!label.isNullOrBlank()) {
        Text(label, style = MaterialTheme.typography.labelMedium)
      }
    }
  }
}

@Composable
private fun BoxScope.DirectoryPanel(
  expanded: Boolean,
  onToggle: () -> Unit,
  query: String,
  onQueryChange: (String) -> Unit,
  searchFocused: Boolean,
  onFocusChange: (Boolean) -> Unit,
<<<<<<< HEAD
  inlineSearch: Boolean,
  onInlineSearchChange: (Boolean) -> Unit,
=======
>>>>>>> origin/main
  focusRequester: FocusRequester,
  suggestionIndex: Int,
  onSuggestionIndexChange: (Int) -> Unit,
  suggestions: List<SearchSuggestion>,
  onSuggestionClick: (SearchSuggestion) -> Unit,
  onSubmitSearch: () -> Unit,
  tierFilter: String,
  onTierFilterChange: (String) -> Unit,
  serviceFilter: String,
  onServiceFilterChange: (String) -> Unit,
  district: String?,
  place: SearchedPlace?,
  photos: List<MapPhoto>,
  facilities: List<HealthcareFacility>,
  savedIds: Set<String>,
  language: MapLanguage,
<<<<<<< HEAD
  onDistrictClick: (String) -> Unit,
  onFacilityClick: (String) -> Unit,
  onToggleSaved: (String) -> Unit,
  mapReady: Boolean = true
=======
  onReset: () -> Unit,
  onDistrictClick: (String) -> Unit,
  onFacilityClick: (String) -> Unit,
  onToggleSaved: (String) -> Unit
>>>>>>> origin/main
) {
  var activeFilterTab by remember { mutableStateOf("care") }
  var filtersOpen by remember { mutableStateOf(false) }
  val hasActiveFilters = tierFilter != "all" || serviceFilter != "any"
<<<<<<< HEAD

  LaunchedEffect(inlineSearch) {
    if (inlineSearch) {
      try {
        focusRequester.requestFocus()
      } catch (_: Exception) {
      }
    }
  }

  LaunchedEffect(expanded) {
    if (expanded && inlineSearch) {
      onInlineSearchChange(false)
      onFocusChange(false)
    }
  }

=======
  val facilitiesCountLabel = "${facilities.size} published"
>>>>>>> origin/main
  Surface(
    modifier = Modifier
      .align(Alignment.BottomCenter)
      .padding(horizontal = 12.dp, vertical = 12.dp)
<<<<<<< HEAD
      .imePadding()
      .then(
        when {
          expanded -> Modifier
            .fillMaxWidth()
            .fillMaxHeight(0.82f)
            .heightIn(max = 680.dp)
          inlineSearch -> Modifier.fillMaxWidth()
          else -> Modifier.widthIn(max = 260.dp)
=======
      .then(
        if (expanded) {
          Modifier
            .fillMaxWidth()
            .fillMaxHeight(0.82f)
            .heightIn(max = 680.dp)
        } else {
          Modifier.widthIn(max = 260.dp)
>>>>>>> origin/main
        }
      ),
    shape = RoundedCornerShape(28.dp),
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(
      1.dp,
      MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
    ),
    tonalElevation = 0.dp,
<<<<<<< HEAD
    shadowElevation = if (mapReady) 10.dp else 0.dp
  ) {
    if (!expanded) {
      if (inlineSearch) {
        Column(modifier = Modifier.fillMaxWidth()) {
          AnimatedVisibility(
            visible = suggestions.isNotEmpty(),
            enter = fadeIn(animationSpec = tween(AppMotion.State)) +
              expandVertically(
                animationSpec = tween(AppMotion.State),
                expandFrom = Alignment.Bottom
              ),
            exit = fadeOut(animationSpec = tween(AppMotion.Press)) +
              shrinkVertically(
                animationSpec = tween(AppMotion.Press),
                shrinkTowards = Alignment.Bottom
              )
          ) {
            Column(
              modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 190.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 10.dp, vertical = 6.dp),
              verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
              suggestions.forEachIndexed { index, suggestion ->
                SuggestionRow(
                  suggestion = suggestion,
                  active = index == suggestionIndex,
                  onClick = { onSuggestionClick(suggestion) }
                )
              }
            }
          }
          HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(start = 8.dp, top = 6.dp, end = 8.dp, bottom = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
          ) {
            OutlinedTextField(
              value = query,
              onValueChange = onQueryChange,
              modifier = Modifier
                .weight(1f)
                .focusRequester(focusRequester)
                .onKeyEvent { event ->
                  if (event.type != KeyEventType.KeyDown) return@onKeyEvent false
                  when (event.key) {
                    Key.DirectionDown -> {
                      onSuggestionIndexChange((suggestionIndex + 1).coerceAtMost(suggestions.lastIndex))
                      true
                    }
                    Key.DirectionUp -> {
                      onSuggestionIndexChange((suggestionIndex - 1).coerceAtLeast(-1))
                      true
                    }
                    Key.Enter -> {
                      onSubmitSearch()
                      true
                    }
                    Key.Escape -> {
                      onInlineSearchChange(false)
                      onQueryChange("")
                      onFocusChange(false)
                      true
                    }
                    else -> false
                  }
                },
              placeholder = { Text(mapText(language, "search"), maxLines = 1) },
              leadingIcon = {
                Icon(Icons.Filled.Search, contentDescription = null, modifier = Modifier.size(18.dp))
              },
              trailingIcon = {
                IconButton(
                  onClick = {
                    if (query.isBlank()) {
                      onInlineSearchChange(false)
                      onFocusChange(false)
                    } else {
                      onQueryChange("")
                    }
                  }
                ) {
                  Icon(
                    imageVector = Icons.Filled.Close,
                    contentDescription = if (query.isBlank()) "Close search" else "Clear search",
                    modifier = Modifier.size(18.dp)
                  )
                }
              },
              singleLine = true,
              shape = RoundedCornerShape(AppRadius.control),
              keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
              keyboardActions = KeyboardActions(onSearch = { onSubmitSearch() })
            )
            IconButton(onClick = onToggle) {
              Icon(
                imageVector = Icons.Filled.ExpandLess,
                contentDescription = "Expand directory",
                modifier = Modifier.size(20.dp)
              )
            }
          }
        }
      } else {
        Row(
          modifier = Modifier
            .clip(RoundedCornerShape(AppRadius.floating))
            .clickable(
              role = Role.Button,
              onClickLabel = "Expand healthcare facilities",
              onClick = onToggle
            )
            .padding(horizontal = 18.dp, vertical = 12.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
          Surface(
            shape = CircleShape,
            color = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
            modifier = Modifier
              .size(36.dp)
              .clickable(
                role = Role.Button,
                onClickLabel = "Open healthcare search",
                onClick = {
                  onInlineSearchChange(true)
                  onFocusChange(true)
                }
              )
          ) {
            Box(contentAlignment = Alignment.Center) {
              Icon(
                imageVector = Icons.Filled.Search,
                contentDescription = null,
                modifier = Modifier.size(18.dp).clip(RoundedCornerShape(4.dp))
              )
            }
          }
          Text(
            text = mapText(language, "healthcare"),
            modifier = Modifier.weight(1f),
=======
    shadowElevation = 10.dp
  ) {
    if (!expanded) {
      Row(
        modifier = Modifier
          .clip(RoundedCornerShape(AppRadius.floating))
          .clickable(
            role = Role.Button,
            onClickLabel = "Expand healthcare facilities",
            onClick = onToggle
          )
          .padding(horizontal = 18.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
      ) {
        Surface(
          shape = CircleShape,
          color = MaterialTheme.colorScheme.primaryContainer,
          contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
          modifier = Modifier.size(36.dp)
        ) {
          Box(contentAlignment = Alignment.Center) {
            Icon(
              imageVector = Icons.Filled.Search,
              contentDescription = null,
              modifier = Modifier.size(18.dp)
            )
          }
        }
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = mapText(language, "healthcare"),
>>>>>>> origin/main
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
          )
<<<<<<< HEAD
          if (hasActiveFilters) {
            Box(
              modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primary)
            )
          }
          Icon(
            imageVector = Icons.Filled.ExpandLess,
            contentDescription = "Expand directory",
            modifier = Modifier.size(18.dp)
          )
        }
=======
          Text(
            text = "$facilitiesCountLabel · Tap to open",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
          )
        }
        if (hasActiveFilters) {
          Box(
            modifier = Modifier
              .size(8.dp)
              .clip(CircleShape)
              .background(MaterialTheme.colorScheme.primary)
          )
        }
        Icon(
          imageVector = Icons.Filled.ExpandLess,
          contentDescription = "Expand directory",
          modifier = Modifier.size(18.dp)
        )
>>>>>>> origin/main
      }
    } else {
      Column(
        modifier = Modifier
          .fillMaxSize()
          .padding(horizontal = AppSpacing.lg, vertical = AppSpacing.md)
      ) {
      Box(
        modifier = Modifier
          .align(Alignment.CenterHorizontally)
          .padding(bottom = AppSpacing.sm)
          .size(width = 36.dp, height = 4.dp)
          .clip(CircleShape)
          .background(MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.75f))
      )
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm)
      ) {
<<<<<<< HEAD
        Text(
          text = mapText(language, "healthcare"),
          modifier = Modifier.weight(1f),
          fontFamily = ModernDisplayFontFamily,
          style = MaterialTheme.typography.titleMedium,
          fontWeight = FontWeight.Bold,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis
        )
=======
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = mapText(language, "healthcare"),
            fontFamily = ModernDisplayFontFamily,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
          )
          Text(
            text = "Search, filter and open published records",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
          )
        }
>>>>>>> origin/main
        Surface(
          shape = RoundedCornerShape(AppRadius.control),
          color = MaterialTheme.colorScheme.primaryContainer,
          contentColor = MaterialTheme.colorScheme.onPrimaryContainer
        ) {
          Text(
            text = facilities.size.toString(),
            modifier = Modifier.padding(horizontal = AppSpacing.sm, vertical = AppSpacing.xs),
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold
          )
        }
        Box {
          IconButton(
            onClick = {
              if (!expanded) {
                onToggle()
                filtersOpen = true
              } else {
                filtersOpen = !filtersOpen
              }
            },
            modifier = Modifier.semantics {
              stateDescription = if (filtersOpen) "Filters shown" else "Filters hidden"
            }
          ) {
            Icon(
              imageVector = Icons.Filled.FilterList,
              contentDescription = if (filtersOpen) "Hide filters" else "Show filters"
            )
          }
          if (hasActiveFilters && !filtersOpen) {
            Box(
              modifier = Modifier
                .size(8.dp)
                .align(Alignment.TopEnd)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primary)
            )
          }
        }
        IconButton(onClick = onToggle) {
          Icon(
            imageVector = if (expanded) Icons.Filled.ExpandMore else Icons.Filled.ExpandLess,
            contentDescription = if (expanded) "Collapse directory" else "Expand directory"
          )
        }
      }
      AnimatedVisibility(
        visible = expanded,
        modifier = if (expanded) Modifier.weight(1f) else Modifier,
        enter = fadeIn(animationSpec = tween(AppMotion.State)),
        exit = fadeOut(animationSpec = tween(AppMotion.Press))
      ) {
        Column(
          modifier = Modifier.fillMaxSize(),
          verticalArrangement = Arrangement.spacedBy(AppSpacing.md)
        ) {
          OutlinedTextField(
            value = query,
            onValueChange = onQueryChange,
            modifier = Modifier
              .fillMaxWidth()
              .focusRequester(focusRequester)
              .onKeyEvent { event ->
                if (event.type != KeyEventType.KeyDown) return@onKeyEvent false
                when (event.key) {
                  Key.DirectionDown -> {
                    onSuggestionIndexChange((suggestionIndex + 1).coerceAtMost(suggestions.lastIndex))
                    true
                  }
                  Key.DirectionUp -> {
                    onSuggestionIndexChange((suggestionIndex - 1).coerceAtLeast(-1))
                    true
                  }
                  Key.Enter -> {
                    onSubmitSearch()
                    true
                  }
                  Key.Escape -> {
                    onFocusChange(false)
                    true
                  }
                  else -> false
                }
              },
            placeholder = { Text(mapText(language, "search")) },
            leadingIcon = { Icon(Icons.Filled.Search, contentDescription = "Search") },
            singleLine = true,
            shape = RoundedCornerShape(AppRadius.control),
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(onSearch = { onSubmitSearch() })
          )

          if (suggestions.isNotEmpty()) {
            Column(
              modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 148.dp)
                .verticalScroll(rememberScrollState())
            ) {
              suggestions.forEachIndexed { index, suggestion ->
<<<<<<< HEAD
                SuggestionRow(
                  suggestion = suggestion,
                  active = index == suggestionIndex,
                  onClick = { onSuggestionClick(suggestion) }
                )
=======
                val active = index == suggestionIndex
                Surface(
                  modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onSuggestionClick(suggestion) }
                    .padding(vertical = 2.dp),
                  shape = RoundedCornerShape(AppRadius.control),
                  color = if (active) MaterialTheme.colorScheme.primaryContainer
                  else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                ) {
                  Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)) {
                    Text(suggestion.label, style = MaterialTheme.typography.bodySmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(suggestion.meta, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                  }
                }
>>>>>>> origin/main
              }
            }
          }

          AnimatedVisibility(
            visible = filtersOpen,
            enter = fadeIn(animationSpec = tween(AppMotion.State)),
            exit = fadeOut(animationSpec = tween(AppMotion.Press))
          ) {
            Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.sm)) {
              Text(
                text = "CARE & SERVICES",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
              )
              Row(horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm)) {
                DirectoryFilterTab(
                  label = "Care",
                  selected = activeFilterTab == "care",
                  onClick = { activeFilterTab = "care" }
                )
                DirectoryFilterTab(
                  label = "Services",
                  selected = activeFilterTab == "services",
                  onClick = { activeFilterTab = "services" }
                )
              }
              if (activeFilterTab == "care") {
                val tierChips = listOf("all", "emergency", "tertiary", "district", "chc", "pharmacies", "cmht", "pmjay", "saved")
                Row(
                  modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                  horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm)
                ) {
                  tierChips.forEach { key ->
                    DirectoryFilterPill(
                      label = mapText(language, key),
                      selected = tierFilter == key
                    ) { onTierFilterChange(key) }
                  }
                }
              } else {
                val serviceChips = listOf("any", "trauma", "icu", "dialysis", "blood", "maternity", "diagnostic")
                Row(
                  modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                  horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm)
                ) {
                  serviceChips.forEach { key ->
                    DirectoryFilterPill(
                      label = when (key) {
                        "any" -> mapText(language, "anyService")
                        "trauma" -> "Trauma/Casualty"
                        "icu" -> "ICU/NICU"
                        "dialysis" -> "Dialysis"
                        "blood" -> "Blood Bank"
                        "maternity" -> "Maternity"
                        else -> "Diagnostic/MRI"
                      },
                      selected = serviceFilter == key
                    ) { onServiceFilterChange(key) }
                  }
                }
              }
            }
          }

          if (district != null || place != null) {
            Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.sm)) {
              Text(
                text = "PLACE PHOTOS",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
              )
              Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
              ) {
                Text(
                  text = place?.name ?: district.orEmpty(),
                  style = MaterialTheme.typography.titleSmall,
                  fontWeight = FontWeight.Bold,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                  modifier = Modifier.weight(1f)
                )
                Text(
                  text = photos.firstOrNull()?.sourceLabel ?: "Loading photos…",
                  style = MaterialTheme.typography.labelSmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant
                )
              }
              if (photos.isEmpty()) {
                Surface(
                  shape = RoundedCornerShape(AppRadius.control),
                  color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                ) {
                  Text(
                    text = "No photos available for this place yet.",
                    modifier = Modifier.padding(AppSpacing.md),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                  )
                }
              } else {
                Row(
                  modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                  horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm)
                ) {
                  photos.forEach { photo ->
                    Surface(
                      shape = RoundedCornerShape(AppRadius.card),
                      color = MaterialTheme.colorScheme.surfaceVariant,
                      border = BorderStroke(
                        1.dp,
                        MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                      ),
                      tonalElevation = 0.dp
                    ) {
                      Box(
                        modifier = Modifier.size(width = 112.dp, height = 84.dp)
                      ) {
                        AsyncImage(
                          model = photo.url,
                          contentDescription = photo.title,
                          modifier = Modifier.fillMaxSize(),
                          contentScale = ContentScale.Crop
                        )
                        Box(
                          modifier = Modifier
                            .align(Alignment.BottomStart)
                            .fillMaxWidth()
                            .background(Color.Black.copy(alpha = 0.55f))
                            .padding(horizontal = AppSpacing.sm, vertical = AppSpacing.xs)
                        ) {
                          Text(
                            text = photo.title,
                            color = Color.White,
                            style = MaterialTheme.typography.labelSmall,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                          )
                        }
                      }
                    }
                  }
                }
              }
            }
          }

<<<<<<< HEAD
=======
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Text(
              text = "Published facilities",
              style = MaterialTheme.typography.titleSmall,
              fontWeight = FontWeight.Bold,
              maxLines = 1
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
              TextButton(onClick = onReset) { Text(mapText(language, "allManipur")) }
              if (district != null) {
                Text(
                  text = district,
                  style = MaterialTheme.typography.labelMedium,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis
                )
              }
            }
          }

>>>>>>> origin/main
          LazyColumn(
            modifier = Modifier
              .fillMaxWidth()
              .weight(1f),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.sm)
          ) {
            items(facilities, key = { it.id }) { facility ->
              FacilityRow(
                facility = facility,
                isSaved = savedIds.contains(facility.id),
                language = language,
                onClick = { onFacilityClick(facility.id) },
                onToggleSaved = { onToggleSaved(facility.id) },
                onDistrictClick = { onDistrictClick(facility.district) }
              )
            }
          }
        }
      }
    }
    }
  }
}

@Composable
<<<<<<< HEAD
private fun SuggestionRow(
  suggestion: SearchSuggestion,
  active: Boolean,
  onClick: () -> Unit
) {
  Surface(
    modifier = Modifier
      .fillMaxWidth()
      .clickable(onClick = onClick),
    shape = RoundedCornerShape(AppRadius.control),
    color = if (active) MaterialTheme.colorScheme.primaryContainer
    else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
  ) {
    Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp)) {
      Text(
        text = suggestion.label,
        style = MaterialTheme.typography.bodySmall,
        fontWeight = FontWeight.SemiBold,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis
      )
      Text(
        text = suggestion.meta,
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis
      )
    }
  }
}

@Composable
=======
>>>>>>> origin/main
private fun DirectoryFilterTab(
  label: String,
  selected: Boolean,
  onClick: () -> Unit
) {
  Surface(
    onClick = onClick,
    shape = RoundedCornerShape(AppRadius.control),
    color = if (selected) MaterialTheme.colorScheme.primaryContainer
    else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
    contentColor = if (selected) MaterialTheme.colorScheme.onPrimaryContainer
    else MaterialTheme.colorScheme.onSurfaceVariant,
    border = BorderStroke(
      1.dp,
      MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
    ),
    tonalElevation = 0.dp,
    modifier = Modifier
      .heightIn(min = 40.dp)
      .semantics { role = Role.Tab }
  ) {
    Text(
      text = label,
      modifier = Modifier.padding(horizontal = AppSpacing.md, vertical = AppSpacing.sm),
      style = MaterialTheme.typography.labelLarge,
      fontWeight = FontWeight.Bold,
      maxLines = 1,
      softWrap = false,
      overflow = TextOverflow.Ellipsis
    )
  }
}

@Composable
private fun DirectoryFilterPill(
  label: String,
  selected: Boolean,
  onClick: () -> Unit
) {
  Surface(
    onClick = onClick,
    shape = RoundedCornerShape(AppRadius.control),
    color = if (selected) MaterialTheme.colorScheme.primary
    else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
    contentColor = if (selected) MaterialTheme.colorScheme.onPrimary
    else MaterialTheme.colorScheme.onSurfaceVariant,
    border = BorderStroke(
      1.dp,
      MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)
    ),
    tonalElevation = 0.dp,
    modifier = Modifier
      .heightIn(min = 36.dp)
      .semantics { role = Role.Button }
  ) {
    Text(
      text = label,
      modifier = Modifier.padding(horizontal = AppSpacing.md, vertical = AppSpacing.xs),
      style = MaterialTheme.typography.labelMedium,
      fontWeight = FontWeight.SemiBold,
      maxLines = 1,
      softWrap = false,
      overflow = TextOverflow.Ellipsis
    )
  }
}

@Composable
private fun FacilityRow(
  facility: HealthcareFacility,
  isSaved: Boolean,
  language: MapLanguage,
  onClick: () -> Unit,
  onToggleSaved: () -> Unit,
  onDistrictClick: () -> Unit
) {
  Surface(
    modifier = Modifier
      .fillMaxWidth()
      .clickable(
        role = Role.Button,
        onClickLabel = "Open ${facility.name}",
        onClick = onClick
      ),
    shape = RoundedCornerShape(20.dp),
    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
    border = BorderStroke(
      1.dp,
      MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f)
    ),
    tonalElevation = 0.dp
  ) {
    Row(
      modifier = Modifier.padding(14.dp),
      verticalAlignment = Alignment.Top,
      horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
      Column(
        modifier = Modifier.weight(1f),
        verticalArrangement = Arrangement.spacedBy(2.dp)
      ) {
        Text(
          text = facility.name,
          style = MaterialTheme.typography.bodyLarge,
          fontWeight = FontWeight.Bold,
          maxLines = 2,
          overflow = TextOverflow.Ellipsis
        )
        TextButton(
          onClick = onDistrictClick,
          modifier = Modifier.height(28.dp),
          contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 6.dp, vertical = 0.dp)
        ) {
          Text(
            text = facility.district,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.primary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
          )
        }
        Text(
          text = if (facility.hasUsableMapPin) {
            "${facility.type} · ${if (facility.emergency24x7) mapText(language, "open247") else facility.openingHours}"
          } else {
            "${facility.type} · ${mapText(language, "addressOnly")}"
          },
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 2,
          overflow = TextOverflow.Ellipsis
        )
      }
      IconButton(onClick = onToggleSaved) {
        Icon(
<<<<<<< HEAD
          imageVector = if (isSaved) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
=======
          imageVector = if (isSaved) Icons.Filled.Star else Icons.Filled.StarBorder,
>>>>>>> origin/main
          contentDescription = if (isSaved) "Remove saved facility" else "Save facility",
          tint = if (isSaved) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
        )
      }
    }
  }
}

@Composable
private fun BoxScope.FacilityDetailPanel(
  facility: HealthcareFacility,
  language: MapLanguage,
  isSaved: Boolean,
  routeResult: RouteResult?,
  routeMode: String,
  routeLoading: Boolean,
  routeOrigin: Pair<Double, Double>?,
  onRouteModeChange: (String) -> Unit,
<<<<<<< HEAD
  onBackToList: () -> Unit,
=======
>>>>>>> origin/main
  onClose: () -> Unit,
  onToggleSaved: () -> Unit,
  onNavigate: () -> Unit,
  onCall: () -> Unit,
  onAmbulance: () -> Unit,
  onAmbulance102: () -> Unit,
  onCopyCoordinates: () -> Unit,
  onShare: () -> Unit,
  onBook: () -> Unit,
  onSuggestPin: () -> Unit
) {
<<<<<<< HEAD
  val status = facility.getOperatingInfo()
  val phone = facility.phone.ifBlank { facility.phoneNumber }
  val services = (facility.services + facility.specialties + facility.knownServices).distinct()
  val plusCode = if (facility.hasUsableMapPin) {
    OpenLocationCode.encode(facility.latitude, facility.longitude)
  } else null
  val statusContainer = when (status.status) {
    FacilityOpenStatus.OPEN_24_7 -> MaterialTheme.colorScheme.primaryContainer
    FacilityOpenStatus.REPORTED, FacilityOpenStatus.UNVERIFIED -> MaterialTheme.colorScheme.surfaceVariant
    else -> MaterialTheme.colorScheme.errorContainer
  }
  val statusContent = when (status.status) {
    FacilityOpenStatus.OPEN_24_7 -> MaterialTheme.colorScheme.onPrimaryContainer
    FacilityOpenStatus.REPORTED, FacilityOpenStatus.UNVERIFIED -> MaterialTheme.colorScheme.onSurfaceVariant
    else -> MaterialTheme.colorScheme.onErrorContainer
  }

=======
>>>>>>> origin/main
  Surface(
    modifier = Modifier
      .align(Alignment.BottomCenter)
      .fillMaxWidth()
<<<<<<< HEAD
      .fillMaxHeight(0.9f)
      .heightIn(max = 640.dp),
=======
      .heightIn(max = 560.dp),
>>>>>>> origin/main
    shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(
      1.dp,
      MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
    ),
    tonalElevation = 0.dp,
    shadowElevation = 10.dp
  ) {
<<<<<<< HEAD
    Column(modifier = Modifier.fillMaxSize()) {
      Column(
        modifier = Modifier.padding(
          start = AppSpacing.lg,
          top = AppSpacing.sm,
          end = AppSpacing.sm,
          bottom = AppSpacing.sm
        )
      ) {
        Box(
          modifier = Modifier
            .align(Alignment.CenterHorizontally)
            .padding(bottom = AppSpacing.sm)
            .size(width = 36.dp, height = 4.dp)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.75f))
        )
        Row(verticalAlignment = Alignment.CenterVertically) {
          IconButton(onClick = onBackToList) {
            Icon(
              imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
              contentDescription = mapText(language, "back")
            )
          }
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = facility.name,
              style = MaterialTheme.typography.titleLarge,
              fontWeight = FontWeight.Bold,
              maxLines = 2,
              overflow = TextOverflow.Ellipsis
            )
            Text(
              text = "${facility.district} · ${facility.type}",
              style = MaterialTheme.typography.labelMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis
            )
          }
          IconButton(onClick = onToggleSaved) {
            Icon(
              imageVector = if (isSaved) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
              contentDescription = "Save facility",
              tint = if (isSaved) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
            )
          }
          IconButton(onClick = onClose) {
            Icon(Icons.Filled.Close, contentDescription = "Close")
          }
        }
        Row(
          modifier = Modifier.padding(start = AppSpacing.md, top = AppSpacing.xs),
          verticalAlignment = Alignment.CenterVertically
        ) {
          Surface(
            shape = RoundedCornerShape(50),
            color = statusContainer,
            contentColor = statusContent
          ) {
            Text(
              text = status.label,
              modifier = Modifier.padding(horizontal = AppSpacing.md, vertical = 6.dp),
              style = MaterialTheme.typography.labelMedium,
              fontWeight = FontWeight.SemiBold,
              maxLines = 1
            )
          }
        }
        if (status.status == FacilityOpenStatus.REPORTED || status.status == FacilityOpenStatus.UNVERIFIED) {
          Text(
            text = status.detail,
            modifier = Modifier.padding(start = AppSpacing.md, top = AppSpacing.xs),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
          )
        }
      }

      HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))

      Column(
        modifier = Modifier
          .verticalScroll(rememberScrollState())
          .padding(horizontal = AppSpacing.lg, vertical = AppSpacing.md),
        verticalArrangement = Arrangement.spacedBy(AppSpacing.md)
      ) {
        Surface(
          shape = RoundedCornerShape(AppRadius.card),
          color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
          tonalElevation = 0.dp
        ) {
          Column(
            modifier = Modifier.padding(AppSpacing.md),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.md)
          ) {
            DetailRow(
              "Address",
              listOf(facility.address, facility.pincode).filter { it.isNotBlank() }.joinToString(" · ")
            )
            DetailRow("Hours", facility.openingHours.ifBlank { "Not published" })
            DetailRow("Phone", phone.ifBlank { "Not published" })
          }
        }

        if (services.isNotEmpty() || facility.abPmjayListed == true) {
          Surface(
            shape = RoundedCornerShape(AppRadius.card),
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
            tonalElevation = 0.dp
          ) {
            Column(
              modifier = Modifier.padding(AppSpacing.md),
              verticalArrangement = Arrangement.spacedBy(AppSpacing.sm)
            ) {
              if (services.isNotEmpty()) {
                Text(
                  text = services.joinToString(" · "),
                  style = MaterialTheme.typography.bodySmall
                )
              }
              if (facility.abPmjayListed == true) {
                Text(
                  text = "PM-JAY listed · confirm current empanelment with the facility.",
                  style = MaterialTheme.typography.labelSmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant
                )
              }
            }
          }
        }

        if (!facility.hasUsableMapPin) {
          Surface(
            shape = RoundedCornerShape(AppRadius.card),
            color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.55f),
            tonalElevation = 0.dp
          ) {
            Text(
              text = mapText(language, "addressOnly"),
              modifier = Modifier.padding(AppSpacing.md),
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onErrorContainer
            )
          }
        }

        if (plusCode != null) {
          Surface(
            shape = RoundedCornerShape(AppRadius.card),
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
            tonalElevation = 0.dp
          ) {
            Row(
              modifier = Modifier.padding(start = AppSpacing.md, top = AppSpacing.sm, end = AppSpacing.sm, bottom = AppSpacing.sm),
              verticalAlignment = Alignment.CenterVertically
            ) {
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = mapText(language, "plusCode"),
                  style = MaterialTheme.typography.labelSmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                  text = plusCode,
                  style = MaterialTheme.typography.bodyMedium,
                  fontWeight = FontWeight.SemiBold
                )
              }
              IconButton(onClick = onCopyCoordinates) {
                Icon(
                  imageVector = Icons.Filled.ContentCopy,
                  contentDescription = mapText(language, "copy")
                )
              }
            }
          }
        }

        Surface(
          shape = RoundedCornerShape(AppRadius.card),
          color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
          tonalElevation = 0.dp
        ) {
          Column(
            modifier = Modifier.padding(AppSpacing.md),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.sm)
          ) {
            Text("Route", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
              listOf("drive" to "Drive", "walk" to "Walk", "cycle" to "Cycle").forEach { (key, label) ->
                FilterChip(
                  selected = routeMode == key,
                  onClick = { onRouteModeChange(key) },
                  label = { Text(label) }
                )
              }
            }
            when {
              routeLoading -> Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
              ) {
                CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                Text("Calculating route…", style = MaterialTheme.typography.bodySmall)
              }
              routeResult != null -> Text(
                text = if (routeResult.isFallback) {
                  "Direct distance ${formatDistance(routeResult.distanceKm)} · live road route unavailable."
                } else {
                  "${formatDistance(routeResult.distanceKm)} · about ${routeResult.etaMinutes} min · ${routeMode.lowercase()} route"
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
              )
              routeOrigin == null || !facility.hasUsableMapPin ->
                Text(
                  "Enable location or long-press the map to drop a route origin.",
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
          }
        }

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm)
        ) {
          Button(
            onClick = onNavigate,
            enabled = facility.hasUsableMapPin,
            modifier = Modifier.weight(1f)
          ) {
            Text(mapText(language, "navigate"), maxLines = 1, overflow = TextOverflow.Ellipsis)
          }
          OutlinedButton(onClick = onCall, modifier = Modifier.weight(1f)) {
            Text(mapText(language, "call"), maxLines = 1, overflow = TextOverflow.Ellipsis)
          }
        }
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm)
        ) {
          OutlinedButton(onClick = onAmbulance, modifier = Modifier.weight(1f)) {
            Text("108", maxLines = 1)
          }
          OutlinedButton(onClick = onAmbulance102, modifier = Modifier.weight(1f)) {
            Text("102", maxLines = 1)
          }
          OutlinedButton(onClick = onShare, modifier = Modifier.weight(1f)) {
            Text(mapText(language, "shareNative"), maxLines = 1, overflow = TextOverflow.Ellipsis)
          }
        }
        Button(onClick = onBook, modifier = Modifier.fillMaxWidth()) {
          Text(mapText(language, "bookOnline"))
        }
        if (!facility.hasUsableMapPin) {
          OutlinedButton(onClick = onSuggestPin, modifier = Modifier.fillMaxWidth()) {
            Text(mapText(language, "suggestPin"))
          }
=======
    Column(
      modifier = Modifier
        .verticalScroll(rememberScrollState())
        .padding(horizontal = AppSpacing.lg, vertical = AppSpacing.md),
      verticalArrangement = Arrangement.spacedBy(AppSpacing.md)
    ) {
      Box(
        modifier = Modifier
          .align(Alignment.CenterHorizontally)
          .padding(bottom = AppSpacing.sm)
          .size(width = 36.dp, height = 4.dp)
          .clip(CircleShape)
          .background(MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.75f))
      )
      Row(verticalAlignment = Alignment.CenterVertically) {
        TextButton(onClick = onClose) { Text(mapText(language, "back")) }
        Spacer(Modifier.weight(1f))
        IconButton(onClick = onToggleSaved) {
          Icon(
            if (isSaved) Icons.Filled.Star else Icons.Filled.StarBorder,
            contentDescription = "Save facility"
          )
        }
        IconButton(onClick = onClose) { Icon(Icons.Filled.Close, contentDescription = "Close") }
      }
      Text(facility.name, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
      Text("${facility.id} · ${facility.district} · ${facility.type}", style = MaterialTheme.typography.labelMedium)
      val status = facility.getOperatingInfo()
      Text(
        status.label,
        style = MaterialTheme.typography.labelLarge,
        color = when (status.status) {
          FacilityOpenStatus.OPEN_24_7 -> MaterialTheme.colorScheme.primary
          FacilityOpenStatus.REPORTED, FacilityOpenStatus.UNVERIFIED -> MaterialTheme.colorScheme.onSurfaceVariant
          else -> MaterialTheme.colorScheme.error
        }
      )
      if (status.status == FacilityOpenStatus.REPORTED || status.status == FacilityOpenStatus.UNVERIFIED) {
        Text(status.detail, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
      }
      if (!facility.hasUsableMapPin) {
        Text(mapText(language, "addressOnly"), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
      }
      Text(
        text = "FACILITY DETAILS",
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant
      )
      DetailRow("Address", listOf(facility.address, facility.pincode).filter { it.isNotBlank() }.joinToString(" · "))
      DetailRow("Hours", facility.openingHours)
      DetailRow("Beds", if (facility.bedCount > 0) facility.bedCount.toString() else "Not published")
      DetailRow("Phone", facility.phone.ifBlank { facility.phoneNumber }.ifBlank { "Not published" })
      DetailRow("Ownership", facility.ownership.ifBlank { "Not published" })
      DetailRow(
        mapText(language, "plusCode"),
        if (facility.hasUsableMapPin) OpenLocationCode.encode(facility.latitude, facility.longitude) else "Unavailable without a verified pin"
      )
      if ((facility.services + facility.specialties + facility.knownServices).isNotEmpty()) {
        Text(
          (facility.services + facility.specialties + facility.knownServices).distinct().joinToString(" · "),
          style = MaterialTheme.typography.bodySmall
        )
      }
      if (facility.abPmjayListed == true) {
        Text("PM-JAY listed · confirm current empanelment with the facility.", style = MaterialTheme.typography.labelSmall)
      }
      if (facility.directoryNotes.isNotBlank()) {
        Text(facility.directoryNotes, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
      }

      HorizontalDivider()
      Text(
        text = "ROUTE",
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant
      )
      Text("Route", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
      Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        listOf("drive" to "Drive", "walk" to "Walk", "cycle" to "Cycle").forEach { (key, label) ->
          FilterChip(selected = routeMode == key, onClick = { onRouteModeChange(key) }, label = { Text(label) })
        }
      }
      when {
        routeLoading -> Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
          Text("Calculating route…", style = MaterialTheme.typography.bodySmall)
        }
        routeResult != null -> Text(
          text = if (routeResult!!.isFallback) {
            "Direct distance ${formatDistance(routeResult!!.distanceKm)} · live road route unavailable."
          } else {
            "${formatDistance(routeResult!!.distanceKm)} · about ${routeResult!!.etaMinutes} min · ${routeMode.lowercase()} route"
          },
          style = MaterialTheme.typography.bodySmall
        )
        routeOrigin == null || !facility.hasUsableMapPin ->
          Text("Enable location or long-press the map to drop a route origin.", style = MaterialTheme.typography.bodySmall)
      }

      Text(
        text = "ACTIONS",
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant
      )
      Row(
        modifier = Modifier.horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm)
      ) {
        Button(onClick = onNavigate, enabled = facility.hasUsableMapPin) { Text(mapText(language, "navigate")) }
        OutlinedButton(onClick = onCall) { Text(mapText(language, "call")) }
        OutlinedButton(onClick = onAmbulance) { Text("Ambulance 108") }
        OutlinedButton(onClick = onAmbulance102) { Text("102") }
        OutlinedButton(onClick = onCopyCoordinates, enabled = facility.hasUsableMapPin) { Text("Copy coordinates") }
        OutlinedButton(onClick = onShare) { Text(mapText(language, "shareNative")) }
      }
      Button(onClick = onBook, modifier = Modifier.fillMaxWidth()) { Text(mapText(language, "bookOnline")) }
      if (!facility.hasUsableMapPin) {
        OutlinedButton(onClick = onSuggestPin, modifier = Modifier.fillMaxWidth()) {
          Text(mapText(language, "suggestPin"))
>>>>>>> origin/main
        }
      }
    }
  }
}

@Composable
private fun DetailRow(label: String, value: String) {
  Column {
    Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    Text(value, style = MaterialTheme.typography.bodySmall)
  }
}

@Composable
private fun BoxScope.SuggestPinDialog(
  facility: HealthcareFacility,
  pin: Pair<Double, Double>?,
  attested: Boolean,
  onAttestedChange: (Boolean) -> Unit,
  onClose: () -> Unit,
  onCopy: (String) -> Unit,
  onShare: (String) -> Unit
) {
  val json = remember(facility.id, pin, attested) {
    if (pin == null || !attested) ""
    else JSONObject().apply {
      put("id", facility.id)
      put("name", facility.name)
      put("latitude", String.format("%.6f", pin.first))
      put("longitude", String.format("%.6f", pin.second))
      put("status", "pending_review")
      put("approx", true)
      put("note", "Suggested by device user; on-site attestation recorded locally only.")
    }.toString()
  }
  Surface(
    modifier = Modifier
      .align(Alignment.Center)
      .padding(24.dp)
      .fillMaxWidth(),
    shape = RoundedCornerShape(24.dp),
    color = MaterialTheme.colorScheme.surface,
    tonalElevation = 4.dp,
    shadowElevation = 8.dp
  ) {
    Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
      Text("Suggest exact pin", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
      Text(facility.name, style = MaterialTheme.typography.bodyMedium)
      Text(
        "Tap the map to place the proposed point. Nothing is submitted automatically.",
        style = MaterialTheme.typography.bodySmall
      )
      Text(
        pin?.let { String.format("%.6f, %.6f", it.first, it.second) } ?: "No pin placed yet.",
        style = MaterialTheme.typography.labelLarge
      )
      Row(verticalAlignment = Alignment.CenterVertically) {
        Checkbox(checked = attested, onCheckedChange = onAttestedChange)
        Text("I am on site and confirm this location.", style = MaterialTheme.typography.bodySmall)
      }
      Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedButton(onClick = onClose) { Text("Cancel") }
        Button(onClick = { onCopy(json) }, enabled = json.isNotBlank()) { Text("Copy JSON") }
        OutlinedButton(onClick = { onShare(json) }, enabled = json.isNotBlank()) { Text("Share") }
      }
    }
  }
}

@Composable
private fun EmergencyHelpOverlay(
  language: MapLanguage,
  latitude: Double,
  longitude: Double,
  isCurrentLocation: Boolean,
  liveAvailable: Boolean,
  nearest: Pair<HealthcareFacility, Double>?,
  onClose: () -> Unit,
  onCall: (String) -> Unit,
  onCopy: (String, String) -> Unit,
  onShare: (String) -> Unit,
  onRequestLocation: () -> Unit
) {
  val overlayContext = LocalContext.current
  val plusCode = OpenLocationCode.encode(latitude, longitude)
  val mapsUrl = "https://maps.google.com/?q=${String.format("%.5f", latitude)},${String.format("%.5f", longitude)}"
  val coordinateLabel = if (isCurrentLocation) "My last available location" else "Map center (not my confirmed location)"
  val message = "${mapText(language, "iNeedHelp")} $coordinateLabel: ${String.format("%.5f, %.5f", latitude, longitude)} Plus Code: $plusCode $mapsUrl".take(300)
<<<<<<< HEAD
=======
  val honestyText = if (isCurrentLocation) {
    "Last available device location. No emergency call is made; no delivery is confirmed."
  } else {
    "Map center, not your confirmed location. No emergency call is made; no delivery is confirmed."
  }
>>>>>>> origin/main
  val helplines = listOf(
    "112" to "Emergency",
    "108" to "Ambulance",
    "102" to "Ambulance",
    "1091" to "Women helpline",
    "14416" to "Telemedicine",
    "eSanjeevani" to "Teleconsultation"
  )

  fun sendSms() {
    val intent = Intent(Intent.ACTION_SENDTO, Uri.parse("sms:?body=${Uri.encode(message)}"))
    runCatching { overlayContext.startActivity(intent) }
      .onFailure { onCopy("SOS message", message) }
  }

  Surface(
<<<<<<< HEAD
    modifier = Modifier
      .fillMaxSize()
      .zIndex(3f),
=======
    modifier = Modifier.fillMaxSize(),
>>>>>>> origin/main
    color = MaterialTheme.colorScheme.surface
  ) {
    Column(
      modifier = Modifier
<<<<<<< HEAD
        .fillMaxSize()
        .statusBarsPadding()
        .navigationBarsPadding()
    ) {
      Row(
        modifier = Modifier.padding(
          start = AppSpacing.lg,
          top = AppSpacing.md,
          end = AppSpacing.sm,
          bottom = AppSpacing.md
        ),
        verticalAlignment = Alignment.CenterVertically
      ) {
=======
        .verticalScroll(rememberScrollState())
        .padding(20.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
      Row(verticalAlignment = Alignment.CenterVertically) {
>>>>>>> origin/main
        Surface(
          shape = CircleShape,
          color = MaterialTheme.colorScheme.errorContainer,
          contentColor = MaterialTheme.colorScheme.error,
<<<<<<< HEAD
          modifier = Modifier.size(44.dp)
        ) {
          Box(contentAlignment = Alignment.Center) {
            Icon(Icons.Filled.Warning, contentDescription = null, modifier = Modifier.size(24.dp))
          }
        }
        Spacer(Modifier.width(AppSpacing.sm))
=======
          modifier = Modifier.size(40.dp)
        ) {
          Box(contentAlignment = Alignment.Center) {
            Icon(Icons.Filled.Warning, contentDescription = null, modifier = Modifier.size(22.dp))
          }
        }
        Spacer(Modifier.width(10.dp))
>>>>>>> origin/main
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = mapText(language, "sosTools"),
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            maxLines = 1
          )
          Text(
            text = if (isCurrentLocation) "Last available device location" else "Map center only",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
          )
        }
<<<<<<< HEAD
        IconButton(onClick = onClose) {
          Icon(Icons.Filled.Close, contentDescription = "Close")
        }
      }

      HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))

      Column(
        modifier = Modifier
          .verticalScroll(rememberScrollState())
          .padding(horizontal = AppSpacing.lg, vertical = AppSpacing.md),
        verticalArrangement = Arrangement.spacedBy(AppSpacing.md)
      ) {
        Surface(
          shape = RoundedCornerShape(AppRadius.card),
          color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
          tonalElevation = 0.dp
        ) {
          Column(
            modifier = Modifier.padding(AppSpacing.md),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.sm)
          ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Box(
                modifier = Modifier
                  .size(8.dp)
                  .clip(CircleShape)
                  .background(
                    if (isCurrentLocation) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.error
                  )
              )
              Spacer(Modifier.width(AppSpacing.sm))
              Text(
                text = coordinateLabel,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
=======
        IconButton(onClick = onClose) { Icon(Icons.Filled.Close, contentDescription = "Close") }
      }

      Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.55f)
      ) {
        Text(
          text = honestyText,
          modifier = Modifier.padding(14.dp),
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurface
        )
      }

      Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
      ) {
        Column(
          modifier = Modifier.padding(16.dp),
          verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
          DetailRow(coordinateLabel, String.format("%.5f, %.5f", latitude, longitude))
          Row(verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = mapText(language, "plusCode"),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
              )
              Text(
                text = plusCode,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
>>>>>>> origin/main
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
              )
            }
<<<<<<< HEAD
            Text(
              text = String.format("%.5f, %.5f", latitude, longitude),
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.Bold
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = mapText(language, "plusCode"),
                  style = MaterialTheme.typography.labelSmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                  text = plusCode,
                  style = MaterialTheme.typography.bodyMedium,
                  fontWeight = FontWeight.SemiBold,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis
                )
              }
              IconButton(onClick = { onCopy("Plus Code", plusCode) }) {
                Icon(
                  imageVector = Icons.Filled.ContentCopy,
                  contentDescription = mapText(language, "copy")
                )
              }
            }
          }
        }

        if (!liveAvailable) {
          SosActionButton(
            text = "Turn on location",
            onClick = onRequestLocation,
            modifier = Modifier.fillMaxWidth()
          )
        }

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm)
        ) {
          SosCallTile(
            number = "112",
            label = "Emergency",
            icon = Icons.Filled.Warning,
            primary = true,
            modifier = Modifier.weight(1f)
          ) { onCall("112") }
          SosCallTile(
            number = "108",
            label = "Ambulance",
            icon = Icons.Filled.LocalPhone,
            modifier = Modifier.weight(1f)
          ) { onCall("108") }
        }

        if (nearest != null) {
          val phone = nearest.first.phone.ifBlank { nearest.first.phoneNumber }
          Surface(
            shape = RoundedCornerShape(AppRadius.card),
            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
            tonalElevation = 0.dp
          ) {
            Column(
              modifier = Modifier.padding(AppSpacing.md),
              verticalArrangement = Arrangement.spacedBy(AppSpacing.sm)
            ) {
              Text(
                text = mapText(language, "nearest"),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onPrimaryContainer
              )
              Text(
                text = nearest.first.name,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
              )
              Text(
                text = formatDistance(nearest.second),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
              )
              SosActionButton(
                text = "${mapText(language, "callNow")} $phone",
                onClick = { onCall(phone) },
                modifier = Modifier.fillMaxWidth(),
                primary = true
=======
            IconButton(onClick = { onCopy("Plus Code", plusCode) }) {
              Icon(
                imageVector = Icons.Filled.ContentCopy,
                contentDescription = mapText(language, "copy")
>>>>>>> origin/main
              )
            }
          }
        }
<<<<<<< HEAD

        Text(
          text = mapText(language, "helplines"),
          style = MaterialTheme.typography.titleSmall,
          fontWeight = FontWeight.Bold
        )
        helplines.chunked(2).forEach { row ->
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm)
          ) {
            row.forEach { (number, label) ->
              SosHelplineButton(
                number = number,
                label = label,
                modifier = Modifier.weight(1f)
              ) {
                if (number.all { it.isDigit() }) {
                  onCall(number)
                } else {
                  runCatching {
                    overlayContext.startActivity(
                      Intent(Intent.ACTION_VIEW, Uri.parse("https://esanjeevani.mohfw.gov.in/"))
                    )
                  }
=======
      }

      if (!liveAvailable) {
        SosActionButton(
          text = "Turn on location",
          onClick = onRequestLocation,
          modifier = Modifier.fillMaxWidth()
        )
      }

      if (nearest != null) {
        val phone = nearest.first.phone.ifBlank { nearest.first.phoneNumber }
        Surface(
          shape = RoundedCornerShape(18.dp),
          color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
        ) {
          Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
          ) {
            Text(
              text = mapText(language, "nearest"),
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onPrimaryContainer
            )
            Text(
              text = nearest.first.name,
              style = MaterialTheme.typography.titleSmall,
              fontWeight = FontWeight.Bold,
              maxLines = 2,
              overflow = TextOverflow.Ellipsis
            )
            Text(
              text = formatDistance(nearest.second),
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            SosActionButton(
              text = "${mapText(language, "callNow")} $phone",
              onClick = { onCall(phone) },
              modifier = Modifier.fillMaxWidth(),
              primary = true
            )
          }
        }
      }

      Text(
        text = mapText(language, "helplines"),
        style = MaterialTheme.typography.titleSmall,
        fontWeight = FontWeight.Bold
      )
      helplines.chunked(2).forEach { row ->
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          row.forEach { (number, label) ->
            SosHelplineButton(
              number = number,
              label = label,
              modifier = Modifier.weight(1f)
            ) {
              if (number.all { it.isDigit() }) {
                onCall(number)
              } else {
                runCatching {
                  overlayContext.startActivity(
                    Intent(Intent.ACTION_VIEW, Uri.parse("https://esanjeevani.mohfw.gov.in/"))
                  )
>>>>>>> origin/main
                }
              }
            }
          }
        }
<<<<<<< HEAD

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(AppSpacing.sm)
        ) {
          SosActionButton(
            text = mapText(language, "sendSms"),
            onClick = ::sendSms,
            modifier = Modifier.weight(1f)
          )
          SosActionButton(
            text = mapText(language, "sendWhatsapp"),
            onClick = { onShare(message) },
            modifier = Modifier.weight(1f)
          )
          SosActionButton(
            text = mapText(language, "shareNative"),
            onClick = { onShare(message) },
            modifier = Modifier.weight(1f)
          )
        }
        Text(
          text = mapText(language, "privacySos"),
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 2,
          overflow = TextOverflow.Ellipsis
        )
      }
    }
  }
}

@Composable
private fun SosCallTile(
  number: String,
  label: String,
  icon: ImageVector,
  modifier: Modifier = Modifier,
  primary: Boolean = false,
  onClick: () -> Unit
) {
  Surface(
    onClick = onClick,
    modifier = modifier.heightIn(min = 96.dp),
    shape = RoundedCornerShape(AppRadius.card),
    color = if (primary) MaterialTheme.colorScheme.error
    else MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.55f),
    contentColor = if (primary) MaterialTheme.colorScheme.onError
    else MaterialTheme.colorScheme.onErrorContainer,
    tonalElevation = 0.dp
  ) {
    Column(
      modifier = Modifier.padding(AppSpacing.md),
      verticalArrangement = Arrangement.spacedBy(AppSpacing.xs)
    ) {
      Icon(icon, contentDescription = null, modifier = Modifier.size(22.dp))
      Text(
        text = number,
        style = MaterialTheme.typography.titleLarge,
        fontWeight = FontWeight.Bold,
        maxLines = 1
      )
      Text(
        text = label,
        style = MaterialTheme.typography.labelSmall,
        maxLines = 1,
=======
      }

      Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        SosActionButton(
          text = mapText(language, "sendSms"),
          onClick = ::sendSms,
          modifier = Modifier.weight(1f)
        )
        SosActionButton(
          text = mapText(language, "sendWhatsapp"),
          onClick = { onShare(message) },
          modifier = Modifier.weight(1f)
        )
        SosActionButton(
          text = mapText(language, "shareNative"),
          onClick = { onShare(message) },
          modifier = Modifier.weight(1f)
        )
      }
      Text(
        text = mapText(language, "privacySos"),
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        maxLines = 2,
>>>>>>> origin/main
        overflow = TextOverflow.Ellipsis
      )
    }
  }
}

@Composable
private fun SosActionButton(
  text: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  primary: Boolean = false
) {
  Button(
    onClick = onClick,
    modifier = modifier.heightIn(min = AppTouchTarget.dp),
    shape = RoundedCornerShape(AppRadius.control),
    colors = ButtonDefaults.buttonColors(
      containerColor = if (primary) MaterialTheme.colorScheme.error
      else MaterialTheme.colorScheme.primaryContainer,
      contentColor = if (primary) MaterialTheme.colorScheme.onError
      else MaterialTheme.colorScheme.onPrimaryContainer
    ),
    elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp),
    contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 12.dp, vertical = 8.dp)
  ) {
    Text(
      text = text,
      style = MaterialTheme.typography.labelMedium,
      fontWeight = FontWeight.SemiBold,
      maxLines = 1,
      softWrap = false,
      overflow = TextOverflow.Ellipsis
    )
  }
}

@Composable
private fun SosHelplineButton(
  number: String,
  label: String,
  modifier: Modifier = Modifier,
  onClick: () -> Unit
) {
  Surface(
    onClick = onClick,
    modifier = modifier.heightIn(min = 64.dp),
    shape = RoundedCornerShape(AppRadius.card),
    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
    contentColor = MaterialTheme.colorScheme.onSurface,
    tonalElevation = 0.dp
  ) {
    Column(
      modifier = Modifier.padding(12.dp),
      verticalArrangement = Arrangement.Center,
      horizontalAlignment = Alignment.CenterHorizontally
    ) {
      Text(
        text = number,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
        maxLines = 1
      )
      Text(
        text = label,
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        maxLines = 1,
        softWrap = false,
        overflow = TextOverflow.Ellipsis
      )
    }
  }
}

<<<<<<< HEAD
=======
@Composable
private fun BoxScope.HelpOverlay(language: MapLanguage, onClose: () -> Unit) {
  Surface(
    modifier = Modifier
      .align(Alignment.Center)
      .padding(24.dp)
      .fillMaxWidth(),
    shape = RoundedCornerShape(24.dp),
    color = MaterialTheme.colorScheme.surface,
    tonalElevation = 4.dp
  ) {
    Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
      Text("Map legend & tips", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
      Text("Red pin · emergency, tertiary or district hospital", style = MaterialTheme.typography.bodySmall)
      Text("Blue pin · community health centre", style = MaterialTheme.typography.bodySmall)
      Text("Green pin · primary health centre", style = MaterialTheme.typography.bodySmall)
      Text("Purple pin · private or diagnostic facility", style = MaterialTheme.typography.bodySmall)
      Text("Numbered circle · grouped facilities; tap to zoom in", style = MaterialTheme.typography.bodySmall)
      Text("Long-press the map to drop a route origin.", style = MaterialTheme.typography.bodySmall)
      Text("Only published coordinates appear as pins. Address-only facilities stay in the directory.", style = MaterialTheme.typography.bodySmall)
      Text("Use arrow keys to choose a result, Enter to open, Escape to close.", style = MaterialTheme.typography.labelSmall)
      Text(mapText(language, "verifyNote"), style = MaterialTheme.typography.labelSmall)
      Button(onClick = onClose, modifier = Modifier.fillMaxWidth()) { Text("Got it") }
    }
  }
}

>>>>>>> origin/main
private fun loadSavedFacilities(context: Context): Set<String> {
  val prefs = context.getSharedPreferences("healthpulse-map", Context.MODE_PRIVATE)
  return prefs.getStringSet(SAVED_FACILITIES_KEY, emptySet()) ?: emptySet()
}

<<<<<<< HEAD
=======
private fun mapScaleMeters(latitude: Double, zoom: Double): Int {
  val metersPerPixel = 156543.03392 * cos(Math.toRadians(latitude)) / Math.pow(2.0, zoom)
  return (metersPerPixel * 100).roundToInt()
}
>>>>>>> origin/main
