package com.example.baliklagi.ui.screens.customer

import android.net.Uri
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.remember
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.automirrored.filled.ArrowBack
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

    val currentTitle = when {
        currentRoute?.startsWith("rewards/") == true -> "Katalog Reward"
        currentRoute == "customer_explore" -> "Jelajah UMKM"
        currentRoute == "customer_cards" -> "Kartu Loyalitas Saya"
        currentRoute == "customer_activity" -> "Riwayat & Tiket"
        currentRoute == "customer_profile" -> "Profil & Arsip Lokal"
        else -> "BalikLagi"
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
                StoreScreen(
                    isAdmin = false,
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
                    isAdmin = false
                )
            }
            composable("customer_cards") {
                MemberCardScreen(isAdmin = false)
            }
            composable("customer_activity") {
                var selectedTabIndex by remember { mutableIntStateOf(0) }
                Column(modifier = Modifier.fillMaxSize()) {
                    TabRow(selectedTabIndex = selectedTabIndex) {
                        Tab(
                            selected = selectedTabIndex == 0,
                            onClick = { selectedTabIndex = 0 },
                            text = { Text("Riwayat Poin") }
                        )
                        Tab(
                            selected = selectedTabIndex == 1,
                            onClick = { selectedTabIndex = 1 },
                            text = { Text("Tiket Redeem") }
                        )
                    }
                    Box(modifier = Modifier.weight(1f)) {
                        if (selectedTabIndex == 0) {
                            TransactionScreen(isAdmin = false)
                        } else {
                            RedemptionScreen(isAdmin = false)
                        }
                    }
                }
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