package com.jakawiguna.tmdbmovies.core.error

import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.fail
import org.junit.Test
import java.io.IOException
import kotlin.coroutines.cancellation.CancellationException

class SafeApiCallTest {
    @Test
    fun success_returnsValue() =
        runTest {
            assertEquals(AppResult.Success(5), safeApiCall { 5 })
        }

    @Test
    fun ioFailure_returnsNoConnection() =
        runTest {
            val result = safeApiCall<Int> { throw IOException("offline") }
            assertEquals(AppResult.Failure(AppError.NoConnection), result)
        }

    @Test
    fun cancellation_isRethrownNotWrapped() =
        runTest {
            try {
                safeApiCall<Int> { throw CancellationException("cancelled") }
                fail("expected CancellationException")
            } catch (expected: CancellationException) {
                assertEquals("cancelled", expected.message)
            }
        }
}
