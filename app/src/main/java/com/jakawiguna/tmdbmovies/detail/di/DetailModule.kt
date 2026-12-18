package com.jakawiguna.tmdbmovies.detail.di

import com.jakawiguna.tmdbmovies.detail.data.NetworkMovieDetailRepository
import com.jakawiguna.tmdbmovies.detail.domain.MovieDetailRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
abstract class DetailModule {
    @Binds
    abstract fun bindMovieDetailRepository(impl: NetworkMovieDetailRepository): MovieDetailRepository
}
