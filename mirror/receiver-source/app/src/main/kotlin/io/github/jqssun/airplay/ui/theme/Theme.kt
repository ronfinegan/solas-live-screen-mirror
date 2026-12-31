package io.github.jqssun.airplay.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val SolasLiveColors = darkColorScheme(
    primary = Color(0xFFE0AE2A),
    onPrimary = Color(0xFF0B1424),
    primaryContainer = Color(0xFF493817),
    onPrimaryContainer = Color(0xFFFFE6A5),
    secondary = Color(0xFFD9BB75),
    secondaryContainer = Color(0xFF23354C),
    onSecondaryContainer = Color(0xFFEDF3FC),
    background = Color(0xFF0B1424),
    onBackground = Color(0xFFF4F7FC),
    surface = Color(0xFF0E1A2E),
    onSurface = Color(0xFFF4F7FC),
    surfaceDim = Color(0xFF0B1424),
    surfaceBright = Color(0xFF22344F),
    surfaceContainerLowest = Color(0xFF07101D),
    surfaceContainerLow = Color(0xFF101D32),
    surfaceContainer = Color(0xFF13223A),
    surfaceContainerHigh = Color(0xFF1A2C46),
    surfaceContainerHighest = Color(0xFF213650),
    surfaceVariant = Color(0xFF15263E),
    onSurfaceVariant = Color(0xFFA6B4C7),
    outline = Color(0xFF52637B),
    error = Color(0xFFFFB4AB)
)

@Composable
fun AirPlayTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = SolasLiveColors, typography = Typography(), content = content)
}
