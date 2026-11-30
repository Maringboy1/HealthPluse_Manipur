package com.example.hackathon.ui.theme

import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.graphics.Color

/**
 * Semantic clinical state colors. These are intentionally separate from the
 * Material color scheme so status meaning stays stable across light and dark.
 */
data class HealthColors(
  val success: Color,
  val onSuccess: Color,
  val successContainer: Color,
  val onSuccessContainer: Color,
  val warning: Color,
  val onWarning: Color,
  val warningContainer: Color,
  val onWarningContainer: Color,
  val danger: Color,
  val onDanger: Color,
  val dangerContainer: Color,
  val onDangerContainer: Color,
  val info: Color,
  val onInfo: Color,
  val infoContainer: Color,
  val onInfoContainer: Color
)

val LightHealthColors = HealthColors(
  success = HealthGreen,
  onSuccess = Color.White,
  successContainer = HealthGreenLight,
  onSuccessContainer = HealthGreenDark,
  warning = HealthAmber,
  onWarning = Color.White,
  warningContainer = HealthAmberLight,
  onWarningContainer = HealthAmberDark,
  danger = HealthRed,
  onDanger = Color.White,
  dangerContainer = HealthRedLight,
  onDangerContainer = HealthRedDark,
  info = primaryLight,
  onInfo = Color.White,
  infoContainer = primaryContainerLight,
  onInfoContainer = onPrimaryContainerLight
)

val DarkHealthColors = HealthColors(
  success = Color(0xFF75CFC0),
  onSuccess = NeutralSlate900,
  successContainer = Color(0xFF1B4F49),
  onSuccessContainer = Color(0xFFD9F0EA),
  warning = Color(0xFFFBBF24),
  onWarning = NeutralSlate900,
  warningContainer = Color(0xFF4A3300),
  onWarningContainer = Color(0xFFFDE68A),
  danger = Color(0xFFFCA5A5),
  onDanger = NeutralSlate900,
  dangerContainer = Color(0xFF4A1D1D),
  onDangerContainer = Color(0xFFFEE2E2),
  info = primaryDark,
  onInfo = NeutralSlate900,
  infoContainer = primaryContainerDark,
  onInfoContainer = NeutralSlate100
)

val LocalHealthColors = compositionLocalOf<HealthColors> {
  error("HealthColors are missing. Wrap the screen in HackathonAppTheme.")
}
