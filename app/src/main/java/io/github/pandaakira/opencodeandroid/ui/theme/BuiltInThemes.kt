package io.github.pandaakira.opencodeandroid.ui.theme

object BuiltInThemes {

    val Cyberpunk = ThemeDef(
        name = "Cyberpunk",
        dark = true,
        font = "default",
        iconStyle = "outlined",
        corner = 12,
        border = 1,
        colors = ThemeColors(
            background = "#07070B",
            surface = "#101018",
            surfaceHigh = "#1A1A24",
            onSurface = "#EAFBFF",
            onSurfaceMuted = "#7E8794",
            yellow = "#FFE600",
            magenta = "#FF2A6D",
            cyan = "#05D9E8",
            green = "#00FF9F",
            red = "#FF124F",
            orange = "#FF9F1C",
        ),
        backgroundEffect = "matrixRain",
    )

    val Nord = ThemeDef(
        name = "Nord",
        dark = true,
        font = "sans",
        iconStyle = "outlined",
        corner = 16,
        border = 1,
        colors = ThemeColors(
            background = "#2E3440",
            surface = "#3B4252",
            surfaceHigh = "#434C5E",
            onSurface = "#ECEFF4",
            onSurfaceMuted = "#7B88A1",
            yellow = "#EBCB8B",
            magenta = "#B48EAD",
            cyan = "#88C0D0",
            green = "#A3BE8C",
            red = "#BF616A",
            orange = "#D08770",
        ),
    )

    val Synthwave = ThemeDef(
        name = "Synthwave",
        dark = true,
        font = "default",
        iconStyle = "filled",
        corner = 20,
        border = 2,
        colors = ThemeColors(
            background = "#1A0A2E",
            surface = "#2D1B4E",
            surfaceHigh = "#3D2B5E",
            onSurface = "#F0E6FF",
            onSurfaceMuted = "#8B7AA8",
            yellow = "#FFD700",
            magenta = "#FF6EC7",
            cyan = "#00F5FF",
            green = "#39FF14",
            red = "#FF3860",
            orange = "#FF8C00",
        ),
    )

    val Matrix = ThemeDef(
        name = "Matrix",
        dark = true,
        font = "mono",
        iconStyle = "outlined",
        corner = 4,
        border = 1,
        colors = ThemeColors(
            background = "#000000",
            surface = "#0A0A0A",
            surfaceHigh = "#141414",
            onSurface = "#00FF41",
            onSurfaceMuted = "#008F11",
            yellow = "#00FF41",
            magenta = "#00FF41",
            cyan = "#00FF41",
            green = "#00FF41",
            red = "#FF0000",
            orange = "#00FF41",
        ),
        backgroundEffect = "matrixRain",
    )

    val Soft = ThemeDef(
        name = "Soft",
        dark = true,
        font = "sans",
        iconStyle = "rounded",
        corner = 24,
        border = 0,
        colors = ThemeColors(
            background = "#1E1E2E",
            surface = "#282838",
            surfaceHigh = "#323242",
            onSurface = "#CDD6F4",
            onSurfaceMuted = "#6C7086",
            yellow = "#F9E2AF",
            magenta = "#F38BA8",
            cyan = "#89B4FA",
            green = "#A6E3A1",
            red = "#F38BA8",
            orange = "#FAB387",
        ),
    )

    val all = listOf(Cyberpunk, Nord, Synthwave, Matrix, Soft)

    fun findByName(name: String): ThemeDef? = all.find { it.name == name }
}
