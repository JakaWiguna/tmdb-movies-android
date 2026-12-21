package com.jakawiguna.tmdbmovies.genres.data.remote

import com.jakawiguna.tmdbmovies.core.network.GenreDto
import kotlinx.serialization.Serializable
import retrofit2.http.GET

interface GenresApi {
    @GET("genre/movie/list")
    suspend fun genres(): GenreListDto
}

@Serializable
data class GenreListDto(
    val genres: List<GenreDto> = emptyList(),
)
