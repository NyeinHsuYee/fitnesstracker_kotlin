package com.example.fitnesstracker.domain.repository

import com.example.fitnesstracker.core.Resource
import com.example.fitnesstracker.domain.model.User

interface AuthRepository {
    suspend fun login(email: String, pass: String): Resource<User>
    suspend fun register(name: String, email: String, pass: String): Resource<Boolean>
}