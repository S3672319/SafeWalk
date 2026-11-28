package com.example.safewalk.screens

import android.content.Intent
import android.content.res.Configuration
import android.location.Location
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.safewalk.data.AppDatabase
import com.example.safewalk.data.Walk
import com.example.safewalk.service.LocationService
import com.example.safewalk.utils.LocationState
import com.example.safewalk.utils.formatCountdown
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.Marker
import com.google.maps.android.compose.rememberCameraPositionState
import com.google.maps.android.compose.rememberMarkerState
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

// onBack takes the user back to the Home screen after the walk is finished
@Composable
fun ActiveWalkScreen(
    destination: String,
    etaMinutes: Int,
    contactIds: String,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val configuration = LocalConfiguration.current

    // a wide screen is a phone in landscape mode or a tablet
    val isWide = configuration.orientation == Configuration.ORIENTATION_LANDSCAPE ||
            configuration.screenWidthDp >= 600

    // get the database and the contacts
    val database = remember { AppDatabase.getDatabase(context) }
    val contactsFlow = remember { database.contactDao().getAllContacts() }
    val allContacts by contactsFlow.collectAsState(initial = emptyList())

    // turn the text 1,2,3 back into a list of numbers, the text none gives an empty list
    val chosenIds = contactIds.split(",").mapNotNull { it.toIntOrNull() }
    val chosenNames = allContacts.filter { chosenIds.contains(it.id) }.map { it.name }

    // the newest location that the service found
    val location by LocationState.currentLocation.collectAsState()

    // the time when the walk started, rememberSaveable keeps it when the phone is rotated
    val etaMillis = etaMinutes * 60 * 1000L
    var startTime by rememberSaveable { mutableStateOf(System.currentTimeMillis()) }
    var now by remember { mutableStateOf(System.currentTimeMillis()) }

    // start the tracking service when the screen opens
    LaunchedEffect(Unit) {
        val serviceIntent = Intent(context, LocationService::class.java)
        ContextCompat.startForegroundService(context, serviceIntent)
    }

    // update the clock every second
    LaunchedEffect(Unit) {
        while (true) {
            now = System.currentTimeMillis()
            delay(1000)
        }
    }

    // the back button of the phone does nothing during a walk
    // the walk ends with the I am safe button
    BackHandler(enabled = true) { }

    val remaining = etaMillis - (now - startTime)

    // this runs when the user presses I am safe
    fun finishWalk() {
        scope.launch {
            // save the walk first, then stop the service, then go back
            database.walkDao().insertWalk(
                Walk(
                    destination = destination,
                    startTime = startTime,
                    endTime = System.currentTimeMillis(),
                    result = "Arrived safely"
                )
            )
            context.stopService(Intent(context, LocationService::class.java))
            onBack()
        }
    }

    // on a wide screen the map sits beside the controls
    if (isWide) {
        Row(modifier = Modifier.fillMaxSize()) {
            WalkMap(
                location = location,
                modifier = Modifier
                    .weight(1.4f)
                    .fillMaxHeight()
            )
            WalkControls(
                destination = destination,
                remainingMillis = remaining,
                hasLocation = location != null,
                contactNames = chosenNames,
                onSafeClick = { finishWalk() },
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp)
            )
        }
    } else {
        Column(modifier = Modifier.fillMaxSize()) {
            WalkMap(
                location = location,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            )
            WalkControls(
                destination = destination,
                remainingMillis = remaining,
                hasLocation = location != null,
                contactNames = chosenNames,
                onSafeClick = { finishWalk() },
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 330.dp)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp)
            )
        }
    }
}

// the live map, the marker moves when a new location arrives
@Composable
fun WalkMap(location: Location?, modifier: Modifier = Modifier) {
    val cameraPositionState = rememberCameraPositionState()
    val markerState = rememberMarkerState()

    LaunchedEffect(location) {
        if (location != null) {
            val here = LatLng(location.latitude, location.longitude)
            markerState.position = here
            cameraPositionState.animate(CameraUpdateFactory.newLatLngZoom(here, 16f))
        }
    }

    GoogleMap(modifier = modifier, cameraPositionState = cameraPositionState) {
        if (location != null) {
            Marker(state = markerState, title = "You are here")
        }
    }
}

// the texts, the timer and the button beside or under the map
@Composable
fun WalkControls(
    destination: String,
    remainingMillis: Long,
    hasLocation: Boolean,
    contactNames: List<String>,
    onSafeClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        Text(text = "Active Walk", fontSize = 24.sp, fontWeight = FontWeight.Bold)
        Text(text = "Going to " + destination)

        Spacer(modifier = Modifier.height(8.dp))

        Text(text = formatCountdown(remainingMillis), fontSize = 48.sp, fontWeight = FontWeight.Bold)

        if (remainingMillis <= 0) {
            Text(
                text = "The timer has ended. Please press I am safe if you have arrived.",
                color = MaterialTheme.colorScheme.error
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        if (hasLocation) {
            Text(text = "Your location is being followed.", fontSize = 13.sp)
        } else {
            Text(text = "Waiting for the first location.", fontSize = 13.sp)
        }

        if (contactNames.isEmpty()) {
            Text(text = "No contacts are chosen for this walk.", fontSize = 13.sp)
        } else {
            Text(text = "Contacts for this walk " + contactNames.joinToString(", "), fontSize = 13.sp)
        }

        Spacer(modifier = Modifier.height(12.dp))

        Button(
            onClick = onSafeClick,
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp)
        ) {
            Text(text = "I am safe", fontSize = 20.sp)
        }
    }
}