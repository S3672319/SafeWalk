package com.example.safewalk.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.safewalk.data.AppDatabase
import com.example.safewalk.data.Contact
import com.example.safewalk.utils.checkName
import com.example.safewalk.utils.checkPhone
import kotlinx.coroutines.launch

@Composable
fun ContactsScreen(onBack: () -> Unit) {
    val context = LocalContext.current

    // get the database and the list of contacts
    val dao = remember { AppDatabase.getDatabase(context).contactDao() }
    val contactsFlow = remember { dao.getAllContacts() }
    val contacts by contactsFlow.collectAsState(initial = emptyList())

    // the scope is needed to run the database work in the background
    val scope = rememberCoroutineScope()

    // what the user types in the form
    var nameText by rememberSaveable { mutableStateOf("") }
    var phoneText by rememberSaveable { mutableStateOf("") }
    var nameError by rememberSaveable { mutableStateOf("") }
    var phoneError by rememberSaveable { mutableStateOf("") }

    // minus 1 means a new contact is being added
    // any other number is the id of the contact that is being edited
    var editingId by rememberSaveable { mutableStateOf(-1) }

    // this runs when the user presses the Add or Save button
    fun saveContact() {
        val nameProblem = checkName(nameText)
        val phoneProblem = checkPhone(phoneText)
        nameError = nameProblem
        phoneError = phoneProblem

        // stop here if something is wrong
        if (nameProblem.isNotEmpty() || phoneProblem.isNotEmpty()) {
            return
        }

        val cleanName = nameText.trim()
        val cleanPhone = phoneText.trim()
        val oldContact = contacts.find { it.id == editingId }

        scope.launch {
            if (oldContact == null) {
                dao.insertContact(Contact(name = cleanName, phone = cleanPhone))
            } else {
                // copy keeps the id and the tick, only name and phone change
                dao.updateContact(oldContact.copy(name = cleanName, phone = cleanPhone))
            }
        }

        // clear the form
        nameText = ""
        phoneText = ""
        editingId = -1
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(text = "Trusted Contacts", fontSize = 28.sp, fontWeight = FontWeight.Bold)
            Text(text = "Tick the people who should get the alert during a walk.")
        }

        // the form to add or edit a contact
        item {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = if (editingId == -1) "Add a contact" else "Edit contact",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = nameText,
                        onValueChange = { nameText = it },
                        label = { Text("Name") },
                        singleLine = true,
                        isError = nameError.isNotEmpty(),
                        supportingText = {
                            if (nameError.isNotEmpty()) {
                                Text(nameError)
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = phoneText,
                        onValueChange = { phoneText = it },
                        label = { Text("Phone number") },
                        singleLine = true,
                        isError = phoneError.isNotEmpty(),
                        supportingText = {
                            if (phoneError.isNotEmpty()) {
                                Text(phoneError)
                            }
                        },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(onClick = { saveContact() }) {
                            Text(if (editingId == -1) "Add Contact" else "Save Changes")
                        }
                        // the cancel button only shows while editing
                        if (editingId != -1) {
                            OutlinedButton(onClick = {
                                nameText = ""
                                phoneText = ""
                                nameError = ""
                                phoneError = ""
                                editingId = -1
                            }) {
                                Text("Cancel")
                            }
                        }
                    }
                }
            }
        }

        item {
            Text(text = "Saved contacts", fontSize = 18.sp, fontWeight = FontWeight.Bold)
        }

        if (contacts.isEmpty()) {
            item {
                Text(text = "No contacts saved yet.")
            }
        }

        // one card for each contact in the list
        items(contacts) { contact ->
            Card(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(
                        checked = contact.includeInWalk,
                        onCheckedChange = { isChecked ->
                            scope.launch {
                                dao.updateContact(contact.copy(includeInWalk = isChecked))
                            }
                        }
                    )

                    Column(modifier = Modifier.weight(1f)) {
                        Text(text = contact.name, fontWeight = FontWeight.Bold)
                        Text(text = contact.phone, fontSize = 13.sp)
                    }

                    TextButton(onClick = {
                        // put the contact into the form so it can be changed
                        nameText = contact.name
                        phoneText = contact.phone
                        nameError = ""
                        phoneError = ""
                        editingId = contact.id
                    }) {
                        Text("Edit")
                    }

                    TextButton(onClick = {
                        // if this contact is open in the form, clear the form
                        if (editingId == contact.id) {
                            nameText = ""
                            phoneText = ""
                            editingId = -1
                        }
                        scope.launch {
                            dao.deleteContact(contact)
                        }
                    }) {
                        Text("Remove")
                    }
                }
            }
        }

        item {
            Button(onClick = onBack) {
                Text("Back to Home")
            }
        }
    }
}