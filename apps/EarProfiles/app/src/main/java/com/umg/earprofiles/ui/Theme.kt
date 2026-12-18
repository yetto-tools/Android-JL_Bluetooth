package com.umg.earprofiles.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

/*
 * One accent family for "saved and active" (teal) and one for "preview, not saved" (amber),
 * on neutral graphite surfaces. Light and dark follow the system setting.
 */

private val DarkColors = darkColorScheme(
    primary = Color(0xFF5FD3C4),
    onPrimary = Color(0xFF00382F),
    primaryContainer = Color(0xFF00504A),
    onPrimaryContainer = Color(0xFFA6F2E6),
    tertiary = Color(0xFFF2BD62),
    onTertiary = Color(0xFF432C00),
    tertiaryContainer = Color(0xFF5E4100),
    onTertiaryContainer = Color(0xFFFFDEA6),
    background = Color(0xFF101413),
    onBackground = Color(0xFFE1E3E0),
    surface = Color(0xFF101413),
    onSurface = Color(0xFFE1E3E0),
    surfaceVariant = Color(0xFF1F2624),
    onSurfaceVariant = Color(0xFFC0C9C5),
    outline = Color(0xFF8A938F),
    error = Color(0xFFFFB4AB),
)

private val LightColors = lightColorScheme(
    primary = Color(0xFF006A62),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFF9EF2E5),
    onPrimaryContainer = Color(0xFF00201C),
    tertiary = Color(0xFF8A5A00),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFFFDEA6),
    onTertiaryContainer = Color(0xFF2B1B00),
    background = Color(0xFFF5F8F6),
    onBackground = Color(0xFF181C1B),
    surface = Color(0xFFF5F8F6),
    onSurface = Color(0xFF181C1B),
    surfaceVariant = Color(0xFFE0E6E3),
    onSurfaceVariant = Color(0xFF3F4946),
    outline = Color(0xFF6F7976),
    error = Color(0xFFBA1A1A),
)

@Composable
fun EarProfilesTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = DarkColors.copy(
            background = Color(0xFF0F0F0F), surface = Color(0xFF0F0F0F),
            surfaceVariant = Color(0xFF232323), onSurfaceVariant = Color(0xFFB8B8B8),
            onSurface = Color.White, onBackground = Color.White,
            primary = Color(0xFFFF5268), onPrimary = Color.Black
        ),
        content = content
    )
}
