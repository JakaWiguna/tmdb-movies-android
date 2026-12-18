package com.jakawiguna.tmdbmovies.reviews.domain

import androidx.paging.PagingData
import kotlinx.coroutines.flow.Flow

interface ReviewsRepository {
    fun reviews(movieId: Int): Flow<PagingData<Review>>
}
