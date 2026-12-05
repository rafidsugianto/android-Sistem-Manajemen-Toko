package com.vintagecafe.inventaris.ui.compose.auth

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.vintagecafe.inventaris.data.GraphqlClient
import com.vintagecafe.inventaris.data.SessionManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject

sealed class LoginState {
    object Idle : LoginState()
    object Loading : LoginState()
    data class Success(val role: String) : LoginState()
    data class Error(val message: String) : LoginState()
}

class LoginViewModel(application: Application) : AndroidViewModel(application) {
    private val sessionManager = SessionManager(application)

    private val _loginState = MutableStateFlow<LoginState>(LoginState.Idle)
    val loginState: StateFlow<LoginState> = _loginState.asStateFlow()

    init {
        // Hapus session lama agar user bisa test login dari awal
        sessionManager.clear()
        // checkSession()
    }

    private fun checkSession() {
        if (sessionManager.isLoggedIn()) {
            _loginState.value = LoginState.Success(sessionManager.role())
        }
    }

    fun login(username: String, password: String) {
        if (username.isBlank() || password.isBlank()) {
            _loginState.value = LoginState.Error("Username dan password wajib diisi.")
            return
        }

        _loginState.value = LoginState.Loading

        // Bypass login
        if (username == "admin" && password == "admin12345") {
            sessionManager.save("dummy-token-admin", "admin", "admin")
            _loginState.value = LoginState.Success("admin")
            return
        } else if (username == "owner" && password == "owner12345") {
            sessionManager.save("dummy-token-owner", "owner", "owner")
            _loginState.value = LoginState.Success("owner")
            return
        }

        val mutation = """
            mutation Login(${'$'}username: String!, ${'$'}password: String!) {
                login(username: ${'$'}username, password: ${'$'}password) {
                    token
                    user { id username role }
                }
            }
        """.trimIndent()

        val vars = JSONObject().apply {
            put("username", username.trim())
            put("password", password)
        }

        viewModelScope.launch {
            try {
                val data = withContext(Dispatchers.IO) { GraphqlClient.execute(mutation, vars) }
                val loginObj = data.getJSONObject("login")
                val token = loginObj.getString("token")
                val userObj = loginObj.getJSONObject("user")
                val role = userObj.getString("role")
                
                sessionManager.save(token, userObj.getString("username"), role)
                _loginState.value = LoginState.Success(role)
            } catch (e: Exception) {
                _loginState.value = LoginState.Error(e.message ?: "Gagal terhubung ke server backend.")
            }
        }
    }
    
    fun resetState() {
        if (_loginState.value is LoginState.Error) {
            _loginState.value = LoginState.Idle
        }
    }
}
