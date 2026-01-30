package com.example.fitnesstracker.data.model

import com.google.gson.annotations.SerializedName


data class LoginRequest(val email: String, val pass: String)
data class RegisterRequest(val name: String, val email: String, val pass: String)


data class ApiResponse<T>(
    @SerializedName("status") val status: Boolean,
    @SerializedName("message") val message: String,
    @SerializedName("data") val data: T?
)


data class UserDto(
    val id: Int,
    val full_name: String,
    val email: String,
    val api_token: String
)