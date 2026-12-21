package com.jakawiguna.tmdbmovies.genres.di

import com.jakawiguna.tmdbmovies.genres.data.remote.GenresApi
import com.jakawiguna.tmdbmovies.genres.data.repository.GenresRepositoryImpl
import com.jakawiguna.tmdbmovies.genres.domain.repository.GenresRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import retrofit2.Retrofit

@Module
@InstallIn(SingletonComponent::class)
abstract class GenresModule {
    @Binds
    abstract fun bindGenresRepository(impl: GenresRepositoryImpl): GenresRepository

    companion object {
        @Provides
        fun provideGenresApi(retrofit: Retrofit): GenresApi = retrofit.create(GenresApi::class.java)
    }
}
