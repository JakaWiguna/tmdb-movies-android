package com.jakawiguna.tmdbmovies.reviews.ui

import org.junit.Assert.assertEquals
import org.junit.Test

class ReviewTextTest {
    @Test
    fun stripsItalicMarkers() {
        assertEquals("If Avengers: Endgame are", plainReviewText("If *Avengers: Endgame* are"))
    }

    @Test
    fun stripsBoldMarkers() {
        assertEquals("A bold claim", plainReviewText("A **bold** claim"))
    }

    @Test
    fun keepsOtherPunctuation() {
        assertEquals("Rated 8/10 - it's_good!", plainReviewText("Rated 8/10 - it's_good!"))
    }

    @Test
    fun blankStaysBlank() {
        assertEquals("", plainReviewText(""))
    }
}
