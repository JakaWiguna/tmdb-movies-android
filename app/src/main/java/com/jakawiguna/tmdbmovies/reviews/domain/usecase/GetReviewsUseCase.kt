package com.jakawiguna.tmdbmovies.reviews.domain.usecase

import androidx.paging.PagingData
import com.jakawiguna.tmdbmovies.reviews.domain.model.Review
import com.jakawiguna.tmdbmovies.reviews.domain.repository.ReviewsRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetReviewsUseCase
    @Inject
    constructor(
        private val repository: ReviewsRepository,
    ) {
        operator fun invoke(movieId: Int): Flow<PagingData<Review>> = repository.reviews(movieId)
    }
