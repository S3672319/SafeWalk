package com.example.safewalk.data

import androidx.room.Entity
import androidx.room.PrimaryKey

// one row of the contacts table is one trusted contact
@Entity(tableName = "contacts")
data class Contact(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val phone: String,
    // true when the contact is chosen to get the alert for a walk
    val includeInWalk: Boolean = false
)