package com.jakawiguna.tmdbmovies.core.network

import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.Json
import okhttp3.OkHttpClient
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class TmdbApiTest {
    private lateinit var server: MockWebServer
    private lateinit var api: TmdbApi

    @Before
    fun setUp() {
        server = MockWebServer()
        server.start()
        api =
            buildTmdbApi(
                baseUrl = server.url("/3/").toString(),
                client = OkHttpClient(),
                json = testJson(),
            )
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
    fun discover_sendsGenreAndPageAndExcludesAdult() =
        runBlocking {
            server.enqueue(MockResponse().setBody("""{"page":2,"results":[],"total_pages":3}"""))

            api.discover(genreId = 28, page = 2)

            val url = server.takeRequest().requestUrl!!
            assertEquals("28", url.queryParameter("with_genres"))
            assertEquals("2", url.queryParameter("page"))
            assertEquals("false", url.queryParameter("include_adult"))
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

    @Test
    fun unknownJsonKeys_areIgnored() =
        runBlocking {
            server.enqueue(MockResponse().setBody("""{"genres":[],"unexpected":{"x":1}}"""))

            assertTrue(api.genres().genres.isEmpty())
        }

    private fun testJson() =
        Json {
            ignoreUnknownKeys = true
            explicitNulls = false
        }
}
