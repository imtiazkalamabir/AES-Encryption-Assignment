package com.technonext.assignment.domain.usecase

import com.technonext.assignment.domain.repository.AuthRepository

class PerformHealthCheckUseCase(
    private val authRepository: AuthRepository
) {
    suspend operator fun invoke(): Result<Map<String, Any>> {
        return authRepository.performHealthCheck()
    }
}
