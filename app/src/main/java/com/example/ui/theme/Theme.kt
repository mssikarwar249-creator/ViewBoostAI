package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Immutable
data class StudioExtendedColors(
    val success: Color,
    val successContainer: Color,
    val warning: Color,
    val warningContainer: Color,
    val info: Color,
    val infoContainer: Color,
    val cardElevated: Color,
    val subtleBorder: Color,
)

private val DarkExtendedColors = StudioExtendedColors(
    success = EmeraldTertiary,
    successContainer = EmeraldSoft,
    warning = AmberSecondary,
    warningContainer = AmberSoft,
    info = SkyInfo,
    infoContainer = SkyInfoSoft,
    cardElevated = DarkSurfaceHigh,
    subtleBorder = DarkOutline,
)

private val LightExtendedColors = StudioExtendedColors(
    success = Color(0xFF059669),
    successContainer = EmeraldContainerLight,
    warning = Color(0xFFD97706),
    warningContainer = AmberContainerLight,
    info = SkyInfoLight,
    infoContainer = Color(0xFFE0F2FE),
    cardElevated = LightSurface,
    subtleBorder = LightOutlineVariant,
)

val LocalStudioColors = staticCompositionLocalOf { DarkExtendedColors }

private val ViewBoostDarkColorScheme = darkColorScheme(
    primary = VermilionPrimary,
    onPrimary = Color.White,
    primaryContainer = VermilionSoft,
    onPrimaryContainer = Color(0xFFFFB4AB),
    secondary = AmberSecondary,
    onSecondary = Color(0xFF1F1602),
    secondaryContainer = AmberSoft,
    onSecondaryContainer = Color(0xFFFDE68A),
    tertiary = EmeraldTertiary,
    onTertiary = Color(0xFF022C22),
    tertiaryContainer = EmeraldSoft,
    onTertiaryContainer = Color(0xFFA7F3D0),
    background = DarkBackground,
    onBackground = DarkOnBackground,
    surface = DarkSurface,
    onSurface = DarkOnSurface,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkOnSurfaceVariant,
    outline = DarkOutline,
    outlineVariant = DarkOutlineVariant,
    surfaceContainerLowest = Color(0xFF080C13),
    surfaceContainerLow = DarkSurface,
    surfaceContainer = Color(0xFF151E2D),
    surfaceContainerHigh = DarkSurfaceVariant,
    surfaceContainerHighest = DarkSurfaceHigh,
)

private val ViewBoostLightColorScheme = lightColorScheme(
    primary = VermilionDark,
    onPrimary = Color.White,
    primaryContainer = VermilionContainerLight,
    onPrimaryContainer = OnVermilionContainerLight,
    secondary = Color(0xFFB45309),
    onSecondary = Color.White,
    secondaryContainer = AmberContainerLight,
    onSecondaryContainer = OnAmberContainerLight,
    tertiary = Color(0xFF047857),
    onTertiary = Color.White,
    tertiaryContainer = EmeraldContainerLight,
    onTertiaryContainer = OnEmeraldContainerLight,
    background = LightBackground,
    onBackground = LightOnBackground,
    surface = LightSurface,
    onSurface = LightOnSurface,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightOnSurfaceVariant,
    outline = LightOutline,
    outlineVariant = LightOutlineVariant,
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color(0xFFFAFBFD),
    surfaceContainer = LightSurfaceVariant,
    surfaceContainerHigh = LightSurfaceHigh,
    surfaceContainerHighest = Color(0xFFDCE2EC),
)

val ViewBoostShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun ViewBoostTheme(
    darkTheme: Boolean = true,
    isHindi: Boolean = true,
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) ViewBoostDarkColorScheme else ViewBoostLightColorScheme
    val extendedColors = if (darkTheme) DarkExtendedColors else LightExtendedColors

    CompositionLocalProvider(LocalStudioColors provides extendedColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = viewBoostTypography(isHindi = isHindi),
            shapes = ViewBoostShapes,
            content = content,
        )
    }
}
