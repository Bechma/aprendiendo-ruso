package com.bechma.aprendiendoruso.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat

// Paleta editorial inspirada en porcelana Gzhel (azul cobalto), carmesí tradicional y papel cálido
val CobaltPrimary = Color(0xFF1B3B6F)
val CobaltContainer = Color(0xFFD8E4F8)
val OnCobaltContainer = Color(0xFF0B1F42)

val KremlinCrimson = Color(0xFFB4232A)
val CrimsonContainer = Color(0xFFFFDAD8)
val OnCrimsonContainer = Color(0xFF410005)

val AmberGold = Color(0xFF9A6700)
val AmberContainer = Color(0xFFFFECC2)
val OnAmberContainer = Color(0xFF321E00)

val ForestSuccess = Color(0xFF1B6E43)
val ForestSuccessContainer = Color(0xFFD2F5E0)

val WarmSurface = Color(0xFFF9F7F2)
val WarmSurfaceVariant = Color(0xFFECE8DE)
val InkOnSurface = Color(0xFF181C24)
val InkMuted = Color(0xFF565E6D)

private val LightColors = lightColorScheme(
    primary = CobaltPrimary,
    onPrimary = Color.White,
    primaryContainer = CobaltContainer,
    onPrimaryContainer = OnCobaltContainer,
    secondary = KremlinCrimson,
    onSecondary = Color.White,
    secondaryContainer = CrimsonContainer,
    onSecondaryContainer = OnCrimsonContainer,
    tertiary = AmberGold,
    onTertiary = Color.White,
    tertiaryContainer = AmberContainer,
    onTertiaryContainer = OnAmberContainer,
    background = WarmSurface,
    onBackground = InkOnSurface,
    surface = Color(0xFFFFFFFF),
    onSurface = InkOnSurface,
    surfaceVariant = WarmSurfaceVariant,
    onSurfaceVariant = InkMuted,
    outline = Color(0xFFC9C4B8)
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFFACC7FF),
    onPrimary = Color(0xFF0A2A5E),
    primaryContainer = Color(0xFF1E3F77),
    onPrimaryContainer = Color(0xFFD8E4F8),
    secondary = Color(0xFFFFB3B0),
    onSecondary = Color(0xFF68000E),
    secondaryContainer = Color(0xFF8C141D),
    onSecondaryContainer = Color(0xFFFFDAD8),
    tertiary = Color(0xFFF6C564),
    onTertiary = Color(0xFF472C00),
    tertiaryContainer = Color(0xFF644100),
    onTertiaryContainer = Color(0xFFFFECC2),
    background = Color(0xFF11151E),
    onBackground = Color(0xFFECEFF4),
    surface = Color(0xFF181E2B),
    onSurface = Color(0xFFECEFF4),
    surfaceVariant = Color(0xFF252D3F),
    onSurfaceVariant = Color(0xFFB5BECE),
    outline = Color(0xFF465066)
)

private val AppTypography = Typography(
    headlineLarge = TextStyle(
        fontSize = 28.sp,
        lineHeight = 34.sp,
        fontWeight = FontWeight.Bold
    ),
    headlineMedium = TextStyle(
        fontSize = 22.sp,
        lineHeight = 28.sp,
        fontWeight = FontWeight.Bold
    ),
    titleLarge = TextStyle(
        fontSize = 19.sp,
        lineHeight = 25.sp,
        fontWeight = FontWeight.SemiBold
    ),
    titleMedium = TextStyle(
        fontSize = 16.sp,
        lineHeight = 22.sp,
        fontWeight = FontWeight.SemiBold
    ),
    bodyLarge = TextStyle(
        fontSize = 15.sp,
        lineHeight = 22.sp,
        fontWeight = FontWeight.Normal
    ),
    bodyMedium = TextStyle(
        fontSize = 14.sp,
        lineHeight = 20.sp,
        fontWeight = FontWeight.Normal
    ),
    labelLarge = TextStyle(
        fontSize = 14.sp,
        lineHeight = 18.sp,
        fontWeight = FontWeight.SemiBold
    ),
    labelMedium = TextStyle(
        fontSize = 12.sp,
        lineHeight = 16.sp,
        fontWeight = FontWeight.Medium
    )
)

@Composable
fun AprendiendoRusoTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                val controller = WindowCompat.getInsetsController(window, view)
                controller.isAppearanceLightStatusBars = !darkTheme
                controller.isAppearanceLightNavigationBars = !darkTheme
            }
        }
    }
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = AppTypography,
        content = content
    )
}
