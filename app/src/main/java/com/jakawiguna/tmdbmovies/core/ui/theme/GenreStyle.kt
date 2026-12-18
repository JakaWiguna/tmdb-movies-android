package com.jakawiguna.tmdbmovies.core.ui.theme

/** Picks a stable accent slot for a genre. The same genre always gets the same slot. */
fun genreAccentIndex(
    genreId: Int,
    paletteSize: Int,
): Int {
    require(paletteSize > 0) { "paletteSize must be positive" }
    return Math.floorMod(genreId, paletteSize)
}
