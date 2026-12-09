package com.vintagecafe.inventaris.data

import android.content.Context

class SessionManager(context: Context) {
    private val prefs = context.getSharedPreferences("vintage_cafe_auth", Context.MODE_PRIVATE)

    fun save(token: String, username: String, role: String) {
        prefs.edit()
            .putString("token", token)
            .putString("username", username)
            .putString("role", role)
            .apply()
    }

    fun token(): String? = prefs.getString("token", null)
    fun username(): String = prefs.getString("username", "") ?: ""
    fun role(): String = prefs.getString("role", "") ?: ""
    fun isLoggedIn(): Boolean {
        val t = token()
        return !t.isNullOrBlank() && !t.startsWith("dummy-token")
    }

    fun clear() {
        prefs.edit().clear().apply()
    }
}
