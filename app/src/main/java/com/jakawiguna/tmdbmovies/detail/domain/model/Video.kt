package com.jakawiguna.tmdbmovies.detail.domain.model

data class Video(
    val key: String,
    val site: String,
    val type: String,
    val official: Boolean,
    val size: Int,
)
