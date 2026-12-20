package com.jakawiguna.tmdbmovies.detail.presentation

import android.content.Context
import android.content.Intent
import android.net.Uri

private const val YOUTUBE_APP_URI = "vnd.youtube:"
private const val YOUTUBE_WATCH_URI = "https://www.youtube.com/watch?v="

/** Opens the video in the YouTube app. */
fun youTubeAppIntent(key: String): Intent = Intent(Intent.ACTION_VIEW, Uri.parse("$YOUTUBE_APP_URI$key"))

/** Opens the video's watch page in a browser. Used when the YouTube app is not installed. */
fun youTubeWebIntent(key: String): Intent = Intent(Intent.ACTION_VIEW, Uri.parse("$YOUTUBE_WATCH_URI$key"))

/**
 * Opens the YouTube app, or the watch page in a browser when no app can handle the link.
 * Starting an activity fails with ActivityNotFoundException when nothing matches; that is the fallback signal.
 */
fun Context.openYouTube(key: String) {
    val appOpened = runCatching { startActivity(youTubeAppIntent(key)) }.isSuccess
    if (!appOpened) {
        runCatching { startActivity(youTubeWebIntent(key)) }
    }
}
