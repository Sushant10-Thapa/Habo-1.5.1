package com.hostel.habo_minimalhabittracker.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import com.hostel.habo_minimalhabittracker.HabitApp

private val HaboShapes = Shapes(
    extraSmall = RoundedCornerShape(10.dp),
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(30.dp),
)

/** Light scheme whose accent family is derived from [seed]; neutrals stay fixed. */
fun lightSchemeFromAccent(seed: Color) = AccentPalette.forLightTheme(seed).let { tones ->
    lightColorScheme(
        primary = tones.primary,
        onPrimary = tones.onPrimary,
        primaryContainer = tones.primaryContainer,
        onPrimaryContainer = tones.onPrimaryContainer,
        secondary = tones.secondary,
        onSecondary = Color.White,
        secondaryContainer = tones.secondaryContainer,
        onSecondaryContainer = tones.onSecondaryContainer,
        tertiary = tones.tertiary,
        onTertiary = Color.White,
        tertiaryContainer = tones.tertiaryContainer,
        onTertiaryContainer = tones.onTertiaryContainer,
        error = Error,
        onError = Color.White,
        errorContainer = Color(0xFFFBE4E7),
        onErrorContainer = Color(0xFF5D202A),
        background = LightBackground,
        onBackground = LightOnBackground,
        surface = LightSurface,
        onSurface = LightOnSurface,
        surfaceVariant = LightSurfaceVariant,
        onSurfaceVariant = LightOnSurfaceVariant,
        surfaceContainerHigh = Color(0xFFF3F1F8),
        outline = LightOutline,
        outlineVariant = LightOutlineVariant,
    )
}

/** Dark scheme whose accent family is derived from [seed]; neutrals stay fixed. */
fun darkSchemeFromAccent(seed: Color) = AccentPalette.forDarkTheme(seed).let { tones ->
    darkColorScheme(
        primary = tones.primary,
        onPrimary = tones.onPrimary,
        primaryContainer = tones.primaryContainer,
        onPrimaryContainer = tones.onPrimaryContainer,
        secondary = tones.secondary,
        onSecondary = tones.onPrimary,
        secondaryContainer = tones.secondaryContainer,
        onSecondaryContainer = tones.onSecondaryContainer,
        tertiary = tones.tertiary,
        onTertiary = tones.onPrimary,
        tertiaryContainer = tones.tertiaryContainer,
        onTertiaryContainer = tones.onTertiaryContainer,
        error = Error,
        onError = Color(0xFF2B0A10),
        errorContainer = Color(0xFF5D202A),
        onErrorContainer = Color(0xFFFFD9DE),
        background = DarkBackground,
        onBackground = DarkOnBackground,
        surface = DarkSurface,
        onSurface = DarkOnSurface,
        surfaceVariant = DarkSurfaceVariant,
        onSurfaceVariant = DarkOnSurfaceVariant,
        surfaceContainerHigh = DarkSurfaceElevated,
        outline = DarkOutline,
        outlineVariant = DarkOutlineVariant,
    )
}

/**
 * App theme. Applies, in priority order:
 *  1. Material You dynamic color (Android 12+) when the user enabled it.
 *  2. The user-picked accent color, expanded into a full tonal scheme.
 *  3. The brand accent ([DefaultAccentHex]) when nothing was picked yet.
 *
 * Both flows come from DataStore, so a change re-themes every screen instantly.
 */
@Composable
fun HaboMinimalHabitTrackerTheme(darkTheme: Boolean = isDarkTheme(), content: @Composable () -> Unit) {
    val context = LocalContext.current
    val app = context.applicationContext as HabitApp
    val accentHex by app.userPreferences.accentColor.collectAsState(initial = DefaultAccentHex)
    val dynamicEnabled by app.userPreferences.useDynamicColor.collectAsState(initial = false)

    val dynamicAvailable = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
    val colors = when {
        dynamicEnabled && dynamicAvailable ->
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        darkTheme -> darkSchemeFromAccent(hexToColor(accentHex))
        else -> lightSchemeFromAccent(hexToColor(accentHex))
    }

    val view = LocalView.current
    if (!view.isInEditMode) SideEffect {
        val window = (view.context as Activity).window
        window.statusBarColor = Color.Transparent.toArgb()
        window.navigationBarColor = Color.Transparent.toArgb()
        WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
        WindowCompat.getInsetsController(window, view).isAppearanceLightNavigationBars = !darkTheme
    }
    MaterialTheme(colorScheme = colors, typography = Typography, shapes = HaboShapes, content = content)
}

/**
 * Rich accent gradient for hero surfaces (momentum card, splash mark).
 * Always dark enough for white content in both light and dark mode.
 * Never use behind body text.
 */
@Composable
fun heroBrush(): Brush {
    val context = LocalContext.current
    val app = context.applicationContext as HabitApp
    val accentHex by app.userPreferences.accentColor.collectAsState(initial = DefaultAccentHex)
    val (start, end) = AccentPalette.heroGradient(hexToColor(accentHex))
    return Brush.linearGradient(listOf(start, end))
}
