package com.example.hackathon.ui.shared

import android.provider.Settings
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.hackathon.ui.theme.ModernDisplayFontFamily
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch

/** Shared bottom bar for doctor, ASHA and admin dashboards. */
data class RoleBottomNavItem(
  val label: String,
  val contentDescription: String,
  val icon: ImageVector,
  val badgeCount: Int = 0
)

enum class DoctorTab(val label: String) {
  QUEUE("Queue"),
  PATIENTS("Patients"),
  ALERTS("Alerts"),
  REPORTS("Reports")
}

enum class AshaTab(val label: String) {
  PATIENTS("Patients"),
  OVERDUE("Overdue"),
  ALERTS("Alerts"),
  LOG_VISIT("Log Visit"),
  AREA_STATS("Area Stats")
}

/** Dock-style icon used by the admin bar (unchanged behaviour). */
@Composable
private fun ShakingRoleIcon(
  imageVector: ImageVector,
  contentDescription: String,
  shakeToken: Int,
  animationsEnabled: Boolean
) {
  val scale = remember { Animatable(1f) }
  val rotation = remember { Animatable(0f) }
  LaunchedEffect(shakeToken, animationsEnabled) {
    if (shakeToken == 0 || !animationsEnabled) {
      scale.snapTo(1f)
      rotation.snapTo(0f)
      return@LaunchedEffect
    }
    coroutineScope {
      launch {
        scale.animateTo(0.9f, tween(70, easing = FastOutSlowInEasing))
        scale.animateTo(1.06f, tween(90, easing = FastOutSlowInEasing))
        scale.animateTo(1f, tween(100, easing = FastOutSlowInEasing))
      }
      launch {
        rotation.animateTo(-6f, tween(45, easing = LinearEasing))
        rotation.animateTo(4f, tween(45, easing = LinearEasing))
        rotation.animateTo(-2f, tween(45, easing = LinearEasing))
        rotation.animateTo(0f, tween(75, easing = FastOutSlowInEasing))
      }
    }
  }
  Icon(
    imageVector = imageVector,
    contentDescription = contentDescription,
    modifier = Modifier
      .size(24.dp)
      .graphicsLayer {
        scaleX = scale.value
        scaleY = scale.value
        rotationZ = rotation.value
      }
  )
}

/** Patient-style floating icon: hover lift, selected scale, shake on tap. */
@Composable
private fun FloatingRoleIcon(
  imageVector: ImageVector,
  contentDescription: String,
  selected: Boolean,
  shakeToken: Int,
  animationsEnabled: Boolean
) {
  val lift by animateDpAsState(
    targetValue = if (selected) (-6).dp else 0.dp,
    animationSpec = tween(200, easing = FastOutSlowInEasing),
    label = "role_bottom_icon_lift"
  )
  val selectedScale by animateFloatAsState(
    targetValue = if (selected) 1.08f else 1f,
    animationSpec = tween(200, easing = FastOutSlowInEasing),
    label = "role_bottom_icon_scale"
  )
  val iconAlpha by animateFloatAsState(
    targetValue = if (selected) 1f else 0.68f,
    animationSpec = tween(200),
    label = "role_bottom_icon_alpha"
  )
  val scale = remember { Animatable(1f) }
  val rotation = remember { Animatable(0f) }
  LaunchedEffect(shakeToken, animationsEnabled) {
    if (shakeToken == 0 || !animationsEnabled) {
      scale.snapTo(1f)
      rotation.snapTo(0f)
      return@LaunchedEffect
    }
    coroutineScope {
      launch {
        scale.animateTo(0.9f, tween(70, easing = FastOutSlowInEasing))
        scale.animateTo(1.06f, tween(90, easing = FastOutSlowInEasing))
        scale.animateTo(1f, tween(100, easing = FastOutSlowInEasing))
      }
      launch {
        rotation.animateTo(-6f, tween(45, easing = LinearEasing))
        rotation.animateTo(4f, tween(45, easing = LinearEasing))
        rotation.animateTo(-2f, tween(45, easing = LinearEasing))
        rotation.animateTo(0f, tween(75, easing = FastOutSlowInEasing))
      }
    }
  }
  Icon(
    imageVector = imageVector,
    contentDescription = contentDescription,
    modifier = Modifier
      .offset(y = lift)
      .size(24.dp)
      .graphicsLayer {
        scaleX = scale.value * selectedScale
        scaleY = scale.value * selectedScale
        rotationZ = rotation.value
        alpha = iconAlpha
      }
  )
}

