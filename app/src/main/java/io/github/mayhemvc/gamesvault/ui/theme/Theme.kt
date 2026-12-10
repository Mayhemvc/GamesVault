package io.github.mayhemvc.gamesvault.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColors = darkColorScheme(
    primary = SteamBlue,
    onPrimary = Color.White,
    primaryContainer = SteamNavy,
    onPrimaryContainer = Color.White,
    secondary = SteamNavy,
    onSecondary = Color.White,
    background = DarkBackground,
    onBackground = Color.White,
    surface = DarkBackground,
    onSurface = Color.White,
    surfaceVariant = CardBackground,
    onSurfaceVariant = Color.White,
)

@Composable
fun GamesVaultTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = DarkColors, content = content)
}
