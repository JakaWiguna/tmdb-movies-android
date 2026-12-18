package com.jakawiguna.tmdbmovies.detail.ui

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jakawiguna.tmdbmovies.core.error.AppResult
import com.jakawiguna.tmdbmovies.detail.domain.GetMovieDetailUseCase
import com.jakawiguna.tmdbmovies.detail.domain.MovieDetail
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

private const val MOVIE_ID_KEY = "movieId"

@HiltViewModel
class DetailViewModel
    @Inject
    constructor(
        private val getMovieDetail: GetMovieDetailUseCase,
        savedStateHandle: SavedStateHandle,
    ) : ViewModel() {
        private val movieId: Int = checkNotNull(savedStateHandle.get<Int>(MOVIE_ID_KEY))

        private val _state = MutableStateFlow<DetailUiState>(DetailUiState.Loading)
        val state: StateFlow<DetailUiState> = _state.asStateFlow()

        // Bounded buffer, one consumer: an event waits for the screen and is handled once.
        private val _events = Channel<DetailEvent>(Channel.BUFFERED)
        val events: Flow<DetailEvent> = _events.receiveAsFlow()

        private var loadJob: Job? = null

        init {
            load()
        }

        fun retry() = load()

        /** The inline player could not play the trailer; hand it to the YouTube app instead. */
        fun onTrailerFailed() {
            val trailer = (state.value as? DetailUiState.Content)?.detail?.trailer ?: return
            _events.trySend(DetailEvent.OpenYouTube(trailer.youtubeKey))
        }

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
    }
