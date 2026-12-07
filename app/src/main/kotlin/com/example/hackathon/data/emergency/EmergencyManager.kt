package com.example.hackathon.data.emergency

import android.content.Context
import android.content.Intent
import android.location.Location
import android.location.LocationManager
import android.net.Uri
import android.telephony.SmsManager
import com.example.hackathon.R
import com.example.hackathon.data.localization.LocaleManager
import com.google.firebase.functions.FirebaseFunctions
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow


data class SosDispatchState(
  val smsRequestSubmitted: Boolean = false,
  val gpsCoordinates: String = "Location not available",
  val googleMapsUrl: String = "",
  val smsSentTo: List<String> = emptyList(),
  val emergencyStatus: String = "Ready to send an emergency alert",
  val ashaNotificationMessage: String = ""
)

internal object EmergencySosValidation {
  private const val MAX_LOCATION_AGE_MILLIS = 5 * 60 * 1000L

  fun normalizeIndianPhone(raw: String?): String? {
    val digits = raw?.filter(Char::isDigit).orEmpty()
    val localNumber = when {
      digits.length == 10 -> digits
      digits.length == 11 && digits.startsWith('0') -> digits.drop(1)
      digits.length == 12 && digits.startsWith("91") -> digits.drop(2)
      else -> return null
    }
    if (!localNumber.matches(Regex("[6-9][0-9]{9}"))) return null
    return "+91$localNumber"
  }

  fun isRecentLocation(timestampMillis: Long, nowMillis: Long = System.currentTimeMillis()): Boolean =
    timestampMillis > 0L && timestampMillis <= nowMillis &&
      nowMillis - timestampMillis <= MAX_LOCATION_AGE_MILLIS
}

object EmergencyManager {

  private val _sosState = MutableStateFlow(SosDispatchState())
  val sosState: StateFlow<SosDispatchState> = _sosState.asStateFlow()

  fun updateCoordinates(lat: Double, lng: Double, acc: Float, addressText: String) {
    val mapsUrl = "https://maps.google.com/?q=$lat,$lng"
    val coordText = String.format(java.util.Locale.US, "%.5f N, %.5f E (±%.0fm • %s)", lat, lng, acc, addressText)
    _sosState.value = _sosState.value.copy(
      gpsCoordinates = coordText,
      googleMapsUrl = mapsUrl
    )
  }

  /** Retrieves exact real-time GPS coordinates from sensor hardware. */
  fun getCurrentLocation(context: Context): Location? {
    try {
      val lm = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
      val providers = mutableListOf(
        LocationManager.GPS_PROVIDER,
        LocationManager.NETWORK_PROVIDER
      )
      if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.S) {
        providers.add(0, LocationManager.FUSED_PROVIDER)
      }
      var best: Location? = null
      val nowMillis = System.currentTimeMillis()
      for (provider in providers) {
        try {
          if (lm?.isProviderEnabled(provider) == true) {
            val location = lm.getLastKnownLocation(provider)
            if (location != null && EmergencySosValidation.isRecentLocation(location.time, nowMillis)) {
              if (best == null || location.time > best.time ||
                (location.time == best.time && location.accuracy < best.accuracy)
              ) {
                best = location
              }
            }
          }
        } catch (_: SecurityException) {}
      }
      if (best != null) {
        LiveLocationManager.applyNewLocation(context, best, isRealFix = true)
        return best
      }
    } catch (_: Exception) {}

