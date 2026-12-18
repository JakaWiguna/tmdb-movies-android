package com.jakawiguna.tmdbmovies.detail.ui

import com.jakawiguna.tmdbmovies.core.error.AppError
import com.jakawiguna.tmdbmovies.detail.domain.MovieDetail

sealed interface DetailUiState {
    data object Loading : DetailUiState

    data class Content(
        val detail: MovieDetail,
    ) : DetailUiState

    data class Error(
        val error: AppError,
    ) : DetailUiState
}
