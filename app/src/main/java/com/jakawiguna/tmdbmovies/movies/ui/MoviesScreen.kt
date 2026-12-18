package com.jakawiguna.tmdbmovies.movies.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.paging.LoadState
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.itemContentType
import androidx.paging.compose.itemKey
import com.jakawiguna.tmdbmovies.R
import com.jakawiguna.tmdbmovies.core.error.messageRes
import com.jakawiguna.tmdbmovies.core.ui.EmptyView
import com.jakawiguna.tmdbmovies.core.ui.ErrorView
import com.jakawiguna.tmdbmovies.core.ui.ListState
import com.jakawiguna.tmdbmovies.core.ui.pagingFooter
import com.jakawiguna.tmdbmovies.core.ui.refreshErrorWithContent
import com.jakawiguna.tmdbmovies.core.ui.toListState
import com.jakawiguna.tmdbmovies.movies.domain.Movie

private val CARD_MIN_WIDTH = 140.dp
private val GRID_SPACING = 12.dp
private val GRID_PADDING = 16.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MoviesScreen(
    genreName: String,
    movies: LazyPagingItems<Movie>,
    onMovieClick: (Movie) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val state = movies.loadState.toListState(movies.itemCount)
    val snackbarHostState = remember { SnackbarHostState() }
    val refreshError = movies.loadState.refreshErrorWithContent(movies.itemCount)
    val refreshErrorMessage = refreshError?.let { stringResource(it.messageRes()) }
    LaunchedEffect(refreshErrorMessage) {
        refreshErrorMessage?.let { snackbarHostState.showSnackbar(it) }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text(genreName) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            painter = painterResource(R.drawable.ic_arrow_back),
                            contentDescription = stringResource(R.string.movies_back),
                        )
                    }
                },
            )
        },
    ) { innerPadding ->
        val contentModifier = Modifier.padding(innerPadding)
        when (state) {
            ListState.Loading -> {
                LoadingContent(contentModifier)
            }

            ListState.Empty -> {
                EmptyView(R.string.movies_empty, contentModifier, onRetry = { movies.refresh() })
            }

            is ListState.Error -> {
                ErrorView(
                    state.error.messageRes(),
                    onRetry = { movies.refresh() },
                    modifier = contentModifier,
                )
            }

            ListState.Content -> {
                PullToRefreshBox(
                    isRefreshing = movies.loadState.refresh is LoadState.Loading,
                    onRefresh = {
                        println("DBG onRefresh")
                        movies.refresh()
                    },
                    modifier = contentModifier,
                ) {
                    MovieGrid(movies, onMovieClick, Modifier.fillMaxSize())
                }
            }
        }
    }
}

@Composable
private fun LoadingContent(modifier: Modifier) {
    val label = stringResource(R.string.movies_loading)
    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        CircularProgressIndicator(modifier = Modifier.semantics { contentDescription = label })
    }
}

@Composable
private fun MovieGrid(
    movies: LazyPagingItems<Movie>,
    onMovieClick: (Movie) -> Unit,
    modifier: Modifier,
) {
    LazyVerticalGrid(
        columns = GridCells.Adaptive(CARD_MIN_WIDTH),
        modifier = modifier,
        contentPadding =
            androidx.compose.foundation.layout
                .PaddingValues(GRID_PADDING),
        horizontalArrangement =
            androidx.compose.foundation.layout.Arrangement
                .spacedBy(GRID_SPACING),
        verticalArrangement =
            androidx.compose.foundation.layout.Arrangement
                .spacedBy(GRID_SPACING),
    ) {
        items(
            count = movies.itemCount,
            key = movies.itemKey { it.id },
            contentType = movies.itemContentType { "movie" },
        ) { index ->
            movies[index]?.let { movie -> MovieCard(movie = movie, onClick = { onMovieClick(movie) }) }
        }
        pagingFooter(movies.loadState) { movies.retry() }
    }
}
