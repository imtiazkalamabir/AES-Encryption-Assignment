package com.technonext.assignment

import android.util.Base64
import androidx.test.core.app.ApplicationProvider
import com.technonext.assignment.service.AuthService
import com.technonext.assignment.network.NetworkConfig
import kotlinx.coroutines.runBlocking
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/**
 * Unit tests for AuthService aligned with the current API.
 */
@RunWith(RobolectricTestRunner::class)
class AuthServiceTest {

    private lateinit var server: MockWebServer
    private lateinit var authService: AuthService

    @Before
    fun setUp() {
        server = MockWebServer()
        server.enqueue(
            MockResponse()
                .setResponseCode(200)
                .setBody("{\"headers\":{\"AuthKey\":\"present\"}}")
        )
        server.start()

        NetworkConfig.setTestMockBaseUrl(server.url("/").toString())
        authService = AuthService()
    }

    @After
    fun tearDown() {
        server.shutdown()
    }

    @Test
    fun testEncryptedAuth_SendsAuthKeyHeader() = runBlocking {
        val result = authService.testEncryptedAuth(
            context = ApplicationProvider.getApplicationContext(),
            userId = "user123",
            sessionId = "sess456"
        )

        assertNotNull(result)

        val request = server.takeRequest()
        val authKey = request.getHeader("AuthKey")
        assertNotNull("AuthKey header should be present", authKey)
        assertTrue("AuthKey should be non-empty", authKey!!.isNotEmpty())

        val decoded = Base64.decode(authKey, Base64.NO_WRAP)
        assertTrue("Decoded payload too short", decoded.size >= 12 + 16)
        val iv = decoded.copyOfRange(0, 12)
        assertEquals(12, iv.size)
    }
}

