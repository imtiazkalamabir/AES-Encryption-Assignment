package com.technonext.assignment

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import org.junit.Test
import org.junit.Assert.*
import org.junit.Before
import org.robolectric.RobolectricTestRunner
import org.junit.runner.RunWith

@RunWith(RobolectricTestRunner::class)
class EncryptionHelperTest {

    private lateinit var encryptionHelper: EncryptionHelper
    private lateinit var context: Context

    @Before
    fun setUp() {
        encryptionHelper = EncryptionHelper()
        context = ApplicationProvider.getApplicationContext()
    }

    @Test
    fun testGenerateAuthKeyGcm_ReturnsBase64Payload() {
        val input = "user_session"
        val b64 = encryptionHelper.generateAuthKeyGcm(context, input, input)
        assertNotNull(b64)
        assertTrue(b64.isNotEmpty())
        // Basic Base64 pattern
        assertTrue(b64.matches(Regex("[A-Za-z0-9+/=]+")))
    }

    @Test
    fun testGenerateAuthKeyGcm_DifferentInputs_DifferentOutputs() {
        val b1 = encryptionHelper.generateAuthKeyGcm(context, "u1_s1", "u1_s1")
        val b2 = encryptionHelper.generateAuthKeyGcm(context, "u2_s2", "u2_s2")
        assertNotEquals(b1, b2)
    }
}

