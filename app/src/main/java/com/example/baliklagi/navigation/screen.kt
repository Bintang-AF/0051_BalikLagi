package com.example.baliklagi.navigation


sealed class Screen(val route: String) {
    data object Login : Screen("login")
    data object Register : Screen("register")
    // Rute dashboard Admin & Customer akan kita tambahkan setelah layar Auth jalan
}