package com.vintagecafe.inventaris.ui.compose.dashboard

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LainnyaScreen(
    role: String,
    onNavigate: (String) -> Unit,
    onLogout: () -> Unit
) {
    val isAdmin = role.equals("admin", ignoreCase = true)

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Menu Lainnya", fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            if (isAdmin) {
                item {
                    MenuSection("Transaksi") {
                        MenuItem(Icons.Filled.ArrowDownward, "Barang Masuk", onClick = { onNavigate("barang_masuk") })
                        MenuItem(Icons.Filled.ArrowUpward, "Barang Keluar", onClick = { onNavigate("barang_keluar") })
                        MenuItem(Icons.Filled.CallSplit, "Pemecahan Manual", onClick = { onNavigate("pemecahan_manual") })
                    }
                }
            }

            item {
                MenuSection("Master Data & Laporan") {
                    MenuItem(Icons.Filled.People, "Users", onClick = { onNavigate("users") })
                    MenuItem(Icons.Filled.BusinessCenter, "Business Partner", onClick = { onNavigate("business_partner") })
                    MenuItem(Icons.Filled.ReceiptLong, "Resep Pemecahan", onClick = { onNavigate("resep_pemecahan") })
                    MenuItem(Icons.Filled.Assessment, "Laporan", onClick = { onNavigate("laporan") })
                    MenuItem(Icons.Filled.History, "Log Aktivitas", onClick = { onNavigate("activity_logs") })
                }
            }

            item {
                MenuSection("Pengaturan Akun") {
                    MenuItem(Icons.Filled.Person, "Profil", onClick = { onNavigate("profile") })
                    MenuItem(Icons.Filled.Settings, "Pengaturan", onClick = { onNavigate("settings") })
                    MenuItem(
                        icon = Icons.Filled.Logout, 
                        title = "Keluar", 
                        onClick = onLogout,
                        isDestructive = true
                    )
                }
            }
            
            item { Spacer(modifier = Modifier.height(24.dp)) }
        }
    }
}

@Composable
fun MenuSection(title: String, content: @Composable ColumnScope.() -> Unit) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.secondary,
            modifier = Modifier.padding(bottom = 8.dp, start = 4.dp)
        )
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                content()
            }
        }
    }
}

@Composable
fun MenuItem(
    icon: ImageVector,
    title: String,
    onClick: () -> Unit,
    isDestructive: Boolean = false
) {
    val color = if (isDestructive) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = title,
            tint = color,
            modifier = Modifier.size(24.dp)
        )
        Spacer(modifier = Modifier.width(16.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = if (isDestructive) FontWeight.Bold else FontWeight.Normal,
            color = color,
            modifier = Modifier.weight(1f)
        )
        if (!isDestructive) {
            Icon(
                imageVector = Icons.Filled.ChevronRight,
                contentDescription = "Go",
                tint = MaterialTheme.colorScheme.secondary,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}
