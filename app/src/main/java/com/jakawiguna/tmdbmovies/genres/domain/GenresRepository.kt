package com.jakawiguna.tmdbmovies.genres.domain

import com.jakawiguna.tmdbmovies.core.error.AppResult

interface GenresRepository {
    suspend fun genres(forceRefresh: Boolean = false): AppResult<List<Genre>>
}
