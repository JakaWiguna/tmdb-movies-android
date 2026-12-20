package com.jakawiguna.tmdbmovies.reviews.presentation

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.Density
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import androidx.paging.PagingSource
import androidx.paging.PagingState
import androidx.paging.compose.collectAsLazyPagingItems
import com.jakawiguna.tmdbmovies.core.ui.theme.TmdbTheme
import com.jakawiguna.tmdbmovies.reviews.domain.model.Review
import kotlinx.coroutines.flow.Flow
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class ReviewsScreenTest {
    @get:Rule
    val composeRule = createComposeRule()

    private val shortReview = Review("r1", "Ana", "Great movie.", rating = 8.0, createdAt = null, avatarPath = null)

    // Hard line breaks: Robolectric does not wrap text, so these lines are what exceed the 4-line limit.
    private val longContent = (1..12).joinToString("\n") { "Paragraph $it of a long review." }

    private fun pagerOf(reviews: List<Review>): Flow<PagingData<Review>> =
        Pager(PagingConfig(pageSize = 20)) {
            object : PagingSource<Int, Review>() {
                override fun getRefreshKey(state: PagingState<Int, Review>): Int? = null

                override suspend fun load(params: LoadParams<Int>): LoadResult<Int, Review> =
                    LoadResult.Page(data = reviews, prevKey = null, nextKey = null)
            }
        }.flow

    @Composable
    private fun Screen(
        reviews: List<Review>,
        fontScale: Float = 1f,
    ) {
        val items = remember { pagerOf(reviews) }.collectAsLazyPagingItems()
        val density = LocalDensity.current
        CompositionLocalProvider(LocalDensity provides Density(density.density, fontScale)) {
            TmdbTheme {
                ReviewsScreen(movieTitle = "Inception", reviews = items, onBack = {})
            }
        }
    }

    @Test
    fun aReview_showsAuthorAndContent() {
        composeRule.setContent { Screen(listOf(shortReview)) }

        composeRule.onNodeWithText("Ana").assertExists()
        composeRule.onNodeWithText("Great movie.").assertExists()
    }

    @Test
    fun aReview_showsItsRating() {
        composeRule.setContent { Screen(listOf(shortReview)) }

        composeRule.onNodeWithText("8.0").assertExists()
    }

    @Test
    fun nullRating_hidesTheRating_andDoesNotCrash() {
        composeRule.setContent { Screen(listOf(shortReview.copy(rating = null))) }

        composeRule.onNodeWithText("Great movie.").assertExists()
        composeRule.onNodeWithText("8.0").assertDoesNotExist()
    }

    @Test
    fun shortContent_hasNoReadMoreControl() {
        composeRule.setContent { Screen(listOf(shortReview)) }

        composeRule.onNodeWithText("Read more").assertDoesNotExist()
    }

    @Test
    fun longContent_expandsAndCollapses() {
        composeRule.setContent { Screen(listOf(shortReview.copy(content = longContent))) }
        composeRule.waitForIdle()

        composeRule.onNodeWithText("Read more").performClick()
        composeRule.onNodeWithText("Show less").assertExists()

        composeRule.onNodeWithText("Show less").performClick()
        composeRule.onNodeWithText("Read more").assertExists()
    }

    // Real wrapping at font scale 2.0 is not measured by Robolectric; verify on a device in Task 13.
    @Test
    fun longContent_stillOffersReadMore_atFontScaleTwo() {
        composeRule.setContent { Screen(listOf(shortReview.copy(content = longContent)), fontScale = 2f) }
        composeRule.waitForIdle()

        composeRule.onNodeWithText("Read more").assertExists()
    }

    @Test
    fun paragraphBreaks_areKept() {
        val text = "First paragraph.\n\nSecond paragraph."
        composeRule.setContent { Screen(listOf(shortReview.copy(content = text))) }

        composeRule.onNodeWithText(text).assertExists()
    }

    @Test
    fun noReviews_showsTheEmptyMessage() {
        composeRule.setContent { Screen(emptyList()) }

        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithText("No reviews yet.").fetchSemanticsNodes().isNotEmpty()
        }
    }
}
