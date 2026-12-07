package com.example.hackathon

import com.example.hackathon.data.schemes.HealthSchemeParseException
import com.example.hackathon.data.schemes.HealthSchemeRepository
import org.json.JSONArray
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test
import java.io.File

class HealthSchemeRepositoryTest {

  private val catalog by lazy { HealthSchemeRepository.parseCatalog(readAsset()) }

  private fun readAsset(): String {
    val asset = File("src/main/assets/${HealthSchemeRepository.ASSET_PATH}").let {
      if (it.exists()) it else File("app/src/main/assets/${HealthSchemeRepository.ASSET_PATH}")
    }
    assertTrue("health_schemes.json asset is missing", asset.exists())
    return asset.readText()
  }

  @Test
  fun assetParsesVersionedCatalogWithExpectedSchemes() {
    assertEquals(HealthSchemeRepository.EXPECTED_VERSION, catalog.version)
    assertEquals(3, catalog.schemes.size)
    assertEquals(setOf("cmht", "pmjay", "jssk"), catalog.schemes.map { it.id }.toSet())
  }

  @Test
  fun everySchemeHasRequiredFields() {
    catalog.schemes.forEach { scheme ->
      assertEquals(HealthSchemeRepository.EXPECTED_VERSION, scheme.version)
      listOf(
        scheme.id,
        scheme.name,
        scheme.shortName,
        scheme.summary,
        scheme.coverage,
        scheme.endDateLabel,
        scheme.sourceName,
        scheme.lastVerifiedAt
      ).forEach { value ->
        assertTrue("${scheme.id} has a blank required field", value.isNotBlank())
      }
      assertTrue("${scheme.id} has no region tags", scheme.regionTags.isNotEmpty())
      assertTrue("${scheme.id} has blank region tags", scheme.regionTags.all { it.isNotBlank() })
    }
  }

  @Test
  fun eligibilityDocumentsAndStepsAreNonEmpty() {
    catalog.schemes.forEach { scheme ->
      assertTrue("${scheme.id} needs eligibility criteria", scheme.eligibilityCriteria.isNotEmpty())
      assertTrue("${scheme.id} needs required documents", scheme.requiredDocuments.isNotEmpty())
      assertTrue("${scheme.id} needs application steps", scheme.howToApplySteps.isNotEmpty())
      listOf(
        scheme.eligibilityCriteria,
        scheme.requiredDocuments,
        scheme.howToApplySteps
      ).forEach { entries ->
        assertTrue("${scheme.id} has blank list entries", entries.all { it.isNotBlank() })
      }
    }
  }

  @Test
  fun ongoingSchemesUseExplicitEndDateLabel() {
    catalog.schemes.forEach { scheme ->
      assertNull("${scheme.id} should not claim a deadline", scheme.endDate)
      assertEquals("Ongoing / no announced end date", scheme.endDateLabel)
    }
  }

  @Test
  fun curatedAssetUsesVerifiedOfficialLinksAndHelplines() {
    val byId = catalog.schemes.associateBy { it.id }
    assertEquals("https://cmhtmanipur.gov.in/", byId.getValue("cmht").officialWebsiteUrl)
    assertEquals("1800 103 2015", byId.getValue("cmht").helpline)
    assertEquals("https://nha.gov.in/PM-JAY", byId.getValue("pmjay").officialWebsiteUrl)
    assertEquals("14555", byId.getValue("pmjay").helpline)
    assertTrue(byId.getValue("jssk").officialWebsiteUrl.orEmpty().contains("nhm.gov.in"))
    catalog.schemes.forEach { scheme ->
      assertNotNull("${scheme.id} needs a source link", scheme.sourceUrl)
      assertTrue("${scheme.id} source link must be https", scheme.sourceUrl.orEmpty().startsWith("https://"))
    }
  }

  @Test
  fun lookupByIdFindsExpectedScheme() {
    val found = HealthSchemeRepository.findById(catalog, "pmjay")
    assertNotNull(found)
    assertEquals("PM-JAY", found?.shortName)
    assertNull(HealthSchemeRepository.findById(catalog, "missing-scheme"))
  }

