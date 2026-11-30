package com.example.hackathon.data.model

import kotlinx.serialization.Serializable

@Serializable
data class FamilyMember(
  val id: String,
  val name: String,
  val relationship: String, // "Self", "Child", "Elderly Parent", "Spouse"
  val age: Int,
  val gender: String,
  val bloodGroup: String,
  val allergies: String,
  val avatarInitial: String
)