@Composable
fun RoleBottomBar(
  items: List<RoleBottomNavItem>,
  selectedIndex: Int?,
  onSelect: (Int) -> Unit,
  modifier: Modifier = Modifier,
  selectedColor: Color = MaterialTheme.colorScheme.primary,
  indicatorColor: Color = MaterialTheme.colorScheme.primaryContainer,
  badgeColor: Color = MaterialTheme.colorScheme.error,
  /** When true, matches the patient bar: floating rounded surface, hover lift and shake. */
  floating: Boolean = false
) {
  val context = LocalContext.current
  val animationsEnabled = remember(context) {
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
  var tappedIndex by remember { mutableStateOf<Int?>(null) }
  var shakeToken by remember { mutableIntStateOf(0) }
  val barVisible = selectedIndex != null

  if (!floating) {
    NavigationBar(
      modifier = modifier
        .fillMaxWidth()
        .navigationBarsPadding()
        .height(56.dp),
      containerColor = MaterialTheme.colorScheme.surface,
      tonalElevation = 0.dp,
      windowInsets = WindowInsets(0.dp)
    ) {
      items.forEachIndexed { index, item ->
        NavigationBarItem(
          modifier = Modifier.height(56.dp),
          selected = barVisible && selectedIndex == index,
          enabled = barVisible,
          onClick = {
            tappedIndex = index
            shakeToken += 1
            onSelect(index)
          },
          icon = {
            BadgedBox(
              badge = {
                if (item.badgeCount > 0) {
                  Badge(
                    modifier = Modifier.semantics {
                      contentDescription = "${item.badgeCount} alerts"
                    },
                    containerColor = badgeColor,
                    contentColor = MaterialTheme.colorScheme.onError
                  ) {
                    Text(
                      text = if (item.badgeCount > 99) "99+" else item.badgeCount.toString()
                    )
                  }
                }
              }
            ) {
              ShakingRoleIcon(
                imageVector = item.icon,
                contentDescription = item.contentDescription,
                shakeToken = if (tappedIndex == index) shakeToken else 0,
                animationsEnabled = animationsEnabled
              )
            }
          },
          label = {
            Text(
              text = item.label,
              fontFamily = ModernDisplayFontFamily,
              style = MaterialTheme.typography.labelSmall.copy(fontFamily = ModernDisplayFontFamily),
              maxLines = 1,
              softWrap = false,
              overflow = TextOverflow.Ellipsis
            )
          },
          colors = NavigationBarItemDefaults.colors(
            selectedIconColor = selectedColor,
            selectedTextColor = selectedColor,
            indicatorColor = indicatorColor
          )
        )
      }
    }
    return
  }

  // Patient-style floating bar: slide/fade in, rounded surface, hover lift and shake.
  val hideOffset by animateDpAsState(
    targetValue = if (barVisible) 0.dp else 108.dp,
    animationSpec = tween(220),
    label = "role_bottom_bar_offset"
  )
  val barAlpha by animateFloatAsState(
    targetValue = if (barVisible) 1f else 0f,
    animationSpec = tween(180),
    label = "role_bottom_bar_alpha"
  )
  val appearAnimation = remember { Animatable(0f) }
  LaunchedEffect(Unit) {
    appearAnimation.animateTo(1f, tween(260, easing = FastOutSlowInEasing))
  }
  val appearProgress = appearAnimation.value

  val itemColors = NavigationBarItemDefaults.colors(
    selectedIconColor = selectedColor,
    selectedTextColor = selectedColor,
    indicatorColor = indicatorColor.copy(alpha = 0.75f)
  )

  Surface(
    modifier = modifier
      .fillMaxWidth()
      .navigationBarsPadding()
      .padding(horizontal = 16.dp)
      .padding(bottom = 4.dp)
      .height(72.dp)
      .offset(y = hideOffset + (18.dp * (1f - appearProgress)))
      .graphicsLayer { alpha = barAlpha * appearProgress },
    shape = RoundedCornerShape(28.dp),
    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f),
    tonalElevation = 3.dp,
    shadowElevation = 12.dp
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceEvenly,
      verticalAlignment = Alignment.CenterVertically
    ) {
      items.forEachIndexed { index, item ->
        NavigationBarItem(
          modifier = Modifier.weight(1f).height(72.dp),
          selected = barVisible && selectedIndex == index,
          enabled = barVisible,
          onClick = {
            tappedIndex = index
            shakeToken += 1
            onSelect(index)
          },
          icon = {
            BadgedBox(
              badge = {
                if (item.badgeCount > 0) {
                  Badge(
                    modifier = Modifier.semantics {
                      contentDescription = "${item.badgeCount} alerts"
                    },
                    containerColor = badgeColor,
                    contentColor = MaterialTheme.colorScheme.onError
                  ) {
                    Text(
                      text = if (item.badgeCount > 99) "99+" else item.badgeCount.toString()
                    )
                  }
                }
              }
            ) {
              FloatingRoleIcon(
                imageVector = item.icon,
                contentDescription = item.contentDescription,
                selected = barVisible && selectedIndex == index,
                shakeToken = if (tappedIndex == index) shakeToken else 0,
                animationsEnabled = animationsEnabled
              )
            }
          },
          label = {
            Text(
              text = item.label,
              style = MaterialTheme.typography.labelSmall.copy(
                fontFamily = ModernDisplayFontFamily,
                fontSize = 7.5.sp
              ),
              maxLines = 1,
              softWrap = false,
              overflow = TextOverflow.Ellipsis
            )
          },
          alwaysShowLabel = true,
          colors = itemColors
        )
      }
    }
  }
}
