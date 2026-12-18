package com.jakawiguna.tmdbmovies.reviews.ui

import androidx.lifecycle.SavedStateHandle
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import androidx.paging.PagingSource
import androidx.paging.PagingState
import androidx.paging.testing.asSnapshot
import com.jakawiguna.tmdbmovies.core.testing.MainDispatcherRule
import com.jakawiguna.tmdbmovies.reviews.domain.GetReviewsUseCase
import com.jakawiguna.tmdbmovies.reviews.domain.Review
import com.jakawiguna.tmdbmovies.reviews.domain.ReviewsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class ReviewsViewModelTest {
    @get:Rule
    val mainDispatcher = MainDispatcherRule()

    /** Three pages of 20 reviews (ids r1..r60). */
    private class ThreePageSource : PagingSource<Int, Review>() {
        override fun getRefreshKey(state: PagingState<Int, Review>): Int? = null

        override suspend fun load(params: LoadParams<Int>): LoadResult<Int, Review> {
            val page = params.key ?: 1
            val ids = (page - 1) * 20 + 1..page * 20
            return LoadResult.Page(
                data = ids.map { Review("r$it", "Author $it", "Text $it", null, null, null) },
                prevKey = if (page == 1) null else page - 1,
                nextKey = if (page == 3) null else page + 1,
            )
        }
    }

    private val repository =
        object : ReviewsRepository {
            override fun reviews(movieId: Int): Flow<PagingData<Review>> =
                Pager(PagingConfig(pageSize = 20, enablePlaceholders = false)) { ThreePageSource() }.flow
        }

    @Test
    fun scrollingToTheEnd_loadsTheLaterPages() =
        runTest {
            val viewModel =
                ReviewsViewModel(
                    getReviews = GetReviewsUseCase(repository),
                    savedStateHandle = SavedStateHandle(mapOf("movieId" to 27205)),
                )

            val shown = viewModel.reviews.asSnapshot { scrollTo(index = 39) }

            assertTrue("page 2 not loaded", shown.any { it.id == "r21" })
            assertTrue("page 3 not loaded", shown.any { it.id == "r41" })
        }
}
