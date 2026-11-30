package com.example.hackathon

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import com.example.hackathon.data.alerts.CommunityAlertsSync
import com.example.hackathon.ui.patient.MedibotActiveChatState
import com.example.hackathon.ui.theme.HackathonAppTheme
import com.example.hackathon.ui.theme.ThemeManager

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    com.example.hackathon.data.HealthDataManager.init(this)
    com.example.hackathon.data.localization.LocaleManager.initTts(this)
    com.example.hackathon.data.MedicineReminderManager.ensureNotificationChannel(this)
    com.example.hackathon.data.MedicineReminderManager.scheduleAllForDevice(this)
    com.example.hackathon.data.MchReminderManager.ensureNotificationChannel(this)
    com.example.hackathon.data.MchReminderManager.scheduleAllForDevice(this)
    CommunityAlertsSync.install(this)
    lifecycle.addObserver(object : DefaultLifecycleObserver {
      override fun onStop(owner: LifecycleOwner) {
        MedibotActiveChatState.appBackgrounded = true
      }
    })

    ThemeManager.init(this)
    enableEdgeToEdge()
    // True full screen: the status bar is hidden, not replaced by a detached strip.
    // Content insets stay accurate, so nothing is drawn underneath system UI.
    WindowCompat.getInsetsController(window, window.decorView)
      .hide(WindowInsetsCompat.Type.statusBars())
    setContent {
      val isDarkMode by ThemeManager.isDarkMode.collectAsState()
      HackathonAppTheme(darkTheme = isDarkMode) {
        Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
          MainNavigation()
        }
      }
    }
  }
}
