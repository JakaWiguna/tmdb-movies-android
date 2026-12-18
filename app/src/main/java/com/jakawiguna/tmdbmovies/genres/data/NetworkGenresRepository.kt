package com.jakawiguna.tmdbmovies.genres.data

import com.jakawiguna.tmdbmovies.core.error.AppResult
import com.jakawiguna.tmdbmovies.core.error.safeApiCall
import com.jakawiguna.tmdbmovies.core.network.TmdbApi
import com.jakawiguna.tmdbmovies.core.network.toDomain
import com.jakawiguna.tmdbmovies.genres.domain.Genre
import com.jakawiguna.tmdbmovies.genres.domain.GenresRepository
import javax.inject.Inject

class NetworkGenresRepository
    @Inject
    constructor(
        private val api: TmdbApi,
    ) : GenresRepository {
        override suspend fun genres(forceRefresh: Boolean): AppResult<List<Genre>> =
            safeApiCall { api.genres().genres.map { it.toDomain() } }
    }
