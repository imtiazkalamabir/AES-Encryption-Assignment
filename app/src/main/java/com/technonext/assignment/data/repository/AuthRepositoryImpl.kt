package com.technonext.assignment.data.repository

import android.content.Context
import com.technonext.assignment.EncryptionHelper
import com.technonext.assignment.api.ApiService
import com.technonext.assignment.api.TestApiService
import com.technonext.assignment.domain.repository.AuthRepository
import com.technonext.assignment.model.ApiResponse
import com.technonext.assignment.model.AuthResponse
import com.technonext.assignment.model.User
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import retrofit2.Response

class AuthRepositoryImpl(
    private val apiService: ApiService,
    private val testApiService: TestApiService,
    private val encryptionHelper: EncryptionHelper
) : AuthRepository {

    override suspend fun testEncryptedAuth(context: Context, userId: String, sessionId: String): Result<Map<String, Any>> {
        return withContext(Dispatchers.IO) {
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
    }

    override suspend fun authenticateUser(context: Context, userId: String, sessionId: String): Result<ApiResponse<AuthResponse>> {
        return withContext(Dispatchers.IO) {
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
    }

    override suspend fun getUserProfile(context: Context, userId: String, sessionId: String): Result<ApiResponse<User>> {
        return withContext(Dispatchers.IO) {
            try {
                val input = "${userId}_${sessionId}"
                val authKey = encryptionHelper.generateAuthKeyGcm(context, input, input)
                val response: Response<ApiResponse<User>> = apiService.getUserProfile(authKey)
                
                if (response.isSuccessful) {
                    response.body()?.let { Result.success(it) } ?: Result.failure(Exception("Empty response body"))
                } else {
                    Result.failure(Exception("Failed to get user profile: ${response.code()} - ${response.message()}"))
                }
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }

    override suspend fun performHealthCheck(): Result<Map<String, Any>> {
        return withContext(Dispatchers.IO) {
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

    override suspend fun generateEncryptedKey(context: Context, input: String, aad: String): Result<String> {
        return try {
            val encryptedKey = encryptionHelper.generateAuthKeyGcm(context, input, aad)
            Result.success(encryptedKey)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
