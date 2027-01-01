package com.example.baliklagi.ui.screens.admin

import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ConfirmationNumber
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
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

private data class AdminTab(
    val route: String,
    val label: String,
    val icon: ImageVector
)

private val adminTabs = listOf(
    AdminTab("admin_stores", "Toko", Icons.Default.Storefront),
    AdminTab("admin_members", "Member", Icons.Default.People),
    AdminTab("admin_transactions", "Transaksi", Icons.Default.ReceiptLong),
    AdminTab("admin_redemptions", "Penukaran", Icons.Default.ConfirmationNumber),
    AdminTab("admin_profile", "Profil", Icons.Default.Person)
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminDashboardScreen(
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
        currentRoute == "admin_stores" -> "Toko Saya"
        currentRoute == "admin_members" -> "Daftar Member"
        currentRoute == "admin_transactions" -> "Transaksi Poin"
        currentRoute == "admin_redemptions" -> "Verifikasi Penukaran"
        currentRoute == "admin_profile" -> "Profil & Arsip Lokal"
        else -> "Admin UMKM"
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
                                text = "Pemilik UMKM",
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
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Menu Arsip File Lokal (.txt) dan info akun akan ditempatkan di halaman ini.",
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
