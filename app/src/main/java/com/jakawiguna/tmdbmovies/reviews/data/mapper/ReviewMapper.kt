package com.jakawiguna.tmdbmovies.reviews.data.mapper

import com.jakawiguna.tmdbmovies.reviews.data.remote.ReviewDto
import com.jakawiguna.tmdbmovies.reviews.domain.model.Review

fun ReviewDto.toDomain(): Review =
    Review(
        id = id,
        author = author,
        content = content,
        rating = authorDetails?.rating,
        createdAt = createdAt,
        avatarPath = authorDetails?.avatarPath,
    )
