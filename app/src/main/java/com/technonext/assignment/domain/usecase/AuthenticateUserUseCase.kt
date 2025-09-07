package com.technonext.assignment.domain.usecase

import android.content.Context
import com.technonext.assignment.domain.repository.AuthRepository
import com.technonext.assignment.model.ApiResponse
import com.technonext.assignment.model.AuthResponse

class AuthenticateUserUseCase(
    private val authRepository: AuthRepository
) {
    suspend operator fun invoke(context: Context, userId: String, sessionId: String): Result<ApiResponse<AuthResponse>> {
        return if (userId.isBlank() || sessionId.isBlank()) {
            Result.failure(IllegalArgumentException("User ID and Session ID cannot be empty"))
        } else {
            authRepository.authenticateUser(context, userId, sessionId)
        }
    }
}
