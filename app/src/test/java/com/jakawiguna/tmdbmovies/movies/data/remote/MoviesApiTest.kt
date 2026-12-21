package com.jakawiguna.tmdbmovies.movies.data.remote

import com.jakawiguna.tmdbmovies.core.network.buildRetrofit
import com.jakawiguna.tmdbmovies.core.network.buildTmdbJson
import kotlinx.coroutines.runBlocking
import okhttp3.OkHttpClient
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class MoviesApiTest {
    private lateinit var server: MockWebServer
    private lateinit var api: MoviesApi

    @Before
    fun setUp() {
        server = MockWebServer()
        server.start()
        api = buildRetrofit(server.url("/3/").toString(), OkHttpClient(), buildTmdbJson()).create(MoviesApi::class.java)
    }

    @After
    fun tearDown() {
        server.shutdown()
    }

    @Test
    fun discover_sendsGenreAndPageAndExcludesAdult() =
        runBlocking {
            server.enqueue(MockResponse().setBody("""{"page":2,"results":[],"total_pages":3}"""))

            api.discover(genreId = 28, page = 2)

            val url = server.takeRequest().requestUrl!!
            assertEquals("28", url.queryParameter("with_genres"))
            assertEquals("2", url.queryParameter("page"))
            assertEquals("false", url.queryParameter("include_adult"))
        }
}
