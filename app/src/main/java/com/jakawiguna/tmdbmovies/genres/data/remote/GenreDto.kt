package com.jakawiguna.tmdbmovies.genres.data.remote

import kotlinx.serialization.Serializable

@Serializable
data class GenreListDto(
    val genres: List<GenreDto> = emptyList(),
)

@Serializable
data class GenreDto(
    val id: Int,
    val name: String,
)
