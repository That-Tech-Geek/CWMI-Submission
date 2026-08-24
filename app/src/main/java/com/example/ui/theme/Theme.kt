package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme = darkColorScheme(
  primary = EpfoSaffronLight,
  onPrimary = EpfoNavyDark,
  primaryContainer = EpfoNavySecondary,
  onPrimaryContainer = EpfoSaffronLight,
  secondary = EpfoNavyLight,
  onSecondary = Color.White,
  tertiary = EpfoGreenLight,
  onTertiary = Color.White,
  background = EpfoBackgroundDark,
  onBackground = Color(0xFFF1F5F9),
  surface = EpfoSurfaceDark,
  onSurface = Color(0xFFF1F5F9),
  surfaceVariant = EpfoSurfaceVariantDark,
  onSurfaceVariant = Color(0xFFCBD5E1),
  error = EpfoRed,
  onError = Color.White
)

private val LightColorScheme = lightColorScheme(
  primary = EpfoNavyPrimary,
  onPrimary = Color.White,
  primaryContainer = EpfoSaffronContainer,
  onPrimaryContainer = EpfoNavyDark,
  secondary = EpfoSaffron,
  onSecondary = Color.White,
  tertiary = EpfoGreen,
  onTertiary = Color.White,
  background = EpfoBackgroundLight,
  onBackground = SlateTextPrimary,
  surface = EpfoSurfaceLight,
  onSurface = SlateTextPrimary,
  surfaceVariant = EpfoSurfaceVariantLight,
  onSurfaceVariant = SlateTextSecondary,
  error = EpfoRed,
  onError = Color.White
)

@Composable
fun MyApplicationTheme(
  themeMode: ThemeMode = ThemeMode.SYSTEM,
  dynamicColor: Boolean = false, // Set false to maintain authoritative EPFO government theme
  content: @Composable () -> Unit,
) {
  val isDark = when (themeMode) {
    ThemeMode.LIGHT -> false
    ThemeMode.DARK -> true
    ThemeMode.SYSTEM -> isSystemInDarkTheme()
  }

  val colorScheme = when {
    dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
      val context = LocalContext.current
      if (isDark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
    }
    isDark -> DarkColorScheme
    else -> LightColorScheme
  }

  MaterialTheme(
    colorScheme = colorScheme,
    typography = Typography,
    content = content
  )
}
