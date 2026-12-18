package com.jakawiguna.tmdbmovies.navigation

import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.jakawiguna.tmdbmovies.MainActivity
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import dagger.hilt.android.testing.HiltTestApplication
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@HiltAndroidTest
@RunWith(RobolectricTestRunner::class)
@Config(application = HiltTestApplication::class)
class AppNavigationTest {
    @get:Rule(order = 0)
    val hiltRule = HiltAndroidRule(this)

    @get:Rule(order = 1)
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Before
    fun setUp() {
        hiltRule.inject()
    }

    private fun waitForText(text: String) {
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithText(text).fetchSemanticsNodes().isNotEmpty()
        }
    }

    private fun goBack() {
        composeRule.runOnUiThread { composeRule.activity.onBackPressedDispatcher.onBackPressed() }
        composeRule.waitForIdle()
    }

    private fun openDetail() {
        waitForText("Action")
        composeRule.onNodeWithText("Action").performClick()
        waitForText("Inception")
        composeRule.onNodeWithText("Inception").performClick()
        waitForText("A thief who steals secrets through dreams.")
    }

    @Test
    fun startsOnGenres() {
        waitForText("Action")

        composeRule.onNodeWithText("Genres").assertExists()
    }

    @Test
    fun clickingAGenre_showsItsMovies() {
        waitForText("Action")
        composeRule.onNodeWithText("Action").performClick()

        waitForText("Inception")
    }

    @Test
    fun clickingAMovie_showsItsDetail() {
        openDetail()

        composeRule.onNodeWithText("Reviews").assertExists()
    }

    @Test
    fun reviewsButton_showsTheReviews_andBackReturnsToDetail() {
        openDetail()

        composeRule.onNodeWithText("Reviews").performScrollTo().performClick()
        waitForText("Ana")
        composeRule.onNodeWithText("Great movie.").assertExists()

        goBack()

        composeRule.onNodeWithText("Ana").assertDoesNotExist()
        composeRule.onNodeWithText("A thief who steals secrets through dreams.").assertExists()
    }

    @Test
    fun backStack_survivesRecreation() {
        openDetail()

        composeRule.activityRule.scenario.recreate()

        waitForText("A thief who steals secrets through dreams.")
    }
}
