package com.jakawiguna.tmdbmovies.core.network

import okhttp3.CacheControl
import okhttp3.Interceptor
import okhttp3.Response
import java.io.IOException
import java.util.concurrent.TimeUnit

/**
 * When the network is unreachable, answers from the HTTP cache even if the copy has expired.
 * With nothing cached the original [IOException] is rethrown, so error handling is unchanged.
 */
class OfflineFallbackInterceptor : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        val failure = runCatching { return chain.proceed(request) }.exceptionOrNull()
        if (failure !is IOException) throw checkNotNull(failure)

        val cacheOnly =
            request
                .newBuilder()
                .cacheControl(
                    CacheControl
                        .Builder()
                        .onlyIfCached()
                        .maxStale(MAX_STALE_DAYS, TimeUnit.DAYS)
                        .build(),
                ).build()
        val cached = chain.proceed(cacheOnly)
        if (cached.code == HTTP_UNSATISFIABLE) {
            cached.close()
            throw failure
        }
        return cached
    }

    private companion object {
        const val MAX_STALE_DAYS = 7
        const val HTTP_UNSATISFIABLE = 504
    }
}
