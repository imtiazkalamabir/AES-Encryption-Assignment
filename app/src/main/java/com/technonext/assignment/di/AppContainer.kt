package com.technonext.assignment.di

import com.technonext.assignment.EncryptionHelper
import com.technonext.assignment.api.ApiService
import com.technonext.assignment.api.TestApiService
import com.technonext.assignment.data.repository.AuthRepositoryImpl
import com.technonext.assignment.domain.repository.AuthRepository
import com.technonext.assignment.domain.usecase.*
import com.technonext.assignment.network.NetworkConfig

/**
 * Manual Dependency Injection Container for MVVM Clean Architecture
 */
class AppContainer {
    
    // Network layer
    private val apiService: ApiService by lazy {
        NetworkConfig.getApiService()
    }
    
    private val testApiService: TestApiService by lazy {
        NetworkConfig.getTestApiService()
    }
    
    // Data layer
    private val encryptionHelper: EncryptionHelper by lazy {
        EncryptionHelper()
    }
    
    private val authRepository: AuthRepository by lazy {
        AuthRepositoryImpl(
            apiService = apiService,
            testApiService = testApiService,
            encryptionHelper = encryptionHelper
        )
    }
    
    // Domain layer - Use Cases
    val testEncryptedAuthUseCase: TestEncryptedAuthUseCase by lazy {
        TestEncryptedAuthUseCase(authRepository)
    }
    
    val performHealthCheckUseCase: PerformHealthCheckUseCase by lazy {
        PerformHealthCheckUseCase(authRepository)
    }
    
    val generateEncryptedKeyUseCase: GenerateEncryptedKeyUseCase by lazy {
        GenerateEncryptedKeyUseCase(authRepository)
    }
    
    val authenticateUserUseCase: AuthenticateUserUseCase by lazy {
        AuthenticateUserUseCase(authRepository)
    }
    
    val getUserProfileUseCase: GetUserProfileUseCase by lazy {
        GetUserProfileUseCase(authRepository)
    }
}
