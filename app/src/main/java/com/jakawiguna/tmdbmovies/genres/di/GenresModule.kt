package com.jakawiguna.tmdbmovies.genres.di

import com.jakawiguna.tmdbmovies.genres.data.NetworkGenresRepository
import com.jakawiguna.tmdbmovies.genres.domain.GenresRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
abstract class GenresModule {
    @Binds
    abstract fun bindGenresRepository(impl: NetworkGenresRepository): GenresRepository
}
