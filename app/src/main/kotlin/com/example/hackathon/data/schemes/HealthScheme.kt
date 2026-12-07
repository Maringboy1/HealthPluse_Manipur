package com.example.hackathon.data.schemes

data class HealthScheme(
  val id: String,
  val name: String,
  val shortName: String,
  val summary: String,
  val coverage: String,
  val eligibilityCriteria: List<String>,
  val requiredDocuments: List<String>,
  val howToApplySteps: List<String>,
  val endDate: String?,
  val endDateLabel: String,
  val officialWebsiteUrl: String?,
  val helpline: String?,
  val sourceName: String,
  val sourceUrl: String?,
  val lastVerifiedAt: String,
  val regionTags: List<String>,
  val version: Int = 1
)

data class HealthSchemeCatalog(
  val version: Int,
  val schemes: List<HealthScheme>
)
