package com.example.baliklagi.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.baliklagi.ui.screens.auth.LoginScreen
import com.example.baliklagi.ui.screens.auth.RegisterScreen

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
                onLoginClick = { _, _ ->
                    // Tahap berikutnya: panggil AuthViewModel -> arahkan ke Dashboard sesuai role
                }
            )
        }

        composable(Screen.Register.route) {
            RegisterScreen(
                onNavigateToLogin = {
                    navController.popBackStack()
                },
                onRegisterClick = { _, _, _, _, _ ->
                    // Tahap berikutnya: kirim ke API Register lalu kembali ke Login
                    navController.popBackStack()
                }
            )
        }
    }
}