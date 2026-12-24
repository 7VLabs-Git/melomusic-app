// File: app/src/main/java/com/melomusic/app/ui/MeloTheme.kt
package com.melomusic.app.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import com.melomusic.app.MeloTab

enum class MeloThemeMode(val prefKey: String, val label: String) {
    DARK("dark", "Dark"),
    LIGHT("light", "Light"),
    SYSTEM("system", "System");

    companion object {
        fun fromPref(value: String?): MeloThemeMode =
            entries.firstOrNull { it.prefKey == value } ?: DARK
    }
}

enum class MeloSpecialTheme(val prefKey: String) {
    NONE("none"),
    SAKURA("sakura"),
    SPIDEY("spidey");

    fun next(): MeloSpecialTheme = when (this) {
        NONE -> SAKURA
        SAKURA -> SPIDEY
        SPIDEY -> NONE
    }

    companion object {
        fun fromPref(value: String?): MeloSpecialTheme =
            entries.firstOrNull { it.prefKey == value } ?: NONE
    }
}

/**
 * Neutral surface, background, text, border, and overlay tokens.
 * Accent colors, glows, and dynamic artwork gradients intentionally stay identical
 * between Dark and Light modes. Special themes (Sakura, Spidey) apply full bespoke palettes.
 */
@Immutable
data class MeloColors(
    val isLight: Boolean,
    val isSakura: Boolean = false,
    val isSpidey: Boolean = false,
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

val SakuraMeloColors = MeloColors(
    isLight = true,
    isSakura = true,
    voidBg = Color(0xFFFFF2F6),
    deepSurface = Color(0xFFFFFFFF),
    cardSurface = Color(0xFFFFFAFC),
    cardSurfaceElevated = Color(0xFFFFE2EC),
    glassSurface = Color(0x1FD84A85),
    glassSubtle = Color(0x11D84A85),
    glassStrong = Color(0x2ED84A85),
    divider = Color(0x22D84A85),
    border = Color(0x2AD84A85),
    textPure = Color(0xFF3A1426),
    textMuted = Color(0xFF7B445E),
    textSubtle = Color(0xFFA8708A),
    navBg = Color(0xF5FFF7FA),
    navBorder = Color(0x2AD84A85),
    miniPlayerBg = Color(0xF6FFF4F8),
    miniPlayerBorder = Color(0x2CD84A85),
    sheetBg = Color(0xFFFFF7FA),
    sheetHandle = Color(0x4AD84A85),
    drawerBg = Color(0xFFF0D2DE),
    drawerCard = Color(0xFFFFEDF4),
    scrim = Color(0x523A1426),
    inputBg = Color(0x16D84A85),
    chipBg = Color(0x1AD84A85),
    shimmerBase = Color(0xFFFAD8E5),
    shimmerHighlight = Color(0xFFFFF2F7),
    skeletonBg = Color(0xFFFAD8E5)
)

val SpideyMeloColors = MeloColors(
    isLight = false,
    isSpidey = true,
    voidBg = Color(0xFF060811),
    deepSurface = Color(0xFF0D1221),
    cardSurface = Color(0xFF10172A),
    cardSurfaceElevated = Color(0xFF18223D),
    glassSurface = Color(0x20E62429),
    glassSubtle = Color(0x142A54A8),
    glassStrong = Color(0x30E62429),
    divider = Color(0x243B5C9E),
    border = Color(0x30E62429),
    textPure = Color(0xFFF7F9FF),
    textMuted = Color(0xFF9EAAD0),
    textSubtle = Color(0xFF637099),
    navBg = Color(0xEE0B101F),
    navBorder = Color(0x42E62429),
    miniPlayerBg = Color(0xF20C1222),
    miniPlayerBorder = Color(0x3DE62429),
    sheetBg = Color(0xFF0D1221),
    sheetHandle = Color(0x55E62429),
    drawerBg = Color(0xFF090E1C),
    drawerCard = Color(0xFF131C33),
    scrim = Color(0xC204060D),
    inputBg = Color(0x182A54A8),
    chipBg = Color(0x1AE62429),
    shimmerBase = Color(0xFF121A30),
    shimmerHighlight = Color(0xFF233054),
    skeletonBg = Color(0xFF121A30)
)

val LocalMeloColors = staticCompositionLocalOf { DarkMeloColors }
val LocalIsLightMode = staticCompositionLocalOf { false }
val LocalSpecialTheme = staticCompositionLocalOf { MeloSpecialTheme.NONE }

object MeloTheme {
    val colors: MeloColors
        @Composable
        @ReadOnlyComposable
        get() = LocalMeloColors.current

    val isLight: Boolean
        @Composable
        @ReadOnlyComposable
        get() = LocalIsLightMode.current

    val specialTheme: MeloSpecialTheme
        @Composable
        @ReadOnlyComposable
        get() = LocalSpecialTheme.current

    val isSakura: Boolean
        @Composable
        @ReadOnlyComposable
        get() = LocalSpecialTheme.current == MeloSpecialTheme.SAKURA

    val isSpidey: Boolean
        @Composable
        @ReadOnlyComposable
        get() = LocalSpecialTheme.current == MeloSpecialTheme.SPIDEY

    /** Primary highlight color — keeps exact original accent outside special themes. */
    val accentPrimary: Color
        @Composable
        @ReadOnlyComposable
        get() = when (specialTheme) {
            MeloSpecialTheme.SAKURA -> Color(0xFFE03E78)
            MeloSpecialTheme.SPIDEY -> Color(0xFFE62429)
            MeloSpecialTheme.NONE -> Color(0xFFFF5252)
        }

    /** Secondary highlight replacing gold inside Sakura / Spidey modes. */
    val accentGold: Color
        @Composable
        @ReadOnlyComposable
        get() = when (specialTheme) {
            MeloSpecialTheme.SAKURA -> Color(0xFFD84A85)
            MeloSpecialTheme.SPIDEY -> Color(0xFFE62429)
            MeloSpecialTheme.NONE -> Color(0xFFFFCD01)
        }

    /** Active pill tint for the bottom navigation bar. */
    @Composable
    @ReadOnlyComposable
    fun tabTint(tab: MeloTab): Color {
        return when (specialTheme) {
            MeloSpecialTheme.SAKURA -> when (tab) {
                MeloTab.HOME -> Color(0xFFFF92B8)
                MeloTab.EXPLORE -> Color(0xFFD7A6F5)
                MeloTab.LIBRARY -> Color(0xFFFFB2C8)
            }
            MeloSpecialTheme.SPIDEY -> when (tab) {
                MeloTab.HOME -> Color(0xFFE62429)
                MeloTab.EXPLORE -> Color(0xFF2E7CFF)
                MeloTab.LIBRARY -> Color(0xFFFF4F5A)
            }
            MeloSpecialTheme.NONE -> tab.activeTint
        }
    }
}

/**
 * Forces dark palette locally for a subtree (e.g. PlaylistDetail dark artwork canvas).
 */
@Composable
fun ForceDarkMeloTheme(content: @Composable () -> Unit) {
    CompositionLocalProvider(
        LocalMeloColors provides DarkMeloColors,
        LocalIsLightMode provides false,
        LocalSpecialTheme provides MeloSpecialTheme.NONE,
        content = content
    )
}
