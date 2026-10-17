package com.hostel.habo_minimalhabittracker.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.ui.graphics.Color

// ---------------------------------------------------------------------------
// Neutrals — shared by every accent, tuned per theme.
// ---------------------------------------------------------------------------

val DarkBackground = Color(0xFF0B0D14)
val DarkSurface = Color(0xFF151823)
val DarkSurfaceVariant = Color(0xFF202536)
val DarkSurfaceElevated = Color(0xFF292E41)
val DarkOutline = Color(0xFF343A50)
val DarkOutlineVariant = Color(0xFF282D3E)

val LightBackground = Color(0xFFF7F6FB)
val LightSurface = Color(0xFFFFFFFF)
val LightSurfaceVariant = Color(0xFFEFEEF7)
val LightOutline = Color(0xFFDCD9E8)
val LightOutlineVariant = Color(0xFFE9E7F0)

val DarkOnBackground = Color(0xFFF8F7FC)
val DarkOnSurface = Color(0xFFEDEBF5)
val DarkOnSurfaceVariant = Color(0xFFB7B4C8)
val DarkOnSurfaceMuted = Color(0xFF858197)

val LightOnBackground = Color(0xFF20202A)
val LightOnSurface = Color(0xFF20202A)
val LightOnSurfaceVariant = Color(0xFF605D70)
val LightOnSurfaceMuted = Color(0xFF8B8798)

// ---------------------------------------------------------------------------
// Brand seed — the default accent. The *applied* primary color always comes
// from MaterialTheme.colorScheme.primary so user accents re-theme everything.
// ---------------------------------------------------------------------------

const val DefaultAccentHex = "#8B7CFF"
val BrandSeed = Color(0xFF8B7CFF)

// ---------------------------------------------------------------------------
// Semantic outcome colors — theme-independent, mid-toned for light + dark.
// ---------------------------------------------------------------------------

val Success = Color(0xFF34B38A)
val Warning = Color(0xFFE89B3C)
val Error = Color(0xFFE85D6C)

// ---------------------------------------------------------------------------
// Per-habit accent palette (identity colors chosen per habit).
// ---------------------------------------------------------------------------

val HabitColorHex = listOf(
    "#8B7CFF", "#34B38A", "#FFB15C", "#FF82B2", "#67A8FF", "#B590FF",
    "#7AD97C", "#FF8A5B", "#42BFE8", "#E85D6C", "#45D0C2", "#D986F3",
)
val HabitColors = HabitColorHex.map(::hexToColor)

fun hexToColor(hex: String): Color = try {
    Color(0xFF000000 or java.lang.Long.parseLong(hex.trimStart('#'), 16))
} catch (_: Exception) {
    BrandSeed
}

// ---------------------------------------------------------------------------
// Theme accessors — read the *active* color scheme so accent changes apply
// instantly everywhere. Prefer these over hardcoded colors in screens.
// ---------------------------------------------------------------------------

@Composable @Stable fun themeBackground(): Color = androidx.compose.material3.MaterialTheme.colorScheme.background
@Composable @Stable fun themeSurface(): Color = androidx.compose.material3.MaterialTheme.colorScheme.surface
@Composable @Stable fun themeSurfaceVariant(): Color = androidx.compose.material3.MaterialTheme.colorScheme.surfaceVariant
@Composable @Stable fun themeSurfaceElevated(): Color = androidx.compose.material3.MaterialTheme.colorScheme.surfaceContainerHigh
@Composable @Stable fun themeOutline(): Color = androidx.compose.material3.MaterialTheme.colorScheme.outline
@Composable @Stable fun themeOnBackground(): Color = androidx.compose.material3.MaterialTheme.colorScheme.onBackground
@Composable @Stable fun themeOnSurface(): Color = androidx.compose.material3.MaterialTheme.colorScheme.onSurface
@Composable @Stable fun themeOnSurfaceVariant(): Color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant
@Composable @Stable fun themeOnSurfaceMuted(): Color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = .70f)

/** The active accent (user-picked or dynamic). Alias for colorScheme.primary. */
@Composable @Stable fun themeAccent(): Color = androidx.compose.material3.MaterialTheme.colorScheme.primary
