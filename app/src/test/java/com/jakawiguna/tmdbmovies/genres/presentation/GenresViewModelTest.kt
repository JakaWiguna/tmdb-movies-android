package com.jakawiguna.tmdbmovies.genres.presentation

import app.cash.turbine.test
import com.jakawiguna.tmdbmovies.core.error.AppError
import com.jakawiguna.tmdbmovies.core.error.AppResult
import com.jakawiguna.tmdbmovies.core.testing.MainDispatcherRule
import com.jakawiguna.tmdbmovies.genres.domain.model.Genre
import com.jakawiguna.tmdbmovies.genres.domain.usecase.GetGenresUseCase
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class GenresViewModelTest {
    @get:Rule
    val mainDispatcher = MainDispatcherRule()

    private val useCase: GetGenresUseCase = mockk()

    @Test
    fun success_emitsLoadingThenContentSortedByName() =
        runTest {
            coEvery { useCase(any()) } returns
                AppResult.Success(listOf(Genre(2, "drama"), Genre(1, "Action")))

            val viewModel = GenresViewModel(useCase)

            viewModel.state.test {
                assertEquals(GenresUiState.Loading, awaitItem())
                mainDispatcher.dispatcher.scheduler.advanceUntilIdle()
                assertEquals(
                    GenresUiState.Content(listOf(Genre(1, "Action"), Genre(2, "drama"))),
                    awaitItem(),
                )
            }
        }

    @Test
    fun emptyList_emitsEmpty() =
        runTest {
            coEvery { useCase(any()) } returns AppResult.Success(emptyList())

            val viewModel = GenresViewModel(useCase)

            viewModel.state.test {
                assertEquals(GenresUiState.Loading, awaitItem())
                mainDispatcher.dispatcher.scheduler.advanceUntilIdle()
                assertEquals(GenresUiState.Empty, awaitItem())
            }
        }

    @Test
    fun failure_emitsErrorWithTheAppError() =
        runTest {
            coEvery { useCase(any()) } returns AppResult.Failure(AppError.Unauthorized)

            val viewModel = GenresViewModel(useCase)

            viewModel.state.test {
                assertEquals(GenresUiState.Loading, awaitItem())
                mainDispatcher.dispatcher.scheduler.advanceUntilIdle()
                assertEquals(GenresUiState.Error(AppError.Unauthorized), awaitItem())
            }
        }

    @Test
    fun retryAfterFailure_loadsAgain() =
        runTest {
            coEvery { useCase(any()) } returns AppResult.Failure(AppError.NoConnection) andThen
                AppResult.Success(listOf(Genre(1, "Action")))

            val viewModel = GenresViewModel(useCase)
            mainDispatcher.dispatcher.scheduler.advanceUntilIdle()

            viewModel.retry()
            viewModel.state.test {
                assertEquals(GenresUiState.Loading, awaitItem())
                mainDispatcher.dispatcher.scheduler.advanceUntilIdle()
                assertEquals(GenresUiState.Content(listOf(Genre(1, "Action"))), awaitItem())
            }
        }
}
