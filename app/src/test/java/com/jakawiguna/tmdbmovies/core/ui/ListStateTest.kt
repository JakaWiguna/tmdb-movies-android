package com.jakawiguna.tmdbmovies.core.ui

import androidx.paging.CombinedLoadStates
import androidx.paging.LoadState
import androidx.paging.LoadStates
import com.jakawiguna.tmdbmovies.core.error.AppError
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response
import java.io.IOException

class ListStateTest {
    @Test
    fun refreshLoading_withNoItems_isLoading() {
        assertEquals(ListState.Loading, loadStates(refresh = LoadState.Loading).toListState(itemCount = 0))
    }

    @Test
    fun refreshDone_withNoItems_isEmpty() {
        assertEquals(ListState.Empty, loadStates().toListState(itemCount = 0))
    }

    @Test
    fun refreshError_withNoItems_isErrorWithTheAppError() {
        val states = loadStates(refresh = LoadState.Error(IOException("offline")))

        assertEquals(ListState.Error(AppError.NoConnection), states.toListState(itemCount = 0))
    }

    @Test
    fun refreshError_withItems_keepsShowingContent() {
        val states = loadStates(refresh = LoadState.Error(IOException("offline")))

        assertEquals(ListState.Content, states.toListState(itemCount = 3))
        assertNull(states.appendError())
    }

    @Test
    fun refreshLoading_withItems_keepsShowingContent() {
        assertEquals(ListState.Content, loadStates(refresh = LoadState.Loading).toListState(itemCount = 3))
    }

    @Test
    fun appendError_429_isRateLimited() {
        val error = HttpException(Response.error<Any>(429, "".toResponseBody()))

        assertEquals(AppError.RateLimited, loadStates(append = LoadState.Error(error)).appendError())
    }

    @Test
    fun noAppendError_returnsNull() {
        assertNull(loadStates(append = LoadState.Loading).appendError())
    }
}

internal fun loadStates(
    refresh: LoadState = LoadState.NotLoading(endOfPaginationReached = false),
    append: LoadState = LoadState.NotLoading(endOfPaginationReached = false),
): CombinedLoadStates {
    val idle = LoadState.NotLoading(endOfPaginationReached = false)
    return CombinedLoadStates(
        refresh = refresh,
        prepend = idle,
        append = append,
        source = LoadStates(refresh = refresh, prepend = idle, append = append),
        mediator = null,
    )
}
