package com.dharmatone.app.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

/**
 * Extended semantic color tokens supplementing Material 3 [androidx.compose.material3.ColorScheme].
 */
@Immutable
data class AppColors(
    val canvasBackground: Color,
    val cardSurface: Color,
    val cardBorder: Color,
    val elevatedSurface: Color,
    val inkPrimary: Color,
    val inkSecondary: Color,
    val inkMuted: Color,
    val accent: Color,
    val accentSoft: Color,
    val vermilion: Color,
    val jade: Color,
    val gold: Color,
    val success: Color,
    val warning: Color,
    val danger: Color
)

/**
 * Predefined "宣纸禅茶" light and "暗夜金莲" dark palettes with harmonious contrast.
 */
object AppPalette {
    val Light = AppColors(
        canvasBackground = Color(0xFFF7F2E7),
        cardSurface = Color(0xFFFFFCF5),
        cardBorder = Color(0xFFE4D9C5),
        elevatedSurface = Color(0xFFEEE6D5),
        inkPrimary = Color(0xFF241D17),
        inkSecondary = Color(0xFF625447),
        inkMuted = Color(0xFF9C8D7B),
        accent = Color(0xFFB83B2A),
        accentSoft = Color(0xFFFCEEE9),
        vermilion = Color(0xFFB83B2A),
        jade = Color(0xFF0D9488),
        gold = Color(0xFFA3701E),
        success = Color(0xFF059669),
        warning = Color(0xFFD97706),
        danger = Color(0xFFDC2626)
    )

    val Dark = AppColors(
        canvasBackground = Color(0xFF0B0908),
        cardSurface = Color(0xFF161210),
        cardBorder = Color(0xFF2E241C),
        elevatedSurface = Color(0xFF221B15),
        inkPrimary = Color(0xFFF6EFE2),
        inkSecondary = Color(0xFFC2B49E),
        inkMuted = Color(0xFF837563),
        accent = Color(0xFFE6B85C),
        accentSoft = Color(0xFF2B2113),
        vermilion = Color(0xFFC84B31),
        jade = Color(0xFF34D399),
        gold = Color(0xFFE6B85C),
        success = Color(0xFF34D399),
        warning = Color(0xFFF59E0B),
        danger = Color(0xFFF87171)
    )
}
