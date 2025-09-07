package com.technonext.assignment.presentation

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.technonext.assignment.domain.usecase.GenerateEncryptedKeyUseCase
import com.technonext.assignment.domain.usecase.PerformHealthCheckUseCase
import com.technonext.assignment.domain.usecase.TestEncryptedAuthUseCase
import com.technonext.assignment.domain.usecase.AuthenticateUserUseCase
import com.technonext.assignment.domain.usecase.GetUserProfileUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class MainViewModel(
    private val testEncryptedAuthUseCase: TestEncryptedAuthUseCase,
    private val performHealthCheckUseCase: PerformHealthCheckUseCase,
    private val generateEncryptedKeyUseCase: GenerateEncryptedKeyUseCase,
    private val authenticateUserUseCase: AuthenticateUserUseCase,
    private val getUserProfileUseCase: GetUserProfileUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(MainUiState())
    val uiState: StateFlow<MainUiState> = _uiState.asStateFlow()

    fun testNDKEncryption(context: Context, userId: String, sessionId: String) {
        if (userId.isBlank() || sessionId.isBlank()) {
            updateUiState(
                isLoading = false,
                result = "Please enter both User ID and Session ID",
                isError = true
            )
            return
        }

        viewModelScope.launch {
            updateUiState(isLoading = true)
            
            try {
                val input = "${userId}_${sessionId}"
                val aad = input
                
                generateEncryptedKeyUseCase(context, input, aad).fold(
                    onSuccess = { gcmPayload ->
                        val result = """
                            === AES-GCM Encryption Test ===
                            Input: $input
                            AAD: $aad
                            AuthKey (Base64 iv||ciphertext||tag):
                            $gcmPayload
                        """.trimIndent()
                        
                        updateUiState(
                            isLoading = false,
                            result = result,
                            isError = false,
                            message = "AES-GCM encryption test completed!"
                        )
                    },
                    onFailure = { error ->
                        val errorResult = """
                            === AES-GCM Encryption Test Failed ===
                            Error: ${error.message}
                        """.trimIndent()
                        
                        updateUiState(
                            isLoading = false,
                            result = errorResult,
                            isError = true,
                            message = "Encryption test failed: ${error.message}"
                        )
                    }
                )
            } catch (e: Exception) {
                updateUiState(
                    isLoading = false,
                    result = "Exception: ${e.message}",
                    isError = true,
                    message = "Encryption test exception: ${e.message}"
                )
            }
        }
    }

    fun testApiCall(context: Context, userId: String, sessionId: String) {
        if (userId.isBlank() || sessionId.isBlank()) {
            updateUiState(
                isLoading = false,
                result = "Please enter both User ID and Session ID",
                isError = true,
                message = "Please enter both User ID and Session ID"
            )
            return
        }

        viewModelScope.launch {
            updateUiState(isLoading = true)
            
            testEncryptedAuthUseCase(context, userId, sessionId).fold(
                onSuccess = { response ->
                    val resultText = """
                        === API Call Test Results ===
                        Status: SUCCESS
                        Response: $response
                    """.trimIndent()
                    
                    updateUiState(
                        isLoading = false,
                        result = resultText,
                        isError = false,
                        message = "API call successful!"
                    )
                },
                onFailure = { error ->
                    val errorResult = """
                        === API Call Test Failed ===
                        Error: ${error.message}
                    """.trimIndent()
                    
                    updateUiState(
                        isLoading = false,
                        result = errorResult,
                        isError = true,
                        message = "API call failed: ${error.message}"
                    )
                }
            )
        }
    }

    fun performHealthCheck() {
        viewModelScope.launch {
            updateUiState(isLoading = true)
            
            performHealthCheckUseCase().fold(
                onSuccess = { response ->
                    val resultText = """
                        === Health Check Results ===
                        Status: SUCCESS
                        Response: $response
                    """.trimIndent()
                    
                    updateUiState(
                        isLoading = false,
                        result = resultText,
                        isError = false,
                        message = "Health check successful!"
                    )
                },
                onFailure = { error ->
                    val errorResult = """
                        === Health Check Failed ===
                        Error: ${error.message}
                    """.trimIndent()
                    
                    updateUiState(
                        isLoading = false,
                        result = errorResult,
                        isError = true,
                        message = "Health check failed: ${error.message}"
                    )
                }
            )
        }
    }

    fun authenticateUser(context: Context, userId: String, sessionId: String) {
        viewModelScope.launch {
            updateUiState(isLoading = true)
            
            authenticateUserUseCase(context, userId, sessionId).fold(
                onSuccess = { response ->
                    val resultText = """
                        === User Authentication Results ===
                        Status: SUCCESS
                        Response: $response
                    """.trimIndent()
                    
                    updateUiState(
                        isLoading = false,
                        result = resultText,
                        isError = false,
                        message = "Authentication successful!"
                    )
                },
                onFailure = { error ->
                    val errorResult = """
                        === Authentication Failed ===
                        Error: ${error.message}
                    """.trimIndent()
                    
                    updateUiState(
                        isLoading = false,
                        result = errorResult,
                        isError = true,
                        message = "Authentication failed: ${error.message}"
                    )
                }
            )
        }
    }

    fun getUserProfile(context: Context, userId: String, sessionId: String) {
        viewModelScope.launch {
            updateUiState(isLoading = true)
            
            getUserProfileUseCase(context, userId, sessionId).fold(
                onSuccess = { response ->
                    val resultText = """
                        === User Profile Results ===
                        Status: SUCCESS
                        Response: $response
                    """.trimIndent()
                    
                    updateUiState(
                        isLoading = false,
                        result = resultText,
                        isError = false,
                        message = "User profile loaded successfully!"
                    )
                },
                onFailure = { error ->
                    val errorResult = """
                        === Get User Profile Failed ===
                        Error: ${error.message}
                    """.trimIndent()
                    
                    updateUiState(
                        isLoading = false,
                        result = errorResult,
                        isError = true,
                        message = "Failed to load user profile: ${error.message}"
                    )
                }
            )
        }
    }

    private fun updateUiState(
        isLoading: Boolean = _uiState.value.isLoading,
        result: String = _uiState.value.result,
        isError: Boolean = _uiState.value.isError,
        message: String = _uiState.value.message
    ) {
        _uiState.value = MainUiState(
            isLoading = isLoading,
            result = result,
            isError = isError,
            message = message
        )
    }
}

data class MainUiState(
    val isLoading: Boolean = false,
    val result: String = "Ready to test...",
    val isError: Boolean = false,
    val message: String = ""
)
