package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme =
  darkColorScheme(
    primary = ToplandPurpleLight,
    secondary = ToplandRed,
    tertiary = ToplandGold,
    background = ToplandTextPrimary,
    surface = ToplandPurpleDark,
    onPrimary = ToplandBackground,
    onSecondary = ToplandBackground,
    onBackground = ToplandBackground,
    onSurface = ToplandBackground
  )

private val LightColorScheme =
  lightColorScheme(
    primary = ToplandPurple,
    secondary = ToplandRed,
    tertiary = ToplandGold,
    background = ToplandBackground,
    surface = ToplandSurface,
    onPrimary = androidx.compose.ui.graphics.Color.White,
    onSecondary = androidx.compose.ui.graphics.Color.White,
    onTertiary = ToplandTextPrimary,
    onBackground = ToplandTextPrimary,
    onSurface = ToplandTextPrimary,
    surfaceVariant = ToplandSurfaceVariant,
    onSurfaceVariant = ToplandTextSecondary
  )

@Composable
fun MyApplicationTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  // Dynamic color is disabled by default to preserve the brand's premium Purple & Red visual identities
  dynamicColor: Boolean = false,
  content: @Composable () -> Unit,
) {
  val colorScheme =
    when {
      dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
        val context = LocalContext.current
        if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
      }

      darkTheme -> DarkColorScheme
      else -> LightColorScheme
    }

  MaterialTheme(colorScheme = colorScheme, typography = Typography, content = content)
}
