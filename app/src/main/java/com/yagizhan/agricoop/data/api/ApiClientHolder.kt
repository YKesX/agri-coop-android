package com.yagizhan.agricoop.data.api

import com.yagizhan.agricoop.data.prefs.SettingsStore
import com.yagizhan.agricoop.util.Logger
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import java.util.concurrent.TimeUnit

class ApiClientHolder(
    private val settingsStore: SettingsStore,
    private val scope: CoroutineScope = CoroutineScope(Dispatchers.IO)
) {
    private var currentUrl: String = ""
    private var cachedApi: AgriCoopApi? = null

    private val json = Json {
        ignoreUnknownKeys = true
        coerceInputValues = true
    }

    private val okHttpClient = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .addInterceptor(HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        })
        .addInterceptor { chain ->
            val request = chain.request()
            val host = request.url.host
            if (BlacklistManager.isBlocked(host)) {
                throw java.io.IOException("Blocked by security blacklist: $host")
            }
            chain.proceed(request)
        }
        .build()

    init {
        scope.launch {
            settingsStore.backendUrlFlow.collectLatest { url ->
                if (url != currentUrl) {
                    Logger.d("Rebuilding Retrofit instance for URL: $url")
                    currentUrl = url
                    cachedApi = if (url.isNotBlank()) {
                        try {
                            val cleanUrl = if (!url.endsWith("/")) "$url/" else url
                            val retrofit = Retrofit.Builder()
                                .baseUrl(cleanUrl)
                                .client(okHttpClient)
                                .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
                                .build()
                            retrofit.create(AgriCoopApi::class.java)
                        } catch (e: Exception) {
                            Logger.e("Failed to create Retrofit instance", e)
                            null
                        }
                    } else {
                        null
                    }
                }
            }
        }
    }

    fun api(): AgriCoopApi {
        return cachedApi ?: throw IllegalStateException("Backend URL is not configured")
    }

    fun getApiOrNull(): AgriCoopApi? = cachedApi

    fun buildTestApi(url: String): AgriCoopApi {
        val cleanUrl = if (!url.endsWith("/")) "$url/" else url
        val retrofit = Retrofit.Builder()
            .baseUrl(cleanUrl)
            .client(okHttpClient)
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build()
        return retrofit.create(AgriCoopApi::class.java)
    }
}
