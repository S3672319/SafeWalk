package com.example.safewalk.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.safewalk.screens.ActiveWalkScreen
import com.example.safewalk.screens.ContactsScreen
import com.example.safewalk.screens.HistorySettingsScreen
import com.example.safewalk.screens.HomeScreen

@Composable
fun AppNavigation() {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = Routes.HOME) {

        composable(Routes.HOME) {
            HomeScreen(
                onStartWalk = { navController.navigate(Routes.ACTIVE_WALK) },
                onOpenContacts = { navController.navigate(Routes.CONTACTS) },
                onOpenSettings = { navController.navigate(Routes.HISTORY_SETTINGS) }
            )
        }

        composable(Routes.ACTIVE_WALK) {
            ActiveWalkScreen(onBack = { navController.popBackStack() })
        }

        composable(Routes.CONTACTS) {
            ContactsScreen(onBack = { navController.popBackStack() })
        }

        composable(Routes.HISTORY_SETTINGS) {
            HistorySettingsScreen(onBack = { navController.popBackStack() })
        }
    }
}