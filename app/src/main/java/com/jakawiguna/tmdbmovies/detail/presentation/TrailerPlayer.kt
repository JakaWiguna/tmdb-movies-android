package com.jakawiguna.tmdbmovies.detail.presentation

import android.content.Context
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import coil3.compose.AsyncImage
import com.jakawiguna.tmdbmovies.R
import com.jakawiguna.tmdbmovies.core.network.ImageUrls
import com.jakawiguna.tmdbmovies.detail.domain.model.Trailer
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.PlayerConstants
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.YouTubePlayer
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.listeners.AbstractYouTubePlayerListener
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.listeners.YouTubePlayerListener
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.views.YouTubePlayerView

/** Builds the player and registers [listener] on it. Tests pass a fake; the app uses [createYouTubePlayer]. */
typealias PlayerFactory = (Context, YouTubePlayerListener) -> YouTubePlayerView

private const val TRAILER_ASPECT_RATIO = 16f / 9f
private val PLAY_BUTTON_SIZE = 64.dp
private val LABEL_SPACING = 8.dp

/**
 * Shows the trailer's thumbnail and a play button. The player is created only after the user taps,
 * so nothing plays on screen entry. A player error calls [onPlayerFailed].
 */
@Composable
fun TrailerPlayer(
    trailer: Trailer,
    onPlayerFailed: () -> Unit,
    modifier: Modifier = Modifier,
    playerFactory: PlayerFactory = ::createYouTubePlayer,
) {
    var playing by rememberSaveable(trailer.youtubeKey) { mutableStateOf(false) }
    val label = stringResource(if (trailer.isTeaser) R.string.trailer_teaser else R.string.trailer_label)

    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(LABEL_SPACING)) {
        Text(text = label, style = MaterialTheme.typography.labelLarge)
        Box(
            modifier = Modifier.fillMaxWidth().aspectRatio(TRAILER_ASPECT_RATIO),
            contentAlignment = Alignment.Center,
        ) {
            if (playing) {
                Player(trailer.youtubeKey, onPlayerFailed, playerFactory)
            } else {
                Thumbnail(trailer.youtubeKey, onPlay = { playing = true })
            }
        }
    }
}

@Composable
private fun Thumbnail(
    videoKey: String,
    onPlay: () -> Unit,
) {
    AsyncImage(
        model = ImageUrls.youtubeThumbnail(videoKey),
        contentDescription = null,
        contentScale = ContentScale.Crop,
        modifier = Modifier.fillMaxSize(),
    )
    FilledIconButton(onClick = onPlay, modifier = Modifier.size(PLAY_BUTTON_SIZE)) {
        Icon(
            painter = painterResource(R.drawable.ic_play_arrow),
            contentDescription = stringResource(R.string.trailer_play),
        )
    }
}

@Composable
private fun Player(
    videoKey: String,
    onPlayerFailed: () -> Unit,
    playerFactory: PlayerFactory,
) {
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    val currentOnPlayerFailed by rememberUpdatedState(onPlayerFailed)
    val listener =
        remember(videoKey) {
            object : AbstractYouTubePlayerListener() {
                // Runs once the player is ready. The user already tapped play, so loading here starts playback.
                override fun onReady(youTubePlayer: YouTubePlayer) {
                    youTubePlayer.loadVideo(videoKey, 0f)
                }

                override fun onError(
                    youTubePlayer: YouTubePlayer,
                    error: PlayerConstants.PlayerError,
                ) {
                    currentOnPlayerFailed()
                }
            }
        }

    AndroidView(
        factory = { context -> playerFactory(context, listener).also { lifecycle.addObserver(it) } },
        onRelease = { view ->
            lifecycle.removeObserver(view)
            view.release()
        },
        modifier = Modifier.fillMaxSize(),
    )
}

/** The app's player: no autoplay, initialized with our listener, network events handled by the library. */
internal fun createYouTubePlayer(
    context: Context,
    listener: YouTubePlayerListener,
): YouTubePlayerView =
    YouTubePlayerView(context).apply {
        enableAutomaticInitialization = false
        initialize(listener, handleNetworkEvents = true)
    }
