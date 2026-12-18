package com.jakawiguna.tmdbmovies.detail.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class FormatRuntimeTest {
    @Test
    fun `hours and minutes`() {
        assertEquals("2h 22m", formatRuntime(142))
    }

    @Test
    fun `under an hour shows minutes only`() {
        assertEquals("45m", formatRuntime(45))
    }

    @Test
    fun `whole hours show hours only`() {
        assertEquals("2h", formatRuntime(120))
    }

    @Test
    fun `null runtime returns null`() {
        assertNull(formatRuntime(null))
    }

    @Test
    fun `zero runtime returns null`() {
        assertNull(formatRuntime(0))
    }
}
