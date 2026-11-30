package com.example.hackathon.data.alerts

import android.content.Context
import android.util.Log
import com.example.hackathon.data.firebase.FirebaseHealthRepository
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.ListenerRegistration
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/**
 * Keeps [CommunityAlertsManager] in sync with Firestore for every signed-in role.
 * The local cache remains the source of truth while offline.
 */
object CommunityAlertsSync {

  private const val TAG = "CommunityAlertsSync"

  private val repository = FirebaseHealthRepository()
  private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
  private var authListener: FirebaseAuth.AuthStateListener? = null
  private var noticeListener: ListenerRegistration? = null
  private var activeUid: String? = null

  fun install(context: Context) {
    CommunityAlertsManager.initialize(context)
    if (authListener != null) return
    val firebaseAuth = runCatching { FirebaseAuth.getInstance() }.getOrNull() ?: return
    val listener = FirebaseAuth.AuthStateListener { state ->
      val uid = state.currentUser?.uid
      when {
        uid == null -> stopListener()
        uid != activeUid -> {
          stopListener()
          startListener(uid)
        }
        noticeListener == null -> startListener(uid)
      }
    }
    authListener = listener
    firebaseAuth.addAuthStateListener(listener)
  }

  private fun startListener(uid: String) {
    activeUid = uid
    CommunityAlertsManager.setPublisher { alert ->
      scope.launch {
        repository.publishCommunityNotice(alert).fold(
          onSuccess = { CommunityAlertsManager.markRemoteSynced(alert.id) },
          onFailure = { error ->
            CommunityAlertsManager.markPublishFailed(alert.id)
            Log.w(TAG, "Could not publish notice ${alert.id}; it remains saved on this device.", error)
          }
        )
      }
    }
    noticeListener = repository.observeCommunityNotices(
      onUpdate = CommunityAlertsManager::mergeRemoteAlerts,
      onError = { error ->
        Log.w(TAG, "Could not stream community notices. Showing saved notices.", error)
      }
    )
    retryPendingNotices()
  }

  fun retryPendingNotices() {
    if (activeUid == null) return
    CommunityAlertsManager.pendingNoticeAlerts().forEach { alert ->
      scope.launch {
        repository.publishCommunityNotice(alert).fold(
          onSuccess = { CommunityAlertsManager.markRemoteSynced(alert.id) },
          onFailure = { error ->
            CommunityAlertsManager.markPublishFailed(alert.id)
            Log.w(TAG, "Retry failed for notice ${alert.id}.", error)
          }
        )
      }
    }
  }

  private fun stopListener() {
    noticeListener?.remove()
    noticeListener = null
    activeUid = null
    CommunityAlertsManager.setPublisher(null)
  }
}
