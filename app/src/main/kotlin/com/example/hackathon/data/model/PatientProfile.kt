package com.example.hackathon.data.model

import com.google.firebase.firestore.PropertyName
import kotlinx.serialization.Serializable

@Serializable
data class PatientProfile(
  @get:PropertyName("uid") val uid: String = "",
  @get:PropertyName("email") val email: String = "",
  @get:PropertyName("phone") val phone: String = "",
  @get:PropertyName("district") val district: String = "",
  @get:PropertyName("pinCode") val pinCode: String = "",
  @get:PropertyName("village") val village: String = "",
  @get:PropertyName("name") val name: String = "",
  @get:PropertyName("age") val age: Int = 0,
  @get:PropertyName("gender") val gender: String = "",
  @get:PropertyName("bloodGroup") val bloodGroup: String = "",
  @get:PropertyName("allergies") val allergies: String = "",
  @get:PropertyName("emergencyContact") val emergencyContact: String = "",
  @get:PropertyName("sosPhone") val sosPhone: String = "",
  @get:PropertyName("insurance") val insurance: String = "",
  @get:PropertyName("photoUri") val photoUri: String = "",
  @get:PropertyName("createdAt") val createdAt: Long = System.currentTimeMillis()
)
