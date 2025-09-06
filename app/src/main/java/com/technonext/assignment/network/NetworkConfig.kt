package com.technonext.assignment.network

import com.google.gson.Gson
import com.google.gson.GsonBuilder
import com.technonext.assignment.api.ApiService
import com.technonext.assignment.api.TestApiService
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

/**
 * Network configuration and Retrofit setup
 */
object NetworkConfig {

    private const val DEFAULT_BASE_URL = "https://jsonplaceholder.typicode.com/"
    private const val DEFAULT_TEST_BASE_URL = "https://httpbin.org/"

    @Volatile private var overrideBaseUrl: String? = null
    @Volatile private var overrideTestBaseUrl: String? = null

    private var retrofit: Retrofit? = null
    private var apiService: ApiService? = null
    private var testRetrofit: Retrofit? = null
    private var testApiService: TestApiService? = null

    fun setTestBaseUrl(baseUrl: String) {
        overrideBaseUrl = if (baseUrl.endsWith('/')) baseUrl else "$baseUrl/"
        retrofit = null
        apiService = null
    }

    fun setTestMockBaseUrl(baseUrl: String) {
        overrideTestBaseUrl = if (baseUrl.endsWith('/')) baseUrl else "$baseUrl/"
        testRetrofit = null
        testApiService = null
    }

    fun getRetrofit(): Retrofit {
        if (retrofit == null) {
            retrofit = createRetrofit(overrideBaseUrl ?: DEFAULT_BASE_URL)
        }
        return retrofit!!
    }

    fun getApiService(): ApiService {
        if (apiService == null) {
            apiService = getRetrofit().create(ApiService::class.java)
        }
        return apiService!!
    }

    private fun createRetrofit(baseUrl: String): Retrofit {
        val gson: Gson = GsonBuilder()
            .setLenient()
            .create()

        val loggingInterceptor = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }

        val okHttpClient = OkHttpClient.Builder()
            .addInterceptor(loggingInterceptor)
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .build()

        return Retrofit.Builder()
            .baseUrl(baseUrl)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create(gson))
            .build()
    }

    fun createApiService(baseUrl: String): ApiService {
        return createRetrofit(baseUrl).create(ApiService::class.java)
    }

    fun getTestApiService(): TestApiService {
        if (testApiService == null) {
            val base = overrideTestBaseUrl ?: DEFAULT_TEST_BASE_URL
            testApiService = createRetrofit(base).create(TestApiService::class.java)
        }
        return testApiService!!
    }
}
