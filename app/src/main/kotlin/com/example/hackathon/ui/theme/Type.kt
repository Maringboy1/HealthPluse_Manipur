package com.example.hackathon.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.hackathon.R

val ModernDisplayFontFamily = FontFamily(
  Font(R.font.plus_jakarta_sans_semibold, FontWeight.SemiBold),
  Font(R.font.plus_jakarta_sans_bold, FontWeight.Bold),
  Font(R.font.plus_jakarta_sans_extrabold, FontWeight.ExtraBold)
)

val BodoniFontFamily = FontFamily(
  Font(R.font.bodoni_moda_regular, FontWeight.Normal),
  Font(R.font.bodoni_moda_bold, FontWeight.Bold),
  Font(R.font.bodoni_moda_bold, FontWeight.ExtraBold)
)

// Material 3 Typography using Plus Jakarta Sans for all high-focus headlines & focal text
val Typography =
  Typography(
    displayLarge = TextStyle(
      fontFamily = ModernDisplayFontFamily,
      fontWeight = FontWeight.ExtraBold,
      fontSize = 57.sp,
      lineHeight = 64.sp,
      letterSpacing = (-0.25).sp
    ),
    displayMedium = TextStyle(
      fontFamily = ModernDisplayFontFamily,
      fontWeight = FontWeight.Bold,
      fontSize = 45.sp,
      lineHeight = 52.sp
    ),
    headlineLarge = TextStyle(
      fontFamily = ModernDisplayFontFamily,
      fontWeight = FontWeight.Bold,
      fontSize = 32.sp,
      lineHeight = 40.sp
    ),
    headlineMedium = TextStyle(
      fontFamily = ModernDisplayFontFamily,
      fontWeight = FontWeight.Bold,
      fontSize = 28.sp,
      lineHeight = 36.sp
    ),
    headlineSmall = TextStyle(
      fontFamily = ModernDisplayFontFamily,
      fontWeight = FontWeight.Bold,
      fontSize = 24.sp,
      lineHeight = 32.sp
    ),
    titleLarge = TextStyle(
      fontFamily = ModernDisplayFontFamily,
      fontWeight = FontWeight.Bold,
      fontSize = 20.sp,
      lineHeight = 26.sp
    ),
    titleMedium = TextStyle(
      fontFamily = ModernDisplayFontFamily,
      fontWeight = FontWeight.SemiBold,
      fontSize = 16.sp,
      lineHeight = 24.sp,
      letterSpacing = 0.15.sp
    ),
    titleSmall = TextStyle(
      fontFamily = ModernDisplayFontFamily,
      fontWeight = FontWeight.SemiBold,
      fontSize = 14.sp,
      lineHeight = 20.sp,
      letterSpacing = 0.1.sp
    ),
    bodyLarge = TextStyle(
      fontFamily = FontFamily.Default,
      fontWeight = FontWeight.Normal,
      fontSize = 16.sp,
      lineHeight = 24.sp,
      letterSpacing = 0.5.sp
    ),
    bodyMedium = TextStyle(
      fontFamily = FontFamily.Default,
      fontWeight = FontWeight.Normal,
      fontSize = 14.sp,
      lineHeight = 20.sp,
      letterSpacing = 0.25.sp
    ),
    labelLarge = TextStyle(
      fontFamily = ModernDisplayFontFamily,
      fontWeight = FontWeight.SemiBold,
      fontSize = 14.sp,
      lineHeight = 20.sp,
      letterSpacing = 0.1.sp
    ),
    // Remaining roles are defined explicitly so no screen falls back to Roboto
    // while the rest of the app uses Plus Jakarta Sans. Body text keeps the
    // system face for Manipuri and Hindi script coverage.
    displaySmall = TextStyle(
      fontFamily = ModernDisplayFontFamily,
      fontWeight = FontWeight.Bold,
      fontSize = 36.sp,
      lineHeight = 44.sp,
      letterSpacing = (-0.2).sp
    ),
    bodySmall = TextStyle(
      fontFamily = FontFamily.Default,
      fontWeight = FontWeight.Normal,
      fontSize = 12.sp,
      lineHeight = 16.sp,
      letterSpacing = 0.4.sp
    ),
    labelMedium = TextStyle(
      fontFamily = ModernDisplayFontFamily,
      fontWeight = FontWeight.SemiBold,
      fontSize = 12.sp,
      lineHeight = 16.sp,
      letterSpacing = 0.5.sp
    ),
    labelSmall = TextStyle(
      fontFamily = ModernDisplayFontFamily,
      fontWeight = FontWeight.SemiBold,
      fontSize = 11.sp,
      lineHeight = 16.sp,
      letterSpacing = 0.5.sp
    )
  )
