package com.example.hackathon.data.model

import kotlinx.serialization.Serializable

@Serializable
data class ChatMessage(
  val id: String = java.util.UUID.randomUUID().toString(),
  val sender: ChatSender,
  val text: String,
  val timestamp: Long = System.currentTimeMillis(),
  val medicalCategory: String = "General Health", // Anatomy, Symptoms, First-Aid, Medication
  val isSuggestedFollowUp: Boolean = false,
  val actionButtons: List<String> = emptyList()
) : java.io.Serializable

@Serializable
data class ChatSession(
  val id: String = java.util.UUID.randomUUID().toString(),
  val title: String,
  val createdAt: Long = System.currentTimeMillis(),
  val updatedAt: Long = System.currentTimeMillis(),
  val messages: List<ChatMessage> = emptyList()
) : java.io.Serializable

enum class ChatSender {
  PATIENT,
  AI_DOCTOR_ASSISTANT
}

