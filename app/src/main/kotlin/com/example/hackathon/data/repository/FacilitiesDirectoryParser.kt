package com.example.hackathon.data.repository

import com.example.hackathon.data.model.FacilityLocationValidation
import com.example.hackathon.data.model.HealthcareFacility
import org.json.JSONArray
import org.json.JSONObject

/**
 * Parses both the new Manipur facility directory schema and the older flat asset schema.
 *
 * The new directory deliberately leaves most coordinates unverified. Those records are kept so
 * patients can still see the address and contact details, but they are never given a map pin.
 */
object FacilitiesDirectoryParser {

  fun parse(jsonText: String): List<HealthcareFacility> {
    val trimmed = jsonText.trim()
    return when {
      trimmed.startsWith("{") -> parseDirectoryObject(JSONObject(trimmed))
      trimmed.startsWith("[") -> parseLegacyArray(JSONArray(trimmed))
      else -> emptyList()
    }
  }

  private fun parseDirectoryObject(root: JSONObject): List<HealthcareFacility> {
    val generatedOn = root.optString("generated_on", "")
    val facilitiesArray = root.optJSONArray("facilities") ?: return emptyList()
    val result = mutableListOf<HealthcareFacility>()

    for (index in 0 until facilitiesArray.length()) {
      val obj = facilitiesArray.optJSONObject(index) ?: continue
      val location = obj.optJSONObject("location")
      val contact = obj.optJSONObject("contact")
      val schemeListing = obj.optJSONObject("scheme_listing")

      val rawType = obj.optString("facility_type", "")
      val aliases = obj.stringList("aliases")
      val knownServices = obj.stringList("known_services")
      val specialties = obj.stringList("specialties")
      val services = (knownServices + specialties).distinct()
      val sourceIds = obj.stringList("source_ids")

      val coordinateStatus = location?.optString("coordinate_status", "not_verified")
        ?: "not_verified"
      val rawLatitude = location?.doubleOrNan("latitude") ?: Double.NaN
      val rawLongitude = location?.doubleOrNan("longitude") ?: Double.NaN
      // source_published coordinates are usable as a starting point, but they are not field-verified.
      val hasUsablePin = coordinateStatus.equals("source_published", ignoreCase = true) &&
        FacilityLocationValidation.isPlausibleFacilityCoordinates(rawLatitude, rawLongitude)
      val latitude = if (hasUsablePin) rawLatitude else Double.NaN
      val longitude = if (hasUsablePin) rawLongitude else Double.NaN

      val emergencyServiceListed = knownServices.any { service ->
        service.contains("emergency", ignoreCase = true) ||
          service.contains("trauma care", ignoreCase = true)
      }
      val emergency24x7 = knownServices.any { service ->
        service.contains("emergency", ignoreCase = true) &&
          (service.contains("24", ignoreCase = true) ||
            service.contains("round the clock", ignoreCase = true))
      }

      result.add(
        HealthcareFacility(
          id = obj.optString("id", ""),
          name = obj.optString("name", ""),
          type = displayFacilityType(rawType),
          facilityType = rawType,
          district = obj.optString("district", ""),
          state = obj.optString("state", "Manipur"),
          address = obj.optString("address", ""),
          pincode = obj.optString("pincode", ""),
          latitude = latitude,
          longitude = longitude,
          phone = contact?.optString("phone", "") ?: "",
          phoneNumber = contact?.optString("phone", "") ?: "",
          email = contact?.optString("email", "") ?: "",
          emergency24x7 = emergency24x7,
          is24x7 = emergency24x7,
          openingHours = "Hours not verified",
          services = services,
          bedCount = obj.intOrNull("bed_capacity") ?: 0,
          bedCapacity = obj.intOrNull("bed_capacity") ?: 0,
          source = sourceIds.joinToString(", ").ifBlank {
            "Manipur Hospital and Health Facility Directory"
          },
          lastVerified = generatedOn,
          verified = false,
          ownership = obj.optString("ownership", ""),
          coordinateStatus = coordinateStatus,
          coordinateSourceId = location?.optString("coordinate_source_id", "") ?: "",
          coordinatePrecision = location?.optString("coordinate_precision", "") ?: "",
          hasUsableMapPin = hasUsablePin,
          specialties = specialties,
          knownServices = knownServices,
          abPmjayListed = schemeListing?.boolOrNull("ab_pmjay_state_directory"),
          sourceIds = sourceIds,
          directoryNotes = obj.optString("notes", ""),
          aliases = aliases,
          emergencyServiceListed = emergencyServiceListed
        )
      )
    }

    return result
  }

