package com.jakawiguna.tmdbmovies.core.network

import com.jakawiguna.tmdbmovies.detail.data.remote.MovieDetailDto
import com.jakawiguna.tmdbmovies.genres.data.remote.GenreListDto
import com.jakawiguna.tmdbmovies.movies.data.remote.MovieDto
import com.jakawiguna.tmdbmovies.reviews.data.remote.ReviewDto
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface TmdbApi {
    @GET("genre/movie/list")
    suspend fun genres(): GenreListDto

    @GET("discover/movie")
    suspend fun discover(
        @Query("with_genres") genreId: Int,
        @Query("page") page: Int,
        @Query("include_adult") includeAdult: Boolean = false,
    ): PagedDto<MovieDto>

    @GET("movie/{id}")
    suspend fun movieDetail(
        @Path("id") id: Int,
        @Query("append_to_response") append: String = "videos",
    ): MovieDetailDto

    @GET("movie/{id}/reviews")
    suspend fun reviews(
        @Path("id") id: Int,
        @Query("page") page: Int,
    ): PagedDto<ReviewDto>
}
