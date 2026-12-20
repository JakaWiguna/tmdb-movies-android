package com.jakawiguna.tmdbmovies.reviews.data.remote

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ReviewDto(
    val id: String,
    val author: String,
    val content: String,
    @SerialName("created_at") val createdAt: String? = null,
    @SerialName("author_details") val authorDetails: AuthorDetailsDto? = null,
)

@Serializable
data class AuthorDetailsDto(
    val rating: Double? = null,
    @SerialName("avatar_path") val avatarPath: String? = null,
)
