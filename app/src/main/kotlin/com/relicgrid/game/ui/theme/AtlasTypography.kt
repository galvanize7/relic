package com.relicgrid.game.ui.theme

import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.relicgrid.game.R

/**
 * Engraved adventurous display font (Cinzel, SIL OFL-1.1) for titles, city plaques,
 * Relic names, stamps, and celebration callouts.
 */
val AtlasDisplayFont = FontFamily(
    Font(R.font.cinzel_semibold, FontWeight.Normal),
    Font(R.font.cinzel_semibold, FontWeight.Medium),
    Font(R.font.cinzel_semibold, FontWeight.SemiBold),
    Font(R.font.cinzel_bold, FontWeight.Bold),
    Font(R.font.cinzel_extrabold, FontWeight.ExtraBold)
)

/**
 * Warm, rounded hybrid-casual game UI font (Baloo 2, SIL OFL-1.1) for scores, buttons,
 * Relic descriptions, rules, and HUD labels.
 */
val AtlasGameFont = FontFamily(
    Font(R.font.baloo2_medium, FontWeight.Normal),
    Font(R.font.baloo2_medium, FontWeight.Medium),
    Font(R.font.baloo2_semibold, FontWeight.SemiBold),
    Font(R.font.baloo2_bold, FontWeight.Bold),
    Font(R.font.baloo2_extrabold, FontWeight.ExtraBold)
)

private val AtlasTypography = Typography(
    displayLarge = TextStyle(fontFamily = AtlasDisplayFont, fontWeight = FontWeight.ExtraBold, fontSize = 36.sp),
    displayMedium = TextStyle(fontFamily = AtlasDisplayFont, fontWeight = FontWeight.Bold, fontSize = 28.sp),
    displaySmall = TextStyle(fontFamily = AtlasDisplayFont, fontWeight = FontWeight.Bold, fontSize = 24.sp),
    headlineLarge = TextStyle(fontFamily = AtlasDisplayFont, fontWeight = FontWeight.Bold, fontSize = 22.sp),
    headlineMedium = TextStyle(fontFamily = AtlasDisplayFont, fontWeight = FontWeight.Bold, fontSize = 20.sp),
    headlineSmall = TextStyle(fontFamily = AtlasDisplayFont, fontWeight = FontWeight.SemiBold, fontSize = 18.sp),
    titleLarge = TextStyle(fontFamily = AtlasGameFont, fontWeight = FontWeight.Bold, fontSize = 18.sp),
    titleMedium = TextStyle(fontFamily = AtlasGameFont, fontWeight = FontWeight.SemiBold, fontSize = 15.sp),
    titleSmall = TextStyle(fontFamily = AtlasGameFont, fontWeight = FontWeight.SemiBold, fontSize = 13.sp),
    bodyLarge = TextStyle(fontFamily = AtlasGameFont, fontWeight = FontWeight.Medium, fontSize = 15.sp),
    bodyMedium = TextStyle(fontFamily = AtlasGameFont, fontWeight = FontWeight.Medium, fontSize = 13.sp),
    bodySmall = TextStyle(fontFamily = AtlasGameFont, fontWeight = FontWeight.Medium, fontSize = 11.5.sp),
    labelLarge = TextStyle(fontFamily = AtlasGameFont, fontWeight = FontWeight.Bold, fontSize = 13.sp),
    labelMedium = TextStyle(fontFamily = AtlasGameFont, fontWeight = FontWeight.Bold, fontSize = 11.sp),
    labelSmall = TextStyle(fontFamily = AtlasGameFont, fontWeight = FontWeight.Bold, fontSize = 9.5.sp)
)

/**
 * Root theme wrapper that applies [AtlasGameFont] via [ProvideTextStyle] so even bare
 * `Text(...)` composables outside a Material `Surface` use the warm game font instead of Roboto.
 */
@Composable
fun AtlasGridTheme(content: @Composable () -> Unit) {
    MaterialTheme(typography = AtlasTypography) {
        ProvideTextStyle(LocalTextStyle.current.copy(fontFamily = AtlasGameFont)) {
            content()
        }
    }
}
