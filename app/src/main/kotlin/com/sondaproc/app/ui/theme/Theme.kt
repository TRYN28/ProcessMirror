package com.sondaproc.app.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

@Immutable
data class SondaColors(
    val isDark: Boolean,
    val bg: Color,
    val surface: Color,
    val surfaceMuted: Color,
    val surfaceHighest: Color,
    val primary: Color,
    val onPrimary: Color,
    val primarySoft: Color,
    val secondary: Color,
    val secondarySoft: Color,
    val danger: Color,
    val dangerSoft: Color,
    val warning: Color,
    val warningSoft: Color,
    val textPrimary: Color,
    val textSecondary: Color
)

val SoftLightColors = SondaColors(
    isDark = false,
    bg = Color(0xFFF6F7F5),
    surface = Color(0xFFFFFFFF),
    surfaceMuted = Color(0xFFECEFE9),
    surfaceHighest = Color(0xFFE1E6DF),
    primary = Color(0xFF3D6B5E),
    onPrimary = Color(0xFFF7F9F8),
    primarySoft = Color(0xFFDCE7E2),
    secondary = Color(0xFF4F6D7A),
    secondarySoft = Color(0xFFDDE6EA),
    danger = Color(0xFFB85C52),
    dangerSoft = Color(0xFFF4E2DF),
    warning = Color(0xFFB5843D),
    warningSoft = Color(0xFFF5EBD8),
    textPrimary = Color(0xFF232826),
    textSecondary = Color(0xFF5D6763)
)

val SoftDarkColors = SondaColors(
    isDark = true,
    bg = Color(0xFF171A19),
    surface = Color(0xFF202423),
    surfaceMuted = Color(0xFF282D2B),
    surfaceHighest = Color(0xFF313735),
    primary = Color(0xFF7FA89B),
    onPrimary = Color(0xFF151918),
    primarySoft = Color(0xFF273631),
    secondary = Color(0xFF7E9CA8),
    secondarySoft = Color(0xFF263338),
    danger = Color(0xFFC97A72),
    dangerSoft = Color(0xFF3A2624),
    warning = Color(0xFFC9A063),
    warningSoft = Color(0xFF383022),
    textPrimary = Color(0xFFE4E8E6),
    textSecondary = Color(0xFF9AA39F)
)

val LocalSondaColors = staticCompositionLocalOf { SoftLightColors }

@Composable
fun SondaProcTheme(
    darkTheme: Boolean,
    content: @Composable () -> Unit
) {
    val palette = if (darkTheme) SoftDarkColors else SoftLightColors
    CompositionLocalProvider(LocalSondaColors provides palette) {
        content()
    }
}
