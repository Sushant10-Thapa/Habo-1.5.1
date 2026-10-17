package com.hostel.habo_minimalhabittracker.ui.theme

import androidx.compose.ui.graphics.Color
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow

/**
 * Derives a Material-3-style tonal palette from any user-picked accent color.
 *
 * The derivation keeps the seed's hue (and a scaled saturation) while moving
 * lightness to Material-like tone steps, so every accent feels native to the
 * app instead of pasted on. Primary tones are adjusted until they reach
 * WCAG AA contrast (4.5:1) against their "on" color.
 *
 * Pure Kotlin: no Android framework calls, so it is fully unit-testable on the JVM.
 */
object AccentPalette {

    /** The four tones the app theme consumes for a given accent seed. */
    data class Tones(
        val primary: Color,
        val onPrimary: Color,
        val primaryContainer: Color,
        val onPrimaryContainer: Color,
        val secondary: Color,
        val secondaryContainer: Color,
        val onSecondaryContainer: Color,
        val tertiary: Color,
        val tertiaryContainer: Color,
        val onTertiaryContainer: Color,
    )

    fun forLightTheme(seed: Color): Tones {
        val container = tone(seed, lightness = 0.91f)
        val secondary = tone(seed, lightness = 0.40f, saturationScale = 0.45f)
        val tertiary = tone(seed, lightness = 0.42f, hueRotate = 36f, saturationScale = 0.65f)
        return Tones(
            primary = toneForContrast(seed, start = 0.44f, against = Color.White, minContrast = 4.5f, direction = -1f),
            onPrimary = Color.White,
            primaryContainer = container,
            onPrimaryContainer = toneForContrast(seed, start = 0.16f, against = container, minContrast = 7f, direction = -1f),
            secondary = secondary,
            secondaryContainer = tone(seed, lightness = 0.93f, saturationScale = 0.40f),
            onSecondaryContainer = tone(seed, lightness = 0.20f, saturationScale = 0.45f),
            tertiary = tertiary,
            tertiaryContainer = tone(seed, lightness = 0.92f, hueRotate = 36f, saturationScale = 0.55f),
            onTertiaryContainer = tone(seed, lightness = 0.20f, hueRotate = 36f, saturationScale = 0.65f),
        )
    }

    fun forDarkTheme(seed: Color): Tones {
        val primary = toneForContrast(seed, start = 0.74f, against = tone(seed, 0.14f), minContrast = 4.5f, direction = 1f)
        val container = tone(seed, lightness = 0.28f, saturationScale = 0.85f)
        return Tones(
            primary = primary,
            onPrimary = tone(seed, lightness = 0.13f),
            primaryContainer = container,
            onPrimaryContainer = toneForContrast(seed, start = 0.90f, against = container, minContrast = 7f, direction = 1f),
            secondary = tone(seed, lightness = 0.72f, saturationScale = 0.40f),
            secondaryContainer = tone(seed, lightness = 0.22f, saturationScale = 0.40f),
            onSecondaryContainer = tone(seed, lightness = 0.90f, saturationScale = 0.40f),
            tertiary = tone(seed, lightness = 0.74f, hueRotate = 36f, saturationScale = 0.60f),
            tertiaryContainer = tone(seed, lightness = 0.24f, hueRotate = 36f, saturationScale = 0.50f),
            onTertiaryContainer = tone(seed, lightness = 0.90f, hueRotate = 36f, saturationScale = 0.55f),
        )
    }

    /**
     * Rich, dark gradient pair (start -> end) used by hero surfaces.
     * Always dark enough for white text in both light and dark mode.
     */
    fun heroGradient(seed: Color): Pair<Color, Color> {
        val start = toneForContrast(seed, start = 0.30f, against = Color.White, minContrast = 4.6f, direction = -1f)
        val hsl = rgbToHsl(seed.red, seed.green, seed.blue)
        val rotatedSeed = hslToColor((hsl.first + 24f) % 360f, (hsl.second * 0.95f).coerceIn(0f, 1f), hsl.third)
        val end = toneForContrast(rotatedSeed, start = 0.42f, against = Color.White, minContrast = 4.6f, direction = -1f)
        return start to end
    }

    /** Re-renders [seed] at a new [lightness], preserving hue and (scaled) saturation. */
    fun tone(
        seed: Color,
        lightness: Float,
        hueRotate: Float = 0f,
        saturationScale: Float = 1f,
    ): Color {
        val hsl = rgbToHsl(seed.red, seed.green, seed.blue)
        val h = (hsl.first + hueRotate + 360f) % 360f
        val s = (hsl.second * saturationScale).coerceIn(0f, 1f)
        return hslToColor(h, s, lightness.coerceIn(0.03f, 0.97f))
    }

    /** Steps lightness away from [against] until [minContrast] is reached (max 40 steps). */
    private fun toneForContrast(
        seed: Color,
        start: Float,
        against: Color,
        minContrast: Float,
        direction: Float,
    ): Color {
        var lightness = start
        repeat(40) {
            val candidate = tone(seed, lightness)
            if (contrastRatio(candidate, against) >= minContrast) return candidate
            lightness = (lightness + direction * 0.02f).coerceIn(0.03f, 0.97f)
        }
        return tone(seed, lightness)
    }

    /** WCAG relative luminance (0..1) of a color. */
    fun luminance(color: Color): Float {
        fun linear(channel: Float): Float =
            if (channel <= 0.04045f) channel / 12.92f else ((channel + 0.055f) / 1.055f).pow(2.4f)
        return 0.2126f * linear(color.red) + 0.7152f * linear(color.green) + 0.0722f * linear(color.blue)
    }

    /** WCAG contrast ratio between two colors, always >= 1. */
    fun contrastRatio(a: Color, b: Color): Float {
        val la = luminance(a)
        val lb = luminance(b)
        val lighter = max(la, lb)
        val darker = min(la, lb)
        return (lighter + 0.05f) / (darker + 0.05f)
    }

    /** RGB (0..1) -> HSL (h: 0..360, s/l: 0..1). */
    internal fun rgbToHsl(r: Float, g: Float, b: Float): Triple<Float, Float, Float> {
        val maxC = max(r, max(g, b))
        val minC = min(r, min(g, b))
        val l = (maxC + minC) / 2f
        if (abs(maxC - minC) < 1e-6f) return Triple(0f, 0f, l)
        val d = maxC - minC
        val s = if (l > 0.5f) d / (2f - maxC - minC) else d / (maxC + minC)
        val h = when (maxC) {
            r -> 60f * (((g - b) / d) % 6f)
            g -> 60f * ((b - r) / d + 2f)
            else -> 60f * ((r - g) / d + 4f)
        }
        return Triple((h + 360f) % 360f, s, l)
    }

    /** HSL (h: 0..360, s/l: 0..1) -> Color. */
    internal fun hslToColor(h: Float, s: Float, l: Float): Color {
        if (s <= 1e-6f) return Color(l, l, l, 1f)
        val q = if (l < 0.5f) l * (1f + s) else l + s - l * s
        val p = 2f * l - q
        fun channel(t0: Float): Float {
            var t = t0
            if (t < 0f) t += 1f
            if (t > 1f) t -= 1f
            return when {
                t < 1f / 6f -> p + (q - p) * 6f * t
                t < 1f / 2f -> q
                t < 2f / 3f -> p + (q - p) * (2f / 3f - t) * 6f
                else -> p
            }
        }
        return Color(channel(h / 360f + 1f / 3f), channel(h / 360f), channel(h / 360f - 1f / 3f), 1f)
    }
}
