package com.jakawiguna.tmdbmovies.reviews.data.paging

import androidx.paging.PagingSource
import androidx.paging.PagingState
import com.jakawiguna.tmdbmovies.core.error.AppException
import com.jakawiguna.tmdbmovies.core.error.AppResult
import com.jakawiguna.tmdbmovies.core.error.safeApiCall
import com.jakawiguna.tmdbmovies.reviews.data.mapper.toDomain
import com.jakawiguna.tmdbmovies.reviews.data.remote.ReviewsApi
import com.jakawiguna.tmdbmovies.reviews.domain.model.Review

private const val FIRST_PAGE = 1

/** Loads one TMDB reviews page per key. The key is the page number; the last page has no next key. */
class ReviewsPagingSource(
    private val api: ReviewsApi,
    private val movieId: Int,
) : PagingSource<Int, Review>() {
    // TMDB pages can overlap while results shift; ids already emitted by this source are skipped so
    // list keys stay unique. A refresh creates a new source, which starts with an empty set.
    private val seenIds = mutableSetOf<String>()

    override fun getRefreshKey(state: PagingState<Int, Review>): Int? =
        state.anchorPosition?.let { position ->
            state.closestPageToPosition(position)?.let { page -> page.prevKey?.plus(1) ?: page.nextKey?.minus(1) }
        }

    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, Review> {
        val page = params.key ?: FIRST_PAGE
        return when (val result = safeApiCall { api.reviews(movieId, page) }) {
            is AppResult.Success -> {
                LoadResult.Page(
                    data =
                        result.value.results
                            .map { it.toDomain() }
                            .filter { seenIds.add(it.id) },
                    prevKey = if (page == FIRST_PAGE) null else page - 1,
                    nextKey = if (page >= result.value.totalPages) null else page + 1,
                )
            }

            is AppResult.Failure -> {
                LoadResult.Error(AppException(result.error))
            }
        }
    }
}
