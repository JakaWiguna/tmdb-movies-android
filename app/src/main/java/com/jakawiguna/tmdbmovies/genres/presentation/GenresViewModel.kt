package com.jakawiguna.tmdbmovies.genres.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jakawiguna.tmdbmovies.core.error.AppResult
import com.jakawiguna.tmdbmovies.genres.domain.model.Genre
import com.jakawiguna.tmdbmovies.genres.domain.usecase.GetGenresUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class GenresViewModel
    @Inject
    constructor(
        private val getGenres: GetGenresUseCase,
    ) : ViewModel() {
        private val _state = MutableStateFlow<GenresUiState>(GenresUiState.Loading)
        val state: StateFlow<GenresUiState> = _state.asStateFlow()

        init {
            load()
        }

        fun retry() = load()

        private fun load() {
            _state.value = GenresUiState.Loading
            viewModelScope.launch {
                _state.value =
                    when (val result = getGenres()) {
                        is AppResult.Success -> result.value.toUiState()
                        is AppResult.Failure -> GenresUiState.Error(result.error)
                    }
            }
        }

        private fun List<Genre>.toUiState(): GenresUiState {
            if (isEmpty()) return GenresUiState.Empty
            return GenresUiState.Content(sortedWith(compareBy(String.CASE_INSENSITIVE_ORDER) { it.name }))
        }
    }
