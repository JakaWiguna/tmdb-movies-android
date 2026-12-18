package com.jakawiguna.tmdbmovies.core.network

import okhttp3.Interceptor
import okhttp3.Response

/** Adds the TMDB read access token as a Bearer header on every request. */
class TmdbAuthInterceptor(
    private val token: () -> String,
) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val request =
            chain
                .request()
                .newBuilder()
                .header("Authorization", "Bearer ${token()}")
                .build()
        return chain.proceed(request)
    }
}
