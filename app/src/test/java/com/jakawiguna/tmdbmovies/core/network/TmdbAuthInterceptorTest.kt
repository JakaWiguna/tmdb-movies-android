package com.jakawiguna.tmdbmovies.core.network

import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.Assert.assertEquals
import org.junit.Test

class TmdbAuthInterceptorTest {
    @Test
    fun addsBearerHeader() {
        val server = MockWebServer()
        server.enqueue(MockResponse().setBody("ok"))
        server.start()
        try {
            val client =
                OkHttpClient
                    .Builder()
                    .addInterceptor(TmdbAuthInterceptor { "abc" })
                    .build()

            client.newCall(Request.Builder().url(server.url("/")).build()).execute().close()

            assertEquals("Bearer abc", server.takeRequest().getHeader("Authorization"))
        } finally {
            server.shutdown()
        }
    }

    @Test
    fun loggingInterceptor_redactsAuthorization() {
        val server = MockWebServer()
        server.enqueue(MockResponse().setBody("ok"))
        server.start()
        val logged = mutableListOf<String>()
        try {
            val client =
                OkHttpClient
                    .Builder()
                    .addInterceptor(TmdbAuthInterceptor { "secret-token-value" })
                    .addInterceptor(createLoggingInterceptor { logged += it })
                    .build()

            client.newCall(Request.Builder().url(server.url("/")).build()).execute().close()

            assertEquals(false, logged.any { it.contains("secret-token-value") })
        } finally {
            server.shutdown()
        }
    }
}
