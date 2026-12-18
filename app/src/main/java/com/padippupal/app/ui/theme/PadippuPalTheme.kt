package com.padippupal.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

enum class ThemeMode(val storageKey: String, val label: String) {
    SYSTEM("system", "System"),
    LIGHT("light", "Light"),
    DARK("dark", "Dark");

    companion object {
        fun fromStorage(raw: String?): ThemeMode =
            entries.firstOrNull { it.storageKey.equals(raw?.trim(), ignoreCase = true) } ?: SYSTEM
    }
}

@Immutable
data class PadippuPalPalette(
    val isDark: Boolean,
    val canvas: Color,
    val surface: Color,
    val surfaceElevated: Color,
    val surfaceSubtle: Color,
    val hairline: Color,
    val inkPrimary: Color,
    val inkSecondary: Color,
    val inkMuted: Color,
    val heroSurface: Color,
    val heroOnSurface: Color,
    val heroSubtext: Color,
    val heroPillSurface: Color,
    val heroPillText: Color,
    val heroCtaSurface: Color,
    val heroCtaText: Color,
    val heroOrnament: Color,
    val accent: Color,
    val accentSoft: Color,
    val accentOnSoft: Color,
    val terracottaSoft: Color,
    val terracottaInk: Color,
    val sageSoft: Color,
    val sageInk: Color,
    val navPillSurface: Color,
    val navPillBorder: Color,
    val navActiveContainer: Color,
    val navActiveContent: Color,
    val navInactiveContent: Color
)

val BotanicalSageLightPalette = PadippuPalPalette(
    isDark = false,
    canvas = Color(0xFFF7F6F2),
    surface = Color(0xFFFFFFFF),
    surfaceElevated = Color(0xFFFFFFFF),
    surfaceSubtle = Color(0xFFEFEDE6),
    hairline = Color(0xFFE6E3DB),
    inkPrimary = Color(0xFF1D2420),
    inkSecondary = Color(0xFF56605A),
    inkMuted = Color(0xFF7B857F),
    heroSurface = Color(0xFF203831),
    heroOnSurface = Color(0xFFFFFFFF),
    heroSubtext = Color(0xFFC4D3CC),
    heroPillSurface = Color(0xFFDDE8E1),
    heroPillText = Color(0xFF213C34),
    heroCtaSurface = Color(0xFFE9EFE6),
    heroCtaText = Color(0xFF1A312A),
    heroOrnament = Color(0xFF315248),
    accent = Color(0xFF254D41),
    accentSoft = Color(0xFFE4EFE8),
    accentOnSoft = Color(0xFF203E35),
    terracottaSoft = Color(0xFFEBCCB9),
    terracottaInk = Color(0xFF7D452D),
    sageSoft = Color(0xFFC4D8CC),
    sageInk = Color(0xFF23473C),
    navPillSurface = Color(0xFFFFFFFF),
    navPillBorder = Color(0xFFE7E4DC),
    navActiveContainer = Color(0xFFE4EFE8),
    navActiveContent = Color(0xFF1E3C33),
    navInactiveContent = Color(0xFF6B756F)
)

val BotanicalSageDarkPalette = PadippuPalPalette(
    isDark = true,
    canvas = Color(0xFF111815),
    surface = Color(0xFF18221E),
    surfaceElevated = Color(0xFF1E2B26),
    surfaceSubtle = Color(0xFF22302A),
    hairline = Color(0xFF2A3933),
    inkPrimary = Color(0xFFF1F3EF),
    inkSecondary = Color(0xFFA7B5AD),
    inkMuted = Color(0xFF7D8E85),
    heroSurface = Color(0xFF213A32),
    heroOnSurface = Color(0xFFF4F7F4),
    heroSubtext = Color(0xFFBBD0C6),
    heroPillSurface = Color(0xFF2E4E44),
    heroPillText = Color(0xFFD9EBE2),
    heroCtaSurface = Color(0xFFE4EFE8),
    heroCtaText = Color(0xFF172D26),
    heroOrnament = Color(0xFF33584C),
    accent = Color(0xFF8CC5AB),
    accentSoft = Color(0xFF223931),
    accentOnSoft = Color(0xFFCDE5D8),
    terracottaSoft = Color(0xFF3B2B24),
    terracottaInk = Color(0xFFE3A98E),
    sageSoft = Color(0xFF233830),
    sageInk = Color(0xFFA3D2BC),
    navPillSurface = Color(0xFF1B2722),
    navPillBorder = Color(0xFF2C3D36),
    navActiveContainer = Color(0xFF274238),
    navActiveContent = Color(0xFFD7ECE1),
    navInactiveContent = Color(0xFF8E9E96)
)

val LocalPadippuPalPalette = staticCompositionLocalOf { BotanicalSageLightPalette }

private val PadippuPalTypography = Typography(
    displaySmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 28.sp,
        lineHeight = 34.sp,
        letterSpacing = (-0.4).sp
    ),
    headlineMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 24.sp,
        lineHeight = 30.sp,
        letterSpacing = (-0.3).sp
    ),
    titleLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 19.sp,
        lineHeight = 25.sp,
        letterSpacing = (-0.2).sp
    ),
    titleMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 15.sp,
        lineHeight = 21.sp
    ),
    bodyLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 15.sp,
        lineHeight = 22.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 13.sp,
        lineHeight = 19.sp
    ),
    labelLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        lineHeight = 18.sp
    ),
    labelMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 16.sp
    ),
    labelSmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 11.sp,
        lineHeight = 14.sp,
        letterSpacing = 0.8.sp
    )
)

fun formatBoardBadge(board: String): String {
    val trimmed = board.trim()
    return when {
        trimmed.equals("Tamil Nadu State Board", ignoreCase = true) -> "TN Board"
        trimmed.isBlank() -> "CBSE"
        else -> trimmed
    }
}

@Composable
fun PadippuPalTheme(
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    content: @Composable () -> Unit
) {
    val useDark = when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }
    val palette = if (useDark) BotanicalSageDarkPalette else BotanicalSageLightPalette
    val colorScheme = if (useDark) {
        darkColorScheme(
            primary = palette.accent,
            onPrimary = palette.heroCtaText,
            primaryContainer = palette.accentSoft,
            onPrimaryContainer = palette.accentOnSoft,
            secondary = palette.sageInk,
            onSecondary = palette.canvas,
            background = palette.canvas,
            onBackground = palette.inkPrimary,
            surface = palette.surface,
            onSurface = palette.inkPrimary,
            surfaceVariant = palette.surfaceSubtle,
            onSurfaceVariant = palette.inkSecondary,
            outline = palette.hairline
        )
    } else {
        lightColorScheme(
            primary = palette.accent,
            onPrimary = Color.White,
            primaryContainer = palette.accentSoft,
            onPrimaryContainer = palette.accentOnSoft,
            secondary = palette.terracottaInk,
            onSecondary = Color.White,
            background = palette.canvas,
            onBackground = palette.inkPrimary,
            surface = palette.surface,
            onSurface = palette.inkPrimary,
            surfaceVariant = palette.surfaceSubtle,
            onSurfaceVariant = palette.inkSecondary,
            outline = palette.hairline
        )
    }

    CompositionLocalProvider(LocalPadippuPalPalette provides palette) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = PadippuPalTypography,
            content = content
        )
    }
}

object PadippuPal {
    val palette: PadippuPalPalette
        @Composable get() = LocalPadippuPalPalette.current
}
