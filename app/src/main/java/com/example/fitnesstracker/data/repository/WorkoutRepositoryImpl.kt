package com.example.fitnesstracker.data.repository

import com.example.fitnesstracker.core.Resource
import com.example.fitnesstracker.data.api.AuthApiService
import com.example.fitnesstracker.data.model.AddWorkoutRequest
import com.example.fitnesstracker.domain.model.WorkoutEntry
import com.example.fitnesstracker.domain.repository.WorkoutRepository

class WorkoutRepositoryImpl(private val api: AuthApiService) : WorkoutRepository {

    override suspend fun getWorkoutHistory(userId: Int): Resource<List<WorkoutEntry>> {
        return try {
            val response = api.getHistory(mapOf("user_id" to userId))
            if (response.isSuccessful && response.body()?.status == true) {
                val dtoList = response.body()?.data ?: emptyList()
                val domainList = dtoList.map { dto ->
                    WorkoutEntry(
                        id = dto.entry_id,
                        workoutName = dto.workout_name,
                        category = dto.category,
                        durationMin = dto.duration_minutes,
                        calories = dto.calories_burned,
                        date = dto.date_time,
                        distanceKm = dto.distance_km,
                        weightKg = dto.weight_kg,
                        sets = dto.sets,
                        reps = dto.reps
                    )
                }
                Resource.Success(domainList)
            } else {
                Resource.Error(response.body()?.message ?: "Failed to load history")
            }
        } catch (e: Exception) {
            Resource.Error("Network error: ${e.message}")
        }
    }

    override suspend fun addWorkout(
        userId: Int, workoutId: Int, duration: Int,
        distance: Double?, weight: Double?, sets: Int?, reps: Int?
    ): Resource<Boolean> {
        return try {
            // Simple calorie calc for demo
            val cal = duration * 5
            val request = AddWorkoutRequest(userId, workoutId, duration, distance, weight, sets, reps, cal)

            val response = api.addWorkout(request)
            if (response.isSuccessful && response.body()?.status == true) {
                Resource.Success(true)
            } else {
                Resource.Error(response.body()?.message ?: "Failed to save")
            }
        } catch (e: Exception) {
            Resource.Error("Error: ${e.message}")
        }
    }
}