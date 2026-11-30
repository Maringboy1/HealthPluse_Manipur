package com.example.hackathon.data.auth

import com.google.android.gms.tasks.Tasks
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Supplies a Firebase ID token for calls to HealthPulse-hosted AI/TTS endpoints.
 *
 * The client must fail closed when there is no signed-in user: adding this header does not by
 * itself secure the endpoint, but it prevents anonymous use from the app and makes the backend's
 * token verification possible.
 */
object ApiAuthTokenProvider {
  suspend fun authorizationHeader(): String? = withContext(Dispatchers.IO) {
    runCatching {
      val user = FirebaseAuth.getInstance().currentUser ?: return@withContext null
      val token = Tasks.await(user.getIdToken(true)).token
      if (token.isNullOrBlank()) null else "Bearer $token"
    }.getOrNull()
  }
}
