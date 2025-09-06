package com.technonext.assignment.service

import android.content.Context
import com.technonext.assignment.EncryptionHelper
import com.technonext.assignment.api.ApiService
import com.technonext.assignment.api.TestApiService
import com.technonext.assignment.model.ApiResponse
import com.technonext.assignment.model.AuthResponse
import com.technonext.assignment.network.NetworkConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import retrofit2.Response

class AuthService {

    private val encryptionHelper = EncryptionHelper()
    private val apiService: ApiService = NetworkConfig.getApiService()
    private val testApiService: TestApiService = NetworkConfig.getTestApiService()

    suspend fun testEncryptedAuth(
        context: Context,
        userId: String,
        sessionId: String
    ): Result<Map<String, Any>> = withContext(Dispatchers.IO) {
        try {
            val input = "${userId}_${sessionId}"
            val authKey = encryptionHelper.generateAuthKeyGcm(context, input, input)
            val response: Response<Map<String, Any>> = testApiService.testAuthKey(authKey)
            if (response.isSuccessful) {
                response.body()?.let { Result.success(it) } ?: Result.failure(Exception("Empty response body"))
            } else {
                Result.failure(Exception("API call failed: ${response.code()} - ${response.message()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun authenticateUser(
        context: Context,
        userId: String,
        sessionId: String
    ): Result<ApiResponse<AuthResponse>> = withContext(Dispatchers.IO) {
        try {
            val input = "${userId}_${sessionId}"
            val authKey = encryptionHelper.generateAuthKeyGcm(context, input, input)
            val response: Response<ApiResponse<AuthResponse>> = apiService.authenticate(authKey, userId)
            if (response.isSuccessful) {
                response.body()?.let { Result.success(it) } ?: Result.failure(Exception("Empty response body"))
            } else {
                Result.failure(Exception("Authentication failed: ${response.code()} - ${response.message()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getUserProfile(
        context: Context,
        userId: String,
        sessionId: String
    ): Result<ApiResponse<com.technonext.assignment.model.User>> = withContext(Dispatchers.IO) {
        try {
            val input = "${userId}_${sessionId}"
            val authKey = encryptionHelper.generateAuthKeyGcm(context, input, input)
            val response: Response<ApiResponse<com.technonext.assignment.model.User>> = apiService.getUserProfile(authKey)
            if (response.isSuccessful) {
                response.body()?.let { Result.success(it) } ?: Result.failure(Exception("Empty response body"))
            } else {
                Result.failure(Exception("Failed to get user profile: ${response.code()} - ${response.message()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun healthCheck(): Result<Map<String, Any>> = withContext(Dispatchers.IO) {
        try {
            val response: Response<Map<String, Any>> = testApiService.healthCheck()
            if (response.isSuccessful) {
                response.body()?.let { Result.success(it) } ?: Result.failure(Exception("Empty response body"))
            } else {
                Result.failure(Exception("Health check failed: ${response.code()} - ${response.message()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
