package com.jakawiguna.tmdbmovies.core.network

import android.content.Context
import com.jakawiguna.tmdbmovies.BuildConfig
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import kotlinx.serialization.json.Json
import okhttp3.Cache
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import java.io.File
import javax.inject.Singleton

fun buildTmdbApi(
    baseUrl: String,
    client: OkHttpClient,
    json: Json,
): TmdbApi =
    Retrofit
        .Builder()
        .baseUrl(baseUrl)
        .client(client)
        .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
        .build()
        .create(TmdbApi::class.java)

/** Logs request and response bodies. The Authorization header is always redacted. */
fun createLoggingInterceptor(log: (String) -> Unit): HttpLoggingInterceptor =
    HttpLoggingInterceptor { log(it) }.apply {
        level = HttpLoggingInterceptor.Level.BODY
        redactHeader("Authorization")
    }

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {
    private const val HTTP_CACHE_DIR = "http"
    private const val HTTP_CACHE_BYTES = 10L * 1024L * 1024L

    @Provides
    @Singleton
    fun provideJson(): Json =
        Json {
            ignoreUnknownKeys = true
            explicitNulls = false
        }

    @Provides
    @Singleton
    fun provideOkHttpClient(
        @ApplicationContext context: Context,
    ): OkHttpClient =
        OkHttpClient
            .Builder()
            .cache(Cache(File(context.cacheDir, HTTP_CACHE_DIR), HTTP_CACHE_BYTES))
            .addInterceptor(TmdbAuthInterceptor { TmdbConfig.token() })
            .addInterceptor(OfflineFallbackInterceptor())
            .apply {
                if (BuildConfig.DEBUG) {
                    addInterceptor(createLoggingInterceptor { println(it) })
                }
            }.build()

    @Provides
    @Singleton
    fun provideTmdbApi(
        json: Json,
        client: OkHttpClient,
    ): TmdbApi = buildTmdbApi(TmdbConfig.BASE_URL, client, json)
}
