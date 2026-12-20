package com.jakawiguna.tmdbmovies.reviews.data.mapper

import com.jakawiguna.tmdbmovies.reviews.data.remote.ReviewDto
import org.junit.Assert.assertNull
import org.junit.Test

class ReviewMapperTest {
    @Test
    fun `review without author details maps to a null rating`() {
        val review = ReviewDto(id = "r1", author = "x", content = "good", authorDetails = null).toDomain()

        assertNull(review.rating)
    }
}
