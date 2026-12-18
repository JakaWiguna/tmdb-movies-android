package com.jakawiguna.tmdbmovies.movies.ui

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import androidx.paging.cachedIn
import com.jakawiguna.tmdbmovies.movies.domain.GetMoviesByGenreUseCase
import com.jakawiguna.tmdbmovies.movies.domain.Movie
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

private const val GENRE_ID_KEY = "genreId"

@HiltViewModel
class MoviesViewModel
    @Inject
    constructor(
        private val getMoviesByGenre: GetMoviesByGenreUseCase,
        savedStateHandle: SavedStateHandle,
    ) : ViewModel() {
        private val genreId: Int = checkNotNull(savedStateHandle.get<Int>(GENRE_ID_KEY))

        /** Paging stream kept alive across configuration changes. */
        val movies: Flow<PagingData<Movie>> = getMoviesByGenre(genreId).cachedIn(viewModelScope)
    }
