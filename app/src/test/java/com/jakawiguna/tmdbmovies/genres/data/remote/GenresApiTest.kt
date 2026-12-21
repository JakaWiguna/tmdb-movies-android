package com.jakawiguna.tmdbmovies.genres.data.remote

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

class GenresApiTest {
    private lateinit var server: MockWebServer
    private lateinit var api: GenresApi

    @Before
    fun setUp() {
        server = MockWebServer()
        server.start()
        api = buildRetrofit(server.url("/3/").toString(), OkHttpClient(), buildTmdbJson()).create(GenresApi::class.java)
    }

    @After
    fun tearDown() {
        server.shutdown()
    }

    @Test
    fun genres_requestPathAndParse() =
        runBlocking {
            server.enqueue(MockResponse().setBody("""{"genres":[{"id":28,"name":"Action"}]}"""))

            val genres = api.genres()

            assertEquals("/3/genre/movie/list", server.takeRequest().requestUrl!!.encodedPath)
            assertEquals("Action", genres.genres.single().name)
        }

    @Test
    fun unknownJsonKeys_areIgnored() =
        runBlocking {
            server.enqueue(MockResponse().setBody("""{"genres":[],"unexpected":{"x":1}}"""))

            assertTrue(api.genres().genres.isEmpty())
        }
}
