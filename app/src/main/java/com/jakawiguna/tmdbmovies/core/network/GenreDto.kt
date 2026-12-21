package com.jakawiguna.tmdbmovies.core.network

import kotlinx.serialization.Serializable

/** TMDB's genre shape, used by the genre list and by movie details. */
@Serializable
data class GenreDto(
    val id: Int,
    val name: String,
)