    val live = LiveLocationManager.liveLocation.value
    if (!live.isRealGpsFix || !EmergencySosValidation.isRecentLocation(live.timestamp)) return null
    return Location(live.provider).apply {
      latitude = live.latitude
      longitude = live.longitude
      accuracy = live.accuracyMeters
      time = live.timestamp
    }
  }

  /**
   * Sends an SMS to the configured emergency contact, asks the secure backend to notify
   * approved ASHA workers assigned to the patient's saved village, and returns a 108 dialer intent.
   * SMS and push submission are not proof of delivery; the user must place the 108 call.
   */
  fun triggerEmergencySos(
    context: Context,
    patientName: String = "",
    bloodGroup: String = "",
    allergies: String = "",
    symptomSummary: String = "",
    customContactNumber: String? = null,
    sendSms: Boolean = true
  ): Intent {
    val location = getCurrentLocation(context)
    val mapsUrl = location?.let { "https://maps.google.com/?q=${it.latitude},${it.longitude}" }
    val gpsCoordText = location?.let {
      String.format(java.util.Locale.US, "%.5f, %.5f (±%.0fm)", it.latitude, it.longitude, it.accuracy)
    } ?: "Location unavailable"

    val message = "HEALTHPULSE 108 SOS ALERT\n" +
      "Patient: ${patientName.ifBlank { "Name not provided" }}\n" +
      "Blood group: ${bloodGroup.ifBlank { "Not provided" }}\n" +
      "Allergies: ${allergies.ifBlank { "Not provided" }}\n" +
      "Location: ${mapsUrl ?: gpsCoordText}\n" +
      "Summary: ${symptomSummary.ifBlank { "Emergency assistance requested" }}\n" +
      "Please call 108 for ambulance assistance. This app does not dispatch an ambulance."

    val configuredContact = customContactNumber?.trim().orEmpty()
    val normalizedContact = EmergencySosValidation.normalizeIndianPhone(configuredContact)
    val targetNumbers = listOfNotNull(normalizedContact)

    val sentRecipients = mutableListOf<String>()
    var sendError: Exception? = null
    if (sendSms && targetNumbers.isNotEmpty()) try {
      val smsManager = SmsManager.getDefault()
      val parts = smsManager.divideMessage(message)
      for (number in targetNumbers) {
        smsManager.sendMultipartTextMessage(number, null, parts, null, null)
        sentRecipients.add(number)
      }
    } catch (error: Exception) {
      sendError = error
    }

    if (sentRecipients.isNotEmpty()) {
      LocaleManager.playAudioClip(context, R.raw.sos_sent)
    }

    _sosState.value = SosDispatchState(
      smsRequestSubmitted = sentRecipients.isNotEmpty(),
      gpsCoordinates = gpsCoordText,
      googleMapsUrl = mapsUrl.orEmpty(),
      smsSentTo = sentRecipients,
      emergencyStatus = when {
        sentRecipients.isNotEmpty() -> "SMS send request submitted. Delivery is not confirmed."
        !sendSms -> "SMS was not submitted. Call 108; grant SMS permission if you also want a contact alert."
        sendError != null -> "Could not submit the SMS: ${sendError.localizedMessage ?: "permission or network error"}. Call 108 directly."
        configuredContact.isNotBlank() && normalizedContact == null -> "Emergency contact phone is invalid. Update it or call 108 directly."
        else -> "No emergency contact is configured. Call 108 directly."
      },
      ashaNotificationMessage = "Sending an SOS notification to approved ASHA workers assigned to your saved village..."
    )
    sendVillageAshaAlert(context, location)

    return Intent(Intent.ACTION_DIAL).apply {
      data = Uri.parse("tel:108")
      flags = Intent.FLAG_ACTIVITY_NEW_TASK
    }
  }

  private fun sendVillageAshaAlert(context: Context, location: Location?) {
    val payload = buildMap<String, Any> {
      if (location != null) {
        put("latitude", location.latitude)
        put("longitude", location.longitude)
      }
    }

    runCatching { FirebaseFunctions.getInstance("asia-south1") }
      .onSuccess { functions ->
        functions.getHttpsCallable("dispatchVillageSos").call(payload)
          .addOnSuccessListener { result ->
            val response = result.getData() as? Map<*, *>
            val status = response?.get("status") as? String
            val acceptedDevices = (response?.get("acceptedDeviceCount") as? Number)?.toInt() ?: 0
            val message = when (status) {
              "sent" -> "SOS alert submitted to $acceptedDevices ASHA device(s). Phone delivery is not confirmed. Call 108 for ambulance assistance."
              "no_matching_asha" -> "No approved ASHA worker is assigned to your saved village. Call 108 directly."
              "no_enabled_device" -> "No ASHA phone is registered with notifications enabled. Call 108 directly."
              "delivery_failed" -> "The ASHA notification could not be delivered. Call 108 directly."
              else -> "The ASHA notification status could not be confirmed. Call 108 directly."
            }
            _sosState.value = _sosState.value.copy(ashaNotificationMessage = message)
          }
          .addOnFailureListener {
            _sosState.value = _sosState.value.copy(
              ashaNotificationMessage = "The ASHA notification could not be sent. Check your connection and call 108 directly."
            )
          }
      }
      .onFailure {
        _sosState.value = _sosState.value.copy(
          ashaNotificationMessage = "The ASHA notification service is unavailable. Call 108 directly."
        )
      }
  }

  fun resetSos() {
    _sosState.value = SosDispatchState()
  }
}
