package io.github.leoglez10.sencillo.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import io.github.leoglez10.sencillo.data.Look
import io.github.leoglez10.sencillo.data.Settings

private fun palette(
    background: Color, text: Color, card: Color, line: Color,
    go: Color, onGo: Color, stop: Color, onStop: Color
) = lightColorScheme(
    background = background, onBackground = text,
    surface = card, onSurface = text, onSurfaceVariant = text,
    surfaceContainerHigh = background, surfaceContainerHighest = card,
    outline = line, primary = go, onPrimary = onGo, error = stop, onError = onStop
)

private val Light = palette(
    background = Color.White, text = Color(0xFF111111), card = Color(0xFFEEF0EC), line = Color(0xFF595959),
    go = Color(0xFF1B7A2F), onGo = Color.White, stop = Color(0xFFA31515), onStop = Color.White
)

private val Dark = palette(
    background = Color(0xFF101010), text = Color.White, card = Color(0xFF2A2A2A), line = Color(0xFFB0B0B0),
    go = Color(0xFF1B7A2F), onGo = Color.White, stop = Color(0xFFFFB4AB), onStop = Color.Black
)

private val Contrast = palette(
    background = Color.Black, text = Color(0xFFFFEB3B), card = Color.Black, line = Color(0xFFFFEB3B),
    go = Color(0xFF00E676), onGo = Color.Black, stop = Color(0xFFFF8A80), onStop = Color.Black
)

// ponytail: past this the screens no longer fit. Every text already starts at 18 sp or more.
private const val MAX_FONT_SCALE = 1.6f

@Composable
fun SencilloTheme(settings: Settings, content: @Composable () -> Unit) {
    val density = LocalDensity.current
    val fontScale = (density.fontScale * settings.textSize.scale).coerceAtMost(MAX_FONT_SCALE)
    MaterialTheme(
        colorScheme = when (settings.look) {
            Look.LIGHT -> Light
            Look.DARK -> Dark
            Look.CONTRAST -> Contrast
        }
    ) {
        CompositionLocalProvider(
            LocalDensity provides Density(density.density, fontScale),
            LocalHaptics provides settings.haptics,
            content = content
        )
    }
}
