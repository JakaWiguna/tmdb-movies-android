package com.jakawiguna.tmdbmovies.detail.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jakawiguna.tmdbmovies.core.error.AppResult
import com.jakawiguna.tmdbmovies.detail.domain.model.MovieDetail
import com.jakawiguna.tmdbmovies.detail.domain.usecase.GetMovieDetailUseCase
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

@HiltViewModel(assistedFactory = DetailViewModel.Factory::class)
class DetailViewModel
    @AssistedInject
    constructor(
        @Assisted private val movieId: Int,
        private val getMovieDetail: GetMovieDetailUseCase,
    ) : ViewModel() {
        private val _state = MutableStateFlow<DetailUiState>(DetailUiState.Loading)
        val state: StateFlow<DetailUiState> = _state.asStateFlow()

        private var loadJob: Job? = null

        init {
            load()
        }

        fun retry() = load()

        private fun load() {
            loadJob?.cancel()
            _state.value = DetailUiState.Loading
            loadJob =
                viewModelScope.launch {
                    getMovieDetail(movieId).collect { result -> _state.value = result.toUiState() }
                }
        }

        private fun AppResult<MovieDetail>.toUiState(): DetailUiState =
            when (this) {
                is AppResult.Success -> DetailUiState.Content(value)
                is AppResult.Failure -> DetailUiState.Error(error)
            }

        @AssistedFactory
        interface Factory {
            fun create(movieId: Int): DetailViewModel
        }
    }
