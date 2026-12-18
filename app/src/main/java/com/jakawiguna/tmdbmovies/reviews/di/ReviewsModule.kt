package com.jakawiguna.tmdbmovies.reviews.di

import com.jakawiguna.tmdbmovies.reviews.data.NetworkReviewsRepository
import com.jakawiguna.tmdbmovies.reviews.domain.ReviewsRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
abstract class ReviewsModule {
    @Binds
    abstract fun bindReviewsRepository(impl: NetworkReviewsRepository): ReviewsRepository
}
