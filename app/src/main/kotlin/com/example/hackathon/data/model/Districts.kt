package com.example.hackathon.data.model

import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * Official 16 Administrative Districts of Manipur, India.
 * Verified against Department of Personnel and Administrative Reforms, Government of Manipur.
 */
enum class ManipurDistrict(
  val id: String,
  val displayName: String,
  val centerLat: Double,
  val centerLon: Double,
  val headquarters: String,
  val headquartersPinCode: String
) {
  BISHNUPUR("bishnupur", "Bishnupur", 24.6323, 93.7645, "Bishnupur", "795126"),
  CHANDEL("chandel", "Chandel", 24.3275, 94.0044, "Chandel", "795127"),
  CHURACHANDPUR("churachandpur", "Churachandpur", 24.3333, 93.6833, "Churachandpur", "795128"),
  IMPHAL_EAST("imphal_east", "Imphal East", 24.8167, 93.9500, "Porompat", "795005"),
  IMPHAL_WEST("imphal_west", "Imphal West", 24.8170, 93.9368, "Lamphelpat", "795004"),
  JIRIBAM("jiribam", "Jiribam", 24.8000, 93.1167, "Jiribam", "795116"),
  KAKCHING("kakching", "Kakching", 24.4833, 93.9833, "Kakching", "795103"),
  KAMJONG("kamjong", "Kamjong", 24.9833, 94.5167, "Kamjong", "795145"),
  KANGPOKPI("kangpokpi", "Kangpokpi", 25.1500, 93.9667, "Kangpokpi", "795129"),
  NONEY("noney", "Noney", 24.7833, 93.6000, "Longmai", "795159"),
  PHERZAWL("pherzawl", "Pherzawl", 24.2500, 93.2000, "Pherzawl", "795143"),
  SENAPATI("senapati", "Senapati", 25.2667, 94.0167, "Senapati", "795106"),
  TAMENGLONG("tamenglong", "Tamenglong", 24.9833, 93.4833, "Tamenglong", "795141"),
  TENGNOUPAL("tengnoupal", "Tengnoupal", 24.3833, 94.1500, "Tengnoupal", "795131"),
  THOUBAL("thoubal", "Thoubal", 24.6333, 93.9833, "Thoubal", "795138"),
  UKHRUL("ukhrul", "Ukhrul", 25.1167, 94.3667, "Ukhrul", "795142");

  companion object {
    fun fromNameOrNull(name: String?): ManipurDistrict? {
      if (name.isNullOrBlank()) return null
      val normalized = name.trim().lowercase().replace(" ", "_").replace("-", "_")
      return entries.find {
        it.id == normalized || it.displayName.equals(name.trim(), ignoreCase = true)
      }
    }

    /**
     * Calculates the nearest district center using geodesic haversine formula.
     */
    fun findNearestDistrict(lat: Double, lon: Double): ManipurDistrict {
      return entries.minByOrNull { d ->
        haversineKm(lat, lon, d.centerLat, d.centerLon)
      } ?: IMPHAL_WEST
    }

    fun distanceBetweenKm(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
      return haversineKm(lat1, lon1, lat2, lon2)
    }

    private fun haversineKm(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
      val r = 6371.0 // Radius of Earth in km
      val dLat = Math.toRadians(lat2 - lat1)
      val dLon = Math.toRadians(lon2 - lon1)
      val a = sin(dLat / 2) * sin(dLat / 2) +
        cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) *
        sin(dLon / 2) * sin(dLon / 2)
      val c = 2 * atan2(sqrt(a), sqrt(1 - a))
      return r * c
    }
  }
}