  private fun parseLegacyArray(array: JSONArray): List<HealthcareFacility> {
    val result = mutableListOf<HealthcareFacility>()

    for (index in 0 until array.length()) {
      val obj = array.optJSONObject(index) ?: continue
      val rawType = obj.optString("type", "")
      val aliases = obj.stringList("aliases")
      val services = obj.stringList("services")
      val rawLatitude = obj.doubleOrNan("latitude")
      val rawLongitude = obj.doubleOrNan("longitude")
      val hasUsablePin = FacilityLocationValidation.isPlausibleFacilityCoordinates(
        rawLatitude,
        rawLongitude
      )
      val latitude = if (hasUsablePin) rawLatitude else Double.NaN
      val longitude = if (hasUsablePin) rawLongitude else Double.NaN
      val is24x7 = obj.boolOrNull("emergency24x7")
        ?: obj.boolOrNull("is24x7")
        ?: false
      val emergencyServiceListed = is24x7 || services.any { service ->
        service.contains("emergency", ignoreCase = true) ||
          service.contains("trauma", ignoreCase = true)
      }
      val bedCount = obj.intOrNull("bedCount")
        ?: obj.intOrNull("bedCapacity")
        ?: 0

      result.add(
        HealthcareFacility(
          id = obj.optString("id", ""),
          name = obj.optString("name", ""),
          type = displayFacilityType(rawType),
          facilityType = rawType,
          district = obj.optString("district", ""),
          state = obj.optString("state", "Manipur"),
          address = obj.optString("address", ""),
          latitude = latitude,
          longitude = longitude,
          phone = obj.optString("phone", ""),
          phoneNumber = obj.optString("phoneNumber", obj.optString("phone", "")),
          email = obj.optString("email", ""),
          emergency24x7 = is24x7,
          is24x7 = is24x7,
          openingHours = obj.optString("openingHours", "Hours not verified"),
          services = services,
          bedCount = bedCount,
          bedCapacity = bedCount,
          source = obj.optString("source", "Static directory; not independently verified"),
          verified = obj.optBoolean("verified", false),
          ownership = obj.optString("ownership", ""),
          coordinateStatus = if (hasUsablePin) "source_published" else "not_verified",
          hasUsableMapPin = hasUsablePin,
          knownServices = services,
          aliases = aliases,
          emergencyServiceListed = emergencyServiceListed
        )
      )
    }

    return result
  }

  fun displayFacilityType(rawType: String): String {
    if (rawType.isBlank()) return "Health facility"
    return when (rawType.lowercase()) {
      "hospital" -> "Hospital"
      "clinic" -> "Clinic"
      "nursing_home" -> "Nursing Home"
      "medical_centre" -> "Medical Centre"
      "diagnostic_centre" -> "Diagnostic Centre"
      "multispecialty_hospital" -> "Multispecialty Hospital"
      "specialty_hospital" -> "Specialty Hospital"
      "specialty_government_hospital" -> "Specialty Government Hospital"
      "government_medical_college_hospital" -> "Government Medical College"
      "medical_college" -> "Medical College"
      "district_hospital" -> "District Hospital"
      "sub_district_hospital" -> "Sub-District Hospital"
      "children_hospital" -> "Children's Hospital"
      "maternity_and_child_hospital" -> "Maternity and Child Hospital"
      "paediatric_clinic" -> "Paediatric Clinic"
      "rehabilitation_clinic" -> "Rehabilitation Clinic"
      "specialty_clinic" -> "Specialty Clinic"
      "healthcare_facility" -> "Healthcare Facility"
      "chc" -> "Community Health Centre"
      "phc" -> "Primary Health Centre"
      "uphc" -> "Urban Primary Health Centre"
      "aam" -> "Ayushman Arogya Mandir"
      else -> rawType
        .replace('_', ' ')
        .replace("-", " ")
        .trim()
        .split(Regex("\\s+"))
        .joinToString(" ") { word -> word.replaceFirstChar { it.uppercase() } }
    }
  }

  private fun JSONObject.stringList(key: String): List<String> {
    val array = optJSONArray(key) ?: return emptyList()
    return (0 until array.length()).mapNotNull { index ->
      val value = array.opt(index)
      if (value == null || value == JSONObject.NULL) null else value.toString().trim().takeIf(String::isNotBlank)
    }
  }

  private fun JSONObject.doubleOrNan(key: String): Double {
    val value = opt(key)
    if (value == null || value == JSONObject.NULL) return Double.NaN
    return runCatching { value.toString().toDouble() }.getOrDefault(Double.NaN)
  }

  private fun JSONObject.intOrNull(key: String): Int? {
    val value = opt(key)
    if (value == null || value == JSONObject.NULL) return null
    return runCatching { value.toString().toInt() }.getOrNull()
  }

  private fun JSONObject.boolOrNull(key: String): Boolean? = when (val value = opt(key)) {
    is Boolean -> value
    else -> null
  }
}
