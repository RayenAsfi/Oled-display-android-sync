package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color

private val LightColorScheme = lightColorScheme(
  primary = LightAppColors.primaryNavy,
  onPrimary = Color.White,
  primaryContainer = LightAppColors.primaryContainer,
  onPrimaryContainer = LightAppColors.primaryNavy,
  secondary = LightAppColors.primaryIndigo,
  onSecondary = Color.White,
  secondaryContainer = LightAppColors.primaryContainer,
  onSecondaryContainer = LightAppColors.primaryNavy,
  background = LightAppColors.background,
  onBackground = LightAppColors.textPrimary,
  surface = LightAppColors.cardBg,
  onSurface = LightAppColors.textPrimary,
  surfaceVariant = LightAppColors.subtleBg,
  onSurfaceVariant = LightAppColors.textSecondary,
  outline = LightAppColors.cardBorder,
)

private val DarkColorScheme = darkColorScheme(
  primary = DarkAppColors.primaryNavy,
  onPrimary = Color(0xFF0D1117),
  primaryContainer = DarkAppColors.primaryContainer,
  onPrimaryContainer = Color(0xFFDDE1FF),
  secondary = DarkAppColors.primaryIndigo,
  onSecondary = Color(0xFF0D1117),
  secondaryContainer = DarkAppColors.primaryContainer,
  onSecondaryContainer = DarkAppColors.primaryNavy,
  background = DarkAppColors.background,
  onBackground = DarkAppColors.textPrimary,
  surface = DarkAppColors.cardBg,
  onSurface = DarkAppColors.textPrimary,
  surfaceVariant = DarkAppColors.subtleBg,
  onSurfaceVariant = DarkAppColors.textSecondary,
  outline = DarkAppColors.cardBorder,
)

@Composable
fun MyApplicationTheme(
  darkTheme: Boolean = false,
  dynamicColor: Boolean = false,
  content: @Composable () -> Unit,
) {
  val themeColors = if (darkTheme) DarkAppColors else LightAppColors
  val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

  CompositionLocalProvider(LocalAppTheme provides themeColors) {
    MaterialTheme(
      colorScheme = colorScheme,
      typography = Typography,
      content = content
    )
  }
}


