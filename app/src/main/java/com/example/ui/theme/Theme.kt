package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val DarkColorScheme =
  darkColorScheme(
    primary = DarkPrimary,
    onPrimary = DarkOnPrimary,
    primaryContainer = SlsuBlue,
    onPrimaryContainer = Color(0xFFD9E8FA),
    secondary = DarkSecondary,
    onSecondary = DarkOnSecondary,
    secondaryContainer = Color(0xFF004F59),
    onSecondaryContainer = SlsuCyanContainer,
    tertiary = SlsuCyanBright,
    background = DarkBackground,
    onBackground = Color(0xFFEAF2FC),
    surface = DarkSurface,
    onSurface = Color(0xFFEAF2FC),
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = Color(0xFFB0C4DB),
    outline = DarkOutline,
    error = Color(0xFFF87171),
    onError = Color(0xFF450A0A),
    errorContainer = Color(0xFF7F1D1D),
    onErrorContainer = Color(0xFFFEE2E2),
  )

private val LightColorScheme =
  lightColorScheme(
    primary = SlsuBlue,
    onPrimary = Color.White,
    primaryContainer = SlsuBlueContainer,
    onPrimaryContainer = OnSlsuBlueContainer,
    secondary = SlsuCyan,
    onSecondary = Color.White,
    secondaryContainer = SlsuCyanContainer,
    onSecondaryContainer = OnSlsuCyanContainer,
    tertiary = SlsuBlueLight,
    onTertiary = Color.White,
    background = WellnessBackground,
    onBackground = TextPrimary,
    surface = WellnessSurface,
    onSurface = TextPrimary,
    surfaceVariant = WellnessSurfaceVariant,
    onSurfaceVariant = TextSecondary,
    outline = WellnessOutline,
    error = ErrorRed,
    onError = Color.White,
    errorContainer = ErrorRedContainer,
    onErrorContainer = OnErrorRedContainer,
  )

val WellnessShapes =
  Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp),
  )

@Composable
fun SlsuWellnessTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  content: @Composable () -> Unit,
) {
  val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

  MaterialTheme(
    colorScheme = colorScheme,
    typography = Typography,
    shapes = WellnessShapes,
    content = content,
  )
}
