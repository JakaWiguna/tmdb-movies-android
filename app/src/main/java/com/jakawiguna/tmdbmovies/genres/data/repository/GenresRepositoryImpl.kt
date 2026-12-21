package com.jakawiguna.tmdbmovies.genres.data.repository

import com.jakawiguna.tmdbmovies.core.error.AppResult
import com.jakawiguna.tmdbmovies.core.error.safeApiCall
import com.jakawiguna.tmdbmovies.core.model.Genre
import com.jakawiguna.tmdbmovies.core.network.toDomain
import com.jakawiguna.tmdbmovies.genres.data.remote.GenresApi
import com.jakawiguna.tmdbmovies.genres.domain.repository.GenresRepository
import javax.inject.Inject

class GenresRepositoryImpl
    @Inject
    constructor(
        private val api: GenresApi,
    ) : GenresRepository {
        override suspend fun genres(forceRefresh: Boolean): AppResult<List<Genre>> =
            safeApiCall { api.genres().genres.map { it.toDomain() } }
    }
