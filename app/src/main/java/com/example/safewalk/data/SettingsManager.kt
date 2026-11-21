package com.example.safewalk.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

// this line makes the DataStore file on the phone
val Context.dataStore by preferencesDataStore(name = "safewalk_settings")

class SettingsManager(private val context: Context) {

    private val retentionKey = intPreferencesKey("retention_days")

    // reads the saved number of days, the default is 7 days
    val retentionDays: Flow<Int> = context.dataStore.data.map { prefs ->
        prefs[retentionKey] ?: 7
    }

    suspend fun saveRetentionDays(days: Int) {
        context.dataStore.edit { prefs ->
            prefs[retentionKey] = days
        }
    }
}