package com.jakawiguna.tmdbmovies.core.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyGridScope
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.paging.CombinedLoadStates
import androidx.paging.LoadState
import com.jakawiguna.tmdbmovies.R
import com.jakawiguna.tmdbmovies.core.error.AppError
import com.jakawiguna.tmdbmovies.core.error.messageRes

private const val FOOTER_KEY = "paging-footer"
private val FOOTER_PADDING = 16.dp
private val FOOTER_SPINNER_SIZE = 24.dp

/**
 * Shows a snackbar when a refresh fails while rows are still on screen. The rows stay visible;
 * the message tells the user the refresh did not work.
 */
@Composable
fun RefreshErrorSnackbar(
    loadStates: CombinedLoadStates,
    itemCount: Int,
    hostState: SnackbarHostState,
) {
    val message =
        loadStates
            .refreshErrorWithContent(itemCount)
            ?.let { stringResource(it.messageRes()) }
    LaunchedEffect(message) {
        message?.let { hostState.showSnackbar(it) }
    }
}

/** Footer of a paged list: a spinner while the next page loads, a Retry row when it fails, nothing otherwise. */
@Composable
fun PagingFooter(
    loadStates: CombinedLoadStates,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val error = loadStates.appendError()
    when {
        error != null -> FooterError(error, onRetry, modifier)
        loadStates.append is LoadState.Loading -> FooterLoading(modifier)
    }
}

fun LazyListScope.pagingFooter(
    loadStates: CombinedLoadStates,
    onRetry: () -> Unit,
) {
    if (loadStates.showsFooter()) {
        item(key = FOOTER_KEY) { PagingFooter(loadStates, onRetry) }
    }
}

fun LazyGridScope.pagingFooter(
    loadStates: CombinedLoadStates,
    onRetry: () -> Unit,
) {
    if (loadStates.showsFooter()) {
        item(key = FOOTER_KEY, span = { GridItemSpan(maxLineSpan) }) { PagingFooter(loadStates, onRetry) }
    }
}

private fun CombinedLoadStates.showsFooter(): Boolean = appendError() != null || append is LoadState.Loading

@Composable
private fun FooterLoading(modifier: Modifier) {
    val label = stringResource(R.string.list_loading_more)
    Box(
        modifier = modifier.fillMaxWidth().padding(FOOTER_PADDING),
        contentAlignment = Alignment.Center,
    ) {
        CircularProgressIndicator(
            modifier = Modifier.size(FOOTER_SPINNER_SIZE).semantics { contentDescription = label },
        )
    }
}

@Composable
private fun FooterError(
    error: AppError,
    onRetry: () -> Unit,
    modifier: Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth().padding(horizontal = FOOTER_PADDING),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = stringResource(error.messageRes()),
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.weight(1f),
        )
        TextButton(onClick = onRetry) { Text(stringResource(R.string.action_retry)) }
    }
}
