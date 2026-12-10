package com.vintagecafe.inventaris.ui.compose.master

import android.app.Application
import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.vintagecafe.inventaris.data.GraphqlClient
import com.vintagecafe.inventaris.data.SessionManager
import com.vintagecafe.inventaris.ui.BarangItem
import com.vintagecafe.inventaris.ui.theme.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray

data class BarangState(
    val isLoading: Boolean = true,
    val error: String? = null,
    val items: List<BarangItem> = emptyList(),
    val searchQuery: String = ""
)

class BarangViewModel(application: Application) : AndroidViewModel(application) {
    private val sessionManager = SessionManager(application)
    
    private val _uiState = MutableStateFlow(BarangState())
    val uiState: StateFlow<BarangState> = _uiState.asStateFlow()

    private var allItems = listOf<BarangItem>()

    init {
        loadData()
    }

    fun loadData() {
        _uiState.value = _uiState.value.copy(isLoading = true, error = null)
        val token = sessionManager.token()

        val query = """
            query {
                getBarang {
                    id kode_barang nama_barang kategori satuan stok_saat_ini
                }
            }
        """.trimIndent()

        viewModelScope.launch {
            try {
                val data = withContext(Dispatchers.IO) {
                    GraphqlClient.execute(query, null, token)
                }
                
                val arr = data.optJSONArray("getBarang") ?: JSONArray()
                val list = mutableListOf<BarangItem>()
                
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    list.add(
                        BarangItem(
                            id = o.optString("id"),
                            kode = o.optString("kode_barang"),
                            nama = o.optString("nama_barang"),
                            kategori = o.optString("kategori", "Lainnya"),
                            satuan = o.optString("satuan", "unit"),
                            stok = o.optInt("stok_saat_ini", 0)
                        )
                    )
                }
                allItems = list
                applyFilter(_uiState.value.searchQuery)
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(isLoading = false, error = "Gagal memuat barang: ${e.message}")
            }
        }
    }

    fun search(query: String) {
        applyFilter(query)
    }

    private fun applyFilter(query: String) {
        val q = query.trim().lowercase()
        val filtered = if (q.isEmpty()) {
            allItems
        } else {
            allItems.filter {
                it.nama.lowercase().contains(q) ||
                it.kode.lowercase().contains(q) ||
                it.kategori.lowercase().contains(q)
            }
        }
        _uiState.value = _uiState.value.copy(
            isLoading = false,
            items = filtered,
            searchQuery = query
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BarangScreen(
    viewModel: BarangViewModel = viewModel(),
    onAddClick: () -> Unit = {}
) {
    val state by viewModel.uiState.collectAsState()
    var selectedCategory by remember { mutableStateOf("Semua") }
    var showAddSheet by remember { mutableStateOf(false) }

    val categories = remember(state.items) {
        listOf("Semua") + state.items.map { it.kategori }.distinct().filter { it.isNotBlank() }
    }

    val filteredItems = remember(state.items, selectedCategory, state.searchQuery) {
        if (selectedCategory == "Semua") {
            state.items
        } else {
            state.items.filter { it.kategori.equals(selectedCategory, ignoreCase = true) }
        }
    }

    Scaffold(
        containerColor = ScreenBackground,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddSheet = true },
                containerColor = Color.Transparent,
                elevation = FloatingActionButtonDefaults.elevation(defaultElevation = 4.dp),
                modifier = Modifier
                    .padding(end = 4.dp, bottom = 4.dp)
                    .background(PrimaryGradient, shape = RoundedCornerShape(16.dp))
            ) {
                Icon(Icons.Filled.Add, contentDescription = "Tambah Barang", tint = SurfaceWhite)
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp)
        ) {
            // Header Top Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Daftar Barang",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
                Text(
                    text = "${filteredItems.size} Item",
                    style = MaterialTheme.typography.labelMedium,
                    color = TextSecondary
                )
            }

            // Search Bar
            OutlinedTextField(
                value = state.searchQuery,
                onValueChange = { viewModel.search(it) },
                placeholder = { Text("Cari nama, SKU, atau kategori...", color = TextSecondary) },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = "Search", tint = EmeraldPrimary) },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = EmeraldPrimary,
                    unfocusedBorderColor = BorderLight,
                    focusedContainerColor = SurfaceWhite,
                    unfocusedContainerColor = SurfaceWhite,
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary
                )
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Category Filter Chips
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(categories) { category ->
                    val isSelected = category == selectedCategory
                    Surface(
                        modifier = Modifier.clickable { selectedCategory = category },
                        shape = RoundedCornerShape(20.dp),
                        color = if (isSelected) EmeraldPrimary else SurfaceWhite,
                        border = if (isSelected) null else BorderStroke(1.dp, BorderLight)
                    ) {
                        Text(
                            text = category,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            color = if (isSelected) SurfaceWhite else TextSecondary,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            if (state.isLoading) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = EmeraldPrimary)
                }
            } else if (state.error != null) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(state.error!!, color = SemanticErrorText, style = MaterialTheme.typography.bodyLarge)
                        Spacer(modifier = Modifier.height(8.dp))
                        Button(
                            onClick = { viewModel.loadData() },
                            colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary)
                        ) {
                            Text("Coba Lagi")
                        }
                    }
                }
            } else if (filteredItems.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("Tidak ada barang ditemukan.", style = MaterialTheme.typography.bodyLarge, color = TextSecondary)
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(filteredItems) { item ->
                        BarangItemCard(item)
                    }
                    item { Spacer(modifier = Modifier.height(80.dp)) }
                }
            }
        }
    }

    // Add Item Bottom Sheet Form
    if (showAddSheet) {
        ModalBottomSheet(
            onDismissRequest = { showAddSheet = false },
            containerColor = SurfaceWhite,
            shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp)
            ) {
                Text(
                    text = "Tambah Barang Baru",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
                Spacer(modifier = Modifier.height(16.dp))

                var kode by remember { mutableStateOf("") }
                var nama by remember { mutableStateOf("") }
                var kategori by remember { mutableStateOf("") }
                var satuan by remember { mutableStateOf("unit") }
                var stokAwal by remember { mutableStateOf("0") }

                val inputColors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = EmeraldPrimary,
                    unfocusedBorderColor = BorderLight,
                    focusedContainerColor = SurfaceWhite,
                    unfocusedContainerColor = SurfaceWhite,
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary
                )

                OutlinedTextField(
                    value = kode,
                    onValueChange = { kode = it },
                    label = { Text("Kode Barang / SKU", color = TextSecondary) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true,
                    colors = inputColors
                )
                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = nama,
                    onValueChange = { nama = it },
                    label = { Text("Nama Barang", color = TextSecondary) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true,
                    colors = inputColors
                )
                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = kategori,
                    onValueChange = { kategori = it },
                    label = { Text("Kategori", color = TextSecondary) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true,
                    colors = inputColors
                )
                Spacer(modifier = Modifier.height(12.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = satuan,
                        onValueChange = { satuan = it },
                        label = { Text("Satuan", color = TextSecondary) },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        singleLine = true,
                        colors = inputColors
                    )
                    OutlinedTextField(
                        value = stokAwal,
                        onValueChange = { stokAwal = it },
                        label = { Text("Stok Awal", color = TextSecondary) },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        singleLine = true,
                        colors = inputColors
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))

                Button(
                    onClick = { showAddSheet = false },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .background(PrimaryGradient, shape = RoundedCornerShape(14.dp)),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                    contentPadding = PaddingValues()
                ) {
                    Text("Simpan Barang Baru", fontWeight = FontWeight.Bold, color = SurfaceWhite)
                }
            }
        }
    }
}

@Composable
fun BarangItemCard(item: BarangItem) {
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
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(SoftMint),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.Category,
                    contentDescription = null,
                    tint = TealDeep,
                    modifier = Modifier.size(22.dp)
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.nama,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "${item.kode} • ${item.kategori}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            val isLow = item.stok <= 5
            val isOut = item.stok <= 0
            
            val (badgeBg, badgeText) = when {
                isOut -> SemanticErrorBg to SemanticErrorText
                isLow -> SemanticWarningBg to SemanticWarningText
                else -> SemanticSuccessBg to SemanticSuccessText
            }

            Box(
                modifier = Modifier
                    .background(color = badgeBg, shape = RoundedCornerShape(8.dp))
                    .padding(horizontal = 10.dp, vertical = 6.dp)
            ) {
                Text(
                    text = "${item.stok} ${item.satuan}",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = badgeText
                )
            }
        }
    }
}
