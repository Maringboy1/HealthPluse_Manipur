package com.example.hackathon.data.model

import com.google.firebase.firestore.PropertyName

data class CareTeamMember(
  @get:PropertyName("uid") val uid: String = "",
  @get:PropertyName("email") val email: String = "",
  @get:PropertyName("name") val name: String = "",
  @get:PropertyName("role") val role: String = "",
  @get:PropertyName("specialty") val specialty: String = "",
  @get:PropertyName("facility") val facility: String = "",
  @get:PropertyName("district") val district: String = "",
  @get:PropertyName("assignedVillage") val assignedVillage: String = "",
  @get:PropertyName("photoDocumentId") val photoDocumentId: String = ""
)
