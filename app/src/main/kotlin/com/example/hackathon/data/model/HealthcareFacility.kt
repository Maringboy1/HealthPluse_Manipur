package com.example.hackathon.data.model

import kotlinx.serialization.Serializable

enum class FacilityOpenStatus {
  OPEN_24_7,
  OPEN_NOW,
  CLOSED_NOW,
  REPORTED,
  UNVERIFIED
}

data class FacilityOperatingInfo(
  val status: FacilityOpenStatus,
  val label: String,
  val detail: String,
  val isOpen: Boolean
)

@Serializable
data class HealthcareFacility(
  val id: String,
  val name: String,
  val type: String,
  val district: String,
  val address: String,
  val latitude: Double,
  val longitude: Double,
  val phone: String = "",
  val phoneNumber: String = phone,
  val emergency24x7: Boolean = false,
  val is24x7: Boolean = emergency24x7,
  val openingHours: String = "09:00 AM - 04:30 PM",
  val services: List<String> = emptyList(),
  val bedCount: Int = 0,
  val bedCapacity: Int = bedCount,
  val source: String = "",
  val lastVerified: String = "",
  val verified: Boolean = false,
  val distanceKm: String = "",
  val ambulanceNumber: String = "108",
  val ashaWorker: String = "",
  val ashaPhone: String = "",
  val ownership: String = "",
  val facilityType: String = type,
  val state: String = "Manipur",
  val pincode: String = "",
  val coordinateStatus: String = "not_verified",
  val coordinateSourceId: String = "",
  val coordinatePrecision: String = "",
  val hasUsableMapPin: Boolean = false,
  val specialties: List<String> = emptyList(),
  val knownServices: List<String> = emptyList(),
  val abPmjayListed: Boolean? = null,
  val sourceIds: List<String> = emptyList(),
  val directoryNotes: String = "",
  val aliases: List<String> = emptyList(),
  val email: String = "",
  val emergencyServiceListed: Boolean = false
) {
  fun getOperatingInfo(): FacilityOperatingInfo {
    if (!verified) {
      return FacilityOperatingInfo(
        status = FacilityOpenStatus.UNVERIFIED,
        label = "HOURS UNVERIFIED",
        detail = "Confirm operating hours with the facility.",
        isOpen = false
      )
    }

    if (emergency24x7 || is24x7) {
      return FacilityOperatingInfo(
        status = FacilityOpenStatus.OPEN_24_7,
        label = "OPEN 24/7",
        detail = "Emergency, Inpatient & Casualty 24 Hours",
        isOpen = true
      )
    }

    // Hours are self-reported and may be stale. Never infer OPEN/CLOSED from a
    // hard-coded schedule; show the reported hours and tell the caller to confirm.
    return FacilityOperatingInfo(
      status = FacilityOpenStatus.REPORTED,
      label = "REPORTED HOURS",
      detail = "$openingHours — call to confirm (Emergency: Call 108)",
      isOpen = false
    )
  }
}

object FacilityLocationValidation {
  private const val MIN_MANIPUR_LATITUDE = 23.5
  private const val MAX_MANIPUR_LATITUDE = 25.9
  private const val MIN_MANIPUR_LONGITUDE = 92.7
  private const val MAX_MANIPUR_LONGITUDE = 95.1
  private const val MAX_GPS_ACCURACY_METERS = 1_000f
  private const val MAX_GPS_AGE_MILLIS = 15 * 60 * 1000L

  fun isPlausibleFacilityCoordinates(latitude: Double, longitude: Double): Boolean =
    latitude.isFinite() && longitude.isFinite() &&
      latitude in MIN_MANIPUR_LATITUDE..MAX_MANIPUR_LATITUDE &&
      longitude in MIN_MANIPUR_LONGITUDE..MAX_MANIPUR_LONGITUDE

  fun hasUsablePatientGpsFix(
    latitude: Double,
    longitude: Double,
    accuracyMeters: Float,
    timestamp: Long,
    provider: String,
    isRealGpsFix: Boolean,
    gpsEnabled: Boolean,
    nowMillis: Long = System.currentTimeMillis()
  ): Boolean {
    val providerIsGpsBased = provider.equals("gps", ignoreCase = true) ||
      provider.equals("fused", ignoreCase = true)
    val ageMillis = nowMillis - timestamp
    return gpsEnabled && isRealGpsFix && providerIsGpsBased &&
      latitude.isFinite() && longitude.isFinite() &&
      latitude in -90.0..90.0 && longitude in -180.0..180.0 &&
      (latitude != 0.0 || longitude != 0.0) &&
      accuracyMeters.isFinite() && accuracyMeters in 1f..MAX_GPS_ACCURACY_METERS &&
      timestamp > 0L && ageMillis in 0L..MAX_GPS_AGE_MILLIS
  }
}
