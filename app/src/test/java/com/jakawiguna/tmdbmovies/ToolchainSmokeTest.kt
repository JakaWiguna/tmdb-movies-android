package com.jakawiguna.tmdbmovies

import app.cash.turbine.test
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.Assert.assertEquals
import org.junit.Test

class ToolchainSmokeTest {
    @Test
    fun turbine_collectsFlow() =
        runTest {
            flowOf(1).test {
                assertEquals(1, awaitItem())
                awaitComplete()
            }
        }

    @Test
    fun mockk_verifiesCall() {
        val runnable = mockk<Runnable>(relaxed = true)
        runnable.run()
        verify { runnable.run() }
    }

    @Test
    fun mockWebServer_roundTrip() {
        val server = MockWebServer()
        server.enqueue(MockResponse().setBody("ok"))
        server.start()
        try {
            val request = Request.Builder().url(server.url("/")).build()
            val body = OkHttpClient().newCall(request).execute().use { it.body?.string() }
            assertEquals("ok", body)
        } finally {
            server.shutdown()
        }
    }

    @Test
    fun serialization_decodes() {
        assertEquals(Ping(1), Json.decodeFromString<Ping>("""{"a":1}"""))
    }

    @Serializable
    data class Ping(
        val a: Int,
    )
}
