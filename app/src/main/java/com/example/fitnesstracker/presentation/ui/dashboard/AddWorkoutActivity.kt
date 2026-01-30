package com.example.fitnesstracker.presentation.ui.dashboard

import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.fitnesstracker.core.Resource
import com.example.fitnesstracker.data.api.RetrofitClient
import com.example.fitnesstracker.data.repository.WorkoutRepositoryImpl
import com.example.fitnesstracker.databinding.ActivityAddWorkoutBinding
import kotlinx.coroutines.launch

class AddWorkoutActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAddWorkoutBinding
    private val workoutMap = mapOf("Running" to 1, "Cycling" to 2, "Swimming" to 3, "Push Ups" to 4)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddWorkoutBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupSpinner()

        val userId = intent.getIntExtra("USER_ID", 1)
        val repo = WorkoutRepositoryImpl(RetrofitClient.instance)

        binding.btnSave.setOnClickListener {
            val workoutName = binding.spinnerWorkout.selectedItem.toString()
            val workoutId = workoutMap[workoutName] ?: 1
            val duration = binding.etDuration.text.toString().toIntOrNull()

            if (duration == null) {
                Toast.makeText(this, "Please enter valid duration", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            lifecycleScope.launch {
                val result = repo.addWorkout(userId, workoutId, duration, null, null, null, null)
                if (result is Resource.Success) {
                    Toast.makeText(this@AddWorkoutActivity, "Saved!", Toast.LENGTH_SHORT).show()
                    finish()
                } else {
                    Toast.makeText(this@AddWorkoutActivity, "Error: ${result.message}", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun setupSpinner() {
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, workoutMap.keys.toList())
        binding.spinnerWorkout.adapter = adapter
    }
}