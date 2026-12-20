package com.jakawiguna.tmdbmovies.detail.presentation

import com.jakawiguna.tmdbmovies.core.error.AppError
import com.jakawiguna.tmdbmovies.core.error.AppResult
import com.jakawiguna.tmdbmovies.core.testing.MainDispatcherRule
import com.jakawiguna.tmdbmovies.detail.domain.model.MovieDetail
import com.jakawiguna.tmdbmovies.detail.domain.model.Trailer
import com.jakawiguna.tmdbmovies.detail.domain.repository.MovieDetailRepository
import com.jakawiguna.tmdbmovies.detail.domain.usecase.GetMovieDetailUseCase
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import org.junit.Assert.assertEquals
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
        return DetailViewModel(movieId = 1, getMovieDetail = GetMovieDetailUseCase(repository))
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
}
