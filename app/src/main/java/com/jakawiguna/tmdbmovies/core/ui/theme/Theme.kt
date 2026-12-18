package com.jakawiguna.tmdbmovies.core.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable

@Composable
fun TmdbTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = if (darkTheme) TmdbDarkColorScheme else TmdbLightColorScheme,
        shapes = TmdbShapes,
        content = content,
    )
}
