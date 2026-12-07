package com.example.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

data class AppThemeColors(
  val background: Color,
  val cardBg: Color,
  val cardBorder: Color,
  val textPrimary: Color,
  val textSecondary: Color,
  val subtleBg: Color,
  val primaryNavy: Color,
  val primaryIndigo: Color,
  val primaryContainer: Color,
  val navInactive: Color,
  val isDark: Boolean
)

val LightAppColors = AppThemeColors(
  background = Color(0xFFF3F4F9),
  cardBg = Color(0xFFFFFFFF),
  cardBorder = Color(0xFFC5C6D0),
  textPrimary = Color(0xFF1B1B1F),
  textSecondary = Color(0xFF44474E),
  subtleBg = Color(0xFFF0F0F7),
  primaryNavy = Color(0xFF001453),
  primaryIndigo = Color(0xFF3F51B5),
  primaryContainer = Color(0xFFDDE1FF),
  navInactive = Color(0xFFE1E2EC),
  isDark = false
)

val DarkAppColors = AppThemeColors(
  background = Color(0xFF0D1117),
  cardBg = Color(0xFF161B22),
  cardBorder = Color(0xFF30363D),
  textPrimary = Color(0xFFF0F6FC),
  textSecondary = Color(0xFF8B949E),
  subtleBg = Color(0xFF21262D),
  primaryNavy = Color(0xFF58A6FF),
  primaryIndigo = Color(0xFF79C0FF),
  primaryContainer = Color(0xFF1E283D),
  navInactive = Color(0xFF2B313A),
  isDark = true
)

val LocalAppTheme = staticCompositionLocalOf { LightAppColors }

val HighDensityBg: Color @Composable get() = LocalAppTheme.current.background
val HighDensityTextPrimary: Color @Composable get() = LocalAppTheme.current.textPrimary
val HighDensityTextSecondary: Color @Composable get() = LocalAppTheme.current.textSecondary
val HighDensityCardBorder: Color @Composable get() = LocalAppTheme.current.cardBorder
val HighDensityCardBg: Color @Composable get() = LocalAppTheme.current.cardBg
val HighDensitySubtleBg: Color @Composable get() = LocalAppTheme.current.subtleBg

val HighDensityPrimaryNavy: Color @Composable get() = LocalAppTheme.current.primaryNavy
val HighDensityPrimaryIndigo: Color @Composable get() = LocalAppTheme.current.primaryIndigo
val HighDensityPrimaryContainer: Color @Composable get() = LocalAppTheme.current.primaryContainer
val HighDensityNavInactive: Color @Composable get() = LocalAppTheme.current.navInactive

val HighDensitySuccessGreen = Color(0xFF1B873F)
val HighDensityWarningAmber = Color(0xFFE65100)

// OLED Display Tokens
val OledScreenBg = Color(0xFF1A1C1E)
val OledBezelBorder = Color(0xFF303033)
val OledCyan = Color(0xFF00B4D8)
val OledCyanGlow = Color(0xFF00E5FF)
val OledAmber = Color(0xFFFFB703)
val OledGreen = Color(0xFF06D6A0)
val OledRed = Color(0xFFEF476F)

