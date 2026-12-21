package com.jakawiguna.tmdbmovies.detail.data.repository

import com.jakawiguna.tmdbmovies.core.error.AppError
import com.jakawiguna.tmdbmovies.core.error.AppResult
import com.jakawiguna.tmdbmovies.core.model.Genre
import com.jakawiguna.tmdbmovies.core.network.GenreDto
import com.jakawiguna.tmdbmovies.detail.data.remote.MovieDetailApi
import com.jakawiguna.tmdbmovies.detail.data.remote.MovieDetailDto
import com.jakawiguna.tmdbmovies.detail.data.remote.VideoDto
import com.jakawiguna.tmdbmovies.detail.data.remote.VideosDto
import com.jakawiguna.tmdbmovies.detail.domain.model.MovieDetail
import com.jakawiguna.tmdbmovies.detail.domain.model.Trailer
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response

class MovieDetailRepositoryImplTest {
    private val api: MovieDetailApi = mockk()
    private val repository = MovieDetailRepositoryImpl(api)

    @Test
    fun success_mapsDetailAndSelectsTrailer() =
        runTest {
            coEvery { api.movieDetail(27205) } returns
                MovieDetailDto(
                    id = 27205,
                    title = "Inception",
                    overview = "A thief.",
                    runtime = 148,
                    voteAverage = 8.4,
                    genres = listOf(GenreDto(878, "Science Fiction")),
                    videos =
                        VideosDto(
                            listOf(VideoDto(key = "abc", site = "YouTube", type = "Trailer", official = true)),
                        ),
                )

            val result = repository.detail(27205).first()

            assertEquals(
                AppResult.Success(
                    MovieDetail(
                        id = 27205,
                        title = "Inception",
                        overview = "A thief.",
                        posterPath = null,
                        backdropPath = null,
                        releaseDate = null,
                        runtimeMinutes = 148,
                        voteAverage = 8.4,
                        genres = listOf(Genre(878, "Science Fiction")),
                        trailer = Trailer(youtubeKey = "abc", isTeaser = false),
                    ),
                ),
                result,
            )
        }

    @Test
    fun notFound_emitsNotFoundFailure() =
        runTest {
            coEvery { api.movieDetail(any()) } throws HttpException(Response.error<Any>(404, "".toResponseBody()))

            assertEquals(AppResult.Failure(AppError.NotFound), repository.detail(1).first())
        }
}
