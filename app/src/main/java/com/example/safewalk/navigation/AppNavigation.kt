package com.example.safewalk.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.safewalk.screens.*

@Composable
fun AppNavigation() {
    val navController = rememberNavController()

    // the app opens on the Home screen
    NavHost(navController = navController, startDestination = Routes.HOME) {

        composable(Routes.HOME) {
            HomeScreen(
                onStartWalk = { destination, eta, contactIdList ->
                    // the ids are joined into one text like 1,2,3
                    // when no contact is chosen the text none is used
                    val idText = if (contactIdList.isEmpty()) {
                        "none"
                    } else {
                        contactIdList.joinToString(",")
                    }
                    navController.navigate(Routes.activeWalkRoute(destination, eta, idText))
                },
                onOpenContacts = { navController.navigate(Routes.CONTACTS) },
                onOpenSettings = { navController.navigate(Routes.HISTORY_SETTINGS) }
            )
        }

        composable(
            route = Routes.ACTIVE_WALK,
            arguments = listOf(
                navArgument("destination") { type = NavType.StringType },
                navArgument("eta") { type = NavType.IntType },
                navArgument("contactIds") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            // read the three values that came with the route
            val destination = backStackEntry.arguments?.getString("destination") ?: ""
            val eta = backStackEntry.arguments?.getInt("eta") ?: 30
            val contactIds = backStackEntry.arguments?.getString("contactIds") ?: "none"

            ActiveWalkScreen(
                destination = destination,
                etaMinutes = eta,
                contactIds = contactIds,
                onBack = { navController.popBackStack() }
            )
        }

        composable(Routes.CONTACTS) {
            ContactsScreen(onBack = { navController.popBackStack() })
        }

        composable(Routes.HISTORY_SETTINGS) {
            HistorySettingsScreen(onBack = { navController.popBackStack() })
        }
    }
}