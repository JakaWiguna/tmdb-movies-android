package com.jakawiguna.tmdbmovies.core.network

import com.jakawiguna.tmdbmovies.detail.domain.Trailer
import com.jakawiguna.tmdbmovies.genres.domain.Genre
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class MappersTest {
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

    @Test
    fun `review without author details maps to a null rating`() {
        val review = ReviewDto(id = "r1", author = "x", content = "good", authorDetails = null).toDomain()

        assertNull(review.rating)
    }

    @Test
    fun `genre maps id and name`() {
        assertEquals(
            Genre(id = 28, name = "Action"),
            GenreDto(id = 28, name = "Action").toDomain(),
        )
    }
}

class MovieDetailMappingTest {
    @Test
    fun `detail picks the trailer from its videos`() {
        val dto =
            MovieDetailDto(
                id = 1,
                title = "A",
                videos =
                    VideosDto(
                        listOf(VideoDto(key = "abc", site = "YouTube", type = "Trailer", official = true, size = 1080)),
                    ),
            )

        assertEquals(Trailer(youtubeKey = "abc", isTeaser = false), dto.toDomain().trailer)
    }
}
