package com.hostel.habo_minimalhabittracker.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

val HaboFontFamily = FontFamily.SansSerif

private fun style(
    size: Int,
    lineHeight: Int,
    weight: FontWeight,
    letterSpacing: Float = 0f,
) = TextStyle(
    fontFamily = HaboFontFamily,
    fontWeight = weight,
    fontSize = size.sp,
    lineHeight = lineHeight.sp,
    letterSpacing = letterSpacing.sp,
)

/** Complete Material 3 type scale with a clear editorial hierarchy. */
val Typography = Typography(
    displayLarge = style(52, 58, FontWeight.ExtraBold, -1.5f),
    displayMedium = style(40, 46, FontWeight.ExtraBold, -1f),
    displaySmall = style(32, 38, FontWeight.ExtraBold, -0.6f),
    headlineLarge = style(28, 34, FontWeight.Bold, -0.5f),
    headlineMedium = style(25, 31, FontWeight.Bold, -0.3f),
    headlineSmall = style(21, 27, FontWeight.Bold, -0.2f),
    titleLarge = style(18, 24, FontWeight.SemiBold, -0.1f),
    titleMedium = style(15, 21, FontWeight.SemiBold, 0.05f),
    titleSmall = style(13, 18, FontWeight.SemiBold, 0.05f),
    bodyLarge = style(16, 24, FontWeight.Normal, 0.15f),
    bodyMedium = style(14, 21, FontWeight.Normal, 0.1f),
    bodySmall = style(12, 17, FontWeight.Normal, 0.1f),
    labelLarge = style(14, 19, FontWeight.SemiBold, 0.1f),
    labelMedium = style(12, 16, FontWeight.SemiBold, 0.4f),
    labelSmall = style(10, 14, FontWeight.SemiBold, 0.6f),
)
