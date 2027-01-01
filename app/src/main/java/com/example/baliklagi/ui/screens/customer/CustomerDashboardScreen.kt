package com.example.baliklagi.ui.screens.customer

import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.remember
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ConfirmationNumber
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavType
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.baliklagi.data.local.TokenManager
import com.example.baliklagi.ui.components.BalikLagiLogoBadge
import com.example.baliklagi.ui.components.VipForestHeaderBrush
import com.example.baliklagi.ui.screens.store.StoreScreen
import com.example.baliklagi.ui.screens.reward.RewardScreen
import com.example.baliklagi.ui.screens.member.MemberCardScreen
import com.example.baliklagi.ui.screens.transaction.TransactionScreen
import com.example.baliklagi.ui.screens.redemption.RedemptionScreen
import com.example.baliklagi.ui.theme.*

private data class CustomerTab(
    val route: String,
    val label: String,
    val icon: ImageVector
)

private val customerTabs = listOf(
    CustomerTab("customer_explore", "Jelajah", Icons.Default.Storefront),
    CustomerTab("customer_cards", "Kartu", Icons.Default.CreditCard),
    CustomerTab("customer_activity", "Riwayat", Icons.Default.ConfirmationNumber),
    CustomerTab("customer_profile", "Profil", Icons.Default.Person)
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustomerDashboardScreen(
    onLogout: () -> Unit
) {
    val tabNavController = rememberNavController()
    val navBackStackEntry by tabNavController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val context = LocalContext.current
    val tokenManager = remember { TokenManager(context) }
    val fullName = tokenManager.getFullName()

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
        containerColor = SurfaceBg,
        topBar = {
            if (isRewardRoute) {
                TopAppBar(
                    title = { Text(currentTitle, fontWeight = FontWeight.SemiBold) },
                    navigationIcon = {
                        IconButton(onClick = { tabNavController.popBackStack() }) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = EmeraldPrimary,
                        titleContentColor = CardWhite,
                        navigationIconContentColor = CardWhite
                    )
                )
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp))
                        .background(VipForestHeaderBrush)
                ) {
                    Box(
                        modifier = Modifier
                            .size(150.dp)
                            .align(Alignment.TopEnd)
                            .offset(x = 50.dp, y = (-30).dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.08f))
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 24.dp, vertical = 20.dp)
                            .statusBarsPadding(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(
                                text = "Halo, $fullName!",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = CardWhite
                            )
                            Text(
                                text = "Pelanggan VIP",
                                style = MaterialTheme.typography.bodyMedium,
                                color = EmeraldSoft
                            )
                        }
                        BalikLagiLogoBadge(size = 48.dp)
                    }
                }
            }
        },
        bottomBar = {
            Column {
                HorizontalDivider(color = Color(0xFFE5E7EB), thickness = 1.dp)
                NavigationBar(
                    containerColor = CardWhite,
                    tonalElevation = 0.dp
                ) {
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
                            label = { Text(tab.label, maxLines = 1, style = MaterialTheme.typography.labelSmall) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = EmeraldPrimary,
                                selectedTextColor = EmeraldPrimary,
                                indicatorColor = EmeraldSoft,
                                unselectedIconColor = TextSecondary,
                                unselectedTextColor = TextSecondary
                            )
                        )
                    }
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
                    TabRow(selectedTabIndex = selectedTabIndex, containerColor = CardWhite, contentColor = EmeraldPrimary) {
                        Tab(
                            selected = selectedTabIndex == 0,
                            onClick = { selectedTabIndex = 0 },
                            text = { Text("Riwayat Poin", color = if (selectedTabIndex == 0) EmeraldPrimary else TextSecondary) }
                        )
                        Tab(
                            selected = selectedTabIndex == 1,
                            onClick = { selectedTabIndex = 1 },
                            text = { Text("Tiket Redeem", color = if (selectedTabIndex == 1) EmeraldPrimary else TextSecondary) }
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
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Arsip bukti tiket penukaran lokal (.txt) yang bisa dibaca offline ada di sini.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                    Spacer(modifier = Modifier.height(24.dp))
                    Button(
                        onClick = onLogout,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ErrorRed,
                            contentColor = CardWhite
                        )
                    ) {
                        Text("Keluar (Logout)")
                    }
                }
            }
        }
    }
}
