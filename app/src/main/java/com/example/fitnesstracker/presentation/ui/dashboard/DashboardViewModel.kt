package com.example.fitnesstracker.presentation.ui.dashboard

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.fitnesstracker.core.Resource
import com.example.fitnesstracker.domain.model.WorkoutEntry
import com.example.fitnesstracker.domain.repository.WorkoutRepository
import kotlinx.coroutines.launch

class DashboardViewModel(private val repository: WorkoutRepository) : ViewModel() {

    private val _workoutHistory = MutableLiveData<Resource<List<WorkoutEntry>>>()
    val workoutHistory: LiveData<Resource<List<WorkoutEntry>>> = _workoutHistory

    fun getHistory(userId: Int) {
        _workoutHistory.value = Resource.Loading()
        viewModelScope.launch {
            val result = repository.getWorkoutHistory(userId)
            _workoutHistory.value = result
        }
    }
}