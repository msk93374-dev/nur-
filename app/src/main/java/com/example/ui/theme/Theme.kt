package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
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
data class NurSemanticColors(
    val success: Color,
    val successContainer: Color,
    val warning: Color,
    val warningContainer: Color,
    val danger: Color,
    val dangerContainer: Color,
    val info: Color,
    val infoContainer: Color
)

val LocalNurColors = staticCompositionLocalOf {
    NurSemanticColors(
        success = NurSuccess,
        successContainer = NurSuccessContainer,
        warning = NurWarning,
        warningContainer = NurWarningContainer,
        danger = NurError,
        dangerContainer = NurErrorContainer,
        info = NurInfo,
        infoContainer = NurInfoContainer
    )
}

private val LightColorScheme = lightColorScheme(
    primary = NurTealPrimary,
    onPrimary = Color.White,
    primaryContainer = NurTealContainer,
    onPrimaryContainer = NurOnTealContainer,
    secondary = NurAmberSecondary,
    onSecondary = Color.White,
    secondaryContainer = NurAmberContainer,
    onSecondaryContainer = NurOnAmberContainer,
    tertiary = NurIndigoTertiary,
    onTertiary = Color.White,
    tertiaryContainer = NurIndigoContainer,
    onTertiaryContainer = NurOnIndigoContainer,
    background = NurLightBackground,
    onBackground = NurOnLightSurface,
    surface = NurLightSurface,
    onSurface = NurOnLightSurface,
    surfaceVariant = NurLightSurfaceVariant,
    onSurfaceVariant = NurOnLightSurfaceVariant,
    outline = NurLightOutline,
    outlineVariant = NurLightOutlineVariant,
    error = NurError,
    onError = Color.White,
    errorContainer = NurErrorContainer,
    onErrorContainer = Color(0xFF7F1D1D)
)

private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFF5EEAD4),
    onPrimary = Color(0xFF042F2E),
    primaryContainer = Color(0xFF115E59),
    onPrimaryContainer = Color(0xFFCCFBF1),
    secondary = Color(0xFFFBBF24),
    onSecondary = Color(0xFF451A03),
    secondaryContainer = Color(0xFF78350F),
    onSecondaryContainer = Color(0xFFFEF3C7),
    tertiary = Color(0xFF93C5FD),
    onTertiary = Color(0xFF1E3A8A),
    tertiaryContainer = Color(0xFF1E40AF),
    onTertiaryContainer = Color(0xFFDBEAFE),
    background = NurDarkBackground,
    onBackground = NurOnDarkSurface,
    surface = NurDarkSurface,
    onSurface = NurOnDarkSurface,
    surfaceVariant = NurDarkSurfaceVariant,
    onSurfaceVariant = NurOnDarkSurfaceVariant,
    outline = NurDarkOutline,
    outlineVariant = Color(0xFF263B38),
    error = Color(0xFFF87171),
    onError = Color(0xFF7F1D1D),
    errorContainer = Color(0xFF7F1D1D),
    onErrorContainer = Color(0xFFFEE2E2)
)

private val NurShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun NurStoreTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    isBengali: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val semanticColors = if (darkTheme) {
        NurSemanticColors(
            success = Color(0xFF34D399),
            successContainer = Color(0xFF064E3B),
            warning = Color(0xFFFBBF24),
            warningContainer = Color(0xFF78350F),
            danger = Color(0xFFF87171),
            dangerContainer = Color(0xFF7F1D1D),
            info = Color(0xFF38BDF8),
            infoContainer = Color(0xFF0C4A6E)
        )
    } else {
        NurSemanticColors(
            success = NurSuccess,
            successContainer = NurSuccessContainer,
            warning = NurWarning,
            warningContainer = NurWarningContainer,
            danger = NurError,
            dangerContainer = NurErrorContainer,
            info = NurInfo,
            infoContainer = NurInfoContainer
        )
    }

    CompositionLocalProvider(LocalNurColors provides semanticColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = buildNurTypography(isBengali),
            shapes = NurShapes,
            content = content
        )
    }
}
