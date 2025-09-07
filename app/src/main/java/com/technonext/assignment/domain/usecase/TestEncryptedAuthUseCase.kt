package com.technonext.assignment.domain.usecase

import android.content.Context
import com.technonext.assignment.domain.repository.AuthRepository

class TestEncryptedAuthUseCase(
    private val authRepository: AuthRepository
) {
    suspend operator fun invoke(context: Context, userId: String, sessionId: String): Result<Map<String, Any>> {
        return if (userId.isBlank() || sessionId.isBlank()) {
            Result.failure(IllegalArgumentException("User ID and Session ID cannot be empty"))
        } else {
            authRepository.testEncryptedAuth(context, userId, sessionId)
        }
    }
}
