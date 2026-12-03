package com.example.baliklagi.ui.screens.admin

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController

private data class AdminTab(
    val route: String,
    val label: String,
    val icon: ImageVector
)

private val adminTabs = listOf(
    AdminTab("admin_stores", "Toko", Icons.Default.Home),
    AdminTab("admin_members", "Member", Icons.Default.Person),
    AdminTab("admin_transactions", "Transaksi", Icons.Default.ShoppingCart),
    AdminTab("admin_redemptions", "Penukaran", Icons.Default.CheckCircle),
    AdminTab("admin_profile", "Profil", Icons.Default.AccountCircle)
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminDashboardScreen(
    onLogout: () -> Unit
) {
    val tabNavController = rememberNavController()
    val navBackStackEntry by tabNavController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val currentTitle = when (currentRoute) {
        "admin_stores" -> "Toko Saya"
        "admin_members" -> "Daftar Member"
        "admin_transactions" -> "Transaksi Poin"
        "admin_redemptions" -> "Verifikasi Penukaran"
        "admin_profile" -> "Profil & Arsip Lokal"
        else -> "Admin UMKM"
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(currentTitle, fontWeight = FontWeight.SemiBold) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        },
        bottomBar = {
            NavigationBar {
                adminTabs.forEach { tab ->
                    NavigationBarItem(
                        selected = currentRoute == tab.route,
                        onClick = {
                            tabNavController.navigate(tab.route) {
                                popUpTo(tabNavController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = { Icon(tab.icon, contentDescription = tab.label) },
                        label = { Text(tab.label, maxLines = 1) }
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = tabNavController,
            startDestination = "admin_stores",
            modifier = Modifier.padding(innerPadding)
        ) {
            composable("admin_stores") {
                AdminTabPlaceholder(
                    title = "Kelola Toko UMKM & Reward",
                    subtitle = "CRUDS profil toko, aturan poin, dan katalog reward akan ditampilkan di sini."
                )
            }
            composable("admin_members") {
                AdminTabPlaceholder(
                    title = "Manajemen Kartu Member",
                    subtitle = "Cari member lewat Nomor HP atau daftarkan pelanggan baru."
                )
            }
            composable("admin_transactions") {
                AdminTabPlaceholder(
                    title = "Catat Transaksi Poin",
                    subtitle = "Input nominal belanja pelanggan untuk menghitung poin otomatis."
                )
            }
            composable("admin_redemptions") {
                AdminTabPlaceholder(
                    title = "Verifikasi Penukaran Reward",
                    subtitle = "Cari kode tiket PENDING dan ubah status menjadi COMPLETED atau REJECTED."
                )
            }
            composable("admin_profile") {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Akun Admin UMKM",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Menu Arsip File Lokal (.txt) dan info akun akan ditempatkan di halaman ini.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(24.dp))
                    Button(
                        onClick = onLogout,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.error
                        )
                    ) {
                        Text("Keluar (Logout)")
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminTabPlaceholder(title: String, subtitle: String) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}