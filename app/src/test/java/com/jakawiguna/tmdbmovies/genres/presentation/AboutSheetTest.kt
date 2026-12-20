package com.jakawiguna.tmdbmovies.genres.presentation

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.jakawiguna.tmdbmovies.core.ui.theme.TmdbTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class AboutSheetTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun aboutAction_opensSheetWithTheTmdbNotice() {
        composeRule.setContent { TmdbTheme { GenresScreen(GenresUiState.Empty, {}, {}) } }

        composeRule.onNodeWithContentDescription("About").performClick()

        composeRule
            .onNodeWithText("This product uses the TMDB API but is not endorsed or certified by TMDB.")
            .assertExists()
    }

    @Test
    fun aboutSheet_showsTheOfficialTmdbLogo() {
        composeRule.setContent { TmdbTheme { GenresScreen(GenresUiState.Empty, {}, {}) } }

        composeRule.onNodeWithContentDescription("About").performClick()

        composeRule.onNodeWithContentDescription("TMDB logo").assertExists()
    }
}
