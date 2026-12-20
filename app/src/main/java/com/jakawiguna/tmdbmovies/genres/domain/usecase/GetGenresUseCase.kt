package com.jakawiguna.tmdbmovies.genres.domain.usecase

import com.jakawiguna.tmdbmovies.core.error.AppResult
import com.jakawiguna.tmdbmovies.genres.domain.model.Genre
import com.jakawiguna.tmdbmovies.genres.domain.repository.GenresRepository
import javax.inject.Inject

class GetGenresUseCase
    @Inject
    constructor(
        private val repository: GenresRepository,
    ) {
        suspend operator fun invoke(forceRefresh: Boolean = false): AppResult<List<Genre>> =
            repository.genres(forceRefresh)
    }
