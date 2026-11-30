package com.example.hackathon.ui.theme

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp

/**
 * Modern On/Off Pill Toggle Switch for Theme Switching.
 * Features an animated sliding knob with smooth sun/moon indicators.
 */
@Composable
fun ModernThemeToggleButton(
  modifier: Modifier = Modifier
) {
  val isDark by ThemeManager.isDarkMode.collectAsState()

  val colors = MaterialTheme.colorScheme
  val warning = LocalHealthColors.current.warning

  val trackColor by animateColorAsState(
    targetValue = if (isDark) colors.surfaceVariant else colors.secondaryContainer,
    animationSpec = tween(durationMillis = AppMotion.State, easing = FastOutSlowInEasing),
    label = "pill_track_color"
  )

  val borderColor by animateColorAsState(
    targetValue = colors.outlineVariant,
    animationSpec = tween(durationMillis = AppMotion.State, easing = FastOutSlowInEasing),
    label = "pill_border_color"
  )

  val thumbOffset by animateDpAsState(
    targetValue = if (isDark) 27.dp else 3.dp,
    animationSpec = tween(durationMillis = AppMotion.State, easing = FastOutSlowInEasing),
    label = "thumb_offset"
  )

  val thumbBgColor by animateColorAsState(
    targetValue = colors.surface,
    animationSpec = tween(durationMillis = AppMotion.State, easing = FastOutSlowInEasing),
    label = "thumb_bg_color"
  )

  Box(
    modifier = modifier
      .heightIn(min = 48.dp)
      .clip(RoundedCornerShape(percent = 50))
      .clickable(
        role = Role.Switch,
        onClick = { ThemeManager.toggleTheme() }
      )
      .semantics {
        contentDescription = "Dark theme"
        stateDescription = if (isDark) "On" else "Off"
      },
    contentAlignment = Alignment.Center
  ) {
    Box(
      modifier = Modifier
        .width(54.dp)
        .height(30.dp)
        .clip(RoundedCornerShape(percent = 50))
        .background(trackColor),
      contentAlignment = Alignment.CenterStart
    ) {
      // Subtle track icons behind thumb
      Row(
        modifier = Modifier
          .fillMaxSize()
          .padding(horizontal = 7.dp),
        verticalAlignment = Alignment.CenterVertically
      ) {
        Icon(
          imageVector = Icons.Rounded.LightMode,
          contentDescription = null,
          tint = colors.onSurfaceVariant.copy(alpha = 0.55f),
          modifier = Modifier.size(13.dp)
        )
        Box(modifier = Modifier.weight(1f))
        Icon(
          imageVector = Icons.Rounded.DarkMode,
          contentDescription = null,
          tint = colors.onSurfaceVariant.copy(alpha = 0.55f),
          modifier = Modifier.size(13.dp)
        )
      }

      // Sliding Knob
      Surface(
        modifier = Modifier
          .offset { IntOffset(thumbOffset.roundToPx(), 0) }
          .size(24.dp),
        shape = CircleShape,
        color = thumbBgColor,
        border = BorderStroke(1.dp, borderColor),
        tonalElevation = 0.dp,
        shadowElevation = 0.dp
      ) {
        Box(
          modifier = Modifier.fillMaxSize(),
          contentAlignment = Alignment.Center
        ) {
          if (isDark) {
            Icon(
              imageVector = Icons.Rounded.DarkMode,
              contentDescription = "Dark Mode Active",
              tint = colors.primary,
              modifier = Modifier.size(14.dp)
            )
          } else {
            Icon(
              imageVector = Icons.Rounded.LightMode,
              contentDescription = "Light Mode Active",
              tint = warning,
              modifier = Modifier.size(14.dp)
            )
          }
        }
      }
    }
  }
}
