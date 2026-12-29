package com.example.baliklagi.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.baliklagi.ui.screens.admin.AdminDashboardScreen
import com.example.baliklagi.ui.screens.auth.LoginScreen
import com.example.baliklagi.ui.screens.auth.RegisterScreen
import com.example.baliklagi.ui.screens.customer.CustomerDashboardScreen
import com.example.baliklagi.viewmodel.AuthViewModel
import com.example.baliklagi.viewmodel.AuthViewModelFactory




@Composable
fun AppNavGraph() {
    val context = LocalContext.current
    val navController = rememberNavController()
    val factory = remember { AuthViewModelFactory(context) }
    val authViewModel: AuthViewModel = viewModel(factory = factory)
    val authState by authViewModel.uiState.collectAsState()

    val startRoute = when (authState.loggedInRole) {
        "ADMIN_UMKM" -> Screen.AdminDashboard.route
        "CUSTOMER" -> Screen.CustomerDashboard.route
        else -> Screen.Login.route
    }

    NavHost(
        navController = navController,
        startDestination = startRoute
    ) {
        composable(Screen.Login.route) {
            LaunchedEffect(authState.loggedInRole) {
                val target = when (authState.loggedInRole) {
                    "ADMIN_UMKM" -> Screen.AdminDashboard.route
                    "CUSTOMER" -> Screen.CustomerDashboard.route
                    else -> null
                }
                if (target != null) {
                    navController.navigate(target) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                }
            }

            LoginScreen(
                isLoading = authState.isLoading,
                serverError = authState.errorMessage,
                infoMessage = authState.successMessage,
                onClearError = { authViewModel.clearFeedback() },
                onNavigateToRegister = {
                    authViewModel.clearFeedback()
                    navController.navigate(Screen.Register.route)
                },
                onLoginClick = { identifier, password ->
                    authViewModel.login(identifier, password)
                }
            )
        }

        composable(Screen.Register.route) {
            LaunchedEffect(authState.registerSuccess) {
                if (authState.registerSuccess) {
                    navController.popBackStack()
                }
            }

            RegisterScreen(
                isLoading = authState.isLoading,
                serverError = authState.errorMessage,
                onClearError = { authViewModel.clearFeedback() },
                onNavigateToLogin = {
                    authViewModel.clearFeedback()
                    navController.popBackStack()
                },
                onRegisterClick = { fullName, phone, email, password, role ->
                    authViewModel.register(fullName, phone, email, password, role)
                }
            )
        }

        composable(Screen.AdminDashboard.route) {
            AdminDashboardScreen(
                onLogout = {
                    authViewModel.logout {
                        navController.navigate(Screen.Login.route) {
                            popUpTo(0) { inclusive = true }
                        }
                    }
                }
            )
        }

        composable(Screen.CustomerDashboard.route) {
            CustomerDashboardScreen(
                onLogout = {
                    authViewModel.logout {
                        navController.navigate(Screen.Login.route) {
                            popUpTo(0) { inclusive = true }
                        }
                    }
                }
            )
        }
    }
}

