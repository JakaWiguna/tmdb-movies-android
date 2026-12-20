package com.jakawiguna.tmdbmovies.genres.data.mapper

import com.jakawiguna.tmdbmovies.genres.data.remote.GenreDto
import com.jakawiguna.tmdbmovies.genres.domain.model.Genre
import org.junit.Assert.assertEquals
import org.junit.Test

class GenreMapperTest {
    @Test
    fun `genre maps id and name`() {
        assertEquals(
            Genre(id = 28, name = "Action"),
            GenreDto(id = 28, name = "Action").toDomain(),
        )
    }
}
