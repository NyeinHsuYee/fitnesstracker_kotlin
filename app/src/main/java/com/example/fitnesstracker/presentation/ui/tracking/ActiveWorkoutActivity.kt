package com.example.fitnesstracker.presentation.ui.tracking

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.lifecycle.lifecycleScope
import com.example.fitnesstracker.core.Resource
import com.example.fitnesstracker.core.SessionManager
import com.example.fitnesstracker.data.api.RetrofitClient
import com.example.fitnesstracker.data.repository.WorkoutRepositoryImpl
import com.example.fitnesstracker.data.service.TrackingService
import com.example.fitnesstracker.databinding.ActivityActiveWorkoutBinding
import kotlinx.coroutines.launch
import java.util.concurrent.TimeUnit

class ActiveWorkoutActivity : AppCompatActivity() {

    private lateinit var binding: ActivityActiveWorkoutBinding
    private var isTracking = false
    private var serviceIntent: Intent? = null
    private var curTimeInMillis = 0L
    private var totalDistance = 0.0

    private val calorieMap = mapOf(
        "Running" to 11.0,
        "Cycling" to 8.0,
        "Walking" to 4.0,
        "Weightlifting" to 6.0,
        "Yoga" to 3.0
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityActiveWorkoutBinding.inflate(layoutInflater)
        setContentView(binding.root)

        serviceIntent = Intent(this, TrackingService::class.java)
        setupSpinner()

        binding.btnToggleRun.setOnClickListener { toggleRun() }

        binding.btnFinishRun.setOnClickListener { saveWorkout() }

        subscribeToObservers()
    }

    private fun setupSpinner() {
        val types = calorieMap.keys.toList()
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, types)
        binding.spinnerWorkoutType.adapter = adapter

        binding.spinnerWorkoutType.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                val type = types[position]
                // Hide distance if not an outdoor cardio activity
                if (type == "Weightlifting" || type == "Yoga") {
                    binding.tvDistance.visibility = View.GONE
                } else {
                    binding.tvDistance.visibility = View.VISIBLE
                }
            }
            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }
    }

    private fun toggleRun() {
        if (isTracking) {
            sendCommandToService("ACTION_STOP_SERVICE")
        } else {
            // Permission Check
            if (hasLocationPermission()) {
                sendCommandToService("ACTION_START_OR_RESUME_SERVICE")
            } else {
                Toast.makeText(this, "Requesting Permissions...", Toast.LENGTH_SHORT).show()
                requestLocationPermission()
            }
        }
    }

    private fun updateTracking(isTracking: Boolean) {
        this.isTracking = isTracking
        if (!isTracking) {
            // PAUSED STATE
            binding.btnToggleRun.text = "Resume"
            binding.btnToggleRun.setBackgroundColor(getColor(android.R.color.holo_green_dark))

            // Only show finish button if we have actually started a run (time > 0)
            if (curTimeInMillis > 0L) {
                binding.btnFinishRun.visibility = View.VISIBLE
            }
        } else {
            // RUNNING STATE
            binding.btnToggleRun.text = "Stop"
            binding.btnToggleRun.setBackgroundColor(getColor(android.R.color.holo_red_dark))
            binding.btnFinishRun.visibility = View.GONE
            binding.spinnerWorkoutType.isEnabled = false
        }
    }

    private fun saveWorkout() {
        binding.btnFinishRun.isEnabled = false // Prevent double clicks
        val sessionManager = SessionManager(this)
        val userId = sessionManager.getUserId()

        val selectedType = binding.spinnerWorkoutType.selectedItem.toString()
        val durationMinutes = TimeUnit.MILLISECONDS.toMinutes(curTimeInMillis).toInt()

        val safeDuration = if (durationMinutes == 0) 1 else durationMinutes

        val calMultiplier = calorieMap[selectedType] ?: 5.0
        val caloriesBurned = (safeDuration * calMultiplier).toInt()

        val workoutIdMap = mapOf("Running" to 1, "Cycling" to 2, "Walking" to 3, "Weightlifting" to 4, "Yoga" to 5)
        val typeId = workoutIdMap[selectedType] ?: 1

        val repository = WorkoutRepositoryImpl(RetrofitClient.instance)

        lifecycleScope.launch {
            val result = repository.addWorkout(
                userId = userId,
                workoutId = typeId,
                duration = safeDuration,
                distance = if(binding.tvDistance.visibility == View.VISIBLE) totalDistance else 0.0,
                weight = null, sets = null, reps = null
            )

            if (result is Resource.Success) {
                Toast.makeText(this@ActiveWorkoutActivity, "Workout Saved!", Toast.LENGTH_SHORT).show()
                sendCommandToService("ACTION_STOP_SERVICE")
                finish()
            } else {
                binding.btnFinishRun.isEnabled = true
                Toast.makeText(this@ActiveWorkoutActivity, "Error: ${result.message}", Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun subscribeToObservers() {
        TrackingService.isTracking.observe(this) { updateTracking(it) }

        TrackingService.timeRunInMillis.observe(this) { ms ->
            curTimeInMillis = ms
            binding.tvTimer.text = getFormattedStopWatchTime(ms)
        }

        TrackingService.locationData.observe(this) { location ->
            if (isTracking && binding.tvDistance.visibility == View.VISIBLE) {
                totalDistance += 0.01
                binding.tvDistance.text = String.format("%.2f km", totalDistance)
            }
        }
    }

    private fun sendCommandToService(action: String) =
        startService(serviceIntent?.also { it.action = action })

    private fun getFormattedStopWatchTime(ms: Long): String {
        var milliseconds = ms
        val hours = TimeUnit.MILLISECONDS.toHours(milliseconds)
        milliseconds -= TimeUnit.HOURS.toMillis(hours)
        val minutes = TimeUnit.MILLISECONDS.toMinutes(milliseconds)
        milliseconds -= TimeUnit.MINUTES.toMillis(minutes)
        val seconds = TimeUnit.MILLISECONDS.toSeconds(milliseconds)
        return "${if (hours < 10) "0" else ""}$hours:" +
                "${if (minutes < 10) "0" else ""}$minutes:" +
                "${if (seconds < 10) "0" else ""}$seconds"
    }


    private fun hasLocationPermission(): Boolean {
        val locationPermission = ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED

        val notificationPermission = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ActivityCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }

        return locationPermission && notificationPermission
    }

    private fun requestLocationPermission() {
        val permissionsToRequest = mutableListOf<String>()

        permissionsToRequest.add(Manifest.permission.ACCESS_FINE_LOCATION)
        permissionsToRequest.add(Manifest.permission.ACCESS_COARSE_LOCATION)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            permissionsToRequest.add(Manifest.permission.POST_NOTIFICATIONS)
        }

        ActivityCompat.requestPermissions(this, permissionsToRequest.toTypedArray(), 0)
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            sendCommandToService("ACTION_START_OR_RESUME_SERVICE")
        } else {
            Toast.makeText(this, "Permission Denied. Cannot start workout.", Toast.LENGTH_SHORT).show()
        }
    }
}