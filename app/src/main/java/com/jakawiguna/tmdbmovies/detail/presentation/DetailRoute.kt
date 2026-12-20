package com.jakawiguna.tmdbmovies.detail.presentation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle

/**
 * Connects [DetailViewModel] to the stateless [DetailScreen]. A trailer that cannot play inline is
 * handed to the YouTube app straight from the UI: the failure starts in the player, so it needs no
 * round trip through the ViewModel.
 */
@Composable
fun DetailRoute(
    viewModel: DetailViewModel,
    onBack: () -> Unit,
    onReviewsClick: (movieTitle: String) -> Unit,
    playerFactory: PlayerFactory = ::createYouTubePlayer,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val context = LocalContext.current

    DetailScreen(
        state = state,
        onReviewsClick = { (state as? DetailUiState.Content)?.detail?.title?.let(onReviewsClick) },
        onRetry = viewModel::retry,
        onBack = onBack,
        trailerContent = { trailer ->
            TrailerPlayer(
                trailer = trailer,
                onPlayerFailed = { context.openYouTube(trailer.youtubeKey) },
                playerFactory = playerFactory,
            )
        },
    )
}
