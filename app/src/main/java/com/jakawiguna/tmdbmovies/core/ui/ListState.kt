package com.jakawiguna.tmdbmovies.core.ui

import androidx.paging.CombinedLoadStates
import androidx.paging.LoadState
import com.jakawiguna.tmdbmovies.core.error.AppError
import com.jakawiguna.tmdbmovies.core.error.toAppError

/** What a paged list shows as a whole. Rows that are already on screen always win over a refresh state. */
sealed interface ListState {
    data object Loading : ListState

    data object Empty : ListState

    data class Error(
        val error: AppError,
    ) : ListState

    data object Content :
        ListState
}

fun CombinedLoadStates.toListState(itemCount: Int): ListState {
    if (itemCount > 0) return ListState.Content
    return when (val state = refresh) {
        is LoadState.Loading -> ListState.Loading
        is LoadState.Error -> ListState.Error(state.error.toAppError())
        is LoadState.NotLoading -> ListState.Empty
    }
}

/** The error from loading the next page, or null when the next page is fine. */
fun CombinedLoadStates.appendError(): AppError? = (append as? LoadState.Error)?.error?.toAppError()

/** The error from a refresh that failed while rows are still on screen, or null. */
fun CombinedLoadStates.refreshErrorWithContent(itemCount: Int): AppError? =
    if (itemCount > 0) (refresh as? LoadState.Error)?.error?.toAppError() else null
