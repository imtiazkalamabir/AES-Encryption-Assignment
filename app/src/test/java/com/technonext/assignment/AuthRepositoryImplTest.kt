package com.technonext.assignment

import android.app.Application
import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.technonext.assignment.api.ApiService
import com.technonext.assignment.api.TestApiService
import com.technonext.assignment.data.repository.AuthRepositoryImpl
import kotlinx.coroutines.runBlocking
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit
import kotlin.intArrayOf

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [28])
class AuthRepositoryImplTest {

    private lateinit var server: MockWebServer
    private lateinit var retrofit: Retrofit
    private lateinit var apiService: ApiService
    private lateinit var testApiService: TestApiService
    private lateinit var encryptionHelper: EncryptionHelper
    private lateinit var repository: com.technonext.assignment.domain.repository.AuthRepository
    private lateinit var appContext: Context

    @Before
    fun setUp() {
        appContext = ApplicationProvider.getApplicationContext<Application>()

        server = MockWebServer()
        server.start()

        val logging = HttpLoggingInterceptor().apply { level = HttpLoggingInterceptor.Level.BASIC }
        val okHttp = OkHttpClient.Builder()
            .addInterceptor(logging)
            .readTimeout(10, TimeUnit.SECONDS)
            .connectTimeout(10, TimeUnit.SECONDS)
            .build()

        retrofit = Retrofit.Builder()
            .baseUrl(server.url("/"))
            .client(okHttp)
            .addConverterFactory(GsonConverterFactory.create())
            .build()

        apiService = retrofit.create(ApiService::class.java)
        testApiService = retrofit.create(TestApiService::class.java)
        encryptionHelper = EncryptionHelper()
        repository = AuthRepositoryImpl(apiService, testApiService, encryptionHelper)
    }

    @After
    fun tearDown() {
        server.shutdown()
    }

    @Test
    fun `testEncryptedAuth sends AuthKey header and parses response`() = runBlocking {
        // Arrange
        val body = """
            {
              "headers": {
                "AuthKey": "SOME_BASE64_VALUE",
                "Host": "mock.server"
              },
              "url": "http://mock.server/headers"
            }
        """.trimIndent()
        server.enqueue(MockResponse().setResponseCode(200).setBody(body))

        // Act
        val result = repository.testEncryptedAuth(appContext, "test_user", "session_123")

        // Assert: success and response parsed
        assertTrue(result.isSuccess)
        val map = result.getOrNull()
        assertNotNull(map)
        assertTrue(map!!.containsKey("headers"))

        // Verify request
        val recorded = server.takeRequest(5, TimeUnit.SECONDS)
        assertNotNull("No request recorded", recorded)
        assertEquals("GET", recorded!!.method)
        assertEquals("/headers", recorded.path)

        val authKeyHeader = recorded.getHeader("AuthKey")
        assertNotNull("AuthKey header missing", authKeyHeader)
        assertTrue("AuthKey header should not be blank", authKeyHeader!!.isNotBlank())
        val base64Regex = Regex("^[A-Za-z0-9+/=]+$")
        assertTrue("AuthKey should look like Base64", base64Regex.matches(authKeyHeader))
    }
}