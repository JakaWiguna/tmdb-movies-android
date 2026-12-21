package com.jakawiguna.tmdbmovies.movies.data.paging

import androidx.paging.PagingSource
import androidx.paging.PagingState
import com.jakawiguna.tmdbmovies.core.error.AppException
import com.jakawiguna.tmdbmovies.core.error.AppResult
import com.jakawiguna.tmdbmovies.core.error.safeApiCall
import com.jakawiguna.tmdbmovies.movies.data.mapper.toDomain
import com.jakawiguna.tmdbmovies.movies.data.remote.MoviesApi
import com.jakawiguna.tmdbmovies.movies.domain.model.Movie

private const val FIRST_PAGE = 1

/** Loads one TMDB discover page per key. The key is the page number; the last page has no next key. */
class MoviesPagingSource(
    private val api: MoviesApi,
    private val genreId: Int,
) : PagingSource<Int, Movie>() {
    // TMDB pages can overlap while results shift; ids already emitted by this source are skipped so
    // list keys stay unique. A refresh creates a new source, which starts with an empty set.
    private val seenIds = mutableSetOf<Int>()

    override fun getRefreshKey(state: PagingState<Int, Movie>): Int? =
        state.anchorPosition?.let { position ->
            state.closestPageToPosition(position)?.let { page -> page.prevKey?.plus(1) ?: page.nextKey?.minus(1) }
        }

    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, Movie> {
        val page = params.key ?: FIRST_PAGE
        return when (val result = safeApiCall { api.discover(genreId, page, includeAdult = false) }) {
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
