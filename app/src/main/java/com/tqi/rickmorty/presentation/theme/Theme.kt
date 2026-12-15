package com.tqi.rickmorty.presentation.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val PortalGreen = Color(0xFF5DDE74)
val AppBackground = Color(0xFF101412)
private val DarkSurface = Color(0xFF19211D)
private val LightPrimary = Color(0xFF217A3A)

@Composable
fun RickMortyTheme(content: @Composable () -> Unit) {
    val scheme =
        if (isSystemInDarkTheme())
            darkColorScheme(
                primary = PortalGreen,
                background = AppBackground,
                surface = DarkSurface,
            )
        else lightColorScheme(primary = LightPrimary)
    MaterialTheme(colorScheme = scheme, content = content)
}
