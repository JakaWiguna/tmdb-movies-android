package com.jakawiguna.tmdbmovies.core.network

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ImageUrlsTest {
    @Test
    fun `poster uses the w342 size`() {
        assertEquals("https://image.tmdb.org/t/p/w342/a.jpg", ImageUrls.poster("/a.jpg"))
    }

    @Test
    fun `backdrop uses the w780 size`() {
        assertEquals("https://image.tmdb.org/t/p/w780/b.jpg", ImageUrls.backdrop("/b.jpg"))
    }

    @Test
    fun `youtube thumbnail uses the hqdefault image`() {
        assertEquals("https://img.youtube.com/vi/abc/hqdefault.jpg", ImageUrls.youtubeThumbnail("abc"))
    }

    @Test
    fun `null poster path returns null`() {
        assertNull(ImageUrls.poster(null))
    }

    @Test
    fun `blank backdrop path returns null`() {
        assertNull(ImageUrls.backdrop("  "))
    }
}
