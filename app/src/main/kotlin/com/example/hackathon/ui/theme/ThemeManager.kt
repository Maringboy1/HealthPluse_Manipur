package com.example.hackathon.ui.theme

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Visual theme preference only. It does not alter app data, permissions, or behavior.
 * The preference is device-local and survives process restarts.
 */
object ThemeManager {
  private const val PREFS_NAME = "healthpulse_appearance"
  private const val KEY_DARK_MODE = "dark_mode"

  private val _isDarkMode = MutableStateFlow(false)
  val isDarkMode: StateFlow<Boolean> = _isDarkMode.asStateFlow()

  private var preferences: android.content.SharedPreferences? = null

  /** Call once from the activity before the theme is collected. */
  fun init(context: Context) {
    if (preferences != null) return
    preferences = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    _isDarkMode.value = preferences?.getBoolean(KEY_DARK_MODE, false) ?: false
  }

  fun toggleTheme() {
    setDarkMode(!_isDarkMode.value)
  }

  fun setDarkMode(enabled: Boolean) {
    _isDarkMode.value = enabled
    preferences?.edit()?.putBoolean(KEY_DARK_MODE, enabled)?.apply()
  }
}
