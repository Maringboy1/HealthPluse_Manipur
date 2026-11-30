package com.example.hackathon.data.emergency

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.location.Geocoder
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Build
import android.os.Bundle
import android.os.IBinder
import android.os.Looper
import androidx.core.app.NotificationCompat
import com.example.hackathon.MainActivity
import com.example.hackathon.R
import com.example.hackathon.data.model.ManipurDistrict
import com.example.hackathon.data.permission.PermissionManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

data class LiveEmergencyLocation(
  val latitude: Double = 0.0,
  val longitude: Double = 0.0,
  val accuracyMeters: Float = 0f,
  val timestamp: Long = 0L,
  val isTrackingActive: Boolean = false,
  val isResolved: Boolean = false,
  val isRealGpsFix: Boolean = false,
  val provider: String = "",
  val resolvedAddress: String = "",
  val manualAddressFallback: String = ""
)

object LiveLocationManager {
  private val _liveLocation = MutableStateFlow(LiveEmergencyLocation())
  val liveLocation: StateFlow<LiveEmergencyLocation> = _liveLocation.asStateFlow()

  var isOptedIn: Boolean = false
  private var activeLocationListener: LocationListener? = null

  fun startTracking(context: Context) {
    _liveLocation.value = _liveLocation.value.copy(
      isTrackingActive = true,
      isResolved = false
    )
    requestExactLocation(context)
    val intent = Intent(context, LiveLocationForegroundService::class.java).apply {
      action = LiveLocationForegroundService.ACTION_START
    }
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
      context.startForegroundService(intent)
    } else {
      context.startService(intent)
    }
  }

  fun stopTracking(context: Context) {
    _liveLocation.value = _liveLocation.value.copy(isTrackingActive = false)
    val intent = Intent(context, LiveLocationForegroundService::class.java).apply {
      action = LiveLocationForegroundService.ACTION_STOP
    }
    context.startService(intent)
  }

  fun markResolved(context: Context) {
    _liveLocation.value = _liveLocation.value.copy(isTrackingActive = false, isResolved = true)
    stopTracking(context)
  }

  fun updateCoordinates(lat: Double, lng: Double, acc: Float) {
    _liveLocation.value = _liveLocation.value.copy(
      latitude = lat,
      longitude = lng,
      accuracyMeters = acc,
      timestamp = System.currentTimeMillis(),
      isRealGpsFix = true
    )
  }

  fun setManualAddress(address: String) {
    _liveLocation.value = _liveLocation.value.copy(manualAddressFallback = address)
  }

  /**
   * Directly queries the hardware GPS sensor and binds exact real-time coordinates.
   */
  fun requestExactLocation(context: Context) {
    try {
      if (!PermissionManager.hasLocationPermission(context)) return
      val lm = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager ?: return

      // 1. Immediately read best cached fix across all available providers
      val providers = mutableListOf(
        LocationManager.GPS_PROVIDER,
        LocationManager.NETWORK_PROVIDER,
        LocationManager.PASSIVE_PROVIDER
      )
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        providers.add(0, LocationManager.FUSED_PROVIDER)
      }
      var bestLoc: Location? = null
      for (p in providers) {
        try {
          if (lm.isProviderEnabled(p)) {
            val loc = lm.getLastKnownLocation(p)
            if (loc != null) {
              if (bestLoc == null || loc.accuracy < bestLoc.accuracy) {
                bestLoc = loc
              }
            }
          }
        } catch (_: SecurityException) {}
      }

      bestLoc?.let {
        applyNewLocation(context, it, isRealFix = true)
      }

      // 2. Register live hardware listener for continuous exact GPS coordinates
      if (activeLocationListener == null) {
        activeLocationListener = object : LocationListener {
          override fun onLocationChanged(location: Location) {
            applyNewLocation(context, location, isRealFix = true)
          }
          override fun onProviderEnabled(provider: String) {}
          override fun onProviderDisabled(provider: String) {}
          @Deprecated("Deprecated in Java")
          override fun onStatusChanged(provider: String?, status: Int, extras: Bundle?) {}
        }
      }

      val updateProviders = mutableListOf(LocationManager.GPS_PROVIDER, LocationManager.NETWORK_PROVIDER)
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && lm.isProviderEnabled(LocationManager.FUSED_PROVIDER)) {
        updateProviders.add(0, LocationManager.FUSED_PROVIDER)
      }

      for (p in updateProviders) {
        try {
          if (lm.isProviderEnabled(p)) {
            lm.requestLocationUpdates(
              p,
              1000L,
              0.5f,
              activeLocationListener!!,
              Looper.getMainLooper()
            )
          }
        } catch (_: SecurityException) {}
      }
    } catch (_: Exception) {}
  }

  fun initAutoLocation(context: Context) {
    requestExactLocation(context)
  }

  fun applyNewLocation(context: Context, location: Location, isRealFix: Boolean) {
    val lat = location.latitude
    val lng = location.longitude
    val acc = location.accuracy

    var addressText = ""
    try {
      if (Geocoder.isPresent()) {
        val geocoder = Geocoder(context, java.util.Locale.getDefault())
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
          geocoder.getFromLocation(lat, lng, 1) { addrs ->
            val first = addrs.firstOrNull()
            if (first != null) {
              val locality = first.subLocality ?: first.locality ?: first.subAdminArea ?: ""
              val district = first.adminArea ?: "Manipur"
              val resolved = if (locality.isNotBlank()) "$locality, $district" else district
              _liveLocation.value = _liveLocation.value.copy(resolvedAddress = resolved)
              EmergencyManager.updateCoordinates(lat, lng, acc, resolved)
            }
          }
        } else {
          @Suppress("DEPRECATION")
          val addrs = geocoder.getFromLocation(lat, lng, 1)
          val first = addrs?.firstOrNull()
          if (first != null) {
            val locality = first.subLocality ?: first.locality ?: first.subAdminArea ?: ""
            val district = first.adminArea ?: "Manipur"
            addressText = if (locality.isNotBlank()) "$locality, $district" else district
          }
        }
      }
    } catch (_: Exception) {}

    if (addressText.isBlank()) {
      val nearestDistrict = ManipurDistrict.findNearestDistrict(lat, lng)
      addressText = "${nearestDistrict.displayName}, Manipur"
    }

    _liveLocation.value = _liveLocation.value.copy(
      latitude = lat,
      longitude = lng,
      accuracyMeters = acc,
      timestamp = location.time,
      isRealGpsFix = isRealFix,
      provider = location.provider ?: "GPS",
      resolvedAddress = addressText
    )

    EmergencyManager.updateCoordinates(lat, lng, acc, addressText)
  }

  fun getDistanceTo(targetLat: Double, targetLng: Double): Double {
    val current = _liveLocation.value
    val r = 6371.0 // Earth radius in km
    val dLat = Math.toRadians(targetLat - current.latitude)
    val dLon = Math.toRadians(targetLng - current.longitude)
    val a = Math.sin(dLat / 2) * Math.sin(dLat / 2) +
      Math.cos(Math.toRadians(current.latitude)) * Math.cos(Math.toRadians(targetLat)) *
      Math.sin(dLon / 2) * Math.sin(dLon / 2)
    val c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a))
    return r * c
  }

  fun getFormattedDistanceTo(targetLat: Double, targetLng: Double): String {
    val dist = getDistanceTo(targetLat, targetLng)
    return if (dist < 1.0) {
      "${(dist * 1000).toInt()} m"
    } else {
      String.format(java.util.Locale.US, "%.1f km", dist)
    }
  }
}

