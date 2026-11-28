package com.example.safewalk.utils

import android.location.Location
import kotlinx.coroutines.flow.MutableStateFlow

// the service puts the newest location here and the screen reads it
// object means there is only one copy in the whole app
object LocationState {
    val currentLocation = MutableStateFlow<Location?>(null)
}