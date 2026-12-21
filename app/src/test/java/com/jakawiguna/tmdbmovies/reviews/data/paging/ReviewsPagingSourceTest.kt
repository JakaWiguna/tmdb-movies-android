package com.jakawiguna.tmdbmovies.reviews.data.paging

import androidx.paging.PagingSource.LoadParams
import androidx.paging.PagingSource.LoadResult
import com.jakawiguna.tmdbmovies.core.network.PagedDto
import com.jakawiguna.tmdbmovies.reviews.data.remote.ReviewDto
import com.jakawiguna.tmdbmovies.reviews.data.remote.ReviewsApi
import com.jakawiguna.tmdbmovies.reviews.domain.model.Review
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ReviewsPagingSourceTest {
    private val api: ReviewsApi = mockk()
    private val source = ReviewsPagingSource(api, movieId = 27205)

    private fun refresh() = LoadParams.Refresh<Int>(key = null, loadSize = 20, placeholdersEnabled = false)

    private fun append(page: Int) = LoadParams.Append(key = page, loadSize = 20, placeholdersEnabled = false)

    @Test
    fun firstPage_requestsPageOneAndReturnsNextKeyTwo() =
        runTest {
            coEvery { api.reviews(27205, 1) } returns
                PagedDto(
                    page = 1,
                    results = listOf(ReviewDto(id = "r1", author = "A", content = "Good")),
                    totalPages = 3,
                )

            val result = source.load(refresh()) as LoadResult.Page<Int, Review>

            assertEquals(listOf(Review("r1", "A", "Good", null, null, null)), result.data)
            assertEquals(2, result.nextKey)
            assertNull(result.prevKey)
        }

    @Test
    fun lastPage_hasNoNextKey() =
        runTest {
            coEvery { api.reviews(27205, 3) } returns
                PagedDto(
                    page = 3,
                    results = listOf(ReviewDto(id = "r9", author = "B", content = "Fine")),
                    totalPages = 3,
                )

            val result = source.load(append(3)) as LoadResult.Page<Int, Review>

            assertNull(result.nextKey)
        }

    @Test
    fun emptyFirstPage_returnsNoItemsAndNoNextKey() =
        runTest {
            coEvery { api.reviews(27205, 1) } returns PagedDto(page = 1, results = emptyList(), totalPages = 0)

            val result = source.load(refresh()) as LoadResult.Page<Int, Review>

            assertEquals(emptyList<Review>(), result.data)
            assertNull(result.nextKey)
        }

    @Test
    fun reviewRepeatedOnALaterPage_isDroppedSoListKeysStayUnique() =
        runTest {
            coEvery { api.reviews(27205, 1) } returns
                PagedDto(page = 1, results = listOf(ReviewDto(id = "r1", author = "A", content = "x")), totalPages = 3)
            coEvery { api.reviews(27205, 2) } returns
                PagedDto(
                    page = 2,
                    results =
                        listOf(
                            ReviewDto(id = "r1", author = "A", content = "x"),
                            ReviewDto(id = "r2", author = "B", content = "y"),
                        ),
                    totalPages = 3,
                )

            source.load(refresh())
            val second = source.load(append(2)) as LoadResult.Page<Int, Review>

            assertEquals(listOf("r2"), second.data.map { it.id })
        }
}
