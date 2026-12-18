package com.jakawiguna.tmdbmovies.genres.domain

import com.jakawiguna.tmdbmovies.core.error.AppResult
import javax.inject.Inject

class GetGenresUseCase
    @Inject
    constructor(
        private val repository: GenresRepository,
    ) {
        suspend operator fun invoke(forceRefresh: Boolean = false): AppResult<List<Genre>> =
            repository.genres(forceRefresh)
    }
