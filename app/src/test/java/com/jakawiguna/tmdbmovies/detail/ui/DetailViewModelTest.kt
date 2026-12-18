package com.jakawiguna.tmdbmovies.detail.ui

import androidx.lifecycle.SavedStateHandle
import app.cash.turbine.test
import com.jakawiguna.tmdbmovies.core.error.AppError
import com.jakawiguna.tmdbmovies.core.error.AppResult
import com.jakawiguna.tmdbmovies.core.testing.MainDispatcherRule
import com.jakawiguna.tmdbmovies.detail.domain.GetMovieDetailUseCase
import com.jakawiguna.tmdbmovies.detail.domain.MovieDetail
import com.jakawiguna.tmdbmovies.detail.domain.MovieDetailRepository
import com.jakawiguna.tmdbmovies.detail.domain.Trailer
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class DetailViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private fun detail(trailer: Trailer? = Trailer("abc", isTeaser = false)) =
        MovieDetail(
            id = 1,
            title = "Inception",
            overview = "A thief.",
            posterPath = null,
            backdropPath = null,
            releaseDate = "2010-07-16",
            runtimeMinutes = 148,
            voteAverage = 8.4,
            genres = emptyList(),
            trailer = trailer,
        )

    private fun viewModel(result: AppResult<MovieDetail>): DetailViewModel {
        val repository =
            object : MovieDetailRepository {
                override fun detail(movieId: Int): Flow<AppResult<MovieDetail>> = flowOf(result)
            }
        return DetailViewModel(GetMovieDetailUseCase(repository), SavedStateHandle(mapOf("movieId" to 1)))
    }

    @Test
    fun success_becomesContent() {
        val viewModel = viewModel(AppResult.Success(detail()))

        mainDispatcherRule.dispatcher.scheduler.advanceUntilIdle()

        assertEquals(DetailUiState.Content(detail()), viewModel.state.value)
    }

    @Test
    fun failure_becomesError() {
        val viewModel = viewModel(AppResult.Failure(AppError.NotFound))

        mainDispatcherRule.dispatcher.scheduler.advanceUntilIdle()

        assertEquals(DetailUiState.Error(AppError.NotFound), viewModel.state.value)
    }

    @Test
    fun trailerFailed_opensYouTubeWithTheKey() =
        runTest {
            val viewModel = viewModel(AppResult.Success(detail()))
            mainDispatcherRule.dispatcher.scheduler.advanceUntilIdle()

            viewModel.events.test {
                viewModel.onTrailerFailed()
                assertEquals(DetailEvent.OpenYouTube("abc"), awaitItem())
                cancelAndIgnoreRemainingEvents()
            }
        }

    @Test
    fun trailerFailed_withoutTrailer_emitsNothing() =
        runTest {
            val viewModel = viewModel(AppResult.Success(detail(trailer = null)))
            mainDispatcherRule.dispatcher.scheduler.advanceUntilIdle()

            viewModel.events.test {
                viewModel.onTrailerFailed()
                expectNoEvents()
            }
            assertTrue(viewModel.state.value is DetailUiState.Content)
        }
}
