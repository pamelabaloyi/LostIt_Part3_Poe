package com.example.foundit.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.foundit.ui.guest.GuestScreen
import com.example.foundit.ui.guest.ViewItemScreen
import com.example.foundit.ui.reporter.*
import com.example.foundit.ui.owner.*
import com.example.foundit.ui.settings.SettingsScreen

@Composable
fun AppNavGraph(navController: NavHostController) {
    NavHost(navController = navController, startDestination = "guest") {
        composable("guest") { GuestScreen(navController) }
        composable("view_item/{caseId}") {
            val caseId = it.arguments?.getString("caseId") ?: ""
            ViewItemScreen(navController, caseId)
        }

        // Reporter
        composable("reporter_login") { ReporterLoginScreen(navController) }
        composable("reporter_signup") { ReporterSignupScreen(navController) }
        composable("reporter_home") { ReporterHomeScreen(navController) }
        composable("create_case") { CreateCaseScreen(navController) }
        composable("update_case/{caseId}") {
            val caseId = it.arguments?.getString("caseId") ?: ""
            UpdateCaseScreen(navController, caseId)
        }
        composable("claims/{caseId}") {
            val caseId = it.arguments?.getString("caseId") ?: ""
            ClaimsScreen(navController, caseId)
        }

        // Owner
        composable("owner_login") { OwnerLoginScreen(navController) }
        composable("owner_signup") { OwnerSignupScreen(navController) }
        composable("owner_home") { OwnerHomeScreen(navController) }

        // Shared
        composable("settings") { SettingsScreen(navController) }
    }
}