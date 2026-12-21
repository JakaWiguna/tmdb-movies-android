package com.jakawiguna.tmdbmovies.reviews.data.repository

import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import com.jakawiguna.tmdbmovies.reviews.data.paging.ReviewsPagingSource
import com.jakawiguna.tmdbmovies.reviews.data.remote.ReviewsApi
import com.jakawiguna.tmdbmovies.reviews.domain.model.Review
import com.jakawiguna.tmdbmovies.reviews.domain.repository.ReviewsRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

private const val PAGE_SIZE = 20

class ReviewsRepositoryImpl
    @Inject
    constructor(
        private val api: ReviewsApi,
    ) : ReviewsRepository {
        override fun reviews(movieId: Int): Flow<PagingData<Review>> =
            Pager(
                config = PagingConfig(pageSize = PAGE_SIZE, enablePlaceholders = false),
                pagingSourceFactory = { ReviewsPagingSource(api, movieId) },
            ).flow
    }
