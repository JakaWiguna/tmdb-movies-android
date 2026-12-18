package com.jakawiguna.tmdbmovies.genres.ui

import com.jakawiguna.tmdbmovies.core.error.AppError
import com.jakawiguna.tmdbmovies.genres.domain.Genre

sealed interface GenresUiState {
    data object Loading : GenresUiState

    data object Empty : GenresUiState

    data class Content(
        val genres: List<Genre>,
    ) : GenresUiState

    data class Error(
        val error: AppError,
    ) : GenresUiState
}
