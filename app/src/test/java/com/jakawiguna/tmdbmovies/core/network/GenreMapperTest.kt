package com.jakawiguna.tmdbmovies.core.network

import com.jakawiguna.tmdbmovies.core.model.Genre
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
