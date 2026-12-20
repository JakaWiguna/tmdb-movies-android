package com.jakawiguna.tmdbmovies.genres.presentation

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LargeTopAppBar
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.jakawiguna.tmdbmovies.BuildConfig
import com.jakawiguna.tmdbmovies.R
import com.jakawiguna.tmdbmovies.core.error.AppError
import com.jakawiguna.tmdbmovies.core.error.messageRes
import com.jakawiguna.tmdbmovies.core.ui.EmptyView
import com.jakawiguna.tmdbmovies.core.ui.ErrorView
import com.jakawiguna.tmdbmovies.core.ui.theme.genreAccentIndex
import com.jakawiguna.tmdbmovies.core.ui.theme.genreIcon
import com.jakawiguna.tmdbmovies.genres.domain.model.Genre

private val TILE_MIN_WIDTH = 156.dp
private val TILE_MIN_HEIGHT = 88.dp
private val GRID_SPACING = 12.dp
private val GRID_PADDING = 16.dp
private val BRAND_START_PADDING = 16.dp
private val BRAND_GAP = 8.dp
private const val NAME_VISIBLE_UNTIL = 0.5f

/**
 * App mark and name at the start of the top bar. The name is dropped once the bar collapses, because the
 * collapsed title ("Genres") would otherwise run into it. The mark is decorative: the name beside it says it.
 */
@Composable
private fun Brand(showName: Boolean) {
    Row(
        modifier = Modifier.padding(start = BRAND_START_PADDING),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(BRAND_GAP),
    ) {
        Image(painter = painterResource(R.drawable.ic_app_logo), contentDescription = null)
        if (showName) {
            Text(
                text = stringResource(R.string.app_name),
                style = MaterialTheme.typography.titleMedium,
                maxLines = 1,
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GenresScreen(
    state: GenresUiState,
    onGenreClick: (Genre) -> Unit,
    onRetry: () -> Unit,
) {
    var showAbout by rememberSaveable { mutableStateOf(false) }
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()

    Scaffold(
        modifier = Modifier.fillMaxSize().nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            LargeTopAppBar(
                title = { Text(stringResource(R.string.genres_title)) },
                scrollBehavior = scrollBehavior,
                navigationIcon = { Brand(showName = scrollBehavior.state.collapsedFraction < NAME_VISIBLE_UNTIL) },
                actions = {
                    IconButton(onClick = { showAbout = true }) {
                        Icon(
                            painter = painterResource(R.drawable.ic_info),
                            contentDescription = stringResource(R.string.genres_about),
                        )
                    }
                },
            )
        },
    ) { innerPadding ->
        val contentModifier = Modifier.padding(innerPadding)
        when (state) {
            GenresUiState.Loading -> {
                LoadingContent(contentModifier)
            }

            GenresUiState.Empty -> {
                EmptyView(R.string.genres_empty, contentModifier)
            }

            is GenresUiState.Content -> {
                GenreGrid(state.genres, onGenreClick, contentModifier)
            }

            is GenresUiState.Error -> {
                ErrorView(
                    message = state.error.messageRes(),
                    onRetry = onRetry,
                    modifier = contentModifier,
                    debugHint =
                        if (BuildConfig.DEBUG &&
                            state.error == AppError.Unauthorized
                        ) {
                            R.string.debug_token_hint
                        } else {
                            null
                        },
                )
            }
        }
    }

    if (showAbout) {
        AboutSheet(onDismiss = { showAbout = false })
    }
}

@Composable
private fun LoadingContent(modifier: Modifier) {
    val label = stringResource(R.string.genres_loading)
    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        CircularProgressIndicator(modifier = Modifier.semantics { contentDescription = label })
    }
}

@Composable
private fun GenreGrid(
    genres: List<Genre>,
    onGenreClick: (Genre) -> Unit,
    modifier: Modifier,
) {
    LazyVerticalGrid(
        columns = GridCells.Adaptive(TILE_MIN_WIDTH),
        modifier = modifier,
        contentPadding =
            androidx.compose.foundation.layout
                .PaddingValues(GRID_PADDING),
        horizontalArrangement = Arrangement.spacedBy(GRID_SPACING),
        verticalArrangement = Arrangement.spacedBy(GRID_SPACING),
    ) {
        items(genres, key = { it.id }) { genre ->
            GenreTile(genre = genre, onClick = { onGenreClick(genre) })
        }
    }
}

@Composable
private fun GenreTile(
    genre: Genre,
    onClick: () -> Unit,
) {
    val (container, content) = genreAccent(genre.id)
    Surface(
        onClick = onClick,
        shape = MaterialTheme.shapes.large,
        color = container,
        contentColor = content,
        modifier = Modifier.fillMaxWidth().heightIn(min = TILE_MIN_HEIGHT),
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(painter = painterResource(genreIcon(genre.id)), contentDescription = null)
            Spacer(Modifier.width(12.dp))
            Text(
                text = genre.name,
                style = MaterialTheme.typography.titleMedium,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

/** Container and on-container colors for a genre tile, chosen by genre id from the M3 accent roles. */
@Composable
private fun genreAccent(genreId: Int): Pair<Color, Color> {
    val scheme = MaterialTheme.colorScheme
    val palette =
        listOf(
            scheme.primaryContainer to scheme.onPrimaryContainer,
            scheme.secondaryContainer to scheme.onSecondaryContainer,
            scheme.tertiaryContainer to scheme.onTertiaryContainer,
        )
    return palette[genreAccentIndex(genreId, palette.size)]
}
