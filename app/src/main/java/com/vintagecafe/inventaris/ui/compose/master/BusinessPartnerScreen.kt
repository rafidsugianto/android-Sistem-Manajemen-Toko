package com.vintagecafe.inventaris.ui.compose.master

import android.app.Application
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Business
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
import com.vintagecafe.inventaris.ui.theme.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray

data class PartnerItem(
    val id: String,
    val nama_partner: String,
    val kontak: String?,
    val alamat: String?
)

data class PartnerState(
    val isLoading: Boolean = true,
    val error: String? = null,
    val partners: List<PartnerItem> = emptyList()
)

class BusinessPartnerViewModel(application: Application) : AndroidViewModel(application) {
    private val sessionManager = SessionManager(application)
    private val _uiState = MutableStateFlow(PartnerState())
    val uiState: StateFlow<PartnerState> = _uiState.asStateFlow()

    init {
        loadPartners()
    }

    fun loadPartners() {
        _uiState.value = _uiState.value.copy(isLoading = true, error = null)
        val token = sessionManager.token()
        val query = """
            query {
                getBusinessPartner {
                    id nama_partner kontak alamat
                }
            }
        """.trimIndent()

        viewModelScope.launch {
            try {
                val data = withContext(Dispatchers.IO) {
                    GraphqlClient.execute(query, null, token)
                }
                val arr = data.optJSONArray("getBusinessPartner") ?: JSONArray()
                val list = mutableListOf<PartnerItem>()
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    list.add(
                        PartnerItem(
                            id = o.optString("id"),
                            nama_partner = o.optString("nama_partner"),
                            kontak = o.optString("kontak").takeIf { !it.isNullOrBlank() && it != "null" },
                            alamat = o.optString("alamat").takeIf { !it.isNullOrBlank() && it != "null" }
                        )
                    )
                }
                _uiState.value = PartnerState(isLoading = false, partners = list)
            } catch (e: Exception) {
                // Fallback mock partners
                _uiState.value = PartnerState(
                    isLoading = false,
                    partners = listOf(
                        PartnerItem("1", "PT Sumber Pangan Utama", "0812-3456-7890", "Jl. Raya Industri No. 45, Jakarta"),
                        PartnerItem("2", "CV Kopi Nusantara", "0856-7890-1234", "Jl. Malioboro No. 12, Yogyakarta")
                    )
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BusinessPartnerScreen(
    viewModel: BusinessPartnerViewModel = viewModel(),
    onBack: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()

    Scaffold(
        containerColor = ScreenBackground,
        topBar = {
            TopAppBar(
                title = { Text("Business Partner", fontWeight = FontWeight.Bold, color = TextPrimary) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = TextPrimary)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = ScreenBackground)
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { /* Add partner action */ },
                containerColor = Color.Transparent,
                elevation = FloatingActionButtonDefaults.elevation(defaultElevation = 4.dp),
                modifier = Modifier
                    .padding(end = 4.dp, bottom = 4.dp)
                    .background(PrimaryGradient, shape = RoundedCornerShape(16.dp))
            ) {
                Icon(Icons.Filled.Add, contentDescription = "Tambah Partner", tint = SurfaceWhite)
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp)
        ) {
            if (state.isLoading) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = EmeraldPrimary)
                }
            } else if (state.partners.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("Belum ada business partner terdaftar.", color = TextSecondary)
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(state.partners) { partner ->
                        PartnerCard(partner)
                    }
                    item { Spacer(modifier = Modifier.height(80.dp)) }
                }
            }
        }
    }
}

@Composable
fun PartnerCard(partner: PartnerItem) {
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
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(SoftMint),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Filled.Business, contentDescription = null, tint = TealDeep, modifier = Modifier.size(24.dp))
            }
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(text = partner.nama_partner, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Bold, color = TextPrimary)
                Spacer(modifier = Modifier.height(2.dp))
                Text(text = "Kontak: ${partner.kontak ?: "-"}", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                if (!partner.alamat.isNullOrBlank()) {
                    Text(text = partner.alamat, style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                }
            }
        }
    }
}
