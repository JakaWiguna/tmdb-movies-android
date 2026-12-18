package com.jakawiguna.tmdbmovies.core.ui

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.util.Locale

class FormatRatingTest {
    private val indonesia: Locale = Locale.forLanguageTag("id-ID")

    @Test
    fun `Indonesian locale uses a decimal comma`() {
        assertEquals("8,4", formatRating(8.4, indonesia))
    }

    @Test
    fun `US locale uses a decimal point`() {
        assertEquals("8.4", formatRating(8.4, Locale.US))
    }

    @Test
    fun `always shows one decimal place`() {
        assertEquals("8.0", formatRating(8.0, Locale.US))
    }

    @Test
    fun `zero rating means no votes and returns null`() {
        assertNull(formatRating(0.0, Locale.US))
    }
}
