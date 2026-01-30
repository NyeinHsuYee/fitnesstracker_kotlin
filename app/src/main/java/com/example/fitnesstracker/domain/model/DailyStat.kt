package com.example.fitnesstracker.domain.model

data class DailyStat(
    val date: String,
    val totalCalories: Float,
    val totalDuration: Int
)