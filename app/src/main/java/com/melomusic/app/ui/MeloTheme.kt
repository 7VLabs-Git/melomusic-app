// File: app/src/main/java/com/melomusic/app/ui/MeloTheme.kt
package com.melomusic.app.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

enum class MeloThemeMode(val prefKey: String, val label: String) {
    DARK("dark", "Dark"),
    LIGHT("light", "Light"),
    SYSTEM("system", "System");

    companion object {
        fun fromPref(value: String?): MeloThemeMode =
            entries.firstOrNull { it.prefKey == value } ?: DARK
    }
}

/**
 * Neutral surface, background, text, border, and overlay tokens.
 * Accent colors, glows, and dynamic artwork gradients intentionally stay identical
 * between Dark and Light modes.
 */
@Immutable
data class MeloColors(
    val isLight: Boolean,
    val voidBg: Color,
    val deepSurface: Color,
    val cardSurface: Color,
    val cardSurfaceElevated: Color,
    val glassSurface: Color,
    val glassSubtle: Color,
    val glassStrong: Color,
    val divider: Color,
    val border: Color,
    val textPure: Color,
    val textMuted: Color,
    val textSubtle: Color,
    val navBg: Color,
    val navBorder: Color,
    val miniPlayerBg: Color,
    val miniPlayerBorder: Color,
    val sheetBg: Color,
    val sheetHandle: Color,
    val drawerBg: Color,
    val drawerCard: Color,
    val scrim: Color,
    val inputBg: Color,
    val chipBg: Color,
    val shimmerBase: Color,
    val shimmerHighlight: Color,
    val skeletonBg: Color
)

val DarkMeloColors = MeloColors(
    isLight = false,
    voidBg = Color(0xFF030304),
    deepSurface = Color(0xFF0D0D11),
    cardSurface = Color(0xFF141418),
    cardSurfaceElevated = Color(0xFF1C1C22),
    glassSurface = Color(0x18FFFFFF),
    glassSubtle = Color(0x0DFFFFFF),
    glassStrong = Color(0x28FFFFFF),
    divider = Color(0x14FFFFFF),
    border = Color(0x1AFFFFFF),
    textPure = Color(0xFFFFFFFF),
    textMuted = Color(0x9EFFFFFF),
    textSubtle = Color(0x60FFFFFF),
    navBg = Color(0xE60B0B0F),
    navBorder = Color(0x1FFFFFFF),
    miniPlayerBg = Color(0xF00E0E13),
    miniPlayerBorder = Color(0x22FFFFFF),
    sheetBg = Color(0xFF101014),
    sheetHandle = Color(0x3DFFFFFF),
    drawerBg = Color(0xFF0A0A11),
    drawerCard = Color(0xFF161622),
    scrim = Color(0xB3000000),
    inputBg = Color(0x14FFFFFF),
    chipBg = Color(0x18FFFFFF),
    shimmerBase = Color(0x18FFFFFF),
    shimmerHighlight = Color(0x38FFFFFF),
    skeletonBg = Color(0xFF16161C)
)

val LightMeloColors = MeloColors(
    isLight = true,
    voidBg = Color(0xFFF2F2F7),
    deepSurface = Color(0xFFFFFFFF),
    cardSurface = Color(0xFFFFFFFF),
    cardSurfaceElevated = Color(0xFFE9E9F0),
    glassSurface = Color(0x14000000),
    glassSubtle = Color(0x0A000000),
    glassStrong = Color(0x22000000),
    divider = Color(0x14000000),
    border = Color(0x1A000000),
    textPure = Color(0xFF0E0E14),
    textMuted = Color(0xFF4F4F5E),
    textSubtle = Color(0xFF7D7D8C),
    navBg = Color(0xF5FFFFFF),
    navBorder = Color(0x1A000000),
    miniPlayerBg = Color(0xF5FFFFFF),
    miniPlayerBorder = Color(0x1A000000),
    sheetBg = Color(0xFFFFFFFF),
    sheetHandle = Color(0x30000000),
    drawerBg = Color(0xFFDDDFEA),
    drawerCard = Color(0xFFECEEF5),
    scrim = Color(0x52000000),
    inputBg = Color(0x0E000000),
    chipBg = Color(0x12000000),
    shimmerBase = Color(0xFFE4E4EC),
    shimmerHighlight = Color(0xFFF5F5FA),
    skeletonBg = Color(0xFFE4E4EC)
)

val LocalMeloColors = staticCompositionLocalOf { DarkMeloColors }
val LocalIsLightMode = staticCompositionLocalOf { false }

object MeloTheme {
    val colors: MeloColors
        @Composable
        @ReadOnlyComposable
        get() = LocalMeloColors.current

    val isLight: Boolean
        @Composable
        @ReadOnlyComposable
        get() = LocalIsLightMode.current
}

/**
 * Forces dark palette locally for a subtree (e.g. fullscreen Immersive / Cinematic player).
 */
@Composable
fun ForceDarkMeloTheme(content: @Composable () -> Unit) {
    CompositionLocalProvider(
        LocalMeloColors provides DarkMeloColors,
        LocalIsLightMode provides false,
        content = content
    )
}
