package com.example.hackathon

import com.example.hackathon.data.model.FacilityLocationValidation
import com.example.hackathon.data.model.HealthcareFacility
import com.example.hackathon.data.model.ManipurDistrict
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class FacilitiesFilterTest {

  @Test
  fun testManipurDistricts_hasSixteenOfficialDistricts() {
    val districts = ManipurDistrict.entries
    assertEquals("Manipur must have exactly 16 official districts", 16, districts.size)

    val districtNames = districts.map { it.displayName }.toSet()
    val expected = setOf(
      "Bishnupur", "Chandel", "Churachandpur", "Imphal East",
      "Imphal West", "Jiribam", "Kakching", "Kamjong",
      "Kangpokpi", "Noney", "Pherzawl", "Senapati",
      "Tamenglong", "Tengnoupal", "Thoubal", "Ukhrul"
    )
    assertEquals(expected, districtNames)
  }

  @Test
  fun testDistrictHeadquartersHaveSixDigitPinCodeDefaults() {
    ManipurDistrict.entries.forEach { district ->
      assertTrue(
        "${district.displayName} should have a six-digit default PIN code",
        district.headquartersPinCode.matches(Regex("\\d{6}"))
      )
    }
    assertEquals("795005", ManipurDistrict.IMPHAL_EAST.headquartersPinCode)
    assertEquals("795004", ManipurDistrict.IMPHAL_WEST.headquartersPinCode)
  }

  @Test
  fun testHaversineDistance_calculatesCorrectDistance() {
    // Imphal West center (24.8170, 93.9368) to Bishnupur center (24.6323, 93.7645)
    val distance = ManipurDistrict.distanceBetweenKm(24.8170, 93.9368, 24.6323, 93.7645)
    assertTrue("Distance between Imphal West and Bishnupur should be roughly 25-30 km", distance in 24.0..32.0)
  }

  @Test
  fun testFindNearestDistrict_locatesCorrectDistrict() {
    // Coordinate near Ukhrul headquarters (25.1167, 94.3667)
    val nearest = ManipurDistrict.findNearestDistrict(25.1150, 94.3650)
    assertEquals("Should detect Ukhrul as nearest district", ManipurDistrict.UKHRUL, nearest)

    // Coordinate near Churachandpur (24.3333, 93.6833)
    val ccpur = ManipurDistrict.findNearestDistrict(24.3300, 93.6800)
    assertEquals("Should detect Churachandpur as nearest district", ManipurDistrict.CHURACHANDPUR, ccpur)
  }

  @Test
  fun testOperatingInfo_handles24x7EmergencyAccurately() {
    val facility24x7 = HealthcareFacility(
      id = "test-fac-1",
      name = "JNIMS Hospital",
      type = "Medical College / Tertiary",
      district = "Imphal East",
      address = "Porompat",
      phone = "0385-2440000",
      latitude = 24.8167,
      longitude = 93.9500,
      emergency24x7 = true,
      openingHours = "24/7",
      is24x7 = true,
      verified = true,
      services = listOf("Trauma", "ICU", "Blood Bank")
    )

    val opInfo = facility24x7.getOperatingInfo()
    assertTrue("24/7 facility must be reported as open", opInfo.isOpen)
    assertTrue("24/7 facility must have 24/7 in label", opInfo.label.contains("24/7") || opInfo.label.contains("OPEN"))
  }

  @Test
  fun facilityDistanceRequiresPlausibleManipurCoordinates() {
    assertTrue(FacilityLocationValidation.isPlausibleFacilityCoordinates(24.8167, 93.9500))
    assertFalse(FacilityLocationValidation.isPlausibleFacilityCoordinates(0.0, 0.0))
    assertFalse(FacilityLocationValidation.isPlausibleFacilityCoordinates(24.8, 100.0))
    assertFalse(FacilityLocationValidation.isPlausibleFacilityCoordinates(Double.NaN, 93.9))
  }

  @Test
  fun nearbyDistanceRequiresFreshAccurateGpsAndEnabledLocation() {
    val now = 1_700_000_000_000L
    assertTrue(
      FacilityLocationValidation.hasUsablePatientGpsFix(
        latitude = 24.8167,
        longitude = 93.9500,
        accuracyMeters = 250f,
        timestamp = now - 60_000L,
        provider = "gps",
        isRealGpsFix = true,
        gpsEnabled = true,
        nowMillis = now
      )
    )
    assertFalse(
      FacilityLocationValidation.hasUsablePatientGpsFix(
        latitude = 24.8167,
        longitude = 93.9500,
        accuracyMeters = 250f,
        timestamp = now - 60_000L,
        provider = "gps",
        isRealGpsFix = true,
        gpsEnabled = false,
        nowMillis = now
      )
    )
    assertFalse(
      FacilityLocationValidation.hasUsablePatientGpsFix(
        latitude = 24.8167,
        longitude = 93.9500,
        accuracyMeters = 1_500f,
        timestamp = now - 60_000L,
        provider = "gps",
        isRealGpsFix = true,
        gpsEnabled = true,
        nowMillis = now
      )
    )
    assertFalse(
      FacilityLocationValidation.hasUsablePatientGpsFix(
        latitude = 24.8167,
        longitude = 93.9500,
        accuracyMeters = 250f,
        timestamp = now - 20 * 60_000L,
        provider = "gps",
        isRealGpsFix = true,
        gpsEnabled = true,
        nowMillis = now
      )
    )
  }
}
