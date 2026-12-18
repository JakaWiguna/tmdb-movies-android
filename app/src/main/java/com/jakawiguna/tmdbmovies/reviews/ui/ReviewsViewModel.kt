package com.jakawiguna.tmdbmovies.reviews.ui

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import androidx.paging.cachedIn
import com.jakawiguna.tmdbmovies.reviews.domain.GetReviewsUseCase
import com.jakawiguna.tmdbmovies.reviews.domain.Review
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

private const val MOVIE_ID_KEY = "movieId"

@HiltViewModel
class ReviewsViewModel
    @Inject
    constructor(
        private val getReviews: GetReviewsUseCase,
        savedStateHandle: SavedStateHandle,
    ) : ViewModel() {
        private val movieId: Int = checkNotNull(savedStateHandle.get<Int>(MOVIE_ID_KEY))

        /** Paging stream kept alive across configuration changes. */
        val reviews: Flow<PagingData<Review>> = getReviews(movieId).cachedIn(viewModelScope)
    }
