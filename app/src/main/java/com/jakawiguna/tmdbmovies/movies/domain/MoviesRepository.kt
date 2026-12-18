package com.jakawiguna.tmdbmovies.movies.domain

import androidx.paging.PagingData
import kotlinx.coroutines.flow.Flow

interface MoviesRepository {
    fun movies(genreId: Int): Flow<PagingData<Movie>>
}
