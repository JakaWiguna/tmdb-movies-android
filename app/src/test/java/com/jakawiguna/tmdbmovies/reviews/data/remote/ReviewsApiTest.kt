package com.jakawiguna.tmdbmovies.reviews.data.remote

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

class ReviewsApiTest {
    private lateinit var server: MockWebServer
    private lateinit var api: ReviewsApi

    @Before
    fun setUp() {
        server = MockWebServer()
        server.start()
        api =
            buildRetrofit(server.url("/3/").toString(), OkHttpClient(), buildTmdbJson()).create(ReviewsApi::class.java)
    }

    @After
    fun tearDown() {
        server.shutdown()
    }

    @Test
    fun reviews_parsesNullRating() =
        runBlocking {
            server.enqueue(
                MockResponse().setBody(
                    """{"page":1,"total_pages":1,"results":[{"id":"r1","author":"a","content":"c",""" +
                        """"authorDetails":{"rating":null,"avatar_path":null}}]}""",
                ),
            )

            val review = api.reviews(id = 1, page = 1).results.single()

            assertNull(review.authorDetails?.rating)
        }
}
