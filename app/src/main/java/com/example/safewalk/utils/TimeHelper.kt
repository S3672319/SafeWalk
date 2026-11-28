package com.example.safewalk.utils

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// turns a time in milliseconds into a text like 25 Nov 2026, 22:10
fun formatTime(millis: Long): String {
    val format = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault())
    return format.format(Date(millis))
}

// turns the time left into a text like 12:05
fun formatCountdown(millis: Long): String {
    val totalSeconds = if (millis < 0) 0L else millis / 1000
    val minutes = totalSeconds / 60
    val seconds = totalSeconds % 60
    return String.format(Locale.getDefault(), "%02d:%02d", minutes, seconds)
}