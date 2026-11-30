package com.example.hackathon

import com.example.hackathon.data.model.HealthcareFacility
import com.example.hackathon.data.repository.FacilitySuggestionEngine
import com.example.hackathon.data.repository.FacilitySuggestionInput
import com.example.hackathon.data.repository.FacilitySuggestionNeed
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class FacilitySuggestionEngineTest {

  @Test
  fun emergencyListedFacilityIsPreferredOverCloserNonEmergencyMatch() {
    val emergencyHospital = facility(
      id = "emergency",
      name = "District Hospital",
      latitude = 24.95,
      longitude = 94.05,
      coordinateStatus = "source_published",
      hasUsableMapPin = true,
      emergency24x7 = true,
      emergencyServiceListed = true,
      services = listOf("Fever clinic")
    )
    val closerClinic = facility(
      id = "clinic",
      name = "Nearby Clinic",
      latitude = 24.818,
      longitude = 93.940,
      coordinateStatus = "source_published",
      hasUsableMapPin = true,
      services = listOf("Fever clinic")
    )

    val results = FacilitySuggestionEngine.suggest(
      listOf(closerClinic, emergencyHospital),
      FacilitySuggestionInput(
        emergency = true,
        needs = setOf(FacilitySuggestionNeed.FEVER),
        userLatitude = 24.817,
        userLongitude = 93.936
      )
    )

    assertEquals(2, results.size)
    assertEquals("emergency", results.first().facility.id)
    assertTrue(results.first().reason.startsWith("Rule: emergency service"))
    assertTrue(results.first().score > results[1].score)
    assertTrue(results.first().distanceKm!! > results[1].distanceKm!!)
  }

  @Test
  fun notVerifiedCoordinatesAreNeverDistanceRanked() {
    val addressOnly = facility(
      id = "address-only",
      name = "Address Only Centre",
      // A stale number must not turn an unverified record into a distance-ranked one.
      latitude = 24.99,
      longitude = 94.10,
      coordinateStatus = "not_verified",
      hasUsableMapPin = true,
      services = listOf("Blood pressure clinic")
    )
    val publishedPin = facility(
      id = "published",
      name = "Published Pin Hospital",
      latitude = 24.00,
      longitude = 93.00,
      coordinateStatus = "source_published",
      hasUsableMapPin = true,
      services = listOf("Blood pressure clinic")
    )

    val results = FacilitySuggestionEngine.suggest(
      listOf(addressOnly, publishedPin),
      FacilitySuggestionInput(
        needs = setOf(FacilitySuggestionNeed.BLOOD_PRESSURE),
        userLatitude = 24.98,
        userLongitude = 94.09,
        limit = 5
      )
    )

    val addressSuggestion = results.first { it.facility.id == "address-only" }
    val publishedSuggestion = results.first { it.facility.id == "published" }
    assertNull(addressSuggestion.distanceKm)
    assertTrue(addressSuggestion.addressOnly)
    assertTrue(addressSuggestion.reason.contains("Address only"))
    assertNotNull(publishedSuggestion.distanceKm)
    assertTrue(results.indexOf(publishedSuggestion) < results.indexOf(addressSuggestion))
  }

  @Test
  fun engineNeverFabricatesCoordinatesForUnpinnedRecords() {
    val unpinned = facility(
      id = "unpinned",
      name = "Unpinned Maternity Centre",
      latitude = Double.NaN,
      longitude = Double.NaN,
      coordinateStatus = "not_verified",
      hasUsableMapPin = false,
      services = listOf("Antenatal check-up")
    )

    val results = FacilitySuggestionEngine.suggest(
      listOf(unpinned),
      FacilitySuggestionInput(
        needs = setOf(FacilitySuggestionNeed.MATERNAL),
        userLatitude = 24.817,
        userLongitude = 93.936
      )
    )

    assertEquals(1, results.size)
    assertTrue("Missing coordinates must stay missing", results.first().facility.latitude.isNaN())
    assertTrue("Missing coordinates must stay missing", results.first().facility.longitude.isNaN())
    assertNull(results.first().distanceKm)
    assertTrue(results.first().reason.contains("no distance shown"))
    assertFalse(results.first().reason.contains("Published map pin"))
  }

  @Test
  fun unrelatedFacilitiesAreNotSuggested() {
    val pharmacy = facility(id = "pharmacy", name = "Pharmacy", services = listOf("Medicines"))
    val results = FacilitySuggestionEngine.suggest(
      listOf(pharmacy),
      FacilitySuggestionInput(needs = setOf(FacilitySuggestionNeed.FEVER))
    )
    assertTrue(results.isEmpty())
  }

  private fun facility(
    id: String,
    name: String,
    latitude: Double = Double.NaN,
    longitude: Double = Double.NaN,
    coordinateStatus: String = "not_verified",
    hasUsableMapPin: Boolean = false,
    emergency24x7: Boolean = false,
    emergencyServiceListed: Boolean = false,
    services: List<String> = emptyList()
  ) = HealthcareFacility(
    id = id,
    name = name,
    type = "Clinic",
    district = "Imphal West",
    address = "Test address",
    latitude = latitude,
    longitude = longitude,
    coordinateStatus = coordinateStatus,
    hasUsableMapPin = hasUsableMapPin,
    emergency24x7 = emergency24x7,
    is24x7 = emergency24x7,
    emergencyServiceListed = emergencyServiceListed,
    services = services
  )
}
