package com.jakawiguna.tmdbmovies.detail.domain

import com.jakawiguna.tmdbmovies.core.error.AppResult
import kotlinx.coroutines.flow.Flow

interface MovieDetailRepository {
    fun detail(movieId: Int): Flow<AppResult<MovieDetail>>
}
