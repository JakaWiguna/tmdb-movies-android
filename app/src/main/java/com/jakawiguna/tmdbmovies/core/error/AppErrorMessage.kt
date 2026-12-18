package com.jakawiguna.tmdbmovies.core.error

import androidx.annotation.StringRes
import com.jakawiguna.tmdbmovies.R

/** The user-facing message for an error. Raw exception text is never shown. */
@StringRes
fun AppError.messageRes(): Int =
    when (this) {
        AppError.NoConnection -> R.string.error_no_connection
        AppError.Unauthorized -> R.string.error_unauthorized
        AppError.NotFound -> R.string.error_not_found
        AppError.RateLimited -> R.string.error_rate_limited
        AppError.Server -> R.string.error_server
        is AppError.Unknown -> R.string.error_unknown
    }
