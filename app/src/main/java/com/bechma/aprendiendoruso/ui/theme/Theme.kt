package com.bechma.aprendiendoruso.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat

/**
 * Colores semánticos sensibles al modo claro/oscuro (alto contraste WCAG AAA).
 * El rojo se reserva exclusivamente para `MaterialTheme.colorScheme.error` / `errorContainer`.
 */
data class AppSemanticColors(
    val success: Color,
    val onSuccess: Color,
    val successContainer: Color,
    val onSuccessContainer: Color
)

private val LightSemanticColors = AppSemanticColors(
    success = Color(0xFF146C43),
    onSuccess = Color(0xFFFFFFFF),
    successContainer = Color(0xFFD4F3E2),
    onSuccessContainer = Color(0xFF07351F)
)

private val DarkSemanticColors = AppSemanticColors(
    success = Color(0xFF6EE7A8),
    onSuccess = Color(0xFF04381E),
    successContainer = Color(0xFF12452B),
    onSuccessContainer = Color(0xFFD4F7E4)
)

val LocalAppSemanticColors = staticCompositionLocalOf { LightSemanticColors }

// Paleta equilibrada en azul cobalto + verde azulado báltico + ámbar cálido (sin rojo fuera de errores)
private val LightColors = lightColorScheme(
    primary = Color(0xFF1B4985),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFDAE6FA),
    onPrimaryContainer = Color(0xFF0B2245),
    secondary = Color(0xFF1B6573),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFD2EFF4),
    onSecondaryContainer = Color(0xFF072D35),
    tertiary = Color(0xFF8C5E00),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFFDECC8),
    onTertiaryContainer = Color(0xFF2E1D00),
    error = Color(0xFFBA1A1A),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFFFDAD6),
    onErrorContainer = Color(0xFF410002),
    background = Color(0xFFF8F7F4),
    onBackground = Color(0xFF171C24),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF171C24),
    surfaceVariant = Color(0xFFE9ECF0),
    onSurfaceVariant = Color(0xFF4A5362),
    outline = Color(0xFFBCC2CC)
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFF9EC5FF),
    onPrimary = Color(0xFF08244D),
    primaryContainer = Color(0xFF1B3B6B),
    onPrimaryContainer = Color(0xFFDCE9FF),
    secondary = Color(0xFF86D4E3),
    onSecondary = Color(0xFF05333C),
    secondaryContainer = Color(0xFF164652),
    onSecondaryContainer = Color(0xFFD4F2F8),
    tertiary = Color(0xFFF2C46D),
    onTertiary = Color(0xFF3F2800),
    tertiaryContainer = Color(0xFF5A3C00),
    onTertiaryContainer = Color(0xFFFFEBBE),
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
    errorContainer = Color(0xFF7A1919),
    onErrorContainer = Color(0xFFFFDAD6),
    background = Color(0xFF10151E),
    onBackground = Color(0xFFEEF2F7),
    surface = Color(0xFF181F2C),
    onSurface = Color(0xFFEEF2F7),
    surfaceVariant = Color(0xFF252E3F),
    onSurfaceVariant = Color(0xFFC4CDDC),
    outline = Color(0xFF4F5B73)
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
    val semantics = if (darkTheme) DarkSemanticColors else LightSemanticColors
    CompositionLocalProvider(LocalAppSemanticColors provides semantics) {
        MaterialTheme(
            colorScheme = if (darkTheme) DarkColors else LightColors,
            typography = AppTypography,
            content = content
        )
    }
}
