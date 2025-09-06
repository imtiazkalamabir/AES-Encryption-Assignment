package com.technonext.assignment

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.technonext.assignment.databinding.ActivityMainBinding
import com.technonext.assignment.service.AuthService
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var authService: AuthService

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        authService = AuthService()
        setupClickListeners()
    }

    private fun setupClickListeners() {
        binding.testEncryptionBtn.setOnClickListener { testNDKEncryption() }
        binding.testApiBtn.setOnClickListener { testApiCall() }
        binding.healthCheckBtn.setOnClickListener { performHealthCheck() }
    }

    private fun testNDKEncryption() {
        val userId = binding.userIdInput.text.toString().trim()
        val sessionId = binding.sessionIdInput.text.toString().trim()
        if (userId.isEmpty() || sessionId.isEmpty()) {
            showToast("Please enter both User ID and Session ID")
            return
        }
        showProgress(true)
        try {
            val helper = EncryptionHelper()
            val input = "${userId}_${sessionId}"
            val aad = input
            val gcmPayload = helper.generateAuthKeyGcm(this, input, aad)
            val result = """
                === AES-GCM Encryption Test ===
                Input: $input
                AAD: $aad
                AuthKey (Base64 iv||ciphertext||tag):
                $gcmPayload
            """.trimIndent()
            displayResult(result)
            showToast("AES-GCM encryption test completed!")
        } catch (e: Exception) {
            val errorResult = """
                === AES-GCM Encryption Test Failed ===
                Error: ${e.message}
            """.trimIndent()
            displayResult(errorResult)
            showToast("Encryption test failed: ${e.message}")
        } finally {
            showProgress(false)
        }
    }

    private fun testApiCall() {
        val userId = binding.userIdInput.text.toString().trim()
        val sessionId = binding.sessionIdInput.text.toString().trim()
        if (userId.isEmpty() || sessionId.isEmpty()) {
            showToast("Please enter both User ID and Session ID")
            return
        }
        showProgress(true)
        lifecycleScope.launch {
            try {
                val result = authService.testEncryptedAuth(this@MainActivity, userId, sessionId)
                result.fold(
                    onSuccess = { response ->
                        val resultText = """
                            === API Call Test Results ===
                            Status: SUCCESS
                            Response: $response
                        """.trimIndent()
                        displayResult(resultText)
                        showToast("API call successful!")
                    },
                    onFailure = { error ->
                        val errorResult = """
                            === API Call Test Failed ===
                            Error: ${error.message}
                        """.trimIndent()
                        displayResult(errorResult)
                        showToast("API call failed: ${error.message}")
                    }
                )
            } catch (e: Exception) {
                val errorResult = """
                    === API Call Test Exception ===
                    Exception: ${e.message}
                """.trimIndent()
                displayResult(errorResult)
                showToast("API call exception: ${e.message}")
            } finally {
                showProgress(false)
            }
        }
    }

    private fun performHealthCheck() {
        showProgress(true)
        lifecycleScope.launch {
            try {
                val result = authService.healthCheck()
                result.fold(
                    onSuccess = { response ->
                        val resultText = """
                            === Health Check Results ===
                            Status: SUCCESS
                            Response: $response
                        """.trimIndent()
                        displayResult(resultText)
                        showToast("Health check successful!")
                    },
                    onFailure = { error ->
                        val errorResult = """
                            === Health Check Failed ===
                            Error: ${error.message}
                        """.trimIndent()
                        displayResult(errorResult)
                        showToast("Health check failed: ${error.message}")
                    }
                )
            } catch (e: Exception) {
                val errorResult = """
                    === Health Check Exception ===
                    Exception: ${e.message}
                """.trimIndent()
                displayResult(errorResult)
                showToast("Health check exception: ${e.message}")
            } finally {
                showProgress(false)
            }
        }
    }

    private fun displayResult(result: String) {
        binding.resultText.text = result
        binding.resultScrollView.post { binding.resultScrollView.fullScroll(View.FOCUS_UP) }
    }

    private fun showProgress(show: Boolean) {
        binding.progressBar.visibility = if (show) View.VISIBLE else View.GONE
        binding.testEncryptionBtn.isEnabled = !show
        binding.testApiBtn.isEnabled = !show
        binding.healthCheckBtn.isEnabled = !show
    }

    private fun showToast(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }
}
