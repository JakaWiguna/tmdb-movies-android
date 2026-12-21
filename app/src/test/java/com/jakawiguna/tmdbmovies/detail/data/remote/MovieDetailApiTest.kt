package com.jakawiguna.tmdbmovies.detail.data.remote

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

class MovieDetailApiTest {
    private lateinit var server: MockWebServer
    private lateinit var api: MovieDetailApi

    @Before
    fun setUp() {
        server = MockWebServer()
        server.start()
        api =
            buildRetrofit(
                server.url("/3/").toString(),
                OkHttpClient(),
                buildTmdbJson(),
            ).create(MovieDetailApi::class.java)
    }

    @After
    fun tearDown() {
        server.shutdown()
    }

    @Test
    fun movieDetail_appendsVideosAndParsesTrailer() =
        runBlocking {
            server.enqueue(
                MockResponse().setBody(
                    """{"id":1,"title":"T","vote_average":7.5,"genres":[],"videos":{"results":[""" +
                        """{"key":"abc","site":"YouTube","type":"Trailer","official":true,"size":1080}]}}""",
                ),
            )

            val detail = api.movieDetail(id = 1)

            assertEquals("videos", server.takeRequest().requestUrl!!.queryParameter("append_to_response"))
            assertEquals(
                "abc",
                detail.videos
                    ?.results
                    ?.single()
                    ?.key,
            )
        }
}
