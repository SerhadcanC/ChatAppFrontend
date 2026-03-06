package com.example.chatapp.models

import com.google.gson.annotations.SerializedName

data class RegisterRequest(
    val username: String,
    val password: String,
    @SerializedName("display_name") val displayName: String,
)

data class LoginRequest(
    val username: String,
    val password: String,
)

data class AuthResponse(
    val token: String,
    @SerializedName("user_id") val userId: Int,
    val username: String,
    @SerializedName("display_name") val displayName: String
)
