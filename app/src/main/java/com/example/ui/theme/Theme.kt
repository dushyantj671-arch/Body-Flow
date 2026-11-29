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
data class BodyFlowExtendedColors(
    val accentLime: Color,
    val holdCyan: Color,
    val alertCoral: Color,
    val masteryGold: Color,
    val recoveryGreen: Color,
    val recoveryAmber: Color,
    val hairlineBorder: Color,
    val cardElevated: Color,
    val muscleBase: Color,
    val isDark: Boolean
)

val LocalBodyFlowColors = staticCompositionLocalOf {
    BodyFlowExtendedColors(
        accentLime = ElectricLime,
        holdCyan = SignalCyan,
        alertCoral = KineticCoral,
        masteryGold = MasteryGold,
        recoveryGreen = RecoveryGreen,
        recoveryAmber = RecoveryAmber,
        hairlineBorder = SlateBorder,
        cardElevated = GraphiteElevated,
        muscleBase = Color(0xFF28303D),
        isDark = true
    )
}

private val DarkColorScheme = darkColorScheme(
    primary = ElectricLime,
    onPrimary = ObsidianVoid,
    primaryContainer = ElectricLimeContainer,
    onPrimaryContainer = ElectricLime,
    secondary = SignalCyan,
    onSecondary = ObsidianVoid,
    secondaryContainer = SignalCyanContainer,
    onSecondaryContainer = SignalCyan,
    tertiary = KineticCoral,
    onTertiary = OffWhiteInk,
    tertiaryContainer = KineticCoralContainer,
    onTertiaryContainer = KineticCoral,
    background = ObsidianVoid,
    onBackground = OffWhiteInk,
    surface = CarbonSurface,
    onSurface = OffWhiteInk,
    surfaceVariant = GraphiteElevated,
    onSurfaceVariant = MutedSlateInk,
    surfaceContainerLowest = ObsidianVoid,
    surfaceContainerLow = Color(0xFF10141A),
    surfaceContainer = CarbonSurface,
    surfaceContainerHigh = GraphiteElevated,
    surfaceContainerHighest = Color(0xFF252D3B),
    outline = SlateBorder,
    outlineVariant = Color(0xFF1F2631),
    error = KineticCoral,
    onError = ObsidianVoid,
    errorContainer = KineticCoralContainer,
    onErrorContainer = KineticCoral
)

private val LightColorScheme = lightColorScheme(
    primary = VoltOlivePrimary,
    onPrimary = Color.White,
    primaryContainer = VoltLimeContainer,
    onPrimaryContainer = Color(0xFF253E06),
    secondary = LightCyan,
    onSecondary = Color.White,
    secondaryContainer = LightCyanContainer,
    onSecondaryContainer = Color(0xFF075985),
    tertiary = LightCoral,
    onTertiary = Color.White,
    tertiaryContainer = LightCoralContainer,
    onTertiaryContainer = Color(0xFF991B1B),
    background = ChalkBackground,
    onBackground = DeepCharcoalInk,
    surface = ChalkSurface,
    onSurface = DeepCharcoalInk,
    surfaceVariant = ChalkElevated,
    onSurfaceVariant = SecondarySlateInk,
    surfaceContainerLowest = ChalkSurface,
    surfaceContainerLow = Color(0xFFF8FAFC),
    surfaceContainer = ChalkSurface,
    surfaceContainerHigh = ChalkElevated,
    surfaceContainerHighest = Color(0xFFDFE7F1),
    outline = ChalkBorder,
    outlineVariant = Color(0xFFE2E8F0),
    error = LightCoral,
    onError = Color.White,
    errorContainer = LightCoralContainer,
    onErrorContainer = Color(0xFF991B1B)
)

private val DarkExtendedColors = BodyFlowExtendedColors(
    accentLime = ElectricLime,
    holdCyan = SignalCyan,
    alertCoral = KineticCoral,
    masteryGold = MasteryGold,
    recoveryGreen = RecoveryGreen,
    recoveryAmber = RecoveryAmber,
    hairlineBorder = SlateBorder,
    cardElevated = GraphiteElevated,
    muscleBase = Color(0xFF2B3442),
    isDark = true
)

private val LightExtendedColors = BodyFlowExtendedColors(
    accentLime = VoltOlivePrimary,
    holdCyan = LightCyan,
    alertCoral = LightCoral,
    masteryGold = Color(0xFFD97706),
    recoveryGreen = Color(0xFF16A34A),
    recoveryAmber = Color(0xFFD97706),
    hairlineBorder = ChalkBorder,
    cardElevated = ChalkElevated,
    muscleBase = Color(0xFFCBD5E1),
    isDark = false
)

val BodyFlowShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun BodyFlowTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val extendedColors = if (darkTheme) DarkExtendedColors else LightExtendedColors

    CompositionLocalProvider(LocalBodyFlowColors provides extendedColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = BodyFlowTypography,
            shapes = BodyFlowShapes,
            content = content
        )
    }
}
