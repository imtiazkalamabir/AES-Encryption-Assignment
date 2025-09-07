package com.technonext.assignment.domain.repository

import android.content.Context
import com.technonext.assignment.model.ApiResponse
import com.technonext.assignment.model.AuthResponse
import com.technonext.assignment.model.User

interface AuthRepository {
    suspend fun testEncryptedAuth(context: Context, userId: String, sessionId: String): Result<Map<String, Any>>
    suspend fun authenticateUser(context: Context, userId: String, sessionId: String): Result<ApiResponse<AuthResponse>>
    suspend fun getUserProfile(context: Context, userId: String, sessionId: String): Result<ApiResponse<User>>
    suspend fun performHealthCheck(): Result<Map<String, Any>>
    suspend fun generateEncryptedKey(context: Context, input: String, aad: String): Result<String>
}