class LiveLocationForegroundService : Service() {

  private val serviceScope = CoroutineScope(Dispatchers.IO + Job())
  private var locationLoopJob: Job? = null
  private var serviceLocationListener: LocationListener? = null

  companion object {
    const val ACTION_START = "ACTION_START_LOCATION"
    const val ACTION_STOP = "ACTION_STOP_LOCATION"
    private const val NOTIFICATION_ID = 9110
    private const val CHANNEL_ID = "emergency_location_channel"
  }

  override fun onCreate() {
    super.onCreate()
    createNotificationChannel()
  }

  override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
    when (intent?.action) {
      ACTION_START -> {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
          startForeground(
            NOTIFICATION_ID,
            buildNotification(),
            android.content.pm.ServiceInfo.FOREGROUND_SERVICE_TYPE_LOCATION
          )
        } else {
          startForeground(NOTIFICATION_ID, buildNotification())
        }
        startLocationUpdates()
      }
      ACTION_STOP -> {
        stopLocationUpdates()
        stopForeground(STOP_FOREGROUND_REMOVE)
        stopSelf()
      }
    }
    return START_STICKY
  }

  private fun startLocationUpdates() {
    locationLoopJob?.cancel()

    // Real hardware GPS listener on the foreground service
    try {
      val lm = getSystemService(Context.LOCATION_SERVICE) as? LocationManager
      if (lm != null && PermissionManager.hasLocationPermission(this)) {
        serviceLocationListener = object : LocationListener {
          override fun onLocationChanged(location: Location) {
            LiveLocationManager.applyNewLocation(
              this@LiveLocationForegroundService,
              location,
              isRealFix = true
            )
          }
          override fun onProviderEnabled(provider: String) {}
          override fun onProviderDisabled(provider: String) {}
          @Deprecated("Deprecated in Java")
          override fun onStatusChanged(provider: String?, status: Int, extras: Bundle?) {}
        }

        val serviceProviders = mutableListOf(LocationManager.GPS_PROVIDER, LocationManager.NETWORK_PROVIDER)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && lm.isProviderEnabled(LocationManager.FUSED_PROVIDER)) {
          serviceProviders.add(0, LocationManager.FUSED_PROVIDER)
        }

        for (p in serviceProviders) {
          try {
            if (lm.isProviderEnabled(p)) {
              lm.requestLocationUpdates(
                p,
                1500L,
                0.5f,
                serviceLocationListener!!,
                Looper.getMainLooper()
              )
            }
          } catch (_: SecurityException) {}
        }
      }
    } catch (_: Exception) {}

    // Fallback sync loop to periodically refresh location state
    locationLoopJob = serviceScope.launch {
      while (isActive) {
        LiveLocationManager.requestExactLocation(this@LiveLocationForegroundService)
        delay(6000)
      }
    }
  }

  private fun stopLocationUpdates() {
    locationLoopJob?.cancel()
    locationLoopJob = null
    try {
      val lm = getSystemService(Context.LOCATION_SERVICE) as? LocationManager
      serviceLocationListener?.let { lm?.removeUpdates(it) }
      serviceLocationListener = null
    } catch (_: Exception) {}
  }

  private fun createNotificationChannel() {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
      val channel = NotificationChannel(
        CHANNEL_ID,
        "Emergency Location Tracking",
        NotificationManager.IMPORTANCE_HIGH
      ).apply {
        description = "Live emergency location dispatch for 108 Ambulance and village ASHA responder"
      }
      val manager = getSystemService(NotificationManager::class.java)
      manager?.createNotificationChannel(channel)
    }
  }

  private fun buildNotification(): Notification {
    val openIntent = Intent(this, MainActivity::class.java)
    val pendingIntent = PendingIntent.getActivity(
      this, 0, openIntent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
    )

    return NotificationCompat.Builder(this, CHANNEL_ID)
      .setContentTitle("HealthPulse Emergency: Live GPS Active")
      .setContentText("Location tracking active. Emergency services are not contacted automatically.")
      .setSmallIcon(R.mipmap.ic_launcher)
      .setPriority(NotificationCompat.PRIORITY_HIGH)
      .setOngoing(true)
      .setContentIntent(pendingIntent)
      .build()
  }

  override fun onDestroy() {
    stopLocationUpdates()
    super.onDestroy()
  }

  override fun onBind(intent: Intent?): IBinder? = null
}
