package com.jakawiguna.tmdbmovies.detail.domain

data class Video(
    val key: String,
    val site: String,
    val type: String,
    val official: Boolean,
    val size: Int,
)
