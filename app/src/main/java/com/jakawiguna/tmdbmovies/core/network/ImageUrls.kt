package com.jakawiguna.tmdbmovies.core.network

object ImageUrls {
    private const val IMAGE_BASE = "https://image.tmdb.org/t/p/"
    private const val POSTER_SIZE = "w342"
    private const val BACKDROP_SIZE = "w780"
    private const val YOUTUBE_THUMB_BASE = "https://img.youtube.com/vi/"

    fun poster(path: String?): String? = image(POSTER_SIZE, path)

    fun backdrop(path: String?): String? = image(BACKDROP_SIZE, path)

    fun youtubeThumbnail(key: String): String = "${YOUTUBE_THUMB_BASE}$key/hqdefault.jpg"

    private fun image(
        size: String,
        path: String?,
    ): String? = path?.takeIf { it.isNotBlank() }?.let { "$IMAGE_BASE$size$it" }
}
