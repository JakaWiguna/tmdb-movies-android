package com.jakawiguna.tmdbmovies.genres.data.mapper

import com.jakawiguna.tmdbmovies.genres.data.remote.GenreDto
import com.jakawiguna.tmdbmovies.genres.domain.model.Genre

fun GenreDto.toDomain(): Genre = Genre(id = id, name = name)
