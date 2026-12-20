package com.jakawiguna.tmdbmovies.movies.domain.repository

import androidx.paging.PagingData
import com.jakawiguna.tmdbmovies.movies.domain.model.Movie
import kotlinx.coroutines.flow.Flow

interface MoviesRepository {
    fun movies(genreId: Int): Flow<PagingData<Movie>>
}
