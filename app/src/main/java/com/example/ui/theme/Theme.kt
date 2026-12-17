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

private val LightColors = lightColorScheme(
  primary = IndigoInk,
  onPrimary = Color.White,
  primaryContainer = IndigoSurfaceTint,
  onPrimaryContainer = BrandCobalt,
  secondary = EmeraldTeal,
  onSecondary = Color.White,
  secondaryContainer = EmeraldTealLight,
  onSecondaryContainer = Color(0xFF065F46),
  tertiary = SaffronAmber,
  onTertiary = Color.White,
  tertiaryContainer = SaffronAmberLight,
  onTertiaryContainer = Color(0xFF78350F),
  background = CanvasIvory,
  onBackground = TextSlatePrimary,
  surface = SurfaceWhite,
  onSurface = TextSlatePrimary,
  surfaceVariant = SurfaceMuted,
  onSurfaceVariant = TextSlateSecondary,
  outline = HairlineBorder,
  outlineVariant = Color(0xFFCBD5E1),
  error = DangerCrimson,
  onError = Color.White,
  errorContainer = DangerSoft,
  onErrorContainer = Color(0xFF7F1D1D),
)

private val DarkColors = darkColorScheme(
  primary = DarkPrimary,
  onPrimary = Color(0xFF061A36),
  primaryContainer = Color(0xFF1E3A5F),
  onPrimaryContainer = Color(0xFFDCEAFE),
  secondary = DarkSecondary,
  onSecondary = Color(0xFF022C22),
  secondaryContainer = Color(0xFF065F46),
  onSecondaryContainer = Color(0xFFD1FAE5),
  tertiary = DarkTertiary,
  onTertiary = Color(0xFF451A03),
  tertiaryContainer = Color(0xFF78350F),
  onTertiaryContainer = Color(0xFFFEF3C7),
  background = DarkBackground,
  onBackground = DarkTextPrimary,
  surface = DarkSurface,
  onSurface = DarkTextPrimary,
  surfaceVariant = DarkSurfaceVariant,
  onSurfaceVariant = DarkTextSecondary,
  outline = Color(0xFF28354D),
  outlineVariant = Color(0xFF475569),
  error = Color(0xFFFCA5A5),
  onError = Color(0xFF7F1D1D),
  errorContainer = Color(0xFF7F1D1D),
  onErrorContainer = Color(0xFFFEE2E2),
)

// Refined architectural radii (avoids oversized rounded bubbles)
val SchoolScopeShapes = Shapes(
  small = RoundedCornerShape(8.dp),
  medium = RoundedCornerShape(12.dp),
  large = RoundedCornerShape(16.dp),
  extraLarge = RoundedCornerShape(20.dp),
)

@Composable
fun SchoolScopeTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  content: @Composable () -> Unit,
) {
  MaterialTheme(
    colorScheme = if (darkTheme) DarkColors else LightColors,
    typography = SchoolScopeTypography,
    shapes = SchoolScopeShapes,
    content = content,
  )
}
