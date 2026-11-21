package com.example.safewalk.utils

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import androidx.core.content.ContextCompat

// only checks the permission, asking for it comes in Sprint 3
fun hasLocationPermission(context: Context): Boolean {
    val result = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION)
    return result == PackageManager.PERMISSION_GRANTED
}