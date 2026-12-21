package com.jakawiguna.tmdbmovies.detail.di

import com.jakawiguna.tmdbmovies.detail.data.remote.MovieDetailApi
import com.jakawiguna.tmdbmovies.detail.data.repository.MovieDetailRepositoryImpl
import com.jakawiguna.tmdbmovies.detail.domain.repository.MovieDetailRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import retrofit2.Retrofit

@Module
@InstallIn(SingletonComponent::class)
abstract class DetailModule {
    @Binds
    abstract fun bindMovieDetailRepository(impl: MovieDetailRepositoryImpl): MovieDetailRepository

    companion object {
        @Provides
        fun provideMovieDetailApi(retrofit: Retrofit): MovieDetailApi = retrofit.create(MovieDetailApi::class.java)
    }
}
