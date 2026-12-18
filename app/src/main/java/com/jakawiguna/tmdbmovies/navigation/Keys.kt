package com.jakawiguna.tmdbmovies.navigation

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

/** Navigation keys. They are serializable so the back stack survives recreation and process death. */
@Serializable
data object GenresKey : NavKey

@Serializable
data class MoviesKey(
    val genreId: Int,
    val genreName: String,
) : NavKey

@Serializable
data class DetailKey(
    val movieId: Int,
) : NavKey

@Serializable
data class ReviewsKey(
    val movieId: Int,
    val movieTitle: String,
) : NavKey
