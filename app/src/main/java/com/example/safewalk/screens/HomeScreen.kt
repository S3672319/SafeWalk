package com.example.safewalk.screens

import android.Manifest
import android.content.res.Configuration
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.safewalk.data.AppDatabase
import com.example.safewalk.data.Walk
import com.example.safewalk.utils.formatTime
import com.example.safewalk.utils.hasLocationPermission

@Composable
fun HomeScreen(
    onStartWalk: (String, Int, List<Int>) -> Unit,
    onOpenContacts: () -> Unit,
    onOpenSettings: () -> Unit
) {
    val context = LocalContext.current

    // true when the phone is turned sideways
    val isLandscape = LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE

    // get the contacts and the recent walks from the database
    val database = remember { AppDatabase.getDatabase(context) }
    val contactsFlow = remember { database.contactDao().getAllContacts() }
    val contacts by contactsFlow.collectAsState(initial = emptyList())
    val recentFlow = remember { database.walkDao().getRecentWalks() }
    val recentWalks by recentFlow.collectAsState(initial = emptyList())

    val chosenContacts = contacts.filter { it.includeInWalk }

    // rememberSaveable keeps the values when the phone is rotated
    var destination by rememberSaveable { mutableStateOf("") }
    var etaMinutes by rememberSaveable { mutableStateOf(30) }
    var errorMessage by rememberSaveable { mutableStateOf("") }
    var showPermissionDialog by rememberSaveable { mutableStateOf(false) }
    var permissionMessage by rememberSaveable { mutableStateOf("") }

    // the permissions that will be asked
    // notifications only need to be asked on Android 13 and newer
    val permissionsToAsk = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        arrayOf(
            Manifest.permission.ACCESS_FINE_LOCATION,
            Manifest.permission.ACCESS_COARSE_LOCATION,
            Manifest.permission.POST_NOTIFICATIONS
        )
    } else {
        arrayOf(
            Manifest.permission.ACCESS_FINE_LOCATION,
            Manifest.permission.ACCESS_COARSE_LOCATION
        )
    }

    // this opens the Active Walk screen
    // only the ids of the chosen contacts are sent, not the names or numbers
    fun openActiveWalk() {
        val chosenIds = chosenContacts.map { it.id }
        onStartWalk(destination.trim(), etaMinutes, chosenIds)
    }

    // this shows the Android permission question and waits for the answer
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { results ->
        val fineGiven = results[Manifest.permission.ACCESS_FINE_LOCATION] == true
        val coarseGiven = results[Manifest.permission.ACCESS_COARSE_LOCATION] == true

        if (fineGiven || coarseGiven) {
            permissionMessage = ""
            openActiveWalk()
        } else {
            permissionMessage = "Location permission is needed to follow the walk. Please allow it and try again."
        }
    }

    // this runs when the user presses Start Walk
    fun checkAndStart() {
        val cleanDestination = destination.trim()

        if (cleanDestination.length < 3) {
            errorMessage = "Please type a destination with at least 3 letters."
        } else if (cleanDestination.length > 100) {
            errorMessage = "That destination is too long. Please use 100 letters or less."
        } else {
            errorMessage = ""
            if (hasLocationPermission(context)) {
                openActiveWalk()
            } else {
                // first explain, then ask
                showPermissionDialog = true
            }
        }
    }

    // the explanation that is shown before Android asks for the permission
    if (showPermissionDialog) {
        AlertDialog(
            onDismissRequest = { showPermissionDialog = false },
            title = { Text("Why SafeWalk needs your location") },
            text = {
                Text(
                    "SafeWalk needs your location to show the map and to follow your walk. " +
                            "The location is used only while a walk is active and at no other time. " +
                            "You can say no and still use the other parts of the app."
                )
            },
            confirmButton = {
                Button(onClick = {
                    showPermissionDialog = false
                    permissionLauncher.launch(permissionsToAsk)
                }) {
                    Text("Continue")
                }
            },
            dismissButton = {
                TextButton(onClick = { showPermissionDialog = false }) {
                    Text("Not now")
                }
            }
        )
    }

    val contactText = if (chosenContacts.isEmpty()) {
        "No contacts are chosen for the walk yet. Open Contacts to choose who gets the alert."
    } else if (chosenContacts.size == 1) {
        "1 contact is chosen for this walk."
    } else {
        "${chosenContacts.size} contacts are chosen for this walk."
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Text(text = "SafeWalk", fontSize = 30.sp, fontWeight = FontWeight.Bold)
        Text(text = "Where are you walking to tonight?")

        Spacer(modifier = Modifier.height(16.dp))

        // in landscape the form and recent walks sit side by side
        if (isLandscape) {
            Row(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.weight(1f)) {
                    WalkForm(
                        destination = destination,
                        onDestinationChange = { destination = it },
                        etaMinutes = etaMinutes,
                        onEtaChange = { etaMinutes = it },
                        errorMessage = errorMessage,
                        onStartClick = { checkAndStart() }
                    )
                }
                Spacer(modifier = Modifier.width(16.dp))
                Column(modifier = Modifier.weight(1f)) {
                    RecentWalksCard(walks = recentWalks)
                }
            }
        } else {
            WalkForm(
                destination = destination,
                onDestinationChange = { destination = it },
                etaMinutes = etaMinutes,
                onEtaChange = { etaMinutes = it },
                errorMessage = errorMessage,
                onStartClick = { checkAndStart() }
            )
            Spacer(modifier = Modifier.height(16.dp))
            RecentWalksCard(walks = recentWalks)
        }

        // shows when the permission was refused
        if (permissionMessage.isNotEmpty()) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = permissionMessage,
                color = MaterialTheme.colorScheme.error,
                fontSize = 13.sp
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        Text(text = contactText, fontSize = 13.sp)

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedButton(onClick = onOpenContacts, modifier = Modifier.weight(1f)) {
                Text("Contacts")
            }
            OutlinedButton(onClick = onOpenSettings, modifier = Modifier.weight(1f)) {
                Text("History and Settings")
            }
        }
    }
}

@Composable
fun WalkForm(
    destination: String,
    onDestinationChange: (String) -> Unit,
    etaMinutes: Int,
    onEtaChange: (Int) -> Unit,
    errorMessage: String,
    onStartClick: () -> Unit
) {
    // the time choices the user can pick from
    val etaOptions = listOf(15, 30, 45, 60)

    Column {
        OutlinedTextField(
            value = destination,
            onValueChange = onDestinationChange,
            label = { Text("Destination") },
            singleLine = true,
            isError = errorMessage.isNotEmpty(),
            supportingText = {
                if (errorMessage.isNotEmpty()) {
                    Text(errorMessage)
                }
            },
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(12.dp))

        Text(text = "How long will your walk take?")

        Spacer(modifier = Modifier.height(8.dp))

        // the chosen time is a filled button, the others are only outlined
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            for (minutes in etaOptions) {
                if (minutes == etaMinutes) {
                    Button(
                        onClick = { onEtaChange(minutes) },
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(0.dp)
                    ) {
                        Text("$minutes min")
                    }
                } else {
                    OutlinedButton(
                        onClick = { onEtaChange(minutes) },
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(0.dp)
                    ) {
                        Text("$minutes min")
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        Button(
            onClick = onStartClick,
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp)
        ) {
            Text(text = "Start Walk", fontSize = 20.sp)
        }
    }
}

// shows the last 3 walks, or a message when there are none
@Composable
fun RecentWalksCard(walks: List<Walk>) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(text = "Recent walks", fontSize = 18.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(8.dp))

            if (walks.isEmpty()) {
                Text(text = "No walks yet.")
            } else {
                for (walk in walks) {
                    Text(text = walk.destination, fontWeight = FontWeight.Bold)
                    Text(text = formatTime(walk.startTime) + ", " + walk.result, fontSize = 13.sp)
                    Spacer(modifier = Modifier.height(8.dp))
                }
            }
        }
    }
}