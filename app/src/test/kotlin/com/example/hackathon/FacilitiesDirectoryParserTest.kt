package com.example.hackathon

import com.example.hackathon.data.repository.FacilitiesDirectoryParser
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class FacilitiesDirectoryParserTest {

  @Test
  fun parsesNewDirectory_withHonestCoordinateStates() {
    val json = """
      {
        "dataset_name": "Manipur Hospital and Health Facility Directory",
        "generated_on": "2026-11-28",
        "facilities": [
          {
            "id": "govt-1",
            "name": "District Hospital Test",
            "aliases": ["DH Test"],
            "ownership": "government",
            "facility_type": "district_hospital",
            "district": "Imphal West",
            "state": "Manipur",
            "country": "India",
            "address": "Porompat",
            "pincode": "795005",
            "location": {
              "latitude": 24.8167,
              "longitude": 93.95,
              "coordinate_status": "source_published",
              "coordinate_source_id": "nmhs_coordinate_study",
              "coordinate_precision": "facility"
            },
            "bed_capacity": 100,
            "specialties": ["secondary_care"],
            "known_services": ["emergency service"],
            "contact": { "phone": "0385-2440000", "email": "test@example.com" },
            "scheme_listing": { "ab_pmjay_state_directory": true },
            "source_ids": ["hfw_admin_2025_26"],
            "notes": "Confirm current status before travel."
          },
          {
            "id": "govt-2",
            "name": "PHC Test",
            "ownership": "government",
            "facility_type": "PHC",
            "district": "Bishnupur",
            "address": "Ningthoukhong",
            "pincode": null,
            "location": {
              "latitude": null,
              "longitude": null,
              "coordinate_status": "not_verified"
            },
            "bed_capacity": null,
            "specialties": [],
            "known_services": ["OPD"],
            "contact": { "phone": null, "email": null },
            "scheme_listing": { "ab_pmjay_state_directory": null },
            "source_ids": ["hfw_admin_2025_26"],
            "notes": ""
          },
          {
            "id": "bad-pin",
            "name": "Unverifiable Pin",
            "ownership": "private",
            "facility_type": "clinic",
            "district": "Churachandpur",
            "address": "Town",
            "location": {
              "latitude": 0.0,
              "longitude": 0.0,
              "coordinate_status": "source_published"
            },
            "specialties": [],
            "known_services": [],
            "contact": { "phone": null, "email": null },
            "scheme_listing": {},
            "source_ids": [],
            "notes": ""
          }
        ]
      }
    """.trimIndent()

    val facilities = FacilitiesDirectoryParser.parse(json)

    assertEquals(3, facilities.size)

    val hospital = facilities[0]
    assertEquals("District Hospital Test", hospital.name)
    assertEquals(listOf("DH Test"), hospital.aliases)
    assertEquals("District Hospital", hospital.type)
    assertEquals("district_hospital", hospital.facilityType)
    assertEquals("government", hospital.ownership)
    assertEquals("795005", hospital.pincode)
    assertEquals("0385-2440000", hospital.phoneNumber)
    assertEquals("test@example.com", hospital.email)
    assertEquals(100, hospital.bedCapacity)
    assertEquals(true, hospital.abPmjayListed)
    assertTrue(hospital.hasUsableMapPin)
    assertTrue(hospital.emergencyServiceListed)
    assertFalse(hospital.emergency24x7)
    assertTrue(hospital.services.contains("emergency service"))
    assertTrue(hospital.services.contains("secondary_care"))
    assertTrue(hospital.directoryNotes.contains("Confirm current status"))

    val phc = facilities[1]
    assertEquals("Primary Health Centre", phc.type)
    assertEquals("PHC", phc.facilityType)
    assertEquals(0, phc.bedCapacity)
    assertNull(phc.abPmjayListed)
    assertFalse(phc.hasUsableMapPin)
    assertTrue(phc.latitude.isNaN())
    assertTrue(phc.longitude.isNaN())

    val badPin = facilities[2]
    assertEquals("source_published", badPin.coordinateStatus)
    assertFalse(badPin.hasUsableMapPin)
    assertTrue(badPin.latitude.isNaN())
  }

  @Test
  fun parsesLegacyFlatFacilityArray() {
    val json = """
      [
        {
          "id": "osm-rims",
          "name": "Regional Institute of Medical Sciences",
          "type": "hospital",
          "district": "Imphal West",
          "address": "Lamphelpat, Imphal West, Manipur 795004",
          "latitude": 24.8167437,
          "longitude": 93.9226811,
          "phone": "0385-2410575",
          "services": ["Trauma", "ICU"],
          "verified": false,
          "source": "© OpenStreetMap contributors, ODbL 1.0"
        }
      ]
    """.trimIndent()

    val facilities = FacilitiesDirectoryParser.parse(json)

    assertEquals(1, facilities.size)
    val facility = facilities.first()
    assertEquals("osm-rims", facility.id)
    assertEquals("Hospital", facility.type)
    assertEquals("hospital", facility.facilityType)
    assertEquals("0385-2410575", facility.phoneNumber)
    assertTrue(facility.services.contains("Trauma"))
    assertTrue(facility.emergencyServiceListed)
    assertTrue(facility.hasUsableMapPin)
    assertEquals("source_published", facility.coordinateStatus)
  }

  @Test
  fun mapsFacilityTypesToReadableLabels() {
    assertEquals("Hospital", FacilitiesDirectoryParser.displayFacilityType("hospital"))
    assertEquals("Community Health Centre", FacilitiesDirectoryParser.displayFacilityType("CHC"))
    assertEquals(
      "Government Medical College",
      FacilitiesDirectoryParser.displayFacilityType("government_medical_college_hospital")
    )
    assertEquals("Ayushman Arogya Mandir", FacilitiesDirectoryParser.displayFacilityType("aam"))
    assertEquals("Some New Type", FacilitiesDirectoryParser.displayFacilityType("some_new_type"))
  }
}
