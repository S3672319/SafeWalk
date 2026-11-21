package com.example.safewalk.navigation

import android.net.Uri

object Routes {
    const val HOME = "home"
    const val CONTACTS = "contacts"
    const val HISTORY_SETTINGS = "history_settings"

    // the Active Walk screen gets three values inside its route
    const val ACTIVE_WALK = "active_walk/{destination}/{eta}/{contactIds}"

    // this builds the real route when a walk starts
    // Uri.encode makes spaces and slashes in the destination safe
    fun activeWalkRoute(destination: String, eta: Int, contactIds: String): String {
        return "active_walk/" + Uri.encode(destination) + "/" + eta + "/" + contactIds
    }
}