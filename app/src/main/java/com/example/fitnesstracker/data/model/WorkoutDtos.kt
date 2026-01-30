package com.example.fitnesstracker.data.model

data class WorkoutHistoryDto(
    val entry_id: Int,
    val workout_name: String,
    val category: String,
    val duration_minutes: Int,
    val calories_burned: Int,
    val date_time: String,
    val distance_km: Double?,
    val weight_kg: Double?,
    val sets: Int?,
    val reps: Int?
)

data class AddWorkoutRequest(
    val user_id: Int,
    val workout_id: Int,
    val duration: Int,
    val distance: Double?,
    val weight: Double?,
    val sets: Int?,
    val reps: Int?,
    val calories: Int // Calculated client-side or server-side
)