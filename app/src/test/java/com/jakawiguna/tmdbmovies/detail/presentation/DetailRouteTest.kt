package com.jakawiguna.tmdbmovies.detail.presentation

import android.content.Context
import androidx.activity.ComponentActivity
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.performClick
import com.jakawiguna.tmdbmovies.core.error.AppResult
import com.jakawiguna.tmdbmovies.core.testing.MainDispatcherRule
import com.jakawiguna.tmdbmovies.core.ui.theme.TmdbTheme
import com.jakawiguna.tmdbmovies.detail.domain.model.MovieDetail
import com.jakawiguna.tmdbmovies.detail.domain.model.Trailer
import com.jakawiguna.tmdbmovies.detail.domain.repository.MovieDetailRepository
import com.jakawiguna.tmdbmovies.detail.domain.usecase.GetMovieDetailUseCase
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.PlayerConstants
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.listeners.YouTubePlayerListener
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.views.YouTubePlayerView
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
class DetailRouteTest {
    @get:Rule(order = 0)
    val mainDispatcherRule = MainDispatcherRule(UnconfinedTestDispatcher())

    @get:Rule(order = 1)
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    private var listener: YouTubePlayerListener? = null

    private val fakeFactory: (Context, YouTubePlayerListener) -> YouTubePlayerView = { context, captured ->
        listener = captured
        YouTubePlayerView(context)
    }

    private fun viewModel(): DetailViewModel {
        val detail =
            MovieDetail(
                id = 1,
                title = "Inception",
                overview = "A thief.",
                posterPath = null,
                backdropPath = null,
                releaseDate = "2010-07-16",
                runtimeMinutes = 148,
                voteAverage = 8.4,
                genres = emptyList(),
                trailer = Trailer("abc", isTeaser = false),
            )
        val repository =
            object : MovieDetailRepository {
                override fun detail(movieId: Int): Flow<AppResult<MovieDetail>> = flowOf(AppResult.Success(detail))
            }
        return DetailViewModel(movieId = 1, getMovieDetail = GetMovieDetailUseCase(repository))
    }

    private fun showAndStartTrailer() {
        composeRule.setContent {
            TmdbTheme {
                DetailRoute(
                    viewModel = viewModel(),
                    onBack = {},
                    onReviewsClick = {},
                    playerFactory = fakeFactory,
                )
            }
        }
        composeRule.onNodeWithContentDescription("Play trailer").performClick()
        composeRule.waitForIdle()
    }

    @Test
    fun playerError_opensTheTrailerInYouTube() {
        showAndStartTrailer()

        composeRule.runOnIdle {
            checkNotNull(listener).onError(mockk(relaxed = true), PlayerConstants.PlayerError.VIDEO_NOT_FOUND)
        }

        val started = shadowOf(composeRule.activity).nextStartedActivity
        assertEquals("vnd.youtube:abc", started.dataString)
    }

    @Test
    fun playerWorking_doesNotOpenYouTube() {
        showAndStartTrailer()

        assertNull(shadowOf(composeRule.activity).nextStartedActivity)
    }
}
