package com.jakawiguna.tmdbmovies.movies.domain.usecase

import androidx.paging.PagingData
import com.jakawiguna.tmdbmovies.movies.domain.model.Movie
import com.jakawiguna.tmdbmovies.movies.domain.repository.MoviesRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetMoviesByGenreUseCase
    @Inject
    constructor(
        private val repository: MoviesRepository,
    ) {
        operator fun invoke(genreId: Int): Flow<PagingData<Movie>> = repository.movies(genreId)
    }
