package com.vintagecafe.inventaris.ui.navigation

sealed class Screen(val route: String) {
    object Splash : Screen("splash")
    object Login : Screen("login")
    object DashboardAdmin : Screen("dashboard_admin")
    object DashboardOwner : Screen("dashboard_owner")
    
    // Master data
    object Users : Screen("users")
    object BusinessPartner : Screen("business_partner")
    object Barang : Screen("barang")
    object ResepPemecahan : Screen("resep_pemecahan")
    
    // Transactions
    object BarangMasuk : Screen("barang_masuk")
    object BarangKeluar : Screen("barang_keluar")
    object PemecahanManual : Screen("pemecahan_manual")
    
    // Reports and Logs
    object KuitansiDetail : Screen("kuitansi/{id}") {
        fun createRoute(id: String) = "kuitansi/$id"
    }
    object Laporan : Screen("laporan")
    object ActivityLogs : Screen("activity_logs")
    
    // Settings
    object Settings : Screen("settings")
    object Profile : Screen("profile")
}
