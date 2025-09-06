package com.technonext.assignment.model

import com.google.gson.annotations.SerializedName

// Generic API response wrapper

data class ApiResponse<T>(
    @SerializedName("success")
    val success: Boolean = true,
    @SerializedName("message")
    val message: String = "",
    @SerializedName("data")
    val data: T? = null,
    @SerializedName("timestamp")
    val timestamp: Long = System.currentTimeMillis()
)

// User data model

data class User(
    @SerializedName("id")
    val id: String,
    @SerializedName("name")
    val name: String,
    @SerializedName("email")
    val email: String,
    @SerializedName("created_at")
    val createdAt: String
)

// Authentication response

data class AuthResponse(
    @SerializedName("token")
    val token: String,
    @SerializedName("user")
    val user: User,
    @SerializedName("expires_at")
    val expiresAt: Long
)

// Test API response

data class TestResponse(
    @SerializedName("status")
    val status: String = "ok",
    @SerializedName("received_auth_key")
    val receivedAuthKey: String = "",
    @SerializedName("server_time")
    val serverTime: Long = System.currentTimeMillis()
)