  @Test
  fun syntheticCatalogPreservesPresentUrls() {
    val schemeJson = sampleSchemeJson()
      .put("officialWebsiteUrl", "https://health.example.test/scheme")
      .put("sourceUrl", "https://health.example.test/source")
      .put("helpline", "1800 000 0000")
    val parsed = HealthSchemeRepository.parseCatalog(sampleCatalog(schemeJson)).schemes.single()

    assertEquals("https://health.example.test/scheme", parsed.officialWebsiteUrl)
    assertEquals("https://health.example.test/source", parsed.sourceUrl)
    assertEquals("1800 000 0000", parsed.helpline)
  }

  @Test
  fun absentUrlsStayNull() {
    val parsed = HealthSchemeRepository.parseCatalog(sampleCatalog(sampleSchemeJson())).schemes.single()

    assertNull(parsed.officialWebsiteUrl)
    assertNull(parsed.sourceUrl)
    assertNull(parsed.helpline)
  }

  @Test
  fun explicitEndDateIsPreservedWithItsLabel() {
    val schemeJson = sampleSchemeJson()
      .put("endDate", "2027-03-31")
      .put("endDateLabel", "Ends 31 March 2027")
    val parsed = HealthSchemeRepository.parseCatalog(sampleCatalog(schemeJson)).schemes.single()

    assertEquals("2027-03-31", parsed.endDate)
    assertEquals("Ends 31 March 2027", parsed.endDateLabel)
  }

  @Test
  fun invalidUrlsAreRejected() {
    listOf("ftp://health.example.test/scheme", "not a url", "https://").forEach { url ->
      expectParseError {
        HealthSchemeRepository.parseCatalog(
          sampleCatalog(sampleSchemeJson().put("officialWebsiteUrl", url))
        )
      }
    }
  }

  @Test
  fun missingRequiredFieldsAreRejected() {
    val missingName = sampleSchemeJson()
    missingName.remove("name")
    expectParseError { HealthSchemeRepository.parseCatalog(sampleCatalog(missingName)) }

    val emptySteps = sampleSchemeJson().put("howToApplySteps", JSONArray())
    expectParseError { HealthSchemeRepository.parseCatalog(sampleCatalog(emptySteps)) }

    val missingLabel = sampleSchemeJson()
    missingLabel.remove("endDateLabel")
    expectParseError { HealthSchemeRepository.parseCatalog(sampleCatalog(missingLabel)) }
  }

  @Test
  fun emptySchemesArrayParsesAsEmptyCatalog() {
    val parsed = HealthSchemeRepository.parseCatalog(
      JSONObject()
        .put("version", HealthSchemeRepository.EXPECTED_VERSION)
        .put("schemes", JSONArray())
        .toString()
    )

    assertTrue(parsed.schemes.isEmpty())
  }

  @Test
  fun unsupportedCatalogVersionIsRejected() {
    val root = JSONObject(readAsset()).put("version", HealthSchemeRepository.EXPECTED_VERSION + 1)
    expectParseError { HealthSchemeRepository.parseCatalog(root.toString()) }
  }

  private fun sampleSchemeJson(): JSONObject = JSONObject()
    .put("version", HealthSchemeRepository.EXPECTED_VERSION)
    .put("id", "sample")
    .put("name", "Sample Scheme")
    .put("shortName", "SAMPLE")
    .put("summary", "Sample summary.")
    .put("coverage", "Sample coverage.")
    .put("eligibilityCriteria", JSONArray().put("Sample criterion."))
    .put("requiredDocuments", JSONArray().put("Sample document."))
    .put("howToApplySteps", JSONArray().put("Sample step."))
    .put("endDate", JSONObject.NULL)
    .put("endDateLabel", "Ongoing / no announced end date")
    .put("officialWebsiteUrl", JSONObject.NULL)
    .put("helpline", JSONObject.NULL)
    .put("sourceName", "Sample source")
    .put("sourceUrl", JSONObject.NULL)
    .put("lastVerifiedAt", "2026-10")
    .put("regionTags", JSONArray().put("India"))

  private fun sampleCatalog(vararg schemes: JSONObject): String =
    JSONObject()
      .put("version", HealthSchemeRepository.EXPECTED_VERSION)
      .put("schemes", JSONArray().apply { schemes.forEach { put(it) } })
      .toString()

  private fun expectParseError(block: () -> Unit) {
    try {
      block()
      fail("Expected HealthSchemeParseException")
    } catch (expected: HealthSchemeParseException) {
      assertTrue(expected.message.orEmpty().isNotBlank())
    }
  }
}
