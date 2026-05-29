package io.github.pandaakira.opencodeandroid.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

data class OpenCodePalette(
    val background: Color,
    val surface: Color,
    val surfaceHigh: Color,
    val onSurface: Color,
    val onSurfaceMuted: Color,
    val yellow: Color,
    val magenta: Color,
    val cyan: Color,
    val green: Color,
    val red: Color,
    val orange: Color,
)

data class OpenCodeShapes(
    val corner: Int,
    val cornerSmall: Int,
    val border: Int,
)

data class OpenCodeThemeData(
    val name: String,
    val dark: Boolean,
    val palette: OpenCodePalette,
    val font: ThemeFont,
    val iconStyle: ThemeIconStyle,
    val shapes: OpenCodeShapes,
    val backgroundImage: String? = null,
    val backgroundEffect: String? = null,
)

val BuiltInPalette = OpenCodePalette(
    background = Color(0xFF07070B),
    surface = Color(0xFF101018),
    surfaceHigh = Color(0xFF1A1A24),
    onSurface = Color(0xFFEAFBFF),
    onSurfaceMuted = Color(0xFF7E8794),
    yellow = Color(0xFFFFE600),
    magenta = Color(0xFFFF2A6D),
    cyan = Color(0xFF05D9E8),
    green = Color(0xFF00FF9F),
    red = Color(0xFFFF124F),
    orange = Color(0xFFFF9F1C),
)

val BuiltInShapes = OpenCodeShapes(
    corner = 12,
    cornerSmall = 8,
    border = 1,
)

val LocalOpenCodeColors = staticCompositionLocalOf { BuiltInPalette }
val LocalOpenCodeShapes = staticCompositionLocalOf { BuiltInShapes }
val LocalOpenCodeChrome = staticCompositionLocalOf { true }
val LocalIconStyle = staticCompositionLocalOf { ThemeIconStyle.Outlined }

fun parseHexColor(hex: String): Color? {
    return try {
        val clean = hex.removePrefix("#")
        val colorLong = when (clean.length) {
            6 -> "FF$clean".toLong(16)
            8 -> clean.toLong(16)
            else -> return null
        }
        Color(colorLong)
    } catch (e: Exception) {
        null
    }
}

fun ThemeColors.toPalette(): OpenCodePalette {
    return OpenCodePalette(
        background = parseHexColor(background) ?: BuiltInPalette.background,
        surface = parseHexColor(surface) ?: BuiltInPalette.surface,
        surfaceHigh = parseHexColor(surfaceHigh) ?: BuiltInPalette.surfaceHigh,
        onSurface = parseHexColor(onSurface) ?: BuiltInPalette.onSurface,
        onSurfaceMuted = parseHexColor(onSurfaceMuted) ?: BuiltInPalette.onSurfaceMuted,
        yellow = parseHexColor(yellow) ?: BuiltInPalette.yellow,
        magenta = parseHexColor(magenta) ?: BuiltInPalette.magenta,
        cyan = parseHexColor(cyan) ?: BuiltInPalette.cyan,
        green = parseHexColor(green) ?: BuiltInPalette.green,
        red = parseHexColor(red) ?: BuiltInPalette.red,
        orange = parseHexColor(orange) ?: BuiltInPalette.orange,
    )
}

@Composable
fun OpenCodeTheme(
    theme: OpenCodeThemeData = BuiltInThemes.Cyberpunk.toOpenCodeTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = darkColorScheme(
        primary = theme.palette.yellow,
        onPrimary = theme.palette.background,
        secondary = theme.palette.magenta,
        onSecondary = theme.palette.onSurface,
        tertiary = theme.palette.cyan,
        background = theme.palette.background,
        onBackground = theme.palette.onSurface,
        surface = theme.palette.surface,
        onSurface = theme.palette.onSurface,
        surfaceVariant = theme.palette.surfaceHigh,
        onSurfaceVariant = theme.palette.onSurfaceMuted,
        error = theme.palette.red,
        onError = theme.palette.onSurface,
        outline = theme.palette.onSurfaceMuted,
    )

    val typography = openCodeTypography(theme.font)
    val usesChrome = theme.font == ThemeFont.Default || theme.font == ThemeFont.Mono

    CompositionLocalProvider(
        LocalOpenCodeColors provides theme.palette,
        LocalOpenCodeShapes provides theme.shapes,
        LocalOpenCodeChrome provides usesChrome,
        LocalIconStyle provides theme.iconStyle,
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = typography,
            content = content,
        )
    }
}
