package com.jakawiguna.tmdbmovies.movies.di

import com.jakawiguna.tmdbmovies.movies.data.NetworkMoviesRepository
import com.jakawiguna.tmdbmovies.movies.domain.MoviesRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
abstract class MoviesModule {
    @Binds
    abstract fun bindMoviesRepository(impl: NetworkMoviesRepository): MoviesRepository
}
