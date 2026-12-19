package com.jakawiguna.tmdbmovies.core.network

import okhttp3.Cache
import okhttp3.HttpUrl
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import okhttp3.mockwebserver.SocketPolicy
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.IOException

class OfflineFallbackInterceptorTest {
    @get:Rule
    val folder = TemporaryFolder()

    private val server = MockWebServer()
    private lateinit var client: OkHttpClient
    private lateinit var url: HttpUrl

    @Before
    fun setUp() {
        server.start()
        url = server.url("/genres")
        client =
            OkHttpClient
                .Builder()
                .cache(Cache(folder.newFolder(), CACHE_BYTES))
                .addInterceptor(OfflineFallbackInterceptor())
                .build()
    }

    @After
    fun tearDown() {
        server.shutdown()
    }

    private fun get(): String =
        client.newCall(Request.Builder().url(url).build()).execute().use { checkNotNull(it.body).string() }

    @Test
    fun offline_serves_expiredCopyOfAnEarlierResponse() {
        server.enqueue(MockResponse().setHeader("Cache-Control", "max-age=0").setBody("first"))

        get()
        server.shutdown()

        assertEquals("first", get())
    }

    @Test
    fun offline_withNothingCached_failsWithTheOriginalIoError() {
        server.enqueue(MockResponse().setSocketPolicy(SocketPolicy.DISCONNECT_AT_START))

        assertThrows(IOException::class.java) { get() }
    }

    @Test
    fun online_prefersTheFreshResponseOverTheCache() {
        server.enqueue(MockResponse().setHeader("Cache-Control", "max-age=0").setBody("first"))
        server.enqueue(MockResponse().setHeader("Cache-Control", "max-age=0").setBody("second"))

        get()

        assertEquals("second", get())
    }

    private companion object {
        const val CACHE_BYTES = 1024L * 1024L
    }
}
