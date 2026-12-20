package com.jakawiguna.tmdbmovies.genres.data.repository

import com.jakawiguna.tmdbmovies.core.error.AppResult
import com.jakawiguna.tmdbmovies.core.error.safeApiCall
import com.jakawiguna.tmdbmovies.core.network.TmdbApi
import com.jakawiguna.tmdbmovies.genres.data.mapper.toDomain
import com.jakawiguna.tmdbmovies.genres.domain.model.Genre
import com.jakawiguna.tmdbmovies.genres.domain.repository.GenresRepository
import javax.inject.Inject

class GenresRepositoryImpl
    @Inject
    constructor(
        private val api: TmdbApi,
    ) : GenresRepository {
        override suspend fun genres(forceRefresh: Boolean): AppResult<List<Genre>> =
            safeApiCall { api.genres().genres.map { it.toDomain() } }
    }
