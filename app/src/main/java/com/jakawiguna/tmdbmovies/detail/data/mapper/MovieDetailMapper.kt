package com.jakawiguna.tmdbmovies.detail.data.mapper

import com.jakawiguna.tmdbmovies.detail.data.remote.MovieDetailDto
import com.jakawiguna.tmdbmovies.detail.data.remote.VideoDto
import com.jakawiguna.tmdbmovies.detail.domain.model.MovieDetail
import com.jakawiguna.tmdbmovies.detail.domain.model.Video
import com.jakawiguna.tmdbmovies.detail.domain.selectTrailer
import com.jakawiguna.tmdbmovies.genres.data.mapper.toDomain

fun VideoDto.toDomain(): Video = Video(key = key, site = site, type = type, official = official, size = size)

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
