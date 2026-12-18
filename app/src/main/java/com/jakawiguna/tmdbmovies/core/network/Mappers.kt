package com.jakawiguna.tmdbmovies.core.network

import com.jakawiguna.tmdbmovies.detail.domain.MovieDetail
import com.jakawiguna.tmdbmovies.detail.domain.Trailer
import com.jakawiguna.tmdbmovies.detail.domain.Video
import com.jakawiguna.tmdbmovies.detail.domain.selectTrailer
import com.jakawiguna.tmdbmovies.genres.domain.Genre
import com.jakawiguna.tmdbmovies.movies.domain.Movie
import com.jakawiguna.tmdbmovies.reviews.domain.Review

private const val YEAR_LENGTH = 4

fun GenreDto.toDomain(): Genre = Genre(id = id, name = name)

fun VideoDto.toDomain(): Video = Video(key = key, site = site, type = type, official = official, size = size)

fun MovieDto.toDomain(): Movie =
    Movie(
        id = id,
        title = title,
        posterPath = posterPath,
        releaseYear = releaseDate.yearOrNull(),
        voteAverage = voteAverage,
        overview = overview.orEmpty(),
    )

fun MovieDetailDto.toDomain(): MovieDetail =
    MovieDetail(
        id = id,
        title = title,
        overview = overview.orEmpty(),
        posterPath = posterPath,
        backdropPath = backdropPath,
        releaseDate = releaseDate,
        runtimeMinutes = runtime,
        voteAverage = voteAverage,
        genres = genres.map { it.toDomain() },
        trailer = selectTrailer(videos?.results.orEmpty().map { it.toDomain() }),
    )

fun ReviewDto.toDomain(): Review =
    Review(
        id = id,
        author = author,
        content = content,
        rating = authorDetails?.rating,
        createdAt = createdAt,
        avatarPath = authorDetails?.avatarPath,
    )

private fun String?.yearOrNull(): String? = this?.takeIf { it.length >= YEAR_LENGTH }?.take(YEAR_LENGTH)
