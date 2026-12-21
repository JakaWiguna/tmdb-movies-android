package com.jakawiguna.tmdbmovies.core.network

import com.jakawiguna.tmdbmovies.core.model.Genre

fun GenreDto.toDomain(): Genre = Genre(id = id, name = name)
