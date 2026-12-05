package com.vintagecafe.inventaris.ui.compose.master

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.vintagecafe.inventaris.ui.BarangItem
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vintagecafe.inventaris.data.GraphqlClient
import com.vintagecafe.inventaris.data.SessionManager
import android.app.Application
import androidx.lifecycle.AndroidViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray

// --- ViewModel ---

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


// --- UI Screen ---

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BarangScreen(
    viewModel: BarangViewModel = viewModel(),
    onAddClick: () -> Unit = {}
) {
    val state by viewModel.uiState.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Master Barang", fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onAddClick,
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            ) {
                Icon(Icons.Filled.Add, "Tambah Barang")
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 20.dp)
        ) {
            OutlinedTextField(
                value = state.searchQuery,
                onValueChange = { viewModel.search(it) },
                placeholder = { Text("Cari nama, kode, kategori...") },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = "Search") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                    focusedContainerColor = MaterialTheme.colorScheme.surface
                )
            )
            
            Spacer(modifier = Modifier.height(16.dp))

            if (state.isLoading) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            } else if (state.error != null) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(state.error!!, color = MaterialTheme.colorScheme.error)
                        Button(onClick = { viewModel.loadData() }, modifier = Modifier.padding(top = 8.dp)) {
                            Text("Coba Lagi")
                        }
                    }
                }
            } else if (state.items.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("Tidak ada barang ditemukan.", color = MaterialTheme.colorScheme.secondary)
                }
            } else {
                Text(
                    text = "${state.items.size} barang ditemukan",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
                
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(state.items) { item ->
                        BarangItemCard(item)
                    }
                    item { Spacer(modifier = Modifier.height(80.dp)) } // padding for FAB
                }
            }
        }
    }
}

@Composable
fun BarangItemCard(item: BarangItem) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(text = item.nama, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                Spacer(modifier = Modifier.height(2.dp))
                Text(text = "${item.kode} • ${item.kategori}", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.secondary)
            }
            
            val isLow = item.stok <= 5
            val bgColor = if (isLow) MaterialTheme.colorScheme.errorContainer else MaterialTheme.colorScheme.primaryContainer
            val txColor = if (isLow) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
            
            Box(
                modifier = Modifier
                    .background(color = bgColor, shape = RoundedCornerShape(8.dp))
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Text(
                    text = "${item.stok} ${item.satuan}",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = txColor
                )
            }
        }
    }
}
