package com.example.fitnesstracker.data.repository

import com.example.fitnesstracker.core.Resource
import com.example.fitnesstracker.data.api.AuthApiService
import com.example.fitnesstracker.domain.model.DailyStat
import com.example.fitnesstracker.domain.repository.StatsRepository

class StatsRepositoryImpl(private val api: AuthApiService) : StatsRepository {

    override suspend fun getWeeklyStats(userId: Int): Resource<List<DailyStat>> {
        return try {
            Resource.Success(emptyList())
        } catch (e: Exception) {
            Resource.Error("Network error: ${e.message}")
        }
    }
}