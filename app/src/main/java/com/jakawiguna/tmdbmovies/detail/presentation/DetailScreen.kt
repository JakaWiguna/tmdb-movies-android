package com.jakawiguna.tmdbmovies.detail.presentation

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.windowInsetsBottomHeight
import androidx.compose.foundation.layout.windowInsetsTopHeight
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.jakawiguna.tmdbmovies.R
import com.jakawiguna.tmdbmovies.core.error.messageRes
import com.jakawiguna.tmdbmovies.core.network.ImageUrls
import com.jakawiguna.tmdbmovies.core.ui.ErrorView
import com.jakawiguna.tmdbmovies.core.ui.formatRating
import com.jakawiguna.tmdbmovies.core.ui.readingWidth
import com.jakawiguna.tmdbmovies.detail.domain.formatRuntime
import com.jakawiguna.tmdbmovies.detail.domain.model.MovieDetail
import com.jakawiguna.tmdbmovies.detail.domain.model.Trailer

private val BACKDROP_HEIGHT = 240.dp
private val CONTENT_PADDING = 16.dp
private val BACK_BUTTON_INSET = 8.dp
private val TOUCH_TARGET = 48.dp
private val META_SPACING = 12.dp
private val SECTION_SPACING = 16.dp
private val LOADING_SIZE = 48.dp
private const val YEAR_LENGTH = 4
private const val BACK_SCRIM_ALPHA = 0.6f
private const val FADE_START = 0.6f
private const val STATUS_SCRIM_ALPHA = 0.92f
private const val GENRE_SEPARATOR = " · "

/** Stateless movie detail. The trailer player is a slot so this screen does not depend on the player. */
@Composable
fun DetailScreen(
    state: DetailUiState,
    onReviewsClick: () -> Unit,
    onRetry: () -> Unit,
    onBack: () -> Unit,
    trailerContent: @Composable (Trailer) -> Unit,
) {
    Surface(modifier = Modifier.fillMaxSize()) {
        Box {
            when (state) {
                DetailUiState.Loading -> {
                    LoadingView()
                }

                is DetailUiState.Error -> {
                    ErrorView(state.error.messageRes(), onRetry = onRetry)
                }

                is DetailUiState.Content -> {
                    DetailContent(
                        detail = state.detail,
                        onReviewsClick = onReviewsClick,
                        trailerContent = trailerContent,
                    )
                }
            }
            IconButton(
                onClick = onBack,
                modifier =
                    Modifier
                        .align(Alignment.TopStart)
                        .statusBarsPadding()
                        .padding(BACK_BUTTON_INSET)
                        .size(TOUCH_TARGET)
                        .background(MaterialTheme.colorScheme.surface.copy(alpha = BACK_SCRIM_ALPHA), CircleShape),
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_arrow_back),
                    contentDescription = stringResource(R.string.detail_back),
                )
            }
        }
    }
}

@Composable
private fun LoadingView() {
    val label = stringResource(R.string.detail_loading)
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        CircularProgressIndicator(modifier = Modifier.size(LOADING_SIZE).semantics { contentDescription = label })
    }
}

@Composable
private fun DetailContent(
    detail: MovieDetail,
    onReviewsClick: () -> Unit,
    trailerContent: @Composable (Trailer) -> Unit,
) {
    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(SECTION_SPACING),
    ) {
        Backdrop(detail.backdropPath)
        Column(
            modifier = Modifier.readingWidth(),
            verticalArrangement = Arrangement.spacedBy(SECTION_SPACING),
        ) {
            Header(detail)
            Box(modifier = Modifier.padding(horizontal = CONTENT_PADDING)) {
                val trailer = detail.trailer
                if (trailer != null) {
                    trailerContent(trailer)
                } else {
                    Text(
                        text = stringResource(R.string.detail_trailer_unavailable),
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
            }
            Text(
                text = detail.overview.ifBlank { stringResource(R.string.detail_no_overview) },
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.padding(horizontal = CONTENT_PADDING),
            )
            FilledTonalButton(
                onClick = onReviewsClick,
                modifier = Modifier.padding(horizontal = CONTENT_PADDING),
            ) {
                Text(stringResource(R.string.detail_reviews))
            }
        }
        Spacer(Modifier.windowInsetsBottomHeight(WindowInsets.navigationBars))
    }
}

@Composable
private fun Backdrop(path: String?) {
    val url = ImageUrls.backdrop(path)
    Box(
        modifier =
            Modifier
                .fillMaxWidth()
                .height(BACKDROP_HEIGHT)
                .background(MaterialTheme.colorScheme.surfaceVariant),
        contentAlignment = Alignment.Center,
    ) {
        if (url != null) {
            AsyncImage(
                model = url,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
            Box(
                modifier =
                    Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colorStops =
                                    arrayOf(
                                        FADE_START to Color.Transparent,
                                        1f to MaterialTheme.colorScheme.surface,
                                    ),
                            ),
                        ),
            )
        } else {
            Image(
                painter = painterResource(R.drawable.ic_movie),
                contentDescription = null,
            )
        }
        // Keeps the status bar icons readable over a busy image: they follow the theme, so the scrim does too.
        Box(
            modifier =
                Modifier
                    .align(Alignment.TopCenter)
                    .fillMaxWidth()
                    .windowInsetsTopHeight(WindowInsets.statusBars)
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                MaterialTheme.colorScheme.surface.copy(alpha = STATUS_SCRIM_ALPHA),
                                Color.Transparent,
                            ),
                        ),
                    ),
        )
    }
}

@Composable
private fun Header(detail: MovieDetail) {
    Column(
        modifier = Modifier.padding(horizontal = CONTENT_PADDING),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(text = detail.title, style = MaterialTheme.typography.headlineMedium)
        Row(
            horizontalArrangement = Arrangement.spacedBy(META_SPACING),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            detail.releaseDate?.take(YEAR_LENGTH)?.let { Text(it, style = MaterialTheme.typography.bodyMedium) }
            formatRuntime(detail.runtimeMinutes)?.let { Text(it, style = MaterialTheme.typography.bodyMedium) }
            formatRating(detail.voteAverage)?.let { rating ->
                val description = stringResource(R.string.movie_rating_out_of_ten, rating)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        painter = painterResource(R.drawable.ic_star),
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.tertiary,
                    )
                    Text(
                        text = rating,
                        style = MaterialTheme.typography.labelLarge,
                        modifier = Modifier.semantics { contentDescription = description },
                    )
                }
            }
        }
        if (detail.genres.isNotEmpty()) {
            Text(
                text = detail.genres.joinToString(GENRE_SEPARATOR) { it.name },
                style = MaterialTheme.typography.bodyMedium,
            )
        }
    }
}
