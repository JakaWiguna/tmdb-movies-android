package com.jakawiguna.tmdbmovies.detail.domain

import com.jakawiguna.tmdbmovies.detail.domain.model.Trailer
import com.jakawiguna.tmdbmovies.detail.domain.model.Video

private const val SITE_YOUTUBE = "YouTube"
private const val TYPE_TRAILER = "Trailer"
private const val TYPE_TEASER = "Teaser"

private val BEST_FIRST = compareByDescending<Video> { it.official }.thenByDescending { it.size }

fun selectTrailer(videos: List<Video>): Trailer? {
    val youtube = videos.filter { it.site == SITE_YOUTUBE }
    val trailer = youtube.filter { it.type == TYPE_TRAILER }.minWithOrNull(BEST_FIRST)
    if (trailer != null) return Trailer(trailer.key, isTeaser = false)
    val teaser = youtube.filter { it.type == TYPE_TEASER }.minWithOrNull(BEST_FIRST)
    return teaser?.let { Trailer(it.key, isTeaser = true) }
}
