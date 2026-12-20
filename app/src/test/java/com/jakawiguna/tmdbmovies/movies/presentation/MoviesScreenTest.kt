package com.jakawiguna.tmdbmovies.movies.presentation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import androidx.paging.PagingSource
import androidx.paging.PagingState
import androidx.paging.compose.collectAsLazyPagingItems
import com.jakawiguna.tmdbmovies.core.error.AppError
import com.jakawiguna.tmdbmovies.core.error.AppException
import com.jakawiguna.tmdbmovies.core.ui.theme.TmdbTheme
import com.jakawiguna.tmdbmovies.movies.domain.model.Movie
import kotlinx.coroutines.flow.Flow
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.util.concurrent.atomic.AtomicInteger

private const val DRAG_START_FRACTION = 0.5f
private const val DRAG_STEPS = 30
private const val DRAG_STEP_PX = 15f

@RunWith(RobolectricTestRunner::class)
class MoviesScreenTest {
    @get:Rule
    val composeRule = createComposeRule()

    private val inception = Movie(1, "Inception", "/p.jpg", "2010", 8.4, "A thief.")
    private val untitled = Movie(2, "Untitled", null, null, 0.0, "")

    private fun pagerOf(
        movies: List<Movie>,
        loads: AtomicInteger = AtomicInteger(),
        failFromLoad: Int = Int.MAX_VALUE,
    ): Flow<PagingData<Movie>> =
        Pager(PagingConfig(pageSize = 20)) {
            object : PagingSource<Int, Movie>() {
                override fun getRefreshKey(state: PagingState<Int, Movie>): Int? = null

                override suspend fun load(params: LoadParams<Int>): LoadResult<Int, Movie> {
                    if (loads.incrementAndGet() >= failFromLoad) {
                        return LoadResult.Error(AppException(AppError.NoConnection))
                    }
                    return LoadResult.Page(data = movies, prevKey = null, nextKey = null)
                }
            }
        }.flow

    @Composable
    private fun Screen(
        movies: List<Movie>,
        onMovieClick: (Movie) -> Unit = {},
        loads: AtomicInteger = AtomicInteger(),
        failFromLoad: Int = Int.MAX_VALUE,
    ) {
        val items = remember { pagerOf(movies, loads, failFromLoad) }.collectAsLazyPagingItems()
        TmdbTheme {
            MoviesScreen(genreName = "Action", movies = items, onMovieClick = onMovieClick, onBack = {})
        }
    }

    @Test
    fun aMovie_showsTitleYearAndRatingAsOneDescribedItem() {
        composeRule.setContent { Screen(listOf(inception)) }

        composeRule.onNodeWithText("Inception").assertExists()
        composeRule.onNodeWithText("2010").assertExists()
        composeRule.onNodeWithContentDescription("Inception, 8.4 out of 10, 2010").assertExists()
        composeRule.onNodeWithText("Load more").assertDoesNotExist()
    }

    @Test
    fun missingPosterAndYear_renderWithoutCrashOrDashPlaceholder() {
        composeRule.setContent { Screen(listOf(untitled)) }

        composeRule.onNodeWithText("Untitled").assertExists()
        composeRule.onNodeWithText("-").assertDoesNotExist()
        composeRule.onNodeWithText("—").assertDoesNotExist()
    }

    @Test
    fun emptyGenre_showsTheEmptyMessage() {
        composeRule.setContent { Screen(emptyList()) }
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithText("No movies in this genre.").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithText("No movies in this genre.").assertExists()
    }

    @Test
    fun swipingDown_refreshesTheList() {
        val loads = AtomicInteger()
        composeRule.setContent {
            Screen(
                List(30) { Movie(it + 1, "Movie ${it + 1}", null, "2010", 7.0, "") },
                loads = loads,
            )
        }
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithText("Movie 1").fetchSemanticsNodes().isNotEmpty()
        }

        pullDown()

        assertEquals(2, loads.get())
    }

    @Test
    fun aFailedRefresh_keepsTheMoviesAndShowsTheMessage() {
        composeRule.setContent { Screen(listOf(inception), failFromLoad = 2) }
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithText("Inception").fetchSemanticsNodes().isNotEmpty()
        }

        pullDown()

        composeRule.onNodeWithText("Inception").assertExists()
        composeRule.onNodeWithText("No internet connection.").assertExists()
    }

    @Test
    fun emptyGenre_retryLoadsAgain() {
        val loads = AtomicInteger()
        composeRule.setContent { Screen(emptyList(), loads = loads) }
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithText("No movies in this genre.").fetchSemanticsNodes().isNotEmpty()
        }

        composeRule.onNodeWithText("Retry").performClick()
        composeRule.waitForIdle()

        assertEquals(2, loads.get())
    }

    @Test
    fun theTopBar_hasNoRefreshButton() {
        composeRule.setContent { Screen(listOf(inception)) }

        composeRule.onNodeWithContentDescription("Refresh").assertDoesNotExist()
    }

    private fun pullDown() {
        composeRule.onRoot().performTouchInput {
            down(Offset(centerX, height * DRAG_START_FRACTION))
            repeat(DRAG_STEPS) { moveBy(Offset(0f, DRAG_STEP_PX)) }
            up()
        }
        composeRule.waitForIdle()
    }

    @Test
    fun clickingAMovie_reportsIt() {
        var clicked: Movie? = null
        composeRule.setContent { Screen(listOf(inception), onMovieClick = { clicked = it }) }

        composeRule.onNodeWithText("Inception").performClick()

        assertEquals(inception, clicked)
    }
}
