package com.jakawiguna.tmdbmovies.detail.presentation

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.unit.dp
import com.jakawiguna.tmdbmovies.core.error.AppError
import com.jakawiguna.tmdbmovies.core.ui.theme.TmdbTheme
import com.jakawiguna.tmdbmovies.detail.domain.model.MovieDetail
import com.jakawiguna.tmdbmovies.detail.domain.model.Trailer
import com.jakawiguna.tmdbmovies.genres.domain.model.Genre
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class DetailScreenTest {
    @get:Rule
    val composeRule = createComposeRule()

    private val inception =
        MovieDetail(
            id = 27205,
            title = "Inception",
            overview = "A thief who steals secrets through dreams.",
            posterPath = null,
            backdropPath = null,
            releaseDate = "2010-07-16",
            runtimeMinutes = 148,
            voteAverage = 8.4,
            genres = listOf(Genre(878, "Science Fiction"), Genre(28, "Action")),
            trailer = Trailer("abc", isTeaser = false),
        )

    private var reviewsClicks = 0
    private var backClicks = 0

    @Composable
    private fun Screen(
        state: DetailUiState,
        onRetry: () -> Unit = {},
    ) {
        TmdbTheme {
            DetailScreen(
                state = state,
                onReviewsClick = { reviewsClicks++ },
                onRetry = onRetry,
                onBack = { backClicks++ },
                trailerContent = { Text("Player stub") },
            )
        }
    }

    @Test
    fun content_showsTitleOverviewGenresRuntimeAndRating() {
        composeRule.setContent { Screen(DetailUiState.Content(inception)) }

        composeRule.onNodeWithText("Inception").assertExists()
        composeRule.onNodeWithText("A thief who steals secrets through dreams.").assertExists()
        composeRule.onNodeWithText("Science Fiction · Action").assertExists()
        composeRule.onNodeWithText("2h 28m").assertExists()
        composeRule.onNodeWithContentDescription("8.4 out of 10").assertExists()
    }

    @Test
    fun blankOverview_showsPlaceholder() {
        composeRule.setContent { Screen(DetailUiState.Content(inception.copy(overview = " "))) }

        composeRule.onNodeWithText("No overview available").assertExists()
    }

    @Test
    fun nullRuntimeAndNullImages_doNotCrash() {
        composeRule.setContent {
            Screen(DetailUiState.Content(inception.copy(runtimeMinutes = null, posterPath = null, backdropPath = null)))
        }

        composeRule.onNodeWithText("Inception").assertExists()
        composeRule.onNodeWithText("2h 28m").assertDoesNotExist()
    }

    @Test
    fun withoutTrailer_showsNotAvailable_andSkipsTheTrailerSlot() {
        composeRule.setContent { Screen(DetailUiState.Content(inception.copy(trailer = null))) }

        composeRule.onNodeWithText("Trailer not available").assertExists()
        composeRule.onNodeWithText("Player stub").assertDoesNotExist()
    }

    @Test
    fun withTrailer_rendersTheTrailerSlot() {
        composeRule.setContent { Screen(DetailUiState.Content(inception)) }

        composeRule.onNodeWithText("Player stub").assertExists()
        composeRule.onNodeWithText("Trailer not available").assertDoesNotExist()
    }

    @Test
    fun reviewsButton_callsOnReviewsClick() {
        composeRule.setContent { Screen(DetailUiState.Content(inception)) }

        composeRule.onNodeWithText("Reviews").performScrollTo().performClick()

        assertEquals(1, reviewsClicks)
    }

    @Test
    fun backButton_isAtLeast48dp() {
        composeRule.setContent { Screen(DetailUiState.Content(inception)) }

        composeRule.onNodeWithContentDescription("Back").assertHeightIsAtLeast(48.dp).performClick()

        assertEquals(1, backClicks)
    }

    @Test
    fun error_showsMessage_andRetryCallsBack() {
        var retries = 0
        composeRule.setContent { Screen(DetailUiState.Error(AppError.NotFound), onRetry = { retries++ }) }

        composeRule.onNodeWithText("Not found.").assertExists()
        composeRule.onNodeWithText("Retry").performClick()

        assertEquals(1, retries)
    }
}
