package com.jakawiguna.tmdbmovies.core.network

import com.jakawiguna.tmdbmovies.BuildConfig

object TmdbConfig {
    const val BASE_URL = "https://api.themoviedb.org/3/"

    fun token(): String = BuildConfig.TMDB_TOKEN
}
