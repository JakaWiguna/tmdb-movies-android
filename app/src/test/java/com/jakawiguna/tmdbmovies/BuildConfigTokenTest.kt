package com.jakawiguna.tmdbmovies

import org.junit.Assert.assertTrue
import org.junit.Test

class BuildConfigTokenTest {

    @Test
    fun token_isNotBlank() {
        assertTrue(BuildConfig.TMDB_TOKEN.isNotBlank())
    }

    @Test
    fun token_hasNoWhitespaceOrQuotes() {
        assertTrue(Regex("^[^\\s\"']+$").matches(BuildConfig.TMDB_TOKEN))
    }
}
