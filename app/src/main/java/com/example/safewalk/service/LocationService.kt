package com.example.safewalk.service

import android.annotation.SuppressLint
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.IBinder
import android.os.Looper
import androidx.core.app.NotificationCompat
import androidx.core.app.ServiceCompat
import com.example.safewalk.MainActivity
import com.example.safewalk.utils.LocationState
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationResult
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority

// this service keeps following the location while a walk is active
class LocationService : Service() {

    private lateinit var fusedClient: FusedLocationProviderClient
    private lateinit var locationCallback: LocationCallback
    private var isTracking = false

    override fun onCreate() {
        super.onCreate()
        fusedClient = LocationServices.getFusedLocationProviderClient(this)

        // this runs every time a new location arrives
        locationCallback = object : LocationCallback() {
            override fun onLocationResult(result: LocationResult) {
                val newLocation = result.lastLocation
                if (newLocation != null) {
                    LocationState.currentLocation.value = newLocation
                }
            }
        }

        makeNotificationChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        // a foreground service must show a notification right away
        ServiceCompat.startForeground(
            this,
            NOTIFICATION_ID,
            makeNotification(),
            ServiceInfo.FOREGROUND_SERVICE_TYPE_LOCATION
        )

        // start the updates only one time
        if (!isTracking) {
            startLocationUpdates()
            isTracking = true
        }

        // if Android stops the service, it does not start again by itself
        return START_NOT_STICKY
    }

    // the permission is checked on the Home screen before the walk starts
    @SuppressLint("MissingPermission")
    private fun startLocationUpdates() {
        // balanced power gives a good position without using the battery very fast
        val request = LocationRequest.Builder(Priority.PRIORITY_BALANCED_POWER_ACCURACY, 10000L)
            .setMinUpdateIntervalMillis(5000L)
            .build()

        fusedClient.requestLocationUpdates(request, locationCallback, Looper.getMainLooper())
    }

    override fun onDestroy() {
        // stop following the location and clear the old value
        fusedClient.removeLocationUpdates(locationCallback)
        LocationState.currentLocation.value = null
        super.onDestroy()
    }

    // when the user closes the app, the tracking stops too
    override fun onTaskRemoved(rootIntent: Intent?) {
        stopSelf()
        super.onTaskRemoved(rootIntent)
    }

    override fun onBind(intent: Intent?): IBinder? {
        return null
    }

    private fun makeNotificationChannel() {
        val channel = NotificationChannel(
            CHANNEL_ID,
            "Walk tracking",
            NotificationManager.IMPORTANCE_LOW
        )
        val manager = getSystemService(NotificationManager::class.java)
        manager.createNotificationChannel(channel)
    }

    // the notification does not show the destination, so nobody can read it on the lock screen
    private fun makeNotification(): Notification {
        val openIntent = Intent(this, MainActivity::class.java)
        val pendingIntent = PendingIntent.getActivity(this, 0, openIntent, PendingIntent.FLAG_IMMUTABLE)

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("SafeWalk is following your walk")
            .setContentText("Open the app to check in when you arrive.")
            .setSmallIcon(android.R.drawable.ic_menu_mylocation)
            .setContentIntent(pendingIntent)
            .setOngoing(true)
            .setVisibility(NotificationCompat.VISIBILITY_PRIVATE)
            .build()
    }

    companion object {
        private const val CHANNEL_ID = "walk_tracking"
        private const val NOTIFICATION_ID = 1
    }
}