package com.jakawiguna.tmdbmovies.reviews.presentation

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.util.Locale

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

    @Test
    fun runsOfBlankLines_becomeOneParagraphBreak() {
        assertEquals("One\n\nTwo", plainReviewText("One\r\n\r\n\r\n\r\nTwo"))
    }

    @Test
    fun surroundingWhitespace_isTrimmed() {
        assertEquals("Fine", plainReviewText("\n  Fine \n\n"))
    }

    @Test
    fun formatReviewDate_usesTheLocalesMediumDate() {
        assertEquals("May 1, 2026", formatReviewDate("2026-05-01T12:34:56.789Z", Locale.US))
    }

    @Test
    fun formatReviewDate_returnsNullWhenMissingOrUnreadable() {
        assertNull(formatReviewDate(null, Locale.US))
        assertNull(formatReviewDate("not a date", Locale.US))
    }
}
