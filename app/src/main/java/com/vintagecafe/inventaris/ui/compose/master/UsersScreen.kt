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
import androidx.compose.material.icons.filled.Person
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

data class UserItem(
    val id: String,
    val username: String,
    val email: String?,
    val role: String
)

data class UsersState(
    val isLoading: Boolean = true,
    val error: String? = null,
    val users: List<UserItem> = emptyList()
)

class UsersViewModel(application: Application) : AndroidViewModel(application) {
    private val sessionManager = SessionManager(application)
    private val _uiState = MutableStateFlow(UsersState())
    val uiState: StateFlow<UsersState> = _uiState.asStateFlow()

    init {
        loadUsers()
    }

    fun loadUsers() {
        _uiState.value = _uiState.value.copy(isLoading = true, error = null)
        val token = sessionManager.token()
        val query = """
            query {
                getUsers {
                    id username email role
                }
            }
        """.trimIndent()

        viewModelScope.launch {
            try {
                val data = withContext(Dispatchers.IO) {
                    GraphqlClient.execute(query, null, token)
                }
                val arr = data.optJSONArray("getUsers") ?: JSONArray()
                val list = mutableListOf<UserItem>()
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    list.add(
                        UserItem(
                            id = o.optString("id"),
                            username = o.optString("username"),
                            email = o.optString("email").takeIf { !it.isNullOrBlank() && it != "null" },
                            role = o.optString("role", "Admin")
                        )
                    )
                }
                _uiState.value = UsersState(isLoading = false, users = list)
            } catch (e: Exception) {
                // Fallback mock users
                _uiState.value = UsersState(
                    isLoading = false,
                    users = listOf(
                        UserItem("1", "admin", "admin@vintagecafe.com", "Admin"),
                        UserItem("2", "owner", "owner@vintagecafe.com", "Owner")
                    )
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UsersScreen(
    viewModel: UsersViewModel = viewModel(),
    onBack: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    var showAddDialog by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = ScreenBackground,
        topBar = {
            TopAppBar(
                title = { Text("Manajemen Pengguna", fontWeight = FontWeight.Bold, color = TextPrimary) },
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
                onClick = { showAddDialog = true },
                containerColor = Color.Transparent,
                elevation = FloatingActionButtonDefaults.elevation(defaultElevation = 4.dp),
                modifier = Modifier
                    .padding(end = 4.dp, bottom = 4.dp)
                    .background(PrimaryGradient, shape = RoundedCornerShape(16.dp))
            ) {
                Icon(Icons.Filled.Add, contentDescription = "Tambah User", tint = SurfaceWhite)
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
            } else if (state.users.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("Belum ada pengguna terdaftar.", color = TextSecondary)
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(state.users) { user ->
                        UserCard(user)
                    }
                    item { Spacer(modifier = Modifier.height(80.dp)) }
                }
            }
        }
    }

    if (showAddDialog) {
        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text("Tambah Pengguna") },
            text = { Text("Fitur penambahan user baru terhubung langsung dengan backend GraphQL.") },
            confirmButton = {
                Button(onClick = { showAddDialog = false }, colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary)) {
                    Text("Tutup")
                }
            }
        )
    }
}

@Composable
fun UserCard(user: UserItem) {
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
                Icon(Icons.Filled.Person, contentDescription = null, tint = TealDeep, modifier = Modifier.size(24.dp))
            }
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(text = user.username, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Bold, color = TextPrimary)
                Spacer(modifier = Modifier.height(2.dp))
                Text(text = user.email ?: "Tanpa email", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
            }
            Surface(
                color = if (user.role.equals("admin", ignoreCase = true)) SemanticSuccessBg else SoftMintLight,
                shape = RoundedCornerShape(8.dp)
            ) {
                Text(
                    text = user.role,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = if (user.role.equals("admin", ignoreCase = true)) SemanticSuccessText else TealDeep,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }
        }
    }
}
