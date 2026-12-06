package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Immutable
data class WoodlandSemanticColors(
  val illustrationCanvas: Color,
  val metaphorBackground: Color,
  val metaphorBorder: Color,
  val goldenRuleBackground: Color,
  val goldenRuleText: Color,
  val inflationAccent: Color,
  val inflationContainer: Color,
  val forecastBlue: Color,
  val forecastContainer: Color,
  val acornGold: Color,
  val terracottaAccent: Color,
  val trailLine: Color,
  val cardBorder: Color,
)

private val LightWoodlandSemantic =
  WoodlandSemanticColors(
    illustrationCanvas = IllustrationIvory,
    metaphorBackground = GoldenOchreSoft,
    metaphorBorder = Color(0xFFE2CCA0),
    goldenRuleBackground = ForestGreenContainer,
    goldenRuleText = OnForestGreenContainer,
    inflationAccent = BerryRed,
    inflationContainer = BerryRedSoft,
    forecastBlue = SkySlate,
    forecastContainer = SkySlateSoft,
    acornGold = GoldenOchre,
    terracottaAccent = TerracottaCopper,
    trailLine = Color(0xFFD0C5AE),
    cardBorder = ParchmentBorder,
  )

val LocalWoodlandColors = staticCompositionLocalOf { LightWoodlandSemantic }

private val LightColorScheme =
  lightColorScheme(
    primary = ForestGreen,
    onPrimary = Color.White,
    primaryContainer = ForestGreenContainer,
    onPrimaryContainer = OnForestGreenContainer,
    secondary = BarkBrownWarm,
    onSecondary = Color.White,
    secondaryContainer = TerracottaSoft,
    onSecondaryContainer = OnBarkBrownContainer,
    tertiary = GoldenOchre,
    onTertiary = Color.White,
    tertiaryContainer = GoldenOchreSoft,
    onTertiaryContainer = OnGoldenOchreContainer,
    background = WarmCream,
    onBackground = InkCharcoal,
    surface = ParchmentCard,
    onSurface = InkCharcoal,
    surfaceVariant = ParchmentTonal,
    onSurfaceVariant = InkMuted,
    outline = ParchmentBorder,
    error = BerryRed,
    onError = Color.White,
    errorContainer = BerryRedSoft,
    onErrorContainer = Color(0xFF4D150F),
  )

val WoodlandShapes =
  Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(28.dp),
  )

@Composable
fun InPocheGhiandeTheme(
  content: @Composable () -> Unit,
) {
  CompositionLocalProvider(LocalWoodlandColors provides LightWoodlandSemantic) {
    MaterialTheme(
      colorScheme = LightColorScheme,
      typography = AppTypography,
      shapes = WoodlandShapes,
      content = content,
    )
  }
}
