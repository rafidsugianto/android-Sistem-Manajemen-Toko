package com.vintagecafe.inventaris.ui.compose

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Inventory
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.vintagecafe.inventaris.ui.compose.dashboard.DashboardScreen
import com.vintagecafe.inventaris.ui.compose.dashboard.LainnyaScreen
import com.vintagecafe.inventaris.ui.compose.master.BarangScreen
import com.vintagecafe.inventaris.ui.compose.master.BusinessPartnerScreen
import com.vintagecafe.inventaris.ui.compose.master.UsersScreen
import com.vintagecafe.inventaris.ui.compose.transaction.BarangKeluarScreen
import com.vintagecafe.inventaris.ui.compose.transaction.BarangMasukScreen
import com.vintagecafe.inventaris.ui.navigation.Screen
import com.vintagecafe.inventaris.ui.theme.*

@Composable
fun MainScreen(
    role: String,
    onLogout: () -> Unit
) {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    Scaffold(
        bottomBar = {
            Column {
                HorizontalDivider(color = BorderLight, thickness = 1.dp)
                NavigationBar(
                    containerColor = SurfaceWhite,
                    contentColor = TextPrimary,
                    tonalElevation = 0.dp
                ) {
                    NavigationBarItem(
                        icon = { Icon(Icons.Filled.Dashboard, contentDescription = "Dashboard") },
                        label = { Text("Dashboard") },
                        selected = currentRoute == Screen.DashboardAdmin.route || currentRoute == Screen.DashboardOwner.route,
                        onClick = {
                            val route = if (role.equals("admin", ignoreCase = true)) Screen.DashboardAdmin.route else Screen.DashboardOwner.route
                            navController.navigate(route) {
                                popUpTo(navController.graph.startDestinationId) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = TealDeep,
                            selectedTextColor = TealDeep,
                            indicatorColor = SoftMintLight,
                            unselectedIconColor = TextSecondary,
                            unselectedTextColor = TextSecondary
                        )
                    )
                    NavigationBarItem(
                        icon = { Icon(Icons.Filled.Inventory, contentDescription = "Barang") },
                        label = { Text("Barang") },
                        selected = currentRoute == Screen.Barang.route,
                        onClick = {
                            navController.navigate(Screen.Barang.route) {
                                popUpTo(navController.graph.startDestinationId) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = TealDeep,
                            selectedTextColor = TealDeep,
                            indicatorColor = SoftMintLight,
                            unselectedIconColor = TextSecondary,
                            unselectedTextColor = TextSecondary
                        )
                    )
                    NavigationBarItem(
                        icon = { Icon(Icons.Filled.Menu, contentDescription = "Lainnya") },
                        label = { Text("Lainnya") },
                        selected = currentRoute == "lainnya",
                        onClick = {
                            navController.navigate("lainnya") {
                                popUpTo(navController.graph.startDestinationId) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = TealDeep,
                            selectedTextColor = TealDeep,
                            indicatorColor = SoftMintLight,
                            unselectedIconColor = TextSecondary,
                            unselectedTextColor = TextSecondary
                        )
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = if (role.equals("admin", ignoreCase = true)) Screen.DashboardAdmin.route else Screen.DashboardOwner.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Screen.DashboardAdmin.route) {
                DashboardScreen(onLogout = onLogout)
            }
            composable(Screen.DashboardOwner.route) {
                DashboardScreen(onLogout = onLogout)
            }
            composable(Screen.Barang.route) {
                BarangScreen()
            }
            composable("lainnya") {
                LainnyaScreen(
                    role = role,
                    onNavigate = { route -> navController.navigate(route) },
                    onLogout = onLogout
                )
            }
            
            // Other modules
            val placeholderRoutes = listOf(
                Screen.ResepPemecahan.route to "Resep Pemecahan",
                Screen.PemecahanManual.route to "Pemecahan Manual",
                Screen.Laporan.route to "Laporan",
                Screen.ActivityLogs.route to "Log Aktivitas",
                Screen.Profile.route to "Profil",
                Screen.Settings.route to "Pengaturan"
            )
            
            composable(Screen.Users.route) {
                UsersScreen(
                    onBack = { navController.popBackStack() }
                )
            }

            composable(Screen.BusinessPartner.route) {
                BusinessPartnerScreen(
                    onBack = { navController.popBackStack() }
                )
            }

            composable(Screen.BarangMasuk.route) {
                BarangMasukScreen(
                    onBack = { navController.popBackStack() }
                )
            }
            
            composable(Screen.BarangKeluar.route) {
                BarangKeluarScreen(
                    onBack = { navController.popBackStack() }
                )
            }
            
            placeholderRoutes.forEach { (route, title) ->
                composable(route) {
                    PlaceholderScreen(
                        title = title,
                        onBack = { navController.popBackStack() }
                    )
                }
            }
        }
    }
}
