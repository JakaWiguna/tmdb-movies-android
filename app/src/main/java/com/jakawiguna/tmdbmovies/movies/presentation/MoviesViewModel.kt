package com.jakawiguna.tmdbmovies.movies.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import androidx.paging.cachedIn
import com.jakawiguna.tmdbmovies.movies.domain.model.Movie
import com.jakawiguna.tmdbmovies.movies.domain.usecase.GetMoviesByGenreUseCase
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.Flow

/** The genre arrives from the navigation key through assisted injection, so it can never be missing. */
@HiltViewModel(assistedFactory = MoviesViewModel.Factory::class)
class MoviesViewModel
    @AssistedInject
    constructor(
        @Assisted genreId: Int,
        getMoviesByGenre: GetMoviesByGenreUseCase,
    ) : ViewModel() {
        /** Paging stream kept alive across configuration changes. */
        val movies: Flow<PagingData<Movie>> = getMoviesByGenre(genreId).cachedIn(viewModelScope)

        @AssistedFactory
        interface Factory {
            fun create(genreId: Int): MoviesViewModel
        }
    }
