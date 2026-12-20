package com.jakawiguna.tmdbmovies.genres.domain.repository

import com.jakawiguna.tmdbmovies.core.error.AppResult
import com.jakawiguna.tmdbmovies.genres.domain.model.Genre

interface GenresRepository {
    suspend fun genres(forceRefresh: Boolean = false): AppResult<List<Genre>>
}
