package com.jakawiguna.tmdbmovies.core.error

private const val HTTP_UNAUTHORIZED = 401
private const val HTTP_NOT_FOUND = 404
private const val HTTP_RATE_LIMITED = 429
private const val HTTP_SERVER_MIN = 500
private const val HTTP_SERVER_MAX = 599

sealed interface AppError {
    data object NoConnection : AppError

    data object Unauthorized : AppError

    data object NotFound : AppError

    data object RateLimited : AppError

    data object Server : AppError

    data class Unknown(
        val message: String? = null,
    ) : AppError
}

class AppException(
    val error: AppError,
) : RuntimeException()

/** Maps an HTTP status code to an [AppError]. A missing token also ends up as [AppError.Unauthorized]. */
fun appErrorForHttpStatus(code: Int): AppError =
    when (code) {
        HTTP_UNAUTHORIZED -> AppError.Unauthorized
        HTTP_NOT_FOUND -> AppError.NotFound
        HTTP_RATE_LIMITED -> AppError.RateLimited
        in HTTP_SERVER_MIN..HTTP_SERVER_MAX -> AppError.Server
        else -> AppError.Unknown()
    }
