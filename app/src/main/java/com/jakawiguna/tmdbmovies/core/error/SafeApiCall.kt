package com.jakawiguna.tmdbmovies.core.error

import retrofit2.HttpException
import java.io.IOException
import kotlin.coroutines.cancellation.CancellationException

fun Throwable.toAppError(): AppError =
    when (this) {
        is AppException -> error
        is HttpException -> appErrorForHttpStatus(code())
        is IOException -> AppError.NoConnection
        else -> AppError.Unknown(message)
    }

/**
 * Runs [block] and turns failures into [AppResult.Failure]. Cancellation is always rethrown.
 * The broad catch is deliberate: this is the boundary where every failure becomes an [AppError].
 */
@Suppress("TooGenericExceptionCaught")
suspend fun <T> safeApiCall(block: suspend () -> T): AppResult<T> =
    try {
        AppResult.Success(block())
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        AppResult.Failure(e.toAppError())
    }
