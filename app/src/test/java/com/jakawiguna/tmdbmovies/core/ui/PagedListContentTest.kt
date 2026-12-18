package com.jakawiguna.tmdbmovies.core.ui

import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.paging.LoadState
import com.jakawiguna.tmdbmovies.core.ui.theme.TmdbTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.IOException

@RunWith(RobolectricTestRunner::class)
class PagedListContentTest {
    @get:Rule
    val composeRule = createComposeRule()

    private val appendFailed = loadStates(append = LoadState.Error(IOException("offline")))

    @Test
    fun appendError_showsMessageAndRetryCallsBack() {
        var retried = false
        composeRule.setContent { TmdbTheme { PagingFooter(appendFailed, onRetry = { retried = true }) } }

        composeRule.onNodeWithText("No internet connection.").assertExists()
        composeRule.onNodeWithText("Retry").performClick()

        assertTrue(retried)
    }

    @Test
    fun appending_showsALoadingIndicator() {
        composeRule.setContent { TmdbTheme { PagingFooter(loadStates(append = LoadState.Loading), onRetry = {}) } }

        composeRule.onNodeWithContentDescription("Loading more").assertExists()
    }

    @Test
    fun idle_showsNothing() {
        composeRule.setContent { TmdbTheme { PagingFooter(loadStates(), onRetry = {}) } }

        composeRule.onNodeWithText("Retry").assertDoesNotExist()
        composeRule.onNodeWithContentDescription("Loading more").assertDoesNotExist()
    }

    @Test
    fun footerWorksAsTheLastItemOfAList() {
        composeRule.setContent {
            TmdbTheme { LazyColumn { pagingFooter(appendFailed, onRetry = {}) } }
        }

        composeRule.onNodeWithText("Retry").assertExists()
    }

    @Test
    fun footerWorksAsTheLastItemOfAGrid() {
        composeRule.setContent {
            TmdbTheme { LazyVerticalGrid(columns = GridCells.Fixed(2)) { pagingFooter(appendFailed, onRetry = {}) } }
        }

        composeRule.onNodeWithText("Retry").assertExists()
    }
}
