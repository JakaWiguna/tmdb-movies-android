package com.jakawiguna.tmdbmovies.detail.presentation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext

/** Connects [DetailViewModel] to the stateless [DetailScreen]: renders state and handles one-shot events. */
@Composable
fun DetailRoute(
    viewModel: DetailViewModel,
    onBack: () -> Unit,
    onReviewsClick: (movieTitle: String) -> Unit,
) {
    val state by viewModel.state.collectAsState()
    val context = LocalContext.current

    LaunchedEffect(viewModel) {
        viewModel.events.collect { event ->
            when (event) {
                is DetailEvent.OpenYouTube -> context.openYouTube(event.key)
            }
        }
    }

    DetailScreen(
        state = state,
        onReviewsClick = { (state as? DetailUiState.Content)?.detail?.title?.let(onReviewsClick) },
        onRetry = viewModel::retry,
        onBack = onBack,
        trailerContent = { trailer ->
            TrailerPlayer(trailer, onPlayerFailed = viewModel::onTrailerFailed)
        },
    )
}
