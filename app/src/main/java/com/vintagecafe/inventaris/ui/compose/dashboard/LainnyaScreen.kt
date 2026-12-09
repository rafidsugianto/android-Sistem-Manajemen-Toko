package com.vintagecafe.inventaris.ui.compose.dashboard

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.CallSplit
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.vintagecafe.inventaris.ui.theme.*
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LainnyaScreen(
    role: String,
    onNavigate: (String) -> Unit,
    onLogout: () -> Unit
) {
    val isAdmin = role.equals("admin", ignoreCase = true)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ScreenBackground)
            .statusBarsPadding()
            .padding(horizontal = 16.dp)
    ) {
        // Tight Top Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Menu Lainnya",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Profile Card at top
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, BorderLight, RoundedCornerShape(16.dp)),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(SoftMint),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = role.take(2).uppercase(Locale.getDefault()),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = TealDeep
                            )
                        }
                        Spacer(modifier = Modifier.width(14.dp))
                        Column {
                            Text(
                                text = if (isAdmin) "Administrator Gudang" else "Owner Gudang",
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Surface(
                                color = SemanticSuccessBg,
                                shape = RoundedCornerShape(6.dp)
                            ) {
                                Text(
                                    text = role.uppercase(Locale.getDefault()),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = SemanticSuccessText,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                }
            }

            if (isAdmin) {
                item {
                    MenuSection("Transaksi") {
                        MenuItem(Icons.Filled.ArrowDownward, "Barang Masuk", onClick = { onNavigate("barang_masuk") })
                        MenuItem(Icons.Filled.ArrowUpward, "Barang Keluar", onClick = { onNavigate("barang_keluar") })
                        MenuItem(Icons.AutoMirrored.Filled.CallSplit, "Pemecahan Manual", onClick = { onNavigate("pemecahan_manual") })
                    }
                }
            }

            item {
                MenuSection("Master Data & Laporan") {
                    MenuItem(Icons.Filled.People, "Users", onClick = { onNavigate("users") })
                    MenuItem(Icons.Filled.BusinessCenter, "Business Partner", onClick = { onNavigate("business_partner") })
                    MenuItem(Icons.AutoMirrored.Filled.ReceiptLong, "Resep Pemecahan", onClick = { onNavigate("resep_pemecahan") })
                    MenuItem(Icons.Filled.Assessment, "Laporan", onClick = { onNavigate("laporan") })
                    MenuItem(Icons.Filled.History, "Log Aktivitas", onClick = { onNavigate("activity_logs") })
                }
            }

            item {
                MenuSection("Pengaturan Akun") {
                    MenuItem(Icons.Filled.Person, "Profil", onClick = { onNavigate("profile") })
                    MenuItem(Icons.Filled.Settings, "Pengaturan", onClick = { onNavigate("settings") })
                    MenuItem(
                        icon = Icons.AutoMirrored.Filled.Logout, 
                        title = "Keluar dari Akun", 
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
            color = TextSecondary,
            modifier = Modifier.padding(bottom = 6.dp, start = 4.dp)
        )
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, BorderLight, RoundedCornerShape(16.dp)),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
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
    val iconBg = if (isDestructive) SemanticErrorBg else SoftMint
    val iconTint = if (isDestructive) SemanticErrorText else TealDeep
    val textColor = if (isDestructive) SemanticErrorText else TextPrimary

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(iconBg),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = iconTint,
                modifier = Modifier.size(20.dp)
            )
        }
        Spacer(modifier = Modifier.width(14.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = if (isDestructive) FontWeight.Bold else FontWeight.Medium,
            color = textColor,
            modifier = Modifier.weight(1f)
        )
        if (!isDestructive) {
            Icon(
                imageVector = Icons.Filled.ChevronRight,
                contentDescription = "Go",
                tint = TextSecondary,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}
