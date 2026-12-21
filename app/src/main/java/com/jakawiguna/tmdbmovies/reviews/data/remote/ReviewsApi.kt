package com.jakawiguna.tmdbmovies.reviews.data.remote

import com.jakawiguna.tmdbmovies.core.network.PagedDto
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface ReviewsApi {
    @GET("movie/{id}/reviews")
    suspend fun reviews(
        @Path("id") id: Int,
        @Query("page") page: Int,
    ): PagedDto<ReviewDto>
}
