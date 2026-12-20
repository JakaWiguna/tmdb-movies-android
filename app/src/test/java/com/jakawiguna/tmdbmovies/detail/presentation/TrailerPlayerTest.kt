package com.jakawiguna.tmdbmovies.detail.presentation

import android.content.Context
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.jakawiguna.tmdbmovies.core.ui.theme.TmdbTheme
import com.jakawiguna.tmdbmovies.detail.domain.model.Trailer
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.PlayerConstants
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.YouTubePlayer
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.listeners.YouTubePlayerListener
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.views.YouTubePlayerView
import io.mockk.mockk
import io.mockk.verify
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class TrailerPlayerTest {
    @get:Rule
    val composeRule = createComposeRule()

    private val trailer = Trailer(youtubeKey = "abc", isTeaser = false)
    private var created = 0
    private var listener: YouTubePlayerListener? = null
    private var failures = 0

    /** Counts player creations and keeps the listener so tests can fire player events. */
    private val fakeFactory: (Context, YouTubePlayerListener) -> YouTubePlayerView = { context, captured ->
        created++
        listener = captured
        YouTubePlayerView(context)
    }

    @Test
    fun beforeTap_showsThumbnailAndPlayControl_withoutCreatingThePlayer() {
        composeRule.setContent { TmdbTheme { TrailerPlayer(trailer, { failures++ }, playerFactory = fakeFactory) } }

        composeRule.onNodeWithContentDescription("Play trailer").assertExists()
        assertEquals(0, created)
    }

    @Test
    fun tap_createsThePlayerExactlyOnce() {
        composeRule.setContent { TmdbTheme { TrailerPlayer(trailer, { failures++ }, playerFactory = fakeFactory) } }

        composeRule.onNodeWithContentDescription("Play trailer").performClick()
        composeRule.waitForIdle()

        assertEquals(1, created)
    }

    @Test
    fun onReady_loadsTheVideo() {
        composeRule.setContent { TmdbTheme { TrailerPlayer(trailer, { failures++ }, playerFactory = fakeFactory) } }
        composeRule.onNodeWithContentDescription("Play trailer").performClick()
        composeRule.waitForIdle()
        val player = mockk<YouTubePlayer>(relaxed = true)

        composeRule.runOnIdle { checkNotNull(listener).onReady(player) }

        verify { player.loadVideo("abc", 0f) }
    }

    @Test
    fun playerError_invokesOnPlayerFailed() {
        composeRule.setContent { TmdbTheme { TrailerPlayer(trailer, { failures++ }, playerFactory = fakeFactory) } }
        composeRule.onNodeWithContentDescription("Play trailer").performClick()
        composeRule.waitForIdle()

        composeRule.runOnIdle {
            checkNotNull(listener).onError(mockk(relaxed = true), PlayerConstants.PlayerError.VIDEO_NOT_FOUND)
        }

        assertEquals(1, failures)
    }

    @Test
    fun label_isTrailer_forAnOfficialTrailer() {
        composeRule.setContent { TmdbTheme { TrailerPlayer(trailer, { failures++ }, playerFactory = fakeFactory) } }

        composeRule.onNodeWithText("Trailer").assertExists()
    }

    @Test
    fun label_isTeaser_forATeaser() {
        composeRule.setContent {
            TmdbTheme { TrailerPlayer(trailer.copy(isTeaser = true), { failures++ }, playerFactory = fakeFactory) }
        }

        composeRule.onNodeWithText("Teaser").assertExists()
    }
}
