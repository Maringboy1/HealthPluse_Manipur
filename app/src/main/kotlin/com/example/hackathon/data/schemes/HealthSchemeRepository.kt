package com.example.hackathon.data.schemes

import android.content.Context
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject
import java.net.URI

class HealthSchemeParseException(message: String, cause: Throwable? = null) : Exception(message, cause)

object HealthSchemeRepository {
  const val ASSET_PATH = "health_schemes.json"
  const val EXPECTED_VERSION = 1

  sealed interface LoadResult {
    data class Success(val catalog: HealthSchemeCatalog) : LoadResult
    data class Failure(val message: String) : LoadResult
  }

  private var cachedResult: LoadResult? = null

  @Synchronized
  fun load(context: Context): LoadResult {
    cachedResult?.let { return it }
    val result = try {
      val json = context.assets.open(ASSET_PATH).bufferedReader().use { it.readText() }
      LoadResult.Success(parseCatalog(json))
    } catch (error: Exception) {
      val detail = error.message?.takeIf { it.isNotBlank() }
      LoadResult.Failure(detail?.let { "Could not load health schemes: $it" } ?: "Could not load health schemes.")
    }
    if (result is LoadResult.Success) cachedResult = result
    return result
  }

  fun getSchemes(context: Context): List<HealthScheme> = when (val result = load(context)) {
    is LoadResult.Success -> result.catalog.schemes
    is LoadResult.Failure -> emptyList()
  }

  fun findById(context: Context, schemeId: String): HealthScheme? = when (val result = load(context)) {
    is LoadResult.Success -> findById(result.catalog, schemeId)
    is LoadResult.Failure -> null
  }

  fun findById(catalog: HealthSchemeCatalog, schemeId: String): HealthScheme? =
    catalog.schemes.firstOrNull { it.id == schemeId }

  fun parseCatalog(rawJson: String): HealthSchemeCatalog {
    val root = try {
      JSONObject(rawJson)
    } catch (error: JSONException) {
      throw HealthSchemeParseException("Health scheme data is not valid JSON.", error)
    }

    val version = root.optInt("version", -1)
    if (version != EXPECTED_VERSION) {
      throw HealthSchemeParseException("Unsupported health scheme data version: $version")
    }

    val schemesArray = root.optJSONArray("schemes")
      ?: throw HealthSchemeParseException("Health scheme data has no schemes list.")

    val schemes = (0 until schemesArray.length()).map { index ->
      parseScheme(schemesArray.getJSONObject(index), version)
    }
    if (schemes.map { it.id }.toSet().size != schemes.size) {
      throw HealthSchemeParseException("Health scheme ids must be unique.")
    }
    return HealthSchemeCatalog(version = version, schemes = schemes)
  }

  private fun parseScheme(obj: JSONObject, catalogVersion: Int): HealthScheme {
    val id = requiredString(obj, "id", "scheme")
    val scope = "scheme $id"
    val version = obj.optInt("version", catalogVersion)
    if (version != EXPECTED_VERSION) {
      throw HealthSchemeParseException("$scope has unsupported version: $version")
    }

    return HealthScheme(
      version = version,
      id = id,
      name = requiredString(obj, "name", scope),
      shortName = requiredString(obj, "shortName", scope),
      summary = requiredString(obj, "summary", scope),
      coverage = requiredString(obj, "coverage", scope),
      eligibilityCriteria = requiredStringList(obj, "eligibilityCriteria", scope),
      requiredDocuments = requiredStringList(obj, "requiredDocuments", scope),
      howToApplySteps = requiredStringList(obj, "howToApplySteps", scope),
      endDate = optionalString(obj, "endDate"),
      endDateLabel = requiredString(obj, "endDateLabel", scope),
      officialWebsiteUrl = optionalUrl(obj, "officialWebsiteUrl", scope),
      helpline = optionalString(obj, "helpline"),
      sourceName = requiredString(obj, "sourceName", scope),
      sourceUrl = optionalUrl(obj, "sourceUrl", scope),
      lastVerifiedAt = requiredString(obj, "lastVerifiedAt", scope),
      regionTags = requiredStringList(obj, "regionTags", scope)
    )
  }

  private fun requiredString(obj: JSONObject, field: String, scope: String): String {
    val value = obj.optString(field, "").trim()
    if (value.isEmpty()) throw HealthSchemeParseException("$scope is missing $field.")
    return value
  }

  private fun optionalString(obj: JSONObject, field: String): String? {
    if (obj.isNull(field)) return null
    return obj.optString(field, "").trim().ifEmpty { null }
  }

  private fun requiredStringList(obj: JSONObject, field: String, scope: String): List<String> {
    val array: JSONArray = obj.optJSONArray(field)
      ?: throw HealthSchemeParseException("$scope is missing $field.")
    if (array.length() == 0) throw HealthSchemeParseException("$scope has an empty $field list.")
    return (0 until array.length()).map { index ->
      val value = array.optString(index, "").trim()
      if (value.isEmpty()) throw HealthSchemeParseException("$scope has a blank entry in $field.")
      value
    }
  }

  private fun optionalUrl(obj: JSONObject, field: String, scope: String): String? {
    val value = optionalString(obj, field) ?: return null
    if (value.any { it.isWhitespace() }) {
      throw HealthSchemeParseException("$scope has an invalid $field.")
    }
    val uri = try {
      URI.create(value)
    } catch (error: IllegalArgumentException) {
      throw HealthSchemeParseException("$scope has an invalid $field.", error)
    }
    if (uri.scheme?.lowercase() !in setOf("http", "https") || uri.host.isNullOrBlank()) {
      throw HealthSchemeParseException("$scope has an invalid $field.")
    }
    return value
  }
}
