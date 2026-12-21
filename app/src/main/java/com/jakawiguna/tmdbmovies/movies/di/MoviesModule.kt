package com.jakawiguna.tmdbmovies.movies.di

import com.jakawiguna.tmdbmovies.movies.data.remote.MoviesApi
import com.jakawiguna.tmdbmovies.movies.data.repository.MoviesRepositoryImpl
import com.jakawiguna.tmdbmovies.movies.domain.repository.MoviesRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import retrofit2.Retrofit

@Module
@InstallIn(SingletonComponent::class)
abstract class MoviesModule {
    @Binds
    abstract fun bindMoviesRepository(impl: MoviesRepositoryImpl): MoviesRepository

    companion object {
        @Provides
        fun provideMoviesApi(retrofit: Retrofit): MoviesApi = retrofit.create(MoviesApi::class.java)
    }
}
