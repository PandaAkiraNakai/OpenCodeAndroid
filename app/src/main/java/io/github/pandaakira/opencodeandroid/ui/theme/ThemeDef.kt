package io.github.pandaakira.opencodeandroid.ui.theme

import kotlinx.serialization.Serializable

enum class ThemeFont { Default, Sans, Serif, Mono }

enum class ThemeIconStyle { Outlined, Filled, Rounded }

@Serializable
data class ThemeColors(
    val background: String,
    val surface: String,
    val surfaceHigh: String,
    val onSurface: String,
    val onSurfaceMuted: String,
    val yellow: String,
    val magenta: String,
    val cyan: String,
    val green: String,
    val red: String,
    val orange: String,
)

@Serializable
data class ThemeDef(
    val name: String,
    val dark: Boolean = true,
    val font: String = "default",
    val iconStyle: String = "outlined",
    val corner: Int = 12,
    val border: Int = 1,
    val colors: ThemeColors,
    val backgroundImage: String? = null,
    val backgroundEffect: String? = null,
) {
    fun toOpenCodeTheme(): OpenCodeThemeData {
        val parsedFont = when (font.lowercase()) {
            "sans" -> ThemeFont.Sans
            "serif" -> ThemeFont.Serif
            "mono" -> ThemeFont.Mono
            else -> ThemeFont.Default
        }
        val parsedIconStyle = when (iconStyle.lowercase()) {
            "filled" -> ThemeIconStyle.Filled
            "rounded" -> ThemeIconStyle.Rounded
            else -> ThemeIconStyle.Outlined
        }
        val palette = colors.toPalette()
        val shapes = OpenCodeShapes(
            corner = corner,
            cornerSmall = (corner - 4).coerceAtLeast(0),
            border = border,
        )
        return OpenCodeThemeData(
            name = name,
            dark = dark,
            palette = palette,
            font = parsedFont,
            iconStyle = parsedIconStyle,
            shapes = shapes,
            backgroundImage = backgroundImage,
            backgroundEffect = backgroundEffect,
        )
    }
}
