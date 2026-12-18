package com.jakawiguna.tmdbmovies.core.error

import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response
import java.io.IOException

class AppErrorMappingTest {
    @Test
    fun ioException_mapsToNoConnection() {
        assertEquals(AppError.NoConnection, IOException("offline").toAppError())
    }

    @Test
    fun httpException_401_mapsToUnauthorized() {
        assertEquals(AppError.Unauthorized, HttpException(errorResponse(401)).toAppError())
    }

    @Test
    fun httpException_503_mapsToServer() {
        assertEquals(AppError.Server, HttpException(errorResponse(503)).toAppError())
    }

    private fun errorResponse(code: Int): Response<Any> = Response.error(code, "".toResponseBody())

    @Test
    fun appException_keepsItsError() {
        assertEquals(AppError.NotFound, AppException(AppError.NotFound).toAppError())
    }

    @Test
    fun otherThrowable_mapsToUnknownWithMessage() {
        assertEquals(AppError.Unknown("boom"), IllegalStateException("boom").toAppError())
    }

    @Test
    fun httpStatus_401_isUnauthorized() {
        assertEquals(AppError.Unauthorized, appErrorForHttpStatus(401))
    }

    @Test
    fun httpStatus_404_isNotFound() {
        assertEquals(AppError.NotFound, appErrorForHttpStatus(404))
    }

    @Test
    fun httpStatus_429_isRateLimited() {
        assertEquals(AppError.RateLimited, appErrorForHttpStatus(429))
    }

    @Test
    fun httpStatus_5xx_isServer() {
        assertEquals(AppError.Server, appErrorForHttpStatus(500))
        assertEquals(AppError.Server, appErrorForHttpStatus(503))
    }

    @Test
    fun httpStatus_unexpectedCode_isUnknown() {
        assertTrue(appErrorForHttpStatus(418) is AppError.Unknown)
    }
}
