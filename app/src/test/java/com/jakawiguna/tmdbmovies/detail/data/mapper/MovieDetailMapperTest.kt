package com.jakawiguna.tmdbmovies.detail.data.mapper

import com.jakawiguna.tmdbmovies.detail.data.remote.MovieDetailDto
import com.jakawiguna.tmdbmovies.detail.data.remote.VideoDto
import com.jakawiguna.tmdbmovies.detail.data.remote.VideosDto
import com.jakawiguna.tmdbmovies.detail.domain.model.Trailer
import org.junit.Assert.assertEquals
import org.junit.Test

class MovieDetailMapperTest {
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
