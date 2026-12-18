package com.jakawiguna.tmdbmovies.movies.domain

import androidx.paging.PagingData
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetMoviesByGenreUseCase
    @Inject
    constructor(
        private val repository: MoviesRepository,
    ) {
        operator fun invoke(genreId: Int): Flow<PagingData<Movie>> = repository.movies(genreId)
    }
