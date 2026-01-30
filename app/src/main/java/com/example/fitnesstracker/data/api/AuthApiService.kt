package com.example.fitnesstracker.data.api

import com.example.fitnesstracker.data.model.*
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

interface AuthApiService {
    // Auth
    @POST("login.php")
    suspend fun loginUser(@Body request: LoginRequest): Response<ApiResponse<UserDto>>

    @POST("register.php")
    suspend fun registerUser(@Body request: RegisterRequest): Response<ApiResponse<Any>>

    // Workouts
    @POST("addWorkout.php")
    suspend fun addWorkout(@Body request: AddWorkoutRequest): Response<ApiResponse<Any>>

    @POST("get_history.php")
    suspend fun getHistory(@Body body: Map<String, Int>): Response<ApiResponse<List<WorkoutHistoryDto>>>
}