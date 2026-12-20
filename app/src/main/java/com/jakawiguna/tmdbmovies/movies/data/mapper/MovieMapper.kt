package com.jakawiguna.tmdbmovies.movies.data.mapper

import com.jakawiguna.tmdbmovies.movies.data.remote.MovieDto
import com.jakawiguna.tmdbmovies.movies.domain.model.Movie

private const val YEAR_LENGTH = 4

fun MovieDto.toDomain(): Movie =
    Movie(
        id = id,
        title = title,
        posterPath = posterPath,
        releaseYear = releaseDate.yearOrNull(),
        voteAverage = voteAverage,
        overview = overview.orEmpty(),
    )

private fun String?.yearOrNull(): String? = this?.takeIf { it.length >= YEAR_LENGTH }?.take(YEAR_LENGTH)
