package com.eshokmusic.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val MusicColorScheme = darkColorScheme(
    primary = MusicPrimary,
    onPrimary = MusicBackground,
    secondary = MusicAccent,
    background = MusicBackground,
    surface = MusicSurface
)

@Composable
fun EShokMusicTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = MusicColorScheme,
        content = content
    )
}
