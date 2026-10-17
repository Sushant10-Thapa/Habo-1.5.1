package com.hostel.habo_minimalhabittracker.domain

import androidx.compose.ui.graphics.Color
import com.hostel.habo_minimalhabittracker.ui.theme.AccentPalette
import com.hostel.habo_minimalhabittracker.ui.theme.HabitColorHex
import com.hostel.habo_minimalhabittracker.ui.theme.hexToColor
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Regression tests for the accent-color feature: every selectable accent must
 * produce a WCAG-AA-safe palette, and the derivation must be deterministic.
 */
class AccentPaletteTest {

    @Test
    fun `light theme primary meets AA contrast on white for every accent`() {
        HabitColorHex.forEach { hex ->
            val tones = AccentPalette.forLightTheme(hexToColor(hex))
            val ratio = AccentPalette.contrastRatio(tones.primary, tones.onPrimary)
            assertTrue("accent $hex primary contrast was $ratio", ratio >= 4.5f)
        }
    }

    @Test
    fun `light theme onPrimaryContainer meets AAA contrast on its container`() {
        HabitColorHex.forEach { hex ->
            val tones = AccentPalette.forLightTheme(hexToColor(hex))
            val ratio = AccentPalette.contrastRatio(tones.onPrimaryContainer, tones.primaryContainer)
            assertTrue("accent $hex container contrast was $ratio", ratio >= 7f)
        }
    }

    @Test
    fun `dark theme primary meets AA contrast on its onPrimary`() {
        HabitColorHex.forEach { hex ->
            val tones = AccentPalette.forDarkTheme(hexToColor(hex))
            val ratio = AccentPalette.contrastRatio(tones.primary, tones.onPrimary)
            assertTrue("accent $hex dark primary contrast was $ratio", ratio >= 4.5f)
        }
    }

    @Test
    fun `palette derivation is deterministic`() {
        val seed = hexToColor("#8B7CFF")
        assertEquals(AccentPalette.forLightTheme(seed), AccentPalette.forLightTheme(seed))
        assertEquals(AccentPalette.forDarkTheme(seed), AccentPalette.forDarkTheme(seed))
    }

    @Test
    fun `different accents produce different primaries`() {
        val a = AccentPalette.forLightTheme(hexToColor("#8B7CFF")).primary
        val b = AccentPalette.forLightTheme(hexToColor("#34B38A")).primary
        assertTrue(a != b)
    }

    @Test
    fun `hero gradient stays dark enough for white text`() {
        HabitColorHex.forEach { hex ->
            val (start, end) = AccentPalette.heroGradient(hexToColor(hex))
            assertTrue(
                "hero start too bright for $hex",
                AccentPalette.contrastRatio(start, Color.White) >= 4.5f
            )
            assertTrue(
                "hero end too bright for $hex",
                AccentPalette.contrastRatio(end, Color.White) >= 4.5f
            )
        }
    }

    @Test
    fun `tone preserves hue`() {
        val seed = hexToColor("#FF8A5B") // orange
        val toned = AccentPalette.tone(seed, 0.5f)
        val seedHue = AccentPalette.rgbToHsl(seed.red, seed.green, seed.blue).first
        val tonedHue = AccentPalette.rgbToHsl(toned.red, toned.green, toned.blue).first
        assertTrue(kotlin.math.abs(seedHue - tonedHue) < 12f)
    }
}
