package com.technonext.assignment.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.technonext.assignment.di.AppContainer

/**
 * ViewModelFactory for creating ViewModels with manual dependency injection
 */
class ViewModelFactory(private val appContainer: AppContainer) : ViewModelProvider.Factory {
    
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return when {
            modelClass.isAssignableFrom(MainViewModel::class.java) -> {
                MainViewModel(
                    testEncryptedAuthUseCase = appContainer.testEncryptedAuthUseCase,
                    performHealthCheckUseCase = appContainer.performHealthCheckUseCase,
                    generateEncryptedKeyUseCase = appContainer.generateEncryptedKeyUseCase,
                    authenticateUserUseCase = appContainer.authenticateUserUseCase,
                    getUserProfileUseCase = appContainer.getUserProfileUseCase
                ) as T
            }
            else -> throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }
    }
}
