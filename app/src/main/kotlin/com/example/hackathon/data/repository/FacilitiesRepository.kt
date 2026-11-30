package com.example.hackathon.data.repository

import android.content.Context
import android.util.Log
import com.example.hackathon.data.model.HealthcareFacility

object FacilitiesRepository {
  private const val PRIMARY_ASSET = "manipur_hospital_directory.json"
  private const val LEGACY_ASSET = "manipur_facilities.json"

  private var cachedFacilities: List<HealthcareFacility>? = null
  private var loadedAssetName: String? = null

  fun getFacilities(context: Context): List<HealthcareFacility> {
    cachedFacilities?.let { return it }

    val primaryFacilities = loadAsset(context, PRIMARY_ASSET)
    val (facilities, assetName) = if (primaryFacilities.isNotEmpty()) {
      primaryFacilities to PRIMARY_ASSET
    } else {
      loadAsset(context, LEGACY_ASSET) to LEGACY_ASSET
    }

    loadedAssetName = assetName
    cachedFacilities = facilities
    return facilities
  }

  fun getDirectorySourceLabel(context: Context): String {
    getFacilities(context)
    return when (loadedAssetName) {
      PRIMARY_ASSET ->
        "Source: Manipur Hospital and Health Facility Directory v1.0 · working directory, not a certified live register"
      LEGACY_ASSET ->
        "Fallback directory: © OpenStreetMap contributors · ODbL 1.0 · verify details before travel"
      else -> "Facility directory is unavailable"
    }
  }

  private fun loadAsset(context: Context, assetName: String): List<HealthcareFacility> =
    runCatching {
      val jsonText = context.assets.open(assetName).bufferedReader().use { it.readText() }
      FacilitiesDirectoryParser.parse(jsonText)
    }.getOrElse { error ->
      Log.e("FacilitiesRepository", "Unable to load facility directory asset: $assetName", error)
      emptyList()
    }
}
