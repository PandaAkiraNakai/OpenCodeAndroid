package io.github.pandaakira.opencodeandroid.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.sp

fun openCodeTypography(font: ThemeFont): Typography {
    val (accent, body) = when (font) {
        ThemeFont.Default -> FontFamily.Monospace to FontFamily.SansSerif
        ThemeFont.Sans -> FontFamily.SansSerif to FontFamily.SansSerif
        ThemeFont.Serif -> FontFamily.Serif to FontFamily.Serif
        ThemeFont.Mono -> FontFamily.Monospace to FontFamily.Monospace
    }

    return Typography(
        headlineLarge = TextStyle(
            fontFamily = accent,
            fontSize = 28.sp,
            lineHeight = 36.sp,
            letterSpacing = 0.sp,
        ),
        headlineMedium = TextStyle(
            fontFamily = accent,
            fontSize = 22.sp,
            lineHeight = 28.sp,
            letterSpacing = 0.sp,
        ),
        titleLarge = TextStyle(
            fontFamily = accent,
            fontSize = 18.sp,
            lineHeight = 24.sp,
            letterSpacing = 0.sp,
        ),
        titleMedium = TextStyle(
            fontFamily = accent,
            fontSize = 14.sp,
            lineHeight = 20.sp,
        ),
        bodyLarge = TextStyle(
            fontFamily = body,
            fontSize = 16.sp,
            lineHeight = 24.sp,
        ),
        bodyMedium = TextStyle(
            fontFamily = body,
            fontSize = 14.sp,
            lineHeight = 20.sp,
        ),
        bodySmall = TextStyle(
            fontFamily = body,
            fontSize = 12.sp,
            lineHeight = 16.sp,
        ),
        labelMedium = TextStyle(
            fontFamily = accent,
            fontSize = 13.sp,
            lineHeight = 18.sp,
        ),
        labelSmall = TextStyle(
            fontFamily = accent,
            fontSize = 10.sp,
            lineHeight = 14.sp,
        ),
    )
}

val OpenCodeTypography = openCodeTypography(ThemeFont.Default)
