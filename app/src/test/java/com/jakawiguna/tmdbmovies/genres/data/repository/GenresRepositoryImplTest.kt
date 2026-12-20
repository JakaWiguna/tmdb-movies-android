package com.jakawiguna.tmdbmovies.genres.data.repository

import com.jakawiguna.tmdbmovies.core.error.AppError
import com.jakawiguna.tmdbmovies.core.error.AppResult
import com.jakawiguna.tmdbmovies.core.network.TmdbApi
import com.jakawiguna.tmdbmovies.genres.data.remote.GenreDto
import com.jakawiguna.tmdbmovies.genres.data.remote.GenreListDto
import com.jakawiguna.tmdbmovies.genres.domain.model.Genre
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response
import java.io.IOException

class GenresRepositoryImplTest {
    private val api: TmdbApi = mockk()
    private val repository = GenresRepositoryImpl(api)

    @Test
    fun success_mapsDtosToGenres() =
        runTest {
            coEvery { api.genres() } returns GenreListDto(listOf(GenreDto(28, "Action")))

            assertEquals(
                AppResult.Success(listOf(Genre(28, "Action"))),
                repository.genres(),
            )
        }

    @Test
    fun unauthorized_returnsUnauthorizedFailure() =
        runTest {
            coEvery { api.genres() } throws HttpException(Response.error<Any>(401, "".toResponseBody()))

            assertEquals(AppResult.Failure(AppError.Unauthorized), repository.genres())
        }

    @Test
    fun ioException_returnsNoConnectionFailure() =
        runTest {
            coEvery { api.genres() } throws IOException("offline")

            assertEquals(AppResult.Failure(AppError.NoConnection), repository.genres())
        }
}
