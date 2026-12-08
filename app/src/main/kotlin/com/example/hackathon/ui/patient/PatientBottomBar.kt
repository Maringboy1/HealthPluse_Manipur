package com.example.hackathon.ui.patient

import android.provider.Settings
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.Image
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.rememberAsyncImagePainter
import com.example.hackathon.ui.shared.assetFileUri
import com.example.hackathon.ui.theme.ModernDisplayFontFamily
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch

enum class PatientTab {
  HOME,
  MEDICINES,
  APPOINTMENTS,
  CARE_TEAM,
  UPDATES
}

private data class BottomNavIcons(
  val path: String
)

private val HomeNavIcons = BottomNavIcons(assetFileUri("buttom_icons", "home.png"))
private val MedicinesNavIcons = BottomNavIcons(assetFileUri("buttom_icons", "medicine.png"))
private val AppointmentsNavIcons = BottomNavIcons(assetFileUri("buttom_icons", "appointment.png"))
private val CareTeamNavIcons = BottomNavIcons(assetFileUri("buttom_icons", "care_team.png"))
private val UpdatesNavIcons = BottomNavIcons(assetFileUri("buttom_icons", "updates.png"))

@Composable
private fun AnimatedBottomIcon(
  icons: BottomNavIcons,
  selected: Boolean,
  contentDescription: String?,
  shakeToken: Int,
  animationsEnabled: Boolean
) {
  val painter = rememberAsyncImagePainter(model = icons.path)
  val lift by animateDpAsState(
    targetValue = if (selected) (-6).dp else 0.dp,
    animationSpec = tween(200, easing = FastOutSlowInEasing),
    label = "bottom_icon_lift"
  )
  val tint by animateColorAsState(
    targetValue = if (selected) {
      MaterialTheme.colorScheme.primary
    } else {
      MaterialTheme.colorScheme.onSurfaceVariant
    },
    animationSpec = tween(200),
    label = "bottom_icon_tint"
  )
  val iconAlpha by animateFloatAsState(
    targetValue = if (selected) 1f else 0.68f,
    animationSpec = tween(200),
    label = "bottom_icon_alpha"
  )
  val selectedScale by animateFloatAsState(
    targetValue = if (selected) 1.08f else 1f,
    animationSpec = tween(200, easing = FastOutSlowInEasing),
    label = "bottom_icon_selected_scale"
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
  Image(
    painter = painter,
    contentDescription = contentDescription,
    colorFilter = ColorFilter.tint(tint),
    contentScale = ContentScale.Fit,
    modifier = Modifier
      .offset(y = lift)
      .size(28.dp)
      .graphicsLayer {
        scaleX = scale.value * selectedScale
        scaleY = scale.value * selectedScale
        rotationZ = rotation.value
        alpha = iconAlpha
      }
  )
}

@Composable
private fun NavLabel(text: String) {
  Text(
    text = text,
    style = MaterialTheme.typography.labelSmall.copy(
      fontFamily = ModernDisplayFontFamily,
      fontSize = 7.5.sp
    ),
    maxLines = 1,
    softWrap = false,
    overflow = TextOverflow.Ellipsis
  )
}

@Composable
fun PatientBottomBar(
  selectedTab: PatientTab?,
  unseenUpdateCount: Int,
  onTabClick: (PatientTab) -> Unit,
  collapsed: Boolean = false,
  modifier: Modifier = Modifier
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
  var tappedTab by remember { mutableStateOf<PatientTab?>(null) }
  var shakeToken by remember { mutableIntStateOf(0) }

  val activeTab = selectedTab ?: PatientTab.HOME
  val barVisible = selectedTab != null
  val hidden = collapsed || !barVisible
  val hideOffset by animateDpAsState(
    targetValue = if (hidden) 108.dp else 0.dp,
    animationSpec = tween(220),
    label = "patient_bottom_bar_offset"
  )
  val barAlpha by animateFloatAsState(
    targetValue = if (hidden) 0f else 1f,
    animationSpec = tween(180),
    label = "patient_bottom_bar_alpha"
  )
  val appearAnimation = remember { Animatable(0f) }
  LaunchedEffect(Unit) {
    appearAnimation.animateTo(1f, tween(260, easing = FastOutSlowInEasing))
  }
  val appearProgress = appearAnimation.value
  val itemColors = NavigationBarItemDefaults.colors(
    selectedIconColor = MaterialTheme.colorScheme.primary,
    selectedTextColor = MaterialTheme.colorScheme.primary,
    indicatorColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.75f)
  )

  fun handleTabClick(tab: PatientTab) {
    tappedTab = tab
    shakeToken += 1
    onTabClick(tab)
  }

  fun iconToken(tab: PatientTab): Int = if (tappedTab == tab) shakeToken else 0

  Surface(
    modifier = modifier
      .fillMaxWidth()
      .navigationBarsPadding()
      .padding(horizontal = 16.dp)
      .padding(bottom = 4.dp)
      .height(72.dp)
      .offset(y = hideOffset + (18.dp * (1f - appearProgress)))
      .graphicsLayer { alpha = barAlpha * appearProgress }
      .then(if (hidden) Modifier.clearAndSetSemantics {} else Modifier),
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
      NavigationBarItem(
        modifier = Modifier.weight(1f).height(72.dp),
        enabled = barVisible && !collapsed,
        selected = activeTab == PatientTab.HOME,
        onClick = { handleTabClick(PatientTab.HOME) },
        icon = {
          AnimatedBottomIcon(
            icons = HomeNavIcons,
            selected = activeTab == PatientTab.HOME,
            contentDescription = null,
            shakeToken = iconToken(PatientTab.HOME),
            animationsEnabled = animationsEnabled
          )
        },
        label = { NavLabel("Home") },
        alwaysShowLabel = true,
        colors = itemColors
      )
      NavigationBarItem(
        modifier = Modifier.weight(1f).height(72.dp),
        enabled = barVisible && !collapsed,
        selected = activeTab == PatientTab.MEDICINES,
        onClick = { handleTabClick(PatientTab.MEDICINES) },
        icon = {
          AnimatedBottomIcon(
            icons = MedicinesNavIcons,
            selected = activeTab == PatientTab.MEDICINES,
            contentDescription = null,
            shakeToken = iconToken(PatientTab.MEDICINES),
            animationsEnabled = animationsEnabled
          )
        },
        label = { NavLabel("Medicine") },
        alwaysShowLabel = true,
        colors = itemColors
      )
      NavigationBarItem(
        modifier = Modifier.weight(1f).height(72.dp),
        enabled = barVisible && !collapsed,
        selected = activeTab == PatientTab.APPOINTMENTS,
        onClick = { handleTabClick(PatientTab.APPOINTMENTS) },
        icon = {
          AnimatedBottomIcon(
            icons = AppointmentsNavIcons,
            selected = activeTab == PatientTab.APPOINTMENTS,
            contentDescription = null,
            shakeToken = iconToken(PatientTab.APPOINTMENTS),
            animationsEnabled = animationsEnabled
          )
        },
        label = { NavLabel("Appointments") },
        alwaysShowLabel = true,
        colors = itemColors
      )
      NavigationBarItem(
        modifier = Modifier.weight(1f).height(72.dp),
        enabled = barVisible && !collapsed,
        selected = activeTab == PatientTab.CARE_TEAM,
        onClick = { handleTabClick(PatientTab.CARE_TEAM) },
        icon = {
          AnimatedBottomIcon(
            icons = CareTeamNavIcons,
            selected = activeTab == PatientTab.CARE_TEAM,
            contentDescription = null,
            shakeToken = iconToken(PatientTab.CARE_TEAM),
            animationsEnabled = animationsEnabled
          )
        },
        label = { NavLabel("Care Team") },
        alwaysShowLabel = true,
        colors = itemColors
      )
      NavigationBarItem(
        modifier = Modifier.weight(1f).height(72.dp),
        enabled = barVisible && !collapsed,
        selected = activeTab == PatientTab.UPDATES,
        onClick = { handleTabClick(PatientTab.UPDATES) },
        icon = {
          val updatesIcon = @Composable {
            AnimatedBottomIcon(
              icons = UpdatesNavIcons,
              selected = activeTab == PatientTab.UPDATES,
              contentDescription = null,
              shakeToken = iconToken(PatientTab.UPDATES),
              animationsEnabled = animationsEnabled
            )
          }
          if (unseenUpdateCount > 0) {
            BadgedBox(
              badge = {
                Badge(
                  modifier = Modifier.semantics {
                    contentDescription = "$unseenUpdateCount unread updates"
                  }
                ) {
                  Text(if (unseenUpdateCount > 99) "99+" else unseenUpdateCount.toString())
                }
              }
            ) {
              updatesIcon()
            }
          } else {
            updatesIcon()
          }
        },
        label = { NavLabel("Updates") },
        alwaysShowLabel = true,
        colors = itemColors
      )
    }
  }
}
