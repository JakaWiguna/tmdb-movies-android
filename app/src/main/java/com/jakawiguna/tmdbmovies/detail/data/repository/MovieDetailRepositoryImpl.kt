package com.jakawiguna.tmdbmovies.detail.data.repository

import com.jakawiguna.tmdbmovies.core.error.AppResult
import com.jakawiguna.tmdbmovies.core.error.safeApiCall
import com.jakawiguna.tmdbmovies.detail.data.mapper.toDomain
import com.jakawiguna.tmdbmovies.detail.data.remote.MovieDetailApi
import com.jakawiguna.tmdbmovies.detail.domain.model.MovieDetail
import com.jakawiguna.tmdbmovies.detail.domain.repository.MovieDetailRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject

class MovieDetailRepositoryImpl
    @Inject
    constructor(
        private val api: MovieDetailApi,
    ) : MovieDetailRepository {
        override fun detail(movieId: Int): Flow<AppResult<MovieDetail>> =
            flow { emit(safeApiCall { api.movieDetail(movieId).toDomain() }) }
    }
