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
import com.example.safewalk.data.AppDatabase

// the live map and the timer come in Sprint 3
// for now this screen only shows the values that came from the Home screen
@Composable
fun ActiveWalkScreen(
    destination: String,
    etaMinutes: Int,
    contactIds: String,
    onBack: () -> Unit
) {
    val context = LocalContext.current

    // get all the contacts from the database
    val dao = remember { AppDatabase.getDatabase(context).contactDao() }
    val contactsFlow = remember { dao.getAllContacts() }
    val allContacts by contactsFlow.collectAsState(initial = emptyList())

    // turn the text 1,2,3 back into a list of numbers
    // the text none gives an empty list
    val chosenIds = contactIds.split(",").mapNotNull { it.toIntOrNull() }

    // find the full contacts that match the ids
    val chosenContacts = allContacts.filter { chosenIds.contains(it.id) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Text(text = "Active Walk", fontSize = 28.sp, fontWeight = FontWeight.Bold)

        Spacer(modifier = Modifier.height(16.dp))

        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(text = "Destination", fontWeight = FontWeight.Bold)
                Text(text = destination)

                Spacer(modifier = Modifier.height(12.dp))

                Text(text = "Expected walk time", fontWeight = FontWeight.Bold)
                Text(text = "$etaMinutes minutes")

                Spacer(modifier = Modifier.height(12.dp))

                Text(text = "Contacts who get the alert", fontWeight = FontWeight.Bold)
                if (chosenContacts.isEmpty()) {
                    Text(text = "No contacts are chosen for this walk.")
                } else {
                    for (contact in chosenContacts) {
                        Text(text = contact.name)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(text = "The live map and the countdown timer will be added in Sprint 3.")

        Spacer(modifier = Modifier.height(16.dp))

        Button(onClick = onBack) {
            Text("Back to Home")
        }
    }
}