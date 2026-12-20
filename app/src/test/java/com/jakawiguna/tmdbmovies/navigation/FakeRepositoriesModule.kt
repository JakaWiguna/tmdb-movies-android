package com.jakawiguna.tmdbmovies.navigation

import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import androidx.paging.PagingSource
import androidx.paging.PagingState
import com.jakawiguna.tmdbmovies.core.error.AppResult
import com.jakawiguna.tmdbmovies.detail.di.DetailModule
import com.jakawiguna.tmdbmovies.detail.domain.model.MovieDetail
import com.jakawiguna.tmdbmovies.detail.domain.repository.MovieDetailRepository
import com.jakawiguna.tmdbmovies.genres.di.GenresModule
import com.jakawiguna.tmdbmovies.genres.domain.model.Genre
import com.jakawiguna.tmdbmovies.genres.domain.repository.GenresRepository
import com.jakawiguna.tmdbmovies.movies.di.MoviesModule
import com.jakawiguna.tmdbmovies.movies.domain.model.Movie
import com.jakawiguna.tmdbmovies.movies.domain.repository.MoviesRepository
import com.jakawiguna.tmdbmovies.reviews.di.ReviewsModule
import com.jakawiguna.tmdbmovies.reviews.domain.model.Review
import com.jakawiguna.tmdbmovies.reviews.domain.repository.ReviewsRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.components.SingletonComponent
import dagger.hilt.testing.TestInstallIn
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf

/** Replaces the network repositories with fixed data so navigation tests never touch the network. */
@Module
@TestInstallIn(
    components = [SingletonComponent::class],
    replaces = [GenresModule::class, MoviesModule::class, DetailModule::class, ReviewsModule::class],
)
object FakeRepositoriesModule {
    val genre = Genre(28, "Action")
    val movie = Movie(27205, "Inception", null, "2010", 8.4, "A thief.")
    val detail =
        MovieDetail(
            id = 27205,
            title = "Inception",
            overview = "A thief who steals secrets through dreams.",
            posterPath = null,
            backdropPath = null,
            releaseDate = "2010-07-16",
            runtimeMinutes = 148,
            voteAverage = 8.4,
            genres = listOf(genre),
            trailer = null,
        )
    val review = Review("r1", "Ana", "Great movie.", 8.0, null, null)

    private fun <T : Any> pagerOf(item: T): Flow<PagingData<T>> =
        Pager(PagingConfig(pageSize = 20)) {
            object : PagingSource<Int, T>() {
                override fun getRefreshKey(state: PagingState<Int, T>): Int? = null

                override suspend fun load(params: LoadParams<Int>): LoadResult<Int, T> =
                    LoadResult.Page(data = listOf(item), prevKey = null, nextKey = null)
            }
        }.flow

    @Provides
    fun genres(): GenresRepository =
        object : GenresRepository {
            override suspend fun genres(forceRefresh: Boolean) = AppResult.Success(listOf(genre))
        }

    @Provides
    fun movies(): MoviesRepository =
        object : MoviesRepository {
            override fun movies(genreId: Int): Flow<PagingData<Movie>> = pagerOf(movie)
        }

    @Provides
    fun detail(): MovieDetailRepository =
        object : MovieDetailRepository {
            override fun detail(movieId: Int): Flow<AppResult<MovieDetail>> = flowOf(AppResult.Success(detail))
        }

    @Provides
    fun reviews(): ReviewsRepository =
        object : ReviewsRepository {
            override fun reviews(movieId: Int): Flow<PagingData<Review>> = pagerOf(review)
        }
}
