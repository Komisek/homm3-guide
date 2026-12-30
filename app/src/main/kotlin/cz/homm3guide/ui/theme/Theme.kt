// MIT License - see LICENSE in the repository root.
// Copyright (c) 2026 Pavel Rypien

package cz.homm3guide.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cz.homm3guide.content.Tier
import cz.homm3guide.data.ThemeMode

// Deep green, brass and slate blue: colours of our own, not the frames of the official cards.

private val LightColors = lightColorScheme(
    primary = Color(0xFF1B5E5A),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFBFE8E3),
    onPrimaryContainer = Color(0xFF00201E),
    inversePrimary = Color(0xFF8CD0C9),
    secondary = Color(0xFF7A5900),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFFFDF9B),
    onSecondaryContainer = Color(0xFF261A00),
    tertiary = Color(0xFF3E5F90),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFD6E3FF),
    onTertiaryContainer = Color(0xFF001B3D),
    error = Color(0xFFBA1A1A),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFFFDAD6),
    onErrorContainer = Color(0xFF410002),
    background = Color(0xFFF6FAF9),
    onBackground = Color(0xFF171D1C),
    surface = Color(0xFFF6FAF9),
    onSurface = Color(0xFF171D1C),
    surfaceVariant = Color(0xFFDAE5E3),
    onSurfaceVariant = Color(0xFF3F4948),
    outline = Color(0xFF6F7978),
    outlineVariant = Color(0xFFBEC9C7),
    inverseSurface = Color(0xFF2B3231),
    inverseOnSurface = Color(0xFFECF2F0),
    surfaceTint = Color(0xFF1B5E5A),
    surfaceBright = Color(0xFFF6FAF9),
    surfaceDim = Color(0xFFD6DBDA),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFF1F4F3),
    surfaceContainer = Color(0xFFEBEFEE),
    surfaceContainerHigh = Color(0xFFE5E9E8),
    surfaceContainerHighest = Color(0xFFDFE3E2),
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFF8CD0C9),
    onPrimary = Color(0xFF003733),
    primaryContainer = Color(0xFF00504B),
    onPrimaryContainer = Color(0xFFBFE8E3),
    inversePrimary = Color(0xFF1B5E5A),
    secondary = Color(0xFFE9C16C),
    onSecondary = Color(0xFF402D00),
    secondaryContainer = Color(0xFF5C4200),
    onSecondaryContainer = Color(0xFFFFDF9B),
    tertiary = Color(0xFFA9C7FF),
    onTertiary = Color(0xFF07305F),
    tertiaryContainer = Color(0xFF254777),
    onTertiaryContainer = Color(0xFFD6E3FF),
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
    errorContainer = Color(0xFF93000A),
    onErrorContainer = Color(0xFFFFDAD6),
    background = Color(0xFF0E1514),
    onBackground = Color(0xFFDDE4E2),
    surface = Color(0xFF0E1514),
    onSurface = Color(0xFFDDE4E2),
    surfaceVariant = Color(0xFF3F4948),
    onSurfaceVariant = Color(0xFFBEC9C7),
    outline = Color(0xFF899391),
    outlineVariant = Color(0xFF3F4948),
    inverseSurface = Color(0xFFDDE4E2),
    inverseOnSurface = Color(0xFF2B3231),
    surfaceTint = Color(0xFF8CD0C9),
    surfaceBright = Color(0xFF343B3A),
    surfaceDim = Color(0xFF0E1514),
    surfaceContainerLowest = Color(0xFF090F0F),
    surfaceContainerLow = Color(0xFF171D1C),
    surfaceContainer = Color(0xFF1B2120),
    surfaceContainerHigh = Color(0xFF252B2A),
    surfaceContainerHighest = Color(0xFF303635),
)

/** Colours with a meaning in the game. The meaning is always written out as well, never carried by the colour alone. */
@Immutable
data class GameColors(
    val bronze: Color,
    val silver: Color,
    val gold: Color,
    val azure: Color,
    val onTier: Color,
    val attacker: Color,
    val defender: Color,
    val good: Color,
) {
    fun of(tier: Tier): Color = when (tier) {
        Tier.BRONZE -> bronze
        Tier.SILVER -> silver
        Tier.GOLD -> gold
        Tier.AZURE -> azure
    }
}

private val LightGameColors = GameColors(
    bronze = Color(0xFFB0672F),
    silver = Color(0xFF8C979E),
    gold = Color(0xFFD9A520),
    azure = Color(0xFF3C7FD0),
    onTier = Color(0xFF11181A),
    attacker = Color(0xFF9C3B1F),
    defender = Color(0xFF3E5F90),
    good = Color(0xFF2F6B2F),
)

private val DarkGameColors = GameColors(
    bronze = Color(0xFFD28A52),
    silver = Color(0xFFB4BEC4),
    gold = Color(0xFFE9C16C),
    azure = Color(0xFF7FB2F2),
    onTier = Color(0xFF11181A),
    attacker = Color(0xFFFFB59D),
    defender = Color(0xFFA9C7FF),
    good = Color(0xFF9AD694),
)

val LocalGameColors = staticCompositionLocalOf { LightGameColors }

private val GuideShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(18.dp),
    extraLarge = RoundedCornerShape(26.dp),
)

private val GuideTypography = Typography().run {
    copy(
        headlineSmall = headlineSmall.copy(fontWeight = FontWeight.SemiBold),
        titleLarge = titleLarge.copy(fontWeight = FontWeight.SemiBold),
        titleMedium = titleMedium.copy(fontWeight = FontWeight.SemiBold, letterSpacing = 0.sp),
        titleSmall = titleSmall.copy(fontWeight = FontWeight.SemiBold),
        // Rules are read at arm's length from a table: a little larger and airier than the default.
        bodyLarge = bodyLarge.copy(lineHeight = 25.sp, letterSpacing = 0.15.sp),
        bodyMedium = bodyMedium.copy(fontSize = 15.sp, lineHeight = 21.sp, letterSpacing = 0.1.sp),
    )
}

@Composable
@ReadOnlyComposable
fun isDark(mode: ThemeMode): Boolean = when (mode) {
    ThemeMode.SYSTEM -> isSystemInDarkTheme()
    ThemeMode.LIGHT -> false
    ThemeMode.DARK -> true
}

@Composable
fun GuideTheme(dark: Boolean, content: @Composable () -> Unit) {
    val colors: ColorScheme = if (dark) DarkColors else LightColors
    CompositionLocalProvider(LocalGameColors provides if (dark) DarkGameColors else LightGameColors) {
        MaterialTheme(colorScheme = colors, shapes = GuideShapes, typography = GuideTypography, content = content)
    }
}
