package com.jakawiguna.tmdbmovies.reviews.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import androidx.paging.cachedIn
import com.jakawiguna.tmdbmovies.reviews.domain.model.Review
import com.jakawiguna.tmdbmovies.reviews.domain.usecase.GetReviewsUseCase
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.Flow

@HiltViewModel(assistedFactory = ReviewsViewModel.Factory::class)
class ReviewsViewModel
    @AssistedInject
    constructor(
        @Assisted movieId: Int,
        getReviews: GetReviewsUseCase,
    ) : ViewModel() {
        /** Paging stream kept alive across configuration changes. */
        val reviews: Flow<PagingData<Review>> = getReviews(movieId).cachedIn(viewModelScope)

        @AssistedFactory
        interface Factory {
            fun create(movieId: Int): ReviewsViewModel
        }
    }
