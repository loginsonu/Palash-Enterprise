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

private val LightColorScheme =
  lightColorScheme(
    primary = GeoPrimaryBlue,
    secondary = GeoMutedText,
    tertiary = GeoAmber,
    background = GeoBrandBg,
    surface = GeoCardBg,
    onPrimary = Color.White,
    onSecondary = Color.White,
    onBackground = GeoTextPrimary,
    onSurface = GeoTextTitle,
    error = GeoError
  )

private val DarkColorScheme =
  darkColorScheme(
    primary = GeoPrimaryBlue,
    secondary = GeoMutedText,
    tertiary = GeoAmber,
    background = Color(0xFF101418), // customized dark modern slate alternative
    surface = Color(0xFF1A1F26),
    onPrimary = Color.White,
    onSecondary = Color.White,
    onBackground = Color.White,
    onSurface = Color.White,
    error = GeoError
  )

@Composable
fun MyApplicationTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  // Disable dynamic system color overrides to preserve our bespoke branded colors explicitly
  dynamicColor: Boolean = false,
  content: @Composable () -> Unit,
) {
  val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

  MaterialTheme(colorScheme = colorScheme, typography = Typography, content = content)
}
