package com.jakawiguna.tmdbmovies.detail.presentation

/** One-shot work for the screen. Each event is handled once, by the single collector. */
sealed interface DetailEvent {
    data class OpenYouTube(
        val key: String,
    ) : DetailEvent
}
