package com.example.fitnesstracker.domain.model

data class WorkoutEntry(
    val id: Int,
    val workoutName: String, // e.g., "Running"
    val category: String,    // e.g., "Cardio"
    val durationMin: Int,
    val calories: Int,
    val date: String,

    val distanceKm: Double? = null,
    val weightKg: Double? = null,
    val sets: Int? = null,
    val reps: Int? = null
)