package com.jakawiguna.tmdbmovies.genres.presentation

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeUp
import com.jakawiguna.tmdbmovies.core.error.AppError
import com.jakawiguna.tmdbmovies.core.ui.theme.TmdbTheme
import com.jakawiguna.tmdbmovies.genres.domain.model.Genre
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

private const val GENRE_COUNT = 30

@RunWith(RobolectricTestRunner::class)
class GenresScreenTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun loading_showsProgressIndicator() {
        composeRule.setContent { TmdbTheme { GenresScreen(GenresUiState.Loading, {}, {}) } }

        composeRule.onNodeWithContentDescription("Loading genres").assertExists()
    }

    @Test
    fun content_showsEachGenreAndClickingOneReportsIt() {
        var clicked: Genre? = null
        val action = Genre(28, "Action")
        composeRule.setContent {
            TmdbTheme {
                GenresScreen(
                    state = GenresUiState.Content(listOf(action, Genre(18, "Drama"))),
                    onGenreClick = { clicked = it },
                    onRetry = {},
                )
            }
        }

        composeRule.onNodeWithText("Drama").assertExists()
        composeRule.onNodeWithText("Action").performClick()

        assertTrue(clicked == action)
    }

    @Test
    fun topBar_showsTheAppName() {
        composeRule.setContent { TmdbTheme { GenresScreen(GenresUiState.Empty, {}, {}) } }

        composeRule.onNodeWithText("TMDB Movies").assertExists()
    }

    @Test
    fun scrolledUp_hidesTheAppNameSoItDoesNotRunIntoTheTitle() {
        val genres = List(GENRE_COUNT) { Genre(it, "Genre $it") }
        composeRule.setContent {
            TmdbTheme { GenresScreen(GenresUiState.Content(genres), {}, {}) }
        }

        composeRule.onNodeWithText("Genre 0").performTouchInput { swipeUp() }
        composeRule.waitForIdle()

        composeRule.onNodeWithText("TMDB Movies").assertDoesNotExist()
        composeRule.onNodeWithText("Genres").assertExists()
    }

    @Test
    fun empty_showsEmptyMessage() {
        composeRule.setContent { TmdbTheme { GenresScreen(GenresUiState.Empty, {}, {}) } }

        composeRule.onNodeWithText("No genres available.").assertExists()
    }

    @Test
    fun unauthorizedError_showsMessageAndRetryCallsOnRetry() {
        var retried = false
        composeRule.setContent {
            TmdbTheme {
                GenresScreen(
                    state = GenresUiState.Error(AppError.Unauthorized),
                    onGenreClick = {},
                    onRetry = { retried = true },
                )
            }
        }

        composeRule.onNodeWithText("The TMDB token was rejected.").assertExists()
        composeRule.onNodeWithText("Retry").performClick()

        assertTrue(retried)
    }
}
