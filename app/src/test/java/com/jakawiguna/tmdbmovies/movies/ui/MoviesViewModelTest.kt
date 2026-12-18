package com.jakawiguna.tmdbmovies.movies.ui

import androidx.lifecycle.SavedStateHandle
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import androidx.paging.PagingSource
import androidx.paging.PagingState
import androidx.paging.testing.asSnapshot
import com.jakawiguna.tmdbmovies.core.testing.MainDispatcherRule
import com.jakawiguna.tmdbmovies.movies.domain.GetMoviesByGenreUseCase
import com.jakawiguna.tmdbmovies.movies.domain.Movie
import com.jakawiguna.tmdbmovies.movies.domain.MoviesRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class MoviesViewModelTest {
    @get:Rule
    val mainDispatcher = MainDispatcherRule()

    /** Three pages of 20 movies (ids 1..60). */
    private class ThreePageSource : PagingSource<Int, Movie>() {
        override fun getRefreshKey(state: PagingState<Int, Movie>): Int? = null

        override suspend fun load(params: LoadParams<Int>): LoadResult<Int, Movie> {
            val page = params.key ?: 1
            val ids = (page - 1) * 20 + 1..page * 20
            return LoadResult.Page(
                data = ids.map { Movie(it, "Movie $it", null, "2010", 7.0, "") },
                prevKey = if (page == 1) null else page - 1,
                nextKey = if (page == 3) null else page + 1,
            )
        }
    }

    private val repository =
        object : MoviesRepository {
            override fun movies(genreId: Int): Flow<PagingData<Movie>> =
                Pager(PagingConfig(pageSize = 20, enablePlaceholders = false)) { ThreePageSource() }.flow
        }

    @Test
    fun scrollingToTheEnd_loadsTheLaterPages() =
        runTest {
            val viewModel =
                MoviesViewModel(
                    getMoviesByGenre = GetMoviesByGenreUseCase(repository),
                    savedStateHandle = SavedStateHandle(mapOf("genreId" to 28)),
                )

            val shown = viewModel.movies.asSnapshot { scrollTo(index = 39) }

            assertTrue("page 2 not loaded", shown.any { it.id == 21 })
            assertTrue("page 3 not loaded", shown.any { it.id == 41 })
        }
}
