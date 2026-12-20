package com.jakawiguna.tmdbmovies.detail.presentation

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment

@RunWith(RobolectricTestRunner::class)
class YouTubeIntentsTest {
    /** Records started intents; the YouTube app is absent when [hasYouTubeApp] is false. */
    private class FakeContext(
        base: Context,
        private val hasYouTubeApp: Boolean,
    ) : ContextWrapper(base) {
        val started = mutableListOf<Intent>()

        override fun startActivity(intent: Intent) {
            if (intent.scheme == "vnd.youtube" && !hasYouTubeApp) throw ActivityNotFoundException()
            started += intent
        }
    }

    @Test
    fun appIntent_usesTheYouTubeScheme() {
        assertEquals("vnd.youtube:abc", youTubeAppIntent("abc").dataString)
    }

    @Test
    fun webIntent_opensTheWatchPage() {
        assertEquals("https://www.youtube.com/watch?v=abc", youTubeWebIntent("abc").dataString)
    }

    @Test
    fun openYouTube_startsTheAppWhenInstalled() {
        val context = FakeContext(RuntimeEnvironment.getApplication(), hasYouTubeApp = true)

        context.openYouTube("abc")

        assertEquals(listOf("vnd.youtube:abc"), context.started.map { it.dataString })
    }

    @Test
    fun openYouTube_fallsBackToTheWebWhenTheAppIsMissing() {
        val context = FakeContext(RuntimeEnvironment.getApplication(), hasYouTubeApp = false)

        context.openYouTube("abc")

        assertEquals(listOf("https://www.youtube.com/watch?v=abc"), context.started.map { it.dataString })
    }
}
