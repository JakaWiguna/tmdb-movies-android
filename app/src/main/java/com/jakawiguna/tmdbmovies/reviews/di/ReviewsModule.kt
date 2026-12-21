package com.jakawiguna.tmdbmovies.reviews.di

import com.jakawiguna.tmdbmovies.reviews.data.remote.ReviewsApi
import com.jakawiguna.tmdbmovies.reviews.data.repository.ReviewsRepositoryImpl
import com.jakawiguna.tmdbmovies.reviews.domain.repository.ReviewsRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import retrofit2.Retrofit

@Module
@InstallIn(SingletonComponent::class)
abstract class ReviewsModule {
    @Binds
    abstract fun bindReviewsRepository(impl: ReviewsRepositoryImpl): ReviewsRepository

    companion object {
        @Provides
        fun provideReviewsApi(retrofit: Retrofit): ReviewsApi = retrofit.create(ReviewsApi::class.java)
    }
}
