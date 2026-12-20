package com.jakawiguna.tmdbmovies.movies.data.mapper

import com.jakawiguna.tmdbmovies.movies.data.remote.MovieDto
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class MovieMapperTest {
    @Test
    fun `null overview maps to an empty string`() {
        val movie = MovieDto(id = 1, title = "A", overview = null).toDomain()

        assertEquals("", movie.overview)
    }

    @Test
    fun `empty release date maps to a null release year`() {
        val movie = MovieDto(id = 1, title = "A", releaseDate = "").toDomain()

        assertNull(movie.releaseYear)
    }

    @Test
    fun `release date maps to its year`() {
        val movie = MovieDto(id = 1, title = "A", releaseDate = "2024-05-17").toDomain()

        assertEquals("2024", movie.releaseYear)
    }
}
