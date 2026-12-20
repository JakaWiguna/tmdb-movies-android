package com.jakawiguna.tmdbmovies.detail.domain.model

import com.jakawiguna.tmdbmovies.genres.domain.model.Genre

data class MovieDetail(
    val id: Int,
    val title: String,
    val overview: String,
    val posterPath: String?,
    val backdropPath: String?,
    val releaseDate: String?,
    val runtimeMinutes: Int?,
    val voteAverage: Double,
    val genres: List<Genre>,
    val trailer: Trailer?,
)
