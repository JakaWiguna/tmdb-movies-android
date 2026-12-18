package com.jakawiguna.tmdbmovies.core.ui.theme

import com.jakawiguna.tmdbmovies.R
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class GenreStyleTest {
    @Test
    fun genreAccentIndex_isStableForTheSameGenre() {
        assertEquals(genreAccentIndex(28, 8), genreAccentIndex(28, 8))
    }

    @Test
    fun genreAccentIndex_staysInsidePalette() {
        listOf(28, 12, 16, 35, 80, 99, 18, 10751, 14, 36, 27, 10402, 9648, 10749, 878, 10770, 53, 10752, 37)
            .forEach { id ->
                val index = genreAccentIndex(id, 8)
                assertTrue("genre $id index $index out of range", index in 0 until 8)
            }
    }

    @Test
    fun genreAccentIndex_rejectsEmptyPalette() {
        val failed = runCatching { genreAccentIndex(28, 0) }.isFailure
        assertTrue(failed)
    }

    @Test
    fun genreIcon_knownGenre_isNotTheGenericFilm() {
        assertNotEquals(R.drawable.ic_movie, genreIcon(28))
    }

    @Test
    fun genreIcon_unknownId_isTheGenericFilm() {
        assertEquals(R.drawable.ic_movie, genreIcon(99999))
    }
}
