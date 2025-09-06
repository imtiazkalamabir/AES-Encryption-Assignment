package com.technonext.assignment.api

import com.technonext.assignment.model.ApiResponse
import com.technonext.assignment.model.AuthResponse
import com.technonext.assignment.model.User
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.Query

interface ApiService {

    @GET("test")
    suspend fun testAuthKey(
        @Header("AuthKey") authKey: String,
        @Query("timestamp") timestamp: Long = System.currentTimeMillis()
    ): Response<ApiResponse<Any>>

    @POST("auth")
    suspend fun authenticate(
        @Header("AuthKey") authKey: String,
        @Query("user_id") userId: String
    ): Response<ApiResponse<AuthResponse>>

    @GET("profile")
    suspend fun getUserProfile(
        @Header("AuthKey") authKey: String
    ): Response<ApiResponse<User>>

    @GET("health")
    suspend fun healthCheck(): Response<ApiResponse<String>>
}
