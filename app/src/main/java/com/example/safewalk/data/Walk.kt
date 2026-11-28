package com.example.safewalk.data

import androidx.room.Entity
import androidx.room.PrimaryKey

// one row of the walks table is one finished walk
// only the destination, the times and the result are saved
// the full route is not saved on purpose
@Entity(tableName = "walks")
data class Walk(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val destination: String,
    val startTime: Long,
    val endTime: Long,
    val result: String
)