package com.example.safewalk.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.safewalk.data.SettingsManager
import kotlinx.coroutines.launch

@Composable
fun HistorySettingsScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val settings = remember { SettingsManager(context) }
    val scope = rememberCoroutineScope()

    // read the saved number of days from DataStore
    val retentionDays by settings.retentionDays.collectAsState(initial = 7)

    // the choices the user can pick from
    val dayOptions = listOf(7, 14, 30)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Text(text = "Walk History and Settings", fontSize = 28.sp, fontWeight = FontWeight.Bold)

        Spacer(modifier = Modifier.height(16.dp))

        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(text = "Settings", fontSize = 18.sp, fontWeight = FontWeight.Bold)

                Spacer(modifier = Modifier.height(8.dp))

                Text(text = "How many days should walk data be kept?")

                Spacer(modifier = Modifier.height(8.dp))

                // the chosen number is a filled button, the others are outlined
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    for (days in dayOptions) {
                        if (days == retentionDays) {
                            Button(
                                onClick = { scope.launch { settings.saveRetentionDays(days) } },
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("$days days")
                            }
                        } else {
                            OutlinedButton(
                                onClick = { scope.launch { settings.saveRetentionDays(days) } },
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("$days days")
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "The choice is saved on the phone. The automatic deletion is added in a later sprint.",
                    fontSize = 12.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(text = "Walk history", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(8.dp))
                Text(text = "Past walks will be shown here after Sprint 3.")
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Button(onClick = onBack) {
            Text("Back to Home")
        }
    }
}