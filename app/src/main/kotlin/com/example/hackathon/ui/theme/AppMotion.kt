package com.example.hackathon.ui.theme

import android.provider.Settings
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext

/** One duration vocabulary for state changes, screen changes, and feedback. */
object AppMotion {
  const val Press = 120
  const val State = 220
  const val Screen = 320
  const val BottomBar = 220
}

/** Respect Android animation scale; zero scale means instant state changes. */
@Composable
fun rememberSystemAnimationsEnabled(): Boolean {
  val context = LocalContext.current
  return remember(context) {
    Settings.Global.getFloat(
      context.contentResolver,
      Settings.Global.TRANSITION_ANIMATION_SCALE,
      1f
    ) > 0f && Settings.Global.getFloat(
      context.contentResolver,
      Settings.Global.ANIMATOR_DURATION_SCALE,
      1f
    ) > 0f
  }
}
