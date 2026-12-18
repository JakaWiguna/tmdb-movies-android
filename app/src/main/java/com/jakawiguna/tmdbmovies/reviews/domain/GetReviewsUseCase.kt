package com.jakawiguna.tmdbmovies.reviews.domain

import androidx.paging.PagingData
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetReviewsUseCase
    @Inject
    constructor(
        private val repository: ReviewsRepository,
    ) {
        operator fun invoke(movieId: Int): Flow<PagingData<Review>> = repository.reviews(movieId)
    }
