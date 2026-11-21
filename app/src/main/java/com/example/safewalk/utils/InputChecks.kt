package com.example.safewalk.utils

// these two functions check what the user typed
// they give back an empty text when everything is fine
// and a message when something is wrong

fun checkName(name: String): String {
    val clean = name.trim()
    if (clean.length < 2) {
        return "Please type a name with at least 2 letters."
    }
    if (clean.length > 50) {
        return "The name is too long. Please use 50 letters or less."
    }
    return ""
}

fun checkPhone(phone: String): String {
    val clean = phone.trim()
    // one plus sign is allowed at the start
    val numberPart = clean.removePrefix("+")
    if (numberPart.length < 7 || numberPart.length > 15) {
        return "Please type a phone number with 7 to 15 digits."
    }
    if (!numberPart.all { it.isDigit() }) {
        return "The phone number can only have digits and one plus sign at the start."
    }
    return ""
}