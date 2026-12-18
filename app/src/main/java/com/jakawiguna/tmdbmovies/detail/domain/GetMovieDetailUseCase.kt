package com.jakawiguna.tmdbmovies.detail.domain

import com.jakawiguna.tmdbmovies.core.error.AppResult
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetMovieDetailUseCase
    @Inject
    constructor(
        private val repository: MovieDetailRepository,
    ) {
        operator fun invoke(movieId: Int): Flow<AppResult<MovieDetail>> = repository.detail(movieId)
    }
