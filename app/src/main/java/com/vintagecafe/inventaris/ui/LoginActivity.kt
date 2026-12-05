package com.vintagecafe.inventaris.ui

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.vintagecafe.inventaris.data.GraphqlClient
import com.vintagecafe.inventaris.data.SessionManager
import com.vintagecafe.inventaris.databinding.ActivityLoginBinding
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject

class LoginActivity : AppCompatActivity() {
    private lateinit var binding: ActivityLoginBinding
    private lateinit var session: SessionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        session = SessionManager(this)
        if (session.isLoggedIn()) {
            goHome()
            return
        }

        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        setupAnimations()

        binding.btnLogin.setOnClickListener { doLogin() }
    }
    
    private fun setupAnimations() {
        // Entrance animation for Branding
        /*
        val branding = binding.root.findViewById<View>(R.id.layoutBranding)
        branding?.let {
            it.alpha = 0f
            it.translationY = -50f
            it.animate().alpha(1f).translationY(0f).setDuration(800).setInterpolator(DecelerateInterpolator()).start()
        }

        // Entrance animation for Login Card
        val card = binding.root.findViewById<View>(com.vintagecafe.inventaris.R.id.cardLogin)
        card?.let {
            it.alpha = 0f
            it.translationY = 100f
            it.animate().alpha(1f).translationY(0f).setDuration(800).setStartDelay(200).setInterpolator(DecelerateInterpolator()).start()
        }
        */
    }

    private fun doLogin() {
        val username = binding.etUsername.text?.toString()?.trim().orEmpty()
        val password = binding.etPassword.text?.toString().orEmpty()
        binding.tvError.visibility = View.GONE

        if (username.isEmpty() || password.isEmpty()) {
            showError("Username dan password wajib diisi.")
            return
        }

        binding.btnLogin.isEnabled = false
        binding.btnLogin.text = "Memproses..."

        val mutation = """
            mutation Login(${'$'}username: String!, ${'$'}password: String!) {
                login(username: ${'$'}username, password: ${'$'}password) {
                    token
                    user { id username role }
                }
            }
        """.trimIndent()

        val vars = JSONObject().apply {
            put("username", username)
            put("password", password)
        }

        lifecycleScope.launch {
            try {
                val data = withContext(Dispatchers.IO) { GraphqlClient.execute(mutation, vars) }
                val loginObj = data.getJSONObject("login")
                val token = loginObj.getString("token")
                val userObj = loginObj.getJSONObject("user")
                session.save(token, userObj.getString("username"), userObj.getString("role"))
                goHome()
            } catch (e: Exception) {
                showError(e.message ?: "Gagal terhubung ke server backend.")
                binding.btnLogin.isEnabled = true
                binding.btnLogin.text = "Masuk"
            }
        }
    }

    private fun showError(msg: String) {
        binding.tvError.text = msg
        binding.tvError.visibility = View.VISIBLE
    }

    private fun goHome() {
        startActivity(Intent(this, MainActivity::class.java))
        finish()
    }
}
