package com.hostel.habo_minimalhabittracker

import androidx.compose.ui.graphics.Color
import com.hostel.habo_minimalhabittracker.ui.theme.AccentPalette
import com.hostel.habo_minimalhabittracker.ui.theme.HabitColorHex
import com.hostel.habo_minimalhabittracker.ui.theme.darkSchemeFromAccent
import com.hostel.habo_minimalhabittracker.ui.theme.hexToColor
import com.hostel.habo_minimalhabittracker.ui.theme.lightSchemeFromAccent
import org.junit.Test

/** Not a test — dumps every accent palette as hex so a visual preview can be rendered. */
class PaletteDumpTest {
    private fun hex(c: Color): String =
        "#%02X%02X%02X".format((c.red * 255).toInt(), (c.green * 255).toInt(), (c.blue * 255).toInt())

    @Test
    fun dumpPalettes() {
        HabitColorHex.forEach { accent ->
            val l = lightSchemeFromAccent(hexToColor(accent))
            val d = darkSchemeFromAccent(hexToColor(accent))
            val hero = AccentPalette.heroGradient(hexToColor(accent))
            println(
                "PALETTE|$accent|L:${hex(l.primary)},${hex(l.onPrimary)},${hex(l.primaryContainer)},${hex(l.onPrimaryContainer)},${hex(l.background)},${hex(l.surface)},${hex(l.onSurface)},${hex(l.surfaceVariant)}" +
                    "|D:${hex(d.primary)},${hex(d.onPrimary)},${hex(d.primaryContainer)},${hex(d.onPrimaryContainer)},${hex(d.background)},${hex(d.surface)},${hex(d.onSurface)},${hex(d.onSurfaceVariant)}" +
                    "|H:${hex(hero.first)},${hex(hero.second)}"
            )
        }
    }
}
