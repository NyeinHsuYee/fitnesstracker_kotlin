package com.example.fitnesstracker.presentation.ui.analytics

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.fitnesstracker.core.Resource
import com.example.fitnesstracker.domain.model.DailyStat
import com.example.fitnesstracker.domain.repository.StatsRepository
import kotlinx.coroutines.launch

class AnalyticsViewModel(private val repository: StatsRepository) : ViewModel() {

    private val _weeklyStats = MutableLiveData<Resource<List<DailyStat>>>()
    val weeklyStats: LiveData<Resource<List<DailyStat>>> = _weeklyStats

    private val _totalCalories = MutableLiveData<Int>()
    val totalCalories: LiveData<Int> = _totalCalories

    fun loadStats(userId: Int) {
        _weeklyStats.value = Resource.Loading()
        viewModelScope.launch {
            val result = repository.getWeeklyStats(userId)
            _weeklyStats.value = result

            if (result is Resource.Success) {
                val total = result.data?.sumOf { it.totalCalories.toInt() } ?: 0
                _totalCalories.value = total
            }
        }
    }
}