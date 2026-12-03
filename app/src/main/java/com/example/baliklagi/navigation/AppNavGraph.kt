package com.example.baliklagi.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.baliklagi.ui.screens.admin.AdminDashboardScreen
import com.example.baliklagi.ui.screens.auth.LoginScreen
import com.example.baliklagi.ui.screens.auth.RegisterScreen
import com.example.baliklagi.ui.screens.customer.CustomerDashboardScreen

@Composable
fun AppNavGraph() {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = Screen.Login.route
    ) {
        composable(Screen.Login.route) {
            LoginScreen(
                onNavigateToRegister = {
                    navController.navigate(Screen.Register.route)
                },
                onLoginClick = { identifier, _ ->
                    // TODO: Ganti dengan role asli dari respons JWT AuthViewModel di Minggu 4
                    val targetRoute = if (identifier.contains("admin", ignoreCase = true)) {
                        Screen.AdminDashboard.route
                    } else {
                        Screen.CustomerDashboard.route
                    }
                    navController.navigate(targetRoute) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.Register.route) {
            RegisterScreen(
                onNavigateToLogin = {
                    navController.popBackStack()
                },
                onRegisterClick = { _, _, _, _, _ ->
                    // TODO: Kirim ke API Register di Minggu 4
                    navController.popBackStack()
                }
            )
        }

        composable(Screen.AdminDashboard.route) {
            AdminDashboardScreen(
                onLogout = {
                    navController.navigate(Screen.Login.route) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.CustomerDashboard.route) {
            CustomerDashboardScreen(
                onLogout = {
                    navController.navigate(Screen.Login.route) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }
    }
}