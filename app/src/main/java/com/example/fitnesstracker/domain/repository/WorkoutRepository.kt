package com.example.fitnesstracker.domain.repository

import com.example.fitnesstracker.core.Resource
import com.example.fitnesstracker.domain.model.WorkoutEntry

interface WorkoutRepository {
    suspend fun getWorkoutHistory(userId: Int): Resource<List<WorkoutEntry>>
    suspend fun addWorkout(
        userId: Int,
        workoutId: Int,
        duration: Int,
        distance: Double?,
        weight: Double?,
        sets: Int?,
        reps: Int?
    ): Resource<Boolean>
}