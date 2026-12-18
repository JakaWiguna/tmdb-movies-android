package com.jakawiguna.tmdbmovies.movies.data

import androidx.paging.PagingSource
import androidx.paging.PagingState
import com.jakawiguna.tmdbmovies.core.error.AppException
import com.jakawiguna.tmdbmovies.core.error.AppResult
import com.jakawiguna.tmdbmovies.core.error.safeApiCall
import com.jakawiguna.tmdbmovies.core.network.TmdbApi
import com.jakawiguna.tmdbmovies.core.network.toDomain
import com.jakawiguna.tmdbmovies.movies.domain.Movie

private const val FIRST_PAGE = 1

/** Loads one TMDB discover page per key. The key is the page number; the last page has no next key. */
class MoviesPagingSource(
    private val api: TmdbApi,
    private val genreId: Int,
) : PagingSource<Int, Movie>() {
    override fun getRefreshKey(state: PagingState<Int, Movie>): Int? =
        state.anchorPosition?.let { position ->
            state.closestPageToPosition(position)?.let { page -> page.prevKey?.plus(1) ?: page.nextKey?.minus(1) }
        }

    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, Movie> {
        val page = params.key ?: FIRST_PAGE
        return when (val result = safeApiCall { api.discover(genreId, page, includeAdult = false) }) {
            is AppResult.Success -> {
                LoadResult.Page(
                    data = result.value.results.map { it.toDomain() },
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
