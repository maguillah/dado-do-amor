package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val ColorBorderMuted = androidx.compose.ui.graphics.Color(0xFF4B2B36)

private val DadoAmorColorScheme = darkColorScheme(
    primary = ChampagneGold,
    onPrimary = VelvetNight,
    primaryContainer = AntiqueBronze,
    onPrimaryContainer = ChampagneGoldBright,
    secondary = RoseBlush,
    onSecondary = VelvetNight,
    secondaryContainer = RoseSoftContainer,
    onSecondaryContainer = WarmIvory,
    tertiary = ChampagneGoldBright,
    onTertiary = VelvetNight,
    background = VelvetNight,
    onBackground = WarmIvory,
    surface = VelvetDeep,
    onSurface = WarmIvory,
    surfaceVariant = VelvetCard,
    onSurfaceVariant = SoftIvory,
    surfaceContainerLowest = VelvetNight,
    surfaceContainerLow = VelvetDeep,
    surfaceContainer = VelvetCard,
    surfaceContainerHigh = VelvetCardElevated,
    surfaceContainerHighest = VelvetWine,
    outline = VelvetBorder,
    outlineVariant = ColorBorderMuted,
    error = ErrorSoftRose,
    onError = VelvetNight,
    errorContainer = ErrorContainerWine,
    onErrorContainer = WarmIvory
)

val DadoAmorShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(36.dp)
)

@Composable
fun DadoDoAmorTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = DadoAmorColorScheme,
        typography = AppTypography,
        shapes = DadoAmorShapes,
        content = content
    )
}
