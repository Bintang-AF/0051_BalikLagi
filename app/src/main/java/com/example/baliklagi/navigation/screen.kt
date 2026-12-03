package com.example.baliklagi.navigation

sealed class Screen(val route: String) {
    data object Login : Screen("login")
    data object Register : Screen("register")
    data object AdminDashboard : Screen("admin_dashboard")
    data object CustomerDashboard : Screen("customer_dashboard")
}