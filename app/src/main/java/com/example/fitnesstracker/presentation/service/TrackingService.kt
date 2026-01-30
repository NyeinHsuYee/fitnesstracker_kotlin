package com.example.fitnesstracker.presentation.service

import android.annotation.SuppressLint
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Intent
import android.location.Location
import android.os.Build
import android.os.IBinder
import android.os.Looper
import androidx.core.app.NotificationCompat
import androidx.lifecycle.MutableLiveData
import com.google.android.gms.location.*
import com.example.fitnesstracker.R

class TrackingService : Service() {

    // Global LiveData to update UI from Service
    companion object {
        val isTracking = MutableLiveData<Boolean>()
        val totalDistance = MutableLiveData<Float>() // In meters
        val locationList = MutableLiveData<MutableList<Location>>()
    }

    private lateinit var fusedLocationProviderClient: FusedLocationProviderClient
    private var lastLocation: Location? = null

    override fun onCreate() {
        super.onCreate()
        fusedLocationProviderClient = LocationServices.getFusedLocationProviderClient(this)
        isTracking.postValue(false)
        totalDistance.postValue(0f)
        locationList.postValue(mutableListOf())
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when(intent?.action) {
            "ACTION_START" -> startForegroundService()
            "ACTION_STOP" -> stopService()
        }
        return START_NOT_STICKY
    }

    @SuppressLint("MissingPermission") // Handled in UI
    private fun startForegroundService() {
        isTracking.postValue(true)

        createNotificationChannel()
        val notification = NotificationCompat.Builder(this, "tracking_channel")
            .setContentTitle("Fitness Tracker")
            .setContentText("Tracking your run...")
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .build()

        startForeground(1, notification)

        val request = LocationRequest.Builder(Priority.PRIORITY_HIGH_ACCURACY, 5000L)
            .setMinUpdateIntervalMillis(2000L)
            .build()

        fusedLocationProviderClient.requestLocationUpdates(
            request,
            locationCallback,
            Looper.getMainLooper()
        )
    }

    private val locationCallback = object : LocationCallback() {
        override fun onLocationResult(result: LocationResult) {
            super.onLocationResult(result)
            if(isTracking.value == true) {
                result.locations.let { locations ->
                    for(location in locations) {
                        addLocation(location)
                    }
                }
            }
        }
    }

    private fun addLocation(location: Location) {
        val currentList = locationList.value ?: mutableListOf()
        currentList.add(location)
        locationList.postValue(currentList)

        if (lastLocation != null) {
            val distance = lastLocation!!.distanceTo(location) // Native Android Math
            val currentDistance = totalDistance.value ?: 0f
            totalDistance.postValue(currentDistance + distance)
        }
        lastLocation = location
    }

    private fun stopService() {
        isTracking.postValue(false)
        fusedLocationProviderClient.removeLocationUpdates(locationCallback)
        stopForeground(STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    private fun createNotificationChannel() {
        if(Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel("tracking_channel", "Tracking", NotificationManager.IMPORTANCE_LOW)
            val manager = getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(channel)
        }
    }

    override fun onBind(intent: Intent?): IBinder? = null
}