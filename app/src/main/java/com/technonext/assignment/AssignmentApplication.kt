package com.technonext.assignment

import android.app.Application
import com.technonext.assignment.di.AppContainer

class AssignmentApplication : Application() {
    
    // Manual DI container
    lateinit var appContainer: AppContainer
        private set
    
    override fun onCreate() {
        super.onCreate()
        
        // Initialize the dependency injection container
        appContainer = AppContainer()
    }
}
