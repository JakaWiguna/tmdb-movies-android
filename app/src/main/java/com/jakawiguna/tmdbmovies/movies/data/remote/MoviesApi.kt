package com.jakawiguna.tmdbmovies.movies.data.remote

import com.jakawiguna.tmdbmovies.core.network.PagedDto
import retrofit2.http.GET
import retrofit2.http.Query

interface MoviesApi {
    @GET("discover/movie")
    suspend fun discover(
        @Query("with_genres") genreId: Int,
        @Query("page") page: Int,
        @Query("include_adult") includeAdult: Boolean = false,
    ): PagedDto<MovieDto>
}
