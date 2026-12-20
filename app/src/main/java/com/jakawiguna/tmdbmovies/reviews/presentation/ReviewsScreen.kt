package com.jakawiguna.tmdbmovies.reviews.presentation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.paging.LoadState
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.itemContentType
import androidx.paging.compose.itemKey
import com.jakawiguna.tmdbmovies.R
import com.jakawiguna.tmdbmovies.core.error.messageRes
import com.jakawiguna.tmdbmovies.core.ui.EmptyView
import com.jakawiguna.tmdbmovies.core.ui.ErrorView
import com.jakawiguna.tmdbmovies.core.ui.ListState
import com.jakawiguna.tmdbmovies.core.ui.LoadingView
import com.jakawiguna.tmdbmovies.core.ui.RefreshErrorSnackbar
import com.jakawiguna.tmdbmovies.core.ui.pagingFooter
import com.jakawiguna.tmdbmovies.core.ui.toListState
import com.jakawiguna.tmdbmovies.reviews.domain.model.Review

/** Stateless reviews list with pull-to-refresh, endless scrolling and the same state rules as the movie list. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReviewsScreen(
    movieTitle: String,
    reviews: LazyPagingItems<Review>,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val state = reviews.loadState.toListState(reviews.itemCount)
    val snackbarHostState = remember { SnackbarHostState() }
    RefreshErrorSnackbar(reviews.loadState, reviews.itemCount, snackbarHostState)

    Scaffold(
        modifier = modifier.fillMaxSize(),
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.reviews_title, movieTitle)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            painter = painterResource(R.drawable.ic_arrow_back),
                            contentDescription = stringResource(R.string.reviews_back),
                        )
                    }
                },
            )
        },
    ) { innerPadding ->
        val contentModifier = Modifier.padding(innerPadding)
        when (state) {
            ListState.Loading -> {
                LoadingView(R.string.reviews_loading, contentModifier)
            }

            ListState.Empty -> {
                EmptyView(R.string.reviews_empty, contentModifier)
            }

            is ListState.Error -> {
                ErrorView(
                    state.error.messageRes(),
                    onRetry = { reviews.refresh() },
                    modifier = contentModifier,
                )
            }

            ListState.Content -> {
                PullToRefreshBox(
                    isRefreshing = reviews.loadState.refresh is LoadState.Loading,
                    onRefresh = { reviews.refresh() },
                    modifier = contentModifier,
                ) {
                    ReviewList(reviews, Modifier.fillMaxSize())
                }
            }
        }
    }
}

@Composable
private fun ReviewList(
    reviews: LazyPagingItems<Review>,
    modifier: Modifier,
) {
    LazyColumn(modifier = modifier) {
        items(
            count = reviews.itemCount,
            key = reviews.itemKey { it.id },
            contentType = reviews.itemContentType { "review" },
        ) { index ->
            reviews[index]?.let { review -> ReviewItem(review) }
        }
        pagingFooter(reviews.loadState) { reviews.retry() }
    }
}
