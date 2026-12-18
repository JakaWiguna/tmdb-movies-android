package com.jakawiguna.tmdbmovies.reviews.data

import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import com.jakawiguna.tmdbmovies.core.network.TmdbApi
import com.jakawiguna.tmdbmovies.reviews.domain.Review
import com.jakawiguna.tmdbmovies.reviews.domain.ReviewsRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

private const val PAGE_SIZE = 20

class NetworkReviewsRepository
    @Inject
    constructor(
        private val api: TmdbApi,
    ) : ReviewsRepository {
        override fun reviews(movieId: Int): Flow<PagingData<Review>> =
            Pager(
                config = PagingConfig(pageSize = PAGE_SIZE, enablePlaceholders = false),
                pagingSourceFactory = { ReviewsPagingSource(api, movieId) },
            ).flow
    }
