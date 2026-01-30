package com.example.fitnesstracker.data.repository

import com.example.fitnesstracker.core.Resource
import com.example.fitnesstracker.domain.model.DailyStat

interface StatsRepository {
    suspend fun getWeeklyStats(userId: Int): Resource<List<DailyStat>>
}