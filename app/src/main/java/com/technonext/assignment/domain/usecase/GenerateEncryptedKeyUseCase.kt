package com.technonext.assignment.domain.usecase

import android.content.Context
import com.technonext.assignment.domain.repository.AuthRepository

class GenerateEncryptedKeyUseCase(
    private val authRepository: AuthRepository
) {
    suspend operator fun invoke(context: Context, input: String, aad: String): Result<String> {
        return if (input.isBlank()) {
            Result.failure(IllegalArgumentException("Input cannot be empty"))
        } else {
            authRepository.generateEncryptedKey(context, input, aad)
        }
    }
}
