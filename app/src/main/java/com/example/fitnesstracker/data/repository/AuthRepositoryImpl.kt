package com.example.fitnesstracker.data.repository

import com.example.fitnesstracker.core.Resource
import com.example.fitnesstracker.data.api.AuthApiService
import com.example.fitnesstracker.data.model.LoginRequest
import com.example.fitnesstracker.data.model.RegisterRequest
import com.example.fitnesstracker.domain.model.User
import com.example.fitnesstracker.domain.repository.AuthRepository

class AuthRepositoryImpl(private val api: AuthApiService) : AuthRepository {

    override suspend fun login(email: String, pass: String): Resource<User> {
        return try {
            val response = api.loginUser(LoginRequest(email, pass))
            if (response.isSuccessful && response.body()?.status == true) {
                val dto = response.body()?.data!!
                // Map DTO to Domain Entity
                val user = User(dto.id, dto.full_name, dto.email, dto.api_token)
                Resource.Success(user)
            } else {
                Resource.Error(response.body()?.message ?: "Login failed")
            }
        } catch (e: Exception) {
            Resource.Error("Network error: ${e.message}")
        }
    }

    override suspend fun register(name: String, email: String, pass: String): Resource<Boolean> {
        return try {
            val response = api.registerUser(RegisterRequest(name, email, pass))
            if (response.isSuccessful && response.body()?.status == true) {
                Resource.Success(true)
            } else {
                Resource.Error(response.body()?.message ?: "Registration failed")
            }
        } catch (e: Exception) {
            Resource.Error("Network error: ${e.message}")
        }
    }
}