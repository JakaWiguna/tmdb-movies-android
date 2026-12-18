package com.jakawiguna.tmdbmovies.core.ui

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

/** Longest comfortable line for body text; wider screens centre a column of this width. */
val READING_MAX_WIDTH = 600.dp

/** Fills the width up to [READING_MAX_WIDTH] and centres the result, so long lines never stretch across a tablet. */
fun Modifier.readingWidth(): Modifier =
    fillMaxWidth()
        .wrapContentWidth(Alignment.CenterHorizontally)
        .widthIn(max = READING_MAX_WIDTH)
        .fillMaxWidth()
