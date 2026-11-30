/*
 * Copyright 2026 The Android Open Source Project
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.example.hackathon.ui.theme

import android.app.Activity
import android.os.Build

import androidx.compose.foundation.IndicationNodeFactory
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.isSystemInDarkTheme

import androidx.compose.material3.LocalRippleConfiguration
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.compositionLocalOf

import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.ContentDrawScope
import androidx.compose.ui.node.DelegatableNode
import androidx.compose.ui.node.DrawModifierNode
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private class NoPressNode : Modifier.Node(), DrawModifierNode {
  override fun ContentDrawScope.draw() {
    drawContent()
  }
}

private object NoPressIndication : IndicationNodeFactory {
  override fun create(interactionSource: InteractionSource): DelegatableNode = NoPressNode()

  override fun hashCode(): Int = System.identityHashCode(this)

  override fun equals(other: Any?): Boolean = other === this
}

private val DarkColorScheme = darkColorScheme(
    primary = primaryDark,
    onPrimary = NeutralSlate900,
    primaryContainer = primaryContainerDark,
    onPrimaryContainer = NeutralSlate100,
    secondary = secondaryDark,
    onSecondary = NeutralSlate900,
    secondaryContainer = secondaryContainerDark,
    onSecondaryContainer = onSecondaryContainerDark,
    tertiary = tertiaryDark,
    onTertiary = NeutralSlate900,
    tertiaryContainer = tertiaryContainerDark,
    onTertiaryContainer = onTertiaryContainerDark,
    background = NeutralSlate900,
    onBackground = NeutralSlate100,
    surface = NeutralSlate800,
    onSurface = NeutralSlate100,
    surfaceVariant = NeutralSlate700,
    onSurfaceVariant = NeutralSlate200,
    outline = NeutralSlate400,
    outlineVariant = NeutralSlate500
)

/** Lets UI-only treatments pick dark variants without guessing from color values. */
val LocalAppThemeIsDark = compositionLocalOf { false }

private val LightColorScheme = lightColorScheme(
    primary = primaryLight,
    onPrimary = onPrimaryLight,
    primaryContainer = primaryContainerLight,
    onPrimaryContainer = onPrimaryContainerLight,
    secondary = secondaryLight,
    onSecondary = onSecondaryLight,
    secondaryContainer = secondaryContainerLight,
    onSecondaryContainer = onSecondaryContainerLight,
    tertiary = tertiaryLight,
    onTertiary = onTertiaryLight,
    tertiaryContainer = tertiaryContainerLight,
    onTertiaryContainer = onTertiaryContainerLight,
    background = NeutralSlate50,
    onBackground = NeutralSlate900,
    surface = Color.White,
    onSurface = NeutralSlate900,
    surfaceVariant = NeutralSlate100,
    onSurfaceVariant = NeutralSlate500,
    outline = NeutralSlate400,
    outlineVariant = NeutralSlate200
)

@Composable
fun HackathonAppTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Dynamic color is available on Android 12+
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val rawColorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }


    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                val insetsController = WindowCompat.getInsetsController(window, view)
                insetsController.isAppearanceLightStatusBars = !darkTheme
                insetsController.isAppearanceLightNavigationBars = !darkTheme
            }
        }
    }

    val healthColors = if (darkTheme) DarkHealthColors else LightHealthColors
    CompositionLocalProvider(
      LocalAppThemeIsDark provides darkTheme,
      LocalHealthColors provides healthColors,
      LocalRippleConfiguration provides null,
      LocalIndication provides NoPressIndication
    ) {
        MaterialTheme(
            colorScheme = rawColorScheme,
            typography = Typography,
            content = content
        )
    }
}

