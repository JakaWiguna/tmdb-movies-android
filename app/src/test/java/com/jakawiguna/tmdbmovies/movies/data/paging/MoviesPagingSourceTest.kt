package com.jakawiguna.tmdbmovies.movies.data.paging

import androidx.paging.PagingSource.LoadParams
import androidx.paging.PagingSource.LoadResult
import com.jakawiguna.tmdbmovies.core.error.AppError
import com.jakawiguna.tmdbmovies.core.error.toAppError
import com.jakawiguna.tmdbmovies.core.network.PagedDto
import com.jakawiguna.tmdbmovies.movies.data.remote.MovieDto
import com.jakawiguna.tmdbmovies.movies.data.remote.MoviesApi
import com.jakawiguna.tmdbmovies.movies.domain.model.Movie
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response

class MoviesPagingSourceTest {
    private val api: MoviesApi = mockk()
    private val source = MoviesPagingSource(api, genreId = 28)

    private fun refresh() = LoadParams.Refresh<Int>(key = null, loadSize = 20, placeholdersEnabled = false)

    private fun append(page: Int) = LoadParams.Append(key = page, loadSize = 20, placeholdersEnabled = false)

    @Test
    fun firstPage_requestsPageOneWithTheGenreAndReturnsNextKeyTwo() =
        runTest {
            coEvery { api.discover(28, 1, false) } returns
                PagedDto(page = 1, results = listOf(MovieDto(id = 1, title = "A")), totalPages = 3)

            val result = source.load(refresh()) as LoadResult.Page<Int, Movie>

            assertEquals(2, result.nextKey)
            assertNull(result.prevKey)
        }

    @Test
    fun lastPage_hasNoNextKeyAndNeverRequestsAPageBeyondTheEnd() =
        runTest {
            coEvery { api.discover(28, 3, false) } returns
                PagedDto(page = 3, results = listOf(MovieDto(id = 41, title = "B")), totalPages = 3)

            val result = source.load(append(3)) as LoadResult.Page<Int, Movie>

            assertNull(result.nextKey)
            coVerify(exactly = 0) { api.discover(any(), 4, any()) }
        }

    @Test
    fun emptyFirstPage_returnsNoItemsAndNoNextKey() =
        runTest {
            coEvery { api.discover(28, 1, false) } returns PagedDto(page = 1, results = emptyList(), totalPages = 0)

            val result = source.load(refresh()) as LoadResult.Page<Int, Movie>

            assertEquals(emptyList<Any>(), result.data)
            assertNull(result.nextKey)
        }

    @Test
    fun rateLimit_returnsAnErrorThatMapsToRateLimited() =
        runTest {
            coEvery { api.discover(28, 1, false) } throws HttpException(Response.error<Any>(429, "".toResponseBody()))

            val result = source.load(refresh())

            assertEquals(AppError.RateLimited, (result as LoadResult.Error).throwable.toAppError())
        }

    @Test
    fun movieRepeatedOnALaterPage_isDroppedSoListKeysStayUnique() =
        runTest {
            coEvery { api.discover(28, 1, false) } returns
                PagedDto(page = 1, results = listOf(MovieDto(id = 98, title = "A")), totalPages = 3)
            coEvery { api.discover(28, 2, false) } returns
                PagedDto(
                    page = 2,
                    results = listOf(MovieDto(id = 98, title = "A"), MovieDto(id = 99, title = "B")),
                    totalPages = 3,
                )

            source.load(refresh())
            val second = source.load(append(2)) as LoadResult.Page<Int, Movie>

            assertEquals(listOf(99), second.data.map { it.id })
        }
}
