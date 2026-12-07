package com.example.hackathon.util

private const val FEELING_DELIMITER = ", "
private val CANONICAL_FEELINGS = listOf("Great", "Okay", "Fair", "Unwell", "Severe")

fun formatFeelings(selected: Set<String>): String {
  val cleaned = selected
    .map { it.trim() }
    .filter { it.isNotBlank() }
    .toSet()
  val canonical = CANONICAL_FEELINGS.filter { it in cleaned }
  val additional = (cleaned - CANONICAL_FEELINGS.toSet()).sorted()
  return (canonical + additional).joinToString(FEELING_DELIMITER)
}

fun parseFeelings(raw: String): Set<String> =
  raw
    .split(',')
    .map { it.trim().dropWhile { character -> !character.isLetterOrDigit() } }
    .filter { it.isNotBlank() }
    .toSet()

fun hasUrgentFeeling(raw: String): Boolean =
  parseFeelings(raw).any { feeling ->
    feeling.contains("Unwell", ignoreCase = true) || feeling.contains("Severe", ignoreCase = true)
  }
