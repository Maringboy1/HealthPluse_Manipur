package com.example.hackathon.ui.facilities
import com.example.hackathon.ui.theme.LocalHealthColors

import com.example.hackathon.ui.shared.ScreenBackButton

import android.Manifest
import android.content.Context
import android.content.Intent
import android.location.LocationManager
import android.net.Uri
import android.provider.Settings
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
<<<<<<< HEAD
import androidx.compose.foundation.layout.imePadding
=======
>>>>>>> origin/main
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons

import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Emergency
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.MedicalServices
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Hotel
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.NearMe
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.hackathon.R
import com.example.hackathon.data.emergency.LiveLocationManager
import com.example.hackathon.data.localization.LocaleManager
import com.example.hackathon.data.model.FacilityLocationValidation
import com.example.hackathon.data.model.HealthcareFacility
import com.example.hackathon.data.model.ManipurDistrict
import com.example.hackathon.data.permission.PermissionManager
import com.example.hackathon.data.repository.FacilitiesRepository
import com.example.hackathon.data.repository.FacilitySuggestionEngine
import com.example.hackathon.data.repository.FacilitySuggestionInput
import com.example.hackathon.data.repository.FacilitySuggestionNeed
import com.example.hackathon.ui.animation.scrollReveal
import com.example.hackathon.ui.theme.AppRadius
import com.example.hackathon.ui.theme.ModernDisplayFontFamily

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun NearbyFacilitiesScreen(
  onBackClick: () -> Unit = {},
  onOpenInteractiveMap: () -> Unit = {},
  modifier: Modifier = Modifier
) {
  val context = LocalContext.current
  val lifecycleOwner = LocalLifecycleOwner.current
  val allFacilities = remember { FacilitiesRepository.getFacilities(context) }
  val liveLocation by LiveLocationManager.liveLocation.collectAsState()
  var gpsEnabled by remember { mutableStateOf(false) }
  var useGpsForNearby by remember { mutableStateOf(false) }
  var pendingGpsEnable by remember { mutableStateOf(false) }
  val locationPermissionLauncher = rememberLauncherForActivityResult(
    ActivityResultContracts.RequestMultiplePermissions()
  ) { permissions ->
    if (permissions.values.any { it }) {
      gpsEnabled = isGpsProviderEnabled(context)
      if (gpsEnabled) {
        useGpsForNearby = true
        LiveLocationManager.requestExactLocation(context)
      } else {
        pendingGpsEnable = true
        Toast.makeText(context, "Turn on GPS in settings.", Toast.LENGTH_SHORT).show()
        runCatching { context.startActivity(Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS)) }
          .onFailure { pendingGpsEnable = false }
      }
    } else {
      useGpsForNearby = false
      Toast.makeText(context, "Allow location for nearby distances.", Toast.LENGTH_SHORT).show()
    }
  }

  LaunchedEffect(Unit) {
    gpsEnabled = isGpsProviderEnabled(context)
    useGpsForNearby = gpsEnabled && PermissionManager.hasLocationPermission(context)
    if (useGpsForNearby) {
      LiveLocationManager.requestExactLocation(context)
    }
  }

  DisposableEffect(lifecycleOwner) {
    val observer = LifecycleEventObserver { _, event ->
      if (event == Lifecycle.Event.ON_RESUME) {
        gpsEnabled = isGpsProviderEnabled(context)
        if (pendingGpsEnable) {
          pendingGpsEnable = false
          if (gpsEnabled && PermissionManager.hasLocationPermission(context)) {
            useGpsForNearby = true
            LiveLocationManager.requestExactLocation(context)
          }
        } else if (useGpsForNearby && gpsEnabled && PermissionManager.hasLocationPermission(context)) {
          LiveLocationManager.requestExactLocation(context)
        }
      }
    }
    lifecycleOwner.lifecycle.addObserver(observer)
    onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
  }

  fun requestLocationForNearbyCare() {
    if (!PermissionManager.hasLocationPermission(context)) {
      locationPermissionLauncher.launch(
        arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION)
      )
      return
    }
    gpsEnabled = isGpsProviderEnabled(context)
    if (gpsEnabled) {
      useGpsForNearby = true
      LiveLocationManager.requestExactLocation(context)
    } else {
      useGpsForNearby = false
      pendingGpsEnable = true
      Toast.makeText(context, "Turn on GPS in settings.", Toast.LENGTH_SHORT).show()
      runCatching { context.startActivity(Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS)) }
        .onFailure { pendingGpsEnable = false }
    }
  }

  val userLat = liveLocation.latitude
  val userLon = liveLocation.longitude
  val gpsToggleOn = useGpsForNearby && gpsEnabled && PermissionManager.hasLocationPermission(context)
  val hasUsablePatientLocation = gpsToggleOn &&
    FacilityLocationValidation.hasUsablePatientGpsFix(
      latitude = liveLocation.latitude,
      longitude = liveLocation.longitude,
      accuracyMeters = liveLocation.accuracyMeters,
      timestamp = liveLocation.timestamp,
      provider = liveLocation.provider,
      isRealGpsFix = liveLocation.isRealGpsFix,
      gpsEnabled = gpsEnabled
    )

  var selectedDistrict by remember { mutableStateOf("All") }
  var selectedType by remember { mutableStateOf("All") }
  var selectedOwnership by remember { mutableStateOf("All") }
  var selectedMapAvailability by remember { mutableStateOf("All") }
  var statusFilter by remember { mutableStateOf("All") }
  var searchQuery by remember { mutableStateOf("") }
  var showFilterSheet by remember { mutableStateOf(false) }

  // Offline suggestion rules: explicit local flags only, never an AI call or uploaded report.
  var emergencyNeed by remember { mutableStateOf(false) }
  var bloodPressureNeed by remember { mutableStateOf(false) }
  var strokeNeed by remember { mutableStateOf(false) }
  var feverNeed by remember { mutableStateOf(false) }
  var maternalNeed by remember { mutableStateOf(false) }
  val selectedNeeds = listOfNotNull(
    if (bloodPressureNeed) FacilitySuggestionNeed.BLOOD_PRESSURE else null,
    if (strokeNeed) FacilitySuggestionNeed.STROKE else null,
    if (feverNeed) FacilitySuggestionNeed.FEVER else null,
    if (maternalNeed) FacilitySuggestionNeed.MATERNAL else null
  ).toSet()
  val directorySuggestions = remember(
    allFacilities,
    emergencyNeed,
    selectedNeeds,
    hasUsablePatientLocation,
    userLat,
    userLon
  ) {
    FacilitySuggestionEngine.suggest(
      allFacilities,
      FacilitySuggestionInput(
        emergency = emergencyNeed,
        needs = selectedNeeds,
        userLatitude = if (hasUsablePatientLocation) userLat else null,
        userLongitude = if (hasUsablePatientLocation) userLon else null
      )
    )
  }

  val hasActiveFilters = selectedDistrict != "All" || selectedType != "All" ||
    selectedOwnership != "All" || selectedMapAvailability != "All" || statusFilter != "All"

  val allDistricts = remember { listOf("All") + ManipurDistrict.entries.map { it.displayName } }
  val facilityTypes = remember(allFacilities) {
    listOf("All") + allFacilities.map { it.type }.distinct().sorted()
  }
  val ownershipFilters = remember(allFacilities) {
    listOf("All") + allFacilities.map { it.ownership }
      .filter(String::isNotBlank)
      .distinct()
      .sorted()
  }
  val mapAvailabilityFilters = listOf("All", "Published pin", "Address only")
  val statusFilters = listOf("All", "Emergency listed")
  val mappedFacilityCount = remember(allFacilities) { allFacilities.count { it.hasUsableMapPin } }
  val addressOnlyFacilityCount = allFacilities.size - mappedFacilityCount

  val matchingFacilities = allFacilities.filter { fac ->
    val matchesDistrict = selectedDistrict == "All" || fac.district.equals(selectedDistrict, ignoreCase = true)
    val matchesType = selectedType == "All" || fac.type.equals(selectedType, ignoreCase = true)
    val matchesOwnership = selectedOwnership == "All" ||
      fac.ownership.equals(selectedOwnership, ignoreCase = true)
    val matchesMapAvailability = when (selectedMapAvailability) {
      "Published pin" -> fac.hasUsableMapPin
      "Address only" -> !fac.hasUsableMapPin
      else -> true
    }
    val matchesSearch = searchQuery.isBlank() ||
      fac.name.contains(searchQuery, true) ||
      fac.aliases.any { it.contains(searchQuery, true) } ||
      fac.type.contains(searchQuery, true) ||
      fac.district.contains(searchQuery, true) ||
      fac.address.contains(searchQuery, true) ||
      fac.ownership.contains(searchQuery, true) ||
      fac.services.any { it.contains(searchQuery, true) }
    val matchesStatus = when (statusFilter) {
      "Emergency listed" -> fac.emergencyServiceListed || fac.emergency24x7 || fac.is24x7
      else -> true
    }
    matchesDistrict && matchesType && matchesOwnership && matchesMapAvailability &&
      matchesSearch && matchesStatus
  }
  val filteredFacilities = if (hasUsablePatientLocation) {
    matchingFacilities.sortedWith(
      compareBy<HealthcareFacility> { facility ->
        if (facility.hasUsableMapPin &&
          FacilityLocationValidation.isPlausibleFacilityCoordinates(facility.latitude, facility.longitude)
        ) {
          ManipurDistrict.distanceBetweenKm(userLat, userLon, facility.latitude, facility.longitude)
        } else {
          Double.POSITIVE_INFINITY
        }
      }.thenBy { it.name }
    )
  } else {
    matchingFacilities.sortedWith(compareByDescending<HealthcareFacility> { it.hasUsableMapPin }
      .thenBy { it.name })
  }

  Column(
    modifier = modifier
      .fillMaxSize()
      .background(MaterialTheme.colorScheme.background)
  ) {
    Surface(
      modifier = Modifier.fillMaxWidth(),
      shape = RoundedCornerShape(bottomStart = AppRadius.section, bottomEnd = AppRadius.section),
      color = MaterialTheme.colorScheme.surface,
      border = BorderStroke(
        1.dp,
        MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)
      ),
      tonalElevation = 0.dp
    ) {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .statusBarsPadding()
          .heightIn(min = 72.dp)
          .padding(horizontal = 12.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
      ScreenBackButton(onBack = onBackClick)
      Text(
        text = "Medical centres",
        modifier = Modifier.weight(1f),
        style = MaterialTheme.typography.titleLarge,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.onBackground,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis
      )
      Column(horizontalAlignment = Alignment.End) {
        Text(
          text = "Enable GPS",
          style = MaterialTheme.typography.labelSmall,
          fontWeight = FontWeight.SemiBold,
          color = MaterialTheme.colorScheme.onSurface,
          maxLines = 1,
          softWrap = false,
          overflow = TextOverflow.Ellipsis
        )
        Text(
          text = if (gpsToggleOn) "On" else "Off",
          style = MaterialTheme.typography.labelSmall,
          fontWeight = FontWeight.Bold,
          color = if (gpsToggleOn) LocalHealthColors.current.success else LocalHealthColors.current.danger
        )
      }
      Switch(
        checked = gpsToggleOn,
        onCheckedChange = { enabled ->
          if (enabled) {
            requestLocationForNearbyCare()
          } else {
            pendingGpsEnable = false
            useGpsForNearby = false
          }
        },
        colors = SwitchDefaults.colors(
          checkedThumbColor = LocalHealthColors.current.onSuccess,
          checkedTrackColor = LocalHealthColors.current.success,
          checkedBorderColor = LocalHealthColors.current.success,
          uncheckedThumbColor = LocalHealthColors.current.onDanger,
          uncheckedTrackColor = LocalHealthColors.current.danger,
          uncheckedBorderColor = LocalHealthColors.current.danger
        )
      )
      Surface(
        onClick = onOpenInteractiveMap,
        modifier = Modifier.size(48.dp),
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.primaryContainer,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
      ) {
        Box(contentAlignment = Alignment.Center) {
          Icon(
            imageVector = Icons.Default.Map,
            contentDescription = "Open interactive facility map",
            tint = MaterialTheme.colorScheme.onPrimaryContainer,
            modifier = Modifier.size(22.dp)
          )
        }
      }
      Surface(
        onClick = { showFilterSheet = true },
        modifier = Modifier.size(48.dp),
        shape = RoundedCornerShape(14.dp),
        color = if (hasActiveFilters) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
      ) {
        Box(contentAlignment = Alignment.Center) {
          Icon(
            imageVector = Icons.Default.FilterList,
            contentDescription = "Open filters",
            tint = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.size(22.dp)
          )
        }
      }
      }
    }

    // Scrollable List: Search Bar sits at the top item so scrolling down naturally hides it!
    LazyColumn(
<<<<<<< HEAD
      modifier = Modifier
        .fillMaxSize()
        .imePadding(),
=======
      modifier = Modifier.fillMaxSize(),
>>>>>>> origin/main
      contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 32.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
      // 1. Search Bar & Active Filters (Hides automatically as user scrolls down!)
      item(key = "search_header") {
        Column(modifier = Modifier.fillMaxWidth().padding(bottom = 2.dp)) {
          OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = { Text("Search facilities", fontFamily = ModernDisplayFontFamily, fontSize = 12.5.sp) },
            leadingIcon = { Icon(Icons.Default.Search, null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(18.dp)) },
            trailingIcon = {
              if (searchQuery.isNotBlank()) {
                IconButton(onClick = { searchQuery = "" }) {
                  Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = "Clear search",
                    modifier = Modifier.size(16.dp)
                  )
                }
              }
            },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            singleLine = true,
            colors = OutlinedTextFieldDefaults.colors(
              focusedContainerColor = MaterialTheme.colorScheme.surface,
              unfocusedContainerColor = MaterialTheme.colorScheme.surface,
              focusedBorderColor = MaterialTheme.colorScheme.primary,
              unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
            )
          )

          Spacer(modifier = Modifier.height(8.dp))
          Text(
            text = if (allFacilities.isEmpty()) {
              "Facility directory is not available offline."
            } else {
              "${allFacilities.size} facilities · $mappedFacilityCount mapped · " +
                "$addressOnlyFacilityCount address-only. Verify details before travel."
            },
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
          )

          // Active Filter Chips Ribbon
          if (hasActiveFilters) {
            Spacer(modifier = Modifier.height(8.dp))
            Row(
              modifier = Modifier.fillMaxWidth(),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.weight(1f, fill = false)
              ) {
                if (selectedDistrict != "All") {
                  Surface(
                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f),
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f))
                  ) {
                    Text(
                      text = selectedDistrict,
                      fontSize = 11.sp,
                      fontWeight = FontWeight.Bold,
                      color = MaterialTheme.colorScheme.primary,
                      modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                  }
                }
                if (selectedType != "All") {
                  Surface(
                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f),
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f))
                  ) {
                    Text(
                      text = selectedType,
                      fontSize = 11.sp,
                      fontWeight = FontWeight.Bold,
                      color = MaterialTheme.colorScheme.primary,
                      maxLines = 1,
                      overflow = TextOverflow.Ellipsis,
                      modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                  }
                }
                if (selectedOwnership != "All") {
                  Surface(
                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f),
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f))
                  ) {
                    Text(
                      text = selectedOwnership.replaceFirstChar { it.uppercase() },
                      fontSize = 11.sp,
                      fontWeight = FontWeight.Bold,
                      color = MaterialTheme.colorScheme.primary,
                      modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                  }
                }
                if (selectedMapAvailability != "All") {
                  Surface(
                    color = LocalHealthColors.current.warning.copy(alpha = 0.14f),
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(1.dp, LocalHealthColors.current.warning.copy(alpha = 0.35f))
                  ) {
                    Text(
                      text = selectedMapAvailability,
                      fontSize = 11.sp,
                      fontWeight = FontWeight.Bold,
                      color = LocalHealthColors.current.warning,
                      modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                  }
                }
                if (statusFilter != "All") {
                  Surface(
                    color = LocalHealthColors.current.success.copy(alpha = 0.12f),
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(1.dp, LocalHealthColors.current.success.copy(alpha = 0.35f))
                  ) {
                    Text(
                      text = statusFilter,
                      fontSize = 11.sp,
                      fontWeight = FontWeight.Bold,
                      color = LocalHealthColors.current.success,
                      modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                  }
                }
              }

              Text(
                text = "Reset",
                fontFamily = ModernDisplayFontFamily,
                fontSize = 11.5.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier
                  .clickable {
                    selectedDistrict = "All"
                    selectedType = "All"
                    selectedOwnership = "All"
                    selectedMapAvailability = "All"
                    statusFilter = "All"
                  }
                  .padding(start = 8.dp)
              )
            }
          }

          AnimatedVisibility(
            visible = useGpsForNearby && !hasUsablePatientLocation,
            enter = fadeIn(animationSpec = tween(160)) + expandVertically(animationSpec = tween(180)),
            exit = shrinkVertically(animationSpec = tween(150)) + fadeOut(animationSpec = tween(120))
          ) {
            Text(
              text = if (gpsToggleOn) "Finding your location…" else "Allow location to use nearby distances.",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.padding(top = 8.dp)
            )
          }
        }
      }

      item(key = "offline_directory_suggestions") {
        val suggestionChipColors = FilterChipDefaults.filterChipColors(
          selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
          selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
          containerColor = MaterialTheme.colorScheme.surface,
          labelColor = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Surface(
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(16.dp),
          color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.35f),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
          Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
          ) {
            Text(
              text = "Suggested from this offline directory",
              style = MaterialTheme.typography.titleSmall,
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.onSurface
            )
            Text(
              text = "Simple on-device rules, not AI and not a certified recommendation. " +
                "Confirm every detail with the facility; for emergencies call 108.",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            FlowRow(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(6.dp),
              verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
              FilterChip(
                selected = emergencyNeed,
                onClick = { emergencyNeed = !emergencyNeed },
                label = { Text("Emergency", fontSize = 11.sp) },
                colors = suggestionChipColors
              )
              FilterChip(
                selected = bloodPressureNeed,
                onClick = { bloodPressureNeed = !bloodPressureNeed },
                label = { Text("Blood pressure", fontSize = 11.sp) },
                colors = suggestionChipColors
              )
              FilterChip(
                selected = strokeNeed,
                onClick = { strokeNeed = !strokeNeed },
                label = { Text("Stroke", fontSize = 11.sp) },
                colors = suggestionChipColors
              )
              FilterChip(
                selected = feverNeed,
                onClick = { feverNeed = !feverNeed },
                label = { Text("Fever", fontSize = 11.sp) },
                colors = suggestionChipColors
              )
              FilterChip(
                selected = maternalNeed,
                onClick = { maternalNeed = !maternalNeed },
                label = { Text("Maternal", fontSize = 11.sp) },
                colors = suggestionChipColors
              )
            }
            when {
              !emergencyNeed && selectedNeeds.isEmpty() -> Text(
                text = "Choose a need above to see rule-based matches from the directory.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
              )
              directorySuggestions.isEmpty() -> Text(
                text = "No directory entry matches these rules. Nothing was invented.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
              )
              else -> directorySuggestions.forEach { suggestion ->
                Surface(
                  modifier = Modifier.fillMaxWidth(),
                  shape = RoundedCornerShape(12.dp),
                  color = MaterialTheme.colorScheme.surface
                ) {
                  Column(
                    modifier = Modifier.padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                  ) {
                    Text(
                      text = suggestion.facility.name,
                      style = MaterialTheme.typography.bodyMedium,
                      fontWeight = FontWeight.SemiBold,
                      color = MaterialTheme.colorScheme.onSurface,
                      maxLines = 2,
                      overflow = TextOverflow.Ellipsis
                    )
                    Text(
                      text = suggestion.reason,
                      style = MaterialTheme.typography.bodySmall,
                      color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    suggestion.distanceKm?.let { km ->
                      Text(
                        text = "Distance from directory coordinates: ${Math.round(km * 10) / 10.0} km",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                      )
                    }
                  }
                }
              }
            }
          }
        }
      }

      // 2. Empty State or Hospital Cards
      if (filteredFacilities.isEmpty()) {
        item(key = "empty_state") {
          Box(
            modifier = Modifier
              .fillMaxWidth()
              .padding(top = 40.dp),
            contentAlignment = Alignment.Center
          ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
              Icon(Icons.Default.LocalHospital, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(48.dp))
              Spacer(modifier = Modifier.height(12.dp))
              Text(
                text = if (allFacilities.isEmpty()) "No facility records are available" else "No facilities match your filter",
                fontFamily = ModernDisplayFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                color = MaterialTheme.colorScheme.onSurface
              )
              Spacer(modifier = Modifier.height(4.dp))
              Text(
                text = if (allFacilities.isEmpty()) {
                  "No facility records are available yet. Check your connection and try again later."
                } else {
                  "Tap Filter to select another district or hospital type"
                },
                fontFamily = ModernDisplayFontFamily,
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
              )
            }
          }
        }
      } else {
        items(filteredFacilities, key = { it.id }) { facility ->
          FacilityCard(
            facility = facility,
            userLat = userLat,
            userLon = userLon,
            hasUsablePatientLocation = hasUsablePatientLocation
          )
        }
      }
      item(key = "data_attribution") {
        Text(
          text = remember { FacilitiesRepository.getDirectorySourceLabel(context) },
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          modifier = Modifier.fillMaxWidth().padding(top = 12.dp),
          textAlign = androidx.compose.ui.text.style.TextAlign.Center
        )
      }
    }

    // Modern Bottom Sheet Filter Dialog
    if (showFilterSheet) {
      ModalBottomSheet(
        onDismissRequest = { showFilterSheet = false },
        containerColor = MaterialTheme.colorScheme.surface
      ) {
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 10.dp)
            .navigationBarsPadding()
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Text(
              text = "Filter Healthcare Facilities",
              fontFamily = ModernDisplayFontFamily,
              fontWeight = FontWeight.Bold,
              fontSize = 16.5.sp,
              color = MaterialTheme.colorScheme.onSurface
            )
            Text(
              text = "Reset All",
              fontFamily = ModernDisplayFontFamily,
              fontSize = 12.sp,
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.primary,
              modifier = Modifier.clickable {
                selectedDistrict = "All"
                selectedType = "All"
                selectedOwnership = "All"
                selectedMapAvailability = "All"
                statusFilter = "All"
              }
            )
          }

          Spacer(modifier = Modifier.height(14.dp))

          // Section 1: Manipur District
          Text(
            text = "Manipur District ($selectedDistrict)",
            fontFamily = ModernDisplayFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 12.5.sp,
            color = MaterialTheme.colorScheme.onSurface
          )
          Spacer(modifier = Modifier.height(6.dp))
          FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
          ) {
            allDistricts.forEach { dist ->
              val isSelected = selectedDistrict.equals(dist, ignoreCase = true)
              FilterChip(
                selected = isSelected,
                onClick = { selectedDistrict = dist },
                label = { Text(dist, fontFamily = ModernDisplayFontFamily, fontSize = 11.sp) },
                shape = RoundedCornerShape(percent = 50),
                colors = FilterChipDefaults.filterChipColors(
                  selectedContainerColor = MaterialTheme.colorScheme.primary,
                  selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                )
              )
            }
          }

          Spacer(modifier = Modifier.height(14.dp))

          // Section 2: Facility Types
          Text(
            text = "Facility Type",
            fontFamily = ModernDisplayFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 12.5.sp,
            color = MaterialTheme.colorScheme.onSurface
          )
          Spacer(modifier = Modifier.height(6.dp))
          FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
          ) {
            facilityTypes.forEach { type ->
              val isSelected = selectedType == type
              FilterChip(
                selected = isSelected,
                onClick = { selectedType = type },
                label = { Text(type, fontFamily = ModernDisplayFontFamily, fontSize = 11.sp) },
                shape = RoundedCornerShape(percent = 50),
                colors = FilterChipDefaults.filterChipColors(
                  selectedContainerColor = MaterialTheme.colorScheme.primary,
                  selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                )
              )
            }
          }

          Spacer(modifier = Modifier.height(14.dp))

          // Section 3: Ownership
          Text(
            text = "Ownership ($selectedOwnership)",
            fontFamily = ModernDisplayFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 12.5.sp,
            color = MaterialTheme.colorScheme.onSurface
          )
          Spacer(modifier = Modifier.height(6.dp))
          FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
          ) {
            ownershipFilters.forEach { ownership ->
              val label = if (ownership == "All") "All" else ownership.replaceFirstChar { it.uppercase() }
              FilterChip(
                selected = selectedOwnership.equals(ownership, ignoreCase = true),
                onClick = { selectedOwnership = ownership },
                label = { Text(label, fontFamily = ModernDisplayFontFamily, fontSize = 11.sp) },
                shape = RoundedCornerShape(percent = 50),
                colors = FilterChipDefaults.filterChipColors(
                  selectedContainerColor = MaterialTheme.colorScheme.primary,
                  selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                )
              )
            }
          }

          Spacer(modifier = Modifier.height(14.dp))

          // Section 4: Map availability
          Text(
            text = "Location data",
            fontFamily = ModernDisplayFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 12.5.sp,
            color = MaterialTheme.colorScheme.onSurface
          )
          Spacer(modifier = Modifier.height(6.dp))
          FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
          ) {
            mapAvailabilityFilters.forEach { availability ->
              FilterChip(
                selected = selectedMapAvailability == availability,
                onClick = { selectedMapAvailability = availability },
                label = { Text(availability, fontFamily = ModernDisplayFontFamily, fontSize = 11.sp) },
                shape = RoundedCornerShape(percent = 50),
                colors = FilterChipDefaults.filterChipColors(
                  selectedContainerColor = LocalHealthColors.current.warning,
                  selectedLabelColor = LocalHealthColors.current.onWarning
                )
              )
            }
          }

          Spacer(modifier = Modifier.height(14.dp))

          // Section 5: Operating Hours
          Text(
            text = "Operating Status",
            fontFamily = ModernDisplayFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 12.5.sp,
            color = MaterialTheme.colorScheme.onSurface
          )
          Spacer(modifier = Modifier.height(6.dp))
          Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
          ) {
            statusFilters.forEach { status ->
              val isSelected = statusFilter == status
              FilterChip(
                selected = isSelected,
                onClick = { statusFilter = status },
                label = { Text(status, fontFamily = ModernDisplayFontFamily, fontSize = 11.sp) },
                shape = RoundedCornerShape(percent = 50),
                colors = FilterChipDefaults.filterChipColors(
                  selectedContainerColor = LocalHealthColors.current.success,
                  selectedLabelColor = LocalHealthColors.current.onSuccess
                )
              )
            }
          }

          Spacer(modifier = Modifier.height(20.dp))

          Button(
            onClick = { showFilterSheet = false },
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
            modifier = Modifier
              .fillMaxWidth()
              .height(48.dp)
          ) {
            Text(
              text = "Show ${filteredFacilities.size} Facilities",
              fontFamily = ModernDisplayFontFamily,
              fontWeight = FontWeight.Bold,
              fontSize = 13.5.sp
            )
          }

          Spacer(modifier = Modifier.height(10.dp))
        }
      }
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FacilityCard(
  facility: HealthcareFacility,
  userLat: Double,
  userLon: Double,
  hasUsablePatientLocation: Boolean
) {
  val context = LocalContext.current
  var showFacilities by remember(facility.id) { mutableStateOf(false) }
  val hasValidMapPin = facility.hasUsableMapPin &&
    FacilityLocationValidation.isPlausibleFacilityCoordinates(facility.latitude, facility.longitude)
  val locationText = listOf(
    facility.address.trim(),
    facility.district.trim(),
    facility.pincode.trim().takeIf { it.isNotBlank() }?.let { "PIN $it" }.orEmpty()
  )
    .filter(String::isNotBlank)
    .distinct()
    .joinToString(", ")
    .ifBlank { "Location not available" }
  val metadataChips = listOfNotNull(
    facility.type.takeIf(String::isNotBlank),
    facility.ownership.trim().takeIf(String::isNotBlank)?.replaceFirstChar { it.uppercase() },
    facility.bedCapacity.takeIf { it > 0 }?.let { "$it beds" },
    facility.emergencyServiceListed.takeIf { it }?.let { "Emergency listed" },
    facility.abPmjayListed?.takeIf { it }?.let { "PM-JAY listed" }
  )

  Card(
    modifier = Modifier.fillMaxWidth().scrollReveal(),
    shape = RoundedCornerShape(16.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
  ) {
    Column(modifier = Modifier.padding(16.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Text(
          text = facility.name,
          modifier = Modifier.weight(1f),
          fontFamily = ModernDisplayFontFamily,
          fontWeight = FontWeight.Bold,
          fontSize = 16.sp,
          color = MaterialTheme.colorScheme.onSurface,
          maxLines = 2,
          overflow = TextOverflow.Ellipsis
        )

      }

      if (metadataChips.isNotEmpty()) {
        FlowRow(
          modifier = Modifier.padding(top = 8.dp),
          horizontalArrangement = Arrangement.spacedBy(6.dp),
          verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
          metadataChips.forEach { label ->
            Surface(
              color = MaterialTheme.colorScheme.surfaceVariant,
              shape = RoundedCornerShape(8.dp)
            ) {
              Text(
                text = label,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                fontFamily = ModernDisplayFontFamily,
                fontSize = 10.5.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
              )
            }
          }
        }
      }

      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(top = 6.dp),
        verticalAlignment = Alignment.CenterVertically
      ) {
        Icon(Icons.Default.LocationOn, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(16.dp))
        Spacer(modifier = Modifier.width(6.dp))
        Text(
          text = locationText,
          fontFamily = ModernDisplayFontFamily,
          fontSize = 12.sp,
          color = MaterialTheme.colorScheme.onSurfaceVariant
        )
      }

      Surface(
        modifier = Modifier.padding(top = 8.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        shape = RoundedCornerShape(8.dp)
      ) {
        Row(
          modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
          verticalAlignment = Alignment.CenterVertically
        ) {
          Icon(
            imageVector = if (hasValidMapPin) Icons.Default.LocationOn else Icons.Default.Warning,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(14.dp)
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text(
            text = if (hasValidMapPin) {
              "Published map pin · confirm before travel"
            } else {
              "Address only · map pin not verified"
            },
            fontFamily = ModernDisplayFontFamily,
            fontSize = 10.5.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
          )
        }
      }

      Row(
        modifier = Modifier
          .fillMaxWidth()
          .clip(RoundedCornerShape(10.dp))
          .clickable { showFacilities = !showFacilities }
          .padding(vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Icon(Icons.Default.MedicalServices, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
          Spacer(modifier = Modifier.width(8.dp))
          Text(
            text = if (facility.services.isEmpty()) "Facilities" else "Facilities (${facility.services.size})",
            fontFamily = ModernDisplayFontFamily,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface
          )
        }
        Icon(
          imageVector = if (showFacilities) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
          contentDescription = if (showFacilities) "Hide facilities" else "Show facilities",
          tint = MaterialTheme.colorScheme.onSurfaceVariant
        )
      }

      AnimatedVisibility(
        visible = showFacilities,
        enter = expandVertically(animationSpec = tween(240, easing = FastOutSlowInEasing)) + fadeIn(animationSpec = tween(180)),
        exit = shrinkVertically(animationSpec = tween(180)) + fadeOut(animationSpec = tween(120))
      ) {
        if (facility.services.isEmpty()) {
          Text(
            text = "No facility services are listed.",
            modifier = Modifier.padding(bottom = 12.dp),
            fontFamily = ModernDisplayFontFamily,
            fontSize = 12.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
          )
        } else {
          FlowRow(
            modifier = Modifier.padding(bottom = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
          ) {
            facility.services.forEach { service ->
              Surface(
                color = MaterialTheme.colorScheme.surfaceVariant,
                shape = RoundedCornerShape(8.dp)
              ) {
                Text(
                  text = service,
                  modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp),
                  fontFamily = ModernDisplayFontFamily,
                  fontSize = 11.sp,
                  color = MaterialTheme.colorScheme.onSurface
                )
              }
            }
          }
        }
        if (facility.directoryNotes.isNotBlank()) {
          Text(
            text = "Source note: ${facility.directoryNotes}",
            modifier = Modifier.padding(bottom = 12.dp),
            fontFamily = ModernDisplayFontFamily,
            fontSize = 10.5.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
          )
        }
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
      ) {
        Button(
          enabled = hasValidMapPin,
          onClick = {
            val mapUri = Uri.parse("https://www.google.com/maps/dir/?api=1&destination=" + facility.latitude + "," + facility.longitude)
            val mapIntent = Intent(Intent.ACTION_VIEW, mapUri)
            try {
              context.startActivity(mapIntent)
            } catch (_: Exception) {
              val geoUri = Uri.parse("geo:" + facility.latitude + "," + facility.longitude + "?q=" + facility.latitude + "," + facility.longitude + "(" + Uri.encode(facility.name) + ")")
              context.startActivity(Intent(Intent.ACTION_VIEW, geoUri))
            }
          },
          modifier = Modifier.weight(1.15f).height(48.dp),
          shape = RoundedCornerShape(12.dp),
          contentPadding = PaddingValues(horizontal = 8.dp),
          colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
        ) {
          Icon(Icons.Default.NearMe, contentDescription = null, modifier = Modifier.size(16.dp))
          Spacer(modifier = Modifier.width(4.dp))
          Text(
            text = if (hasValidMapPin) "Directions" else "No map pin",
            fontFamily = ModernDisplayFontFamily,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
          )
        }

        OutlinedButton(
          enabled = facility.phoneNumber.isNotBlank(),
          onClick = {
            context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:" + facility.phoneNumber)))
          },
          modifier = Modifier.weight(1f).height(48.dp),
          shape = RoundedCornerShape(12.dp),
          contentPadding = PaddingValues(horizontal = 8.dp),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
          colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.onSurface)
        ) {
          Icon(Icons.Default.Call, contentDescription = null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.primary)
          Spacer(modifier = Modifier.width(4.dp))
          Text("Call Desk", fontFamily = ModernDisplayFontFamily, fontSize = 11.sp, fontWeight = FontWeight.Bold, maxLines = 1)
        }

        Surface(
          onClick = {
            context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:" + facility.ambulanceNumber)))
          },
          shape = RoundedCornerShape(12.dp),
          color = LocalHealthColors.current.danger.copy(alpha = 0.12f),
          border = BorderStroke(1.dp, LocalHealthColors.current.danger.copy(alpha = 0.35f)),
          modifier = Modifier.height(48.dp)
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 10.dp),
            verticalAlignment = Alignment.CenterVertically
          ) {
            Icon(Icons.Default.Emergency, contentDescription = null, modifier = Modifier.size(16.dp), tint = LocalHealthColors.current.danger)
            Spacer(modifier = Modifier.width(4.dp))
            Text("108", fontFamily = ModernDisplayFontFamily, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = LocalHealthColors.current.danger)
          }
        }
      }
    }
  }
}

private fun isGpsProviderEnabled(context: Context): Boolean {
  val locationManager = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager ?: return false
  return runCatching { locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER) }.getOrDefault(false)
}
