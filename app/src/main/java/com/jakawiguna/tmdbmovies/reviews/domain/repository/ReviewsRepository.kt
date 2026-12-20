package com.jakawiguna.tmdbmovies.reviews.domain.repository

import androidx.paging.PagingData
import com.jakawiguna.tmdbmovies.reviews.domain.model.Review
import kotlinx.coroutines.flow.Flow

interface ReviewsRepository {
    fun reviews(movieId: Int): Flow<PagingData<Review>>
}
