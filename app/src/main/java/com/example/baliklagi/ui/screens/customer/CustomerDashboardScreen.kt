package com.example.baliklagi.ui.screens.customer

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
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

private data class CustomerTab(
    val route: String,
    val label: String,
    val icon: ImageVector
)

private val customerTabs = listOf(
    CustomerTab("customer_explore", "Jelajah", Icons.Default.Search),
    CustomerTab("customer_cards", "Kartu Saya", Icons.Default.Star),
    CustomerTab("customer_activity", "Riwayat", Icons.Default.DateRange),
    CustomerTab("customer_profile", "Profil", Icons.Default.AccountCircle)
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustomerDashboardScreen(
    onLogout: () -> Unit
) {
    val tabNavController = rememberNavController()
    val navBackStackEntry by tabNavController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val currentTitle = when (currentRoute) {
        "customer_explore" -> "Jelajah UMKM"
        "customer_cards" -> "Kartu Loyalitas Saya"
        "customer_activity" -> "Riwayat & Tiket"
        "customer_profile" -> "Profil & Arsip Lokal"
        else -> "BalikLagi"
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
                customerTabs.forEach { tab ->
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
            startDestination = "customer_explore",
            modifier = Modifier.padding(innerPadding)
        ) {
            composable("customer_explore") {
                CustomerTabPlaceholder(
                    title = "Jelajah Toko UMKM",
                    subtitle = "Cari UMKM mitra, lihat katalog reward, dan gabung sebagai member."
                )
            }
            composable("customer_cards") {
                CustomerTabPlaceholder(
                    title = "Kartu Member Saya",
                    subtitle = "Daftar kartu loyalitas dengan saldo poin terpisah per toko UMKM."
                )
            }
            composable("customer_activity") {
                CustomerTabPlaceholder(
                    title = "Riwayat Poin & Tiket Redeem",
                    subtitle = "Pantau riwayat penambahan poin, kode tiket PENDING, atau batalkan tiket."
                )
            }
            composable("customer_profile") {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Akun Pelanggan",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Arsip bukti tiket penukaran lokal (.txt) yang bisa dibaca offline ada di sini.",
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
private fun CustomerTabPlaceholder(title: String, subtitle: String) {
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