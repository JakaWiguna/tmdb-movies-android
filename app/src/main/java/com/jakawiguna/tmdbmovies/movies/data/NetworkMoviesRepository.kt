package com.jakawiguna.tmdbmovies.movies.data

import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import com.jakawiguna.tmdbmovies.core.network.TmdbApi
import com.jakawiguna.tmdbmovies.movies.domain.Movie
import com.jakawiguna.tmdbmovies.movies.domain.MoviesRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

private const val PAGE_SIZE = 20

class NetworkMoviesRepository
    @Inject
    constructor(
        private val api: TmdbApi,
    ) : MoviesRepository {
        override fun movies(genreId: Int): Flow<PagingData<Movie>> =
            Pager(
                config = PagingConfig(pageSize = PAGE_SIZE, enablePlaceholders = false),
                pagingSourceFactory = { MoviesPagingSource(api, genreId) },
            ).flow
    }
