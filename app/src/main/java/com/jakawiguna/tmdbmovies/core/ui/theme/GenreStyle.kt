package com.jakawiguna.tmdbmovies.core.ui.theme

import androidx.annotation.DrawableRes
import com.jakawiguna.tmdbmovies.R

/** Picks a stable accent slot for a genre. The same genre always gets the same slot. */
fun genreAccentIndex(
    genreId: Int,
    paletteSize: Int,
): Int {
    require(paletteSize > 0) { "paletteSize must be positive" }
    return Math.floorMod(genreId, paletteSize)
}

private val GENRE_ICONS: Map<Int, Int> =
    mapOf(
        28 to R.drawable.ic_bolt,
        12 to R.drawable.ic_hiking,
        16 to R.drawable.ic_animation,
        35 to R.drawable.ic_sentiment_very_satisfied,
        80 to R.drawable.ic_gavel,
        99 to R.drawable.ic_videocam,
        18 to R.drawable.ic_theater_comedy,
        10751 to R.drawable.ic_family_restroom,
        14 to R.drawable.ic_auto_fix_high,
        36 to R.drawable.ic_history_edu,
        27 to R.drawable.ic_skull,
        10402 to R.drawable.ic_music_note,
        9648 to R.drawable.ic_search,
        10749 to R.drawable.ic_favorite,
        878 to R.drawable.ic_rocket_launch,
        10770 to R.drawable.ic_tv,
        53 to R.drawable.ic_visibility,
        10752 to R.drawable.ic_shield,
        37 to R.drawable.ic_landscape,
    )

/** Icon for a TMDB genre id. Unknown ids get the generic film icon. */
@DrawableRes
fun genreIcon(genreId: Int): Int = GENRE_ICONS[genreId] ?: R.drawable.ic_movie
