package com.jakawiguna.tmdbmovies.detail.domain

import com.jakawiguna.tmdbmovies.detail.domain.model.Trailer
import com.jakawiguna.tmdbmovies.detail.domain.model.Video
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class TrailerSelectorTest {
    @Test
    fun `official trailer beats an unofficial one`() {
        val videos =
            listOf(
                video(key = "unofficial", official = false, size = 1080),
                video(key = "official", official = true, size = 720),
            )

        assertEquals(Trailer("official", isTeaser = false), selectTrailer(videos))
    }

    @Test
    fun `among equally official trailers the larger size wins`() {
        val videos =
            listOf(
                video(key = "small", official = true, size = 720),
                video(key = "large", official = true, size = 1080),
            )

        assertEquals(Trailer("large", isTeaser = false), selectTrailer(videos))
    }

    @Test
    fun `a YouTube teaser is used when there is no trailer`() {
        val videos = listOf(video(key = "teaser", type = "Teaser", official = true, size = 1080))

        assertEquals(Trailer("teaser", isTeaser = true), selectTrailer(videos))
    }

    @Test
    fun `only a Vimeo trailer returns null`() {
        val videos = listOf(video(key = "v1", site = "Vimeo"))

        assertNull(selectTrailer(videos))
    }

    @Test
    fun `only a Clip returns null`() {
        val videos = listOf(video(key = "c1", type = "Clip"))

        assertNull(selectTrailer(videos))
    }

    @Test
    fun `an empty video list returns null`() {
        assertNull(selectTrailer(emptyList()))
    }

    private fun video(
        key: String,
        site: String = "YouTube",
        type: String = "Trailer",
        official: Boolean = false,
        size: Int = 0,
    ) = Video(key = key, site = site, type = type, official = official, size = size)
}
