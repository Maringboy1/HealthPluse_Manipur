package com.example.hackathon.ui.animation

import android.provider.Settings
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.onVisibilityChanged
import androidx.compose.ui.platform.LocalContext
import com.example.hackathon.ui.theme.AppMotion

/**
 * One-shot, alpha-only reveal for cards that enter a scroll viewport.
 *
 * It animates a `graphicsLayer` value instead of layout size or position, so the
 * card is measured and placed once and every frame is a cheap compositor update.
 * Groups should wear this modifier rather than each small tile inside them: the
 * whole group fades together without stacking several alpha layers.
 */
@Composable
fun Modifier.scrollReveal(): Modifier {
  val context = LocalContext.current
  val motionEnabled = remember(context) {
    runCatching {
      Settings.Global.getFloat(context.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) > 0f &&
        Settings.Global.getFloat(context.contentResolver, Settings.Global.TRANSITION_ANIMATION_SCALE, 1f) > 0f &&
        Settings.Global.getFloat(context.contentResolver, Settings.Global.WINDOW_ANIMATION_SCALE, 1f) > 0f
    }.getOrDefault(true)
  }
  var hasBeenVisible by rememberSaveable { mutableStateOf(false) }
  val revealProgress by animateFloatAsState(
    targetValue = if (hasBeenVisible || !motionEnabled) 1f else 0f,
    animationSpec = tween(
      durationMillis = if (motionEnabled) AppMotion.State else 0,
      easing = LinearOutSlowInEasing
    ),
    label = "scroll_card_reveal"
  )

  return this
    .onVisibilityChanged(minFractionVisible = 0.08f) { isVisible ->
      if (isVisible && !hasBeenVisible) hasBeenVisible = true
    }
    .graphicsLayer {
      alpha = revealProgress
    }
}
