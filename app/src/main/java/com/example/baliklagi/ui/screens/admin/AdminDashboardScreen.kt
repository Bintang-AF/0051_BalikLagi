package com.example.baliklagi.ui.screens.admin

import android.net.Uri
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.automirrored.filled.ArrowBack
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
import androidx.navigation.NavType
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.baliklagi.ui.screens.store.StoreScreen
import com.example.baliklagi.ui.screens.reward.RewardScreen
import com.example.baliklagi.ui.screens.member.MemberCardScreen
import com.example.baliklagi.ui.screens.transaction.TransactionScreen
import com.example.baliklagi.ui.screens.redemption.RedemptionScreen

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

    val currentTitle = when {
        currentRoute?.startsWith("rewards/") == true -> "Katalog Reward"
        currentRoute == "admin_stores" -> "Toko Saya"
        currentRoute == "admin_members" -> "Daftar Member"
        currentRoute == "admin_transactions" -> "Transaksi Poin"
        currentRoute == "admin_redemptions" -> "Verifikasi Penukaran"
        currentRoute == "admin_profile" -> "Profil & Arsip Lokal"
        else -> "Admin UMKM"
    }

    val isRewardRoute = currentRoute?.startsWith("rewards/") == true

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(currentTitle, fontWeight = FontWeight.SemiBold) },
                navigationIcon = {
                    if (isRewardRoute) {
                        IconButton(onClick = { tabNavController.popBackStack() }) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary,
                    navigationIconContentColor = MaterialTheme.colorScheme.onPrimary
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
                StoreScreen(
                    isAdmin = true,
                    onOpenRewards = { store ->
                        val encodedName = Uri.encode(store.name)
                        tabNavController.navigate("rewards/${store.id}/$encodedName")
                    }
                )
            }
            composable(
                route = "rewards/{storeId}/{storeName}",
                arguments = listOf(
                    navArgument("storeId") { type = NavType.LongType },
                    navArgument("storeName") { type = NavType.StringType }
                )
            ) { backStackEntry ->
                val storeId = backStackEntry.arguments?.getLong("storeId") ?: 0L
                val storeName = Uri.decode(backStackEntry.arguments?.getString("storeName") ?: "")
                RewardScreen(
                    storeId = storeId,
                    storeName = storeName,
                    isAdmin = true
                )
            }
            composable("admin_members") {
                MemberCardScreen(isAdmin = true)
            }
            composable("admin_transactions") {
                TransactionScreen(isAdmin = true)
            }
            composable("admin_redemptions") {
                RedemptionScreen(isAdmin = true)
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