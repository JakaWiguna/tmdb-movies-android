package com.jakawiguna.tmdbmovies.detail.domain.repository

import com.jakawiguna.tmdbmovies.core.error.AppResult
import com.jakawiguna.tmdbmovies.detail.domain.model.MovieDetail
import kotlinx.coroutines.flow.Flow

interface MovieDetailRepository {
    fun detail(movieId: Int): Flow<AppResult<MovieDetail>>
}
