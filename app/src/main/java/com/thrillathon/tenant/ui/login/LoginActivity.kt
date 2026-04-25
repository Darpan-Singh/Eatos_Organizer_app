package com.thrillathon.tenant.ui.login

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.google.android.material.textfield.TextInputEditText
import com.thrillathon.tenant.R
import com.thrillathon.tenant.repository.TenantAuthRepository
import com.thrillathon.tenant.ui.main.MainActivity
import com.thrillathon.tenant.utils.PreferencesManager
import kotlinx.coroutines.launch

class LoginActivity : AppCompatActivity() {

    private val TAG = "LoginActivity"
    private lateinit var preferencesManager: PreferencesManager
    private val authRepository = TenantAuthRepository()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        preferencesManager = PreferencesManager(this)

        // Check if user is already logged in
        if (preferencesManager.isLoggedIn()) {
            navigateToMainActivity()
            return
        }

        val etUsername = findViewById<TextInputEditText>(R.id.etUsername)
        val etPassword = findViewById<TextInputEditText>(R.id.etPassword)
        val btnLogin = findViewById<Button>(R.id.btnLogin)
        val tvError = findViewById<TextView>(R.id.tvError)

        btnLogin.setOnClickListener {
            val email = etUsername.text.toString().trim()
            val password = etPassword.text.toString().trim()

            if (email.isEmpty() || password.isEmpty()) {
                tvError.text = "Email and password cannot be empty"
                tvError.visibility = View.VISIBLE
                return@setOnClickListener
            }

            btnLogin.isEnabled = false
            tvError.visibility = View.GONE
            performLogin(email, password, tvError, btnLogin)
        }
    }

    private fun performLogin(email: String, password: String, tvError: TextView, btnLogin: Button) {
        lifecycleScope.launch {
            try {
                val result = authRepository.login(email, password)
                
                result.onSuccess { responseJson ->
                    val success = responseJson.optBoolean("success", false)
                    val message = responseJson.optString("message", "Login failed")
                    val data = responseJson.optJSONObject("data")
                    
                    if (success && data != null) {
                        val token = data.optString("token")
                        val tenantId = data.optString("tenantId")
                        
                        if (!token.isNullOrEmpty()) {
                            // Store token in SharedPreferences
                            preferencesManager.saveAuthToken(token)
                            
                            // Save tenant login data
                            preferencesManager.saveTenantLoginData(
                                tenantId = tenantId,
                                token = token,
                                name = data.optString("name"),
                                email = data.optString("email"),
                                phone = data.optString("phone"),
                                type = data.optString("type"),
                                plan = data.optString("plan"),
                                status = data.optString("status")
                            )

                            // Set organizer info for compatibility
                            preferencesManager.saveOrganizerInfo(
                                id = tenantId,
                                name = data.optString("name"),
                                email = data.optString("email"),
                                phone = data.optString("phone"),
                                address = data.optString("type"),
                                logo = ""
                            )
                            
                            Toast.makeText(this@LoginActivity, "Login Successful", Toast.LENGTH_SHORT).show()
                            navigateToMainActivity()
                        } else {
                            tvError.text = "Login failed: No token received"
                            tvError.visibility = View.VISIBLE
                            btnLogin.isEnabled = true
                        }
                    } else {
                        tvError.text = message
                        tvError.visibility = View.VISIBLE
                        btnLogin.isEnabled = true
                    }
                }.onFailure { e ->
                    Log.e(TAG, "Login failure: ${e.message}", e)
                    tvError.text = "Failed to connect to server. Please try again later."
                    tvError.visibility = View.VISIBLE
                    btnLogin.isEnabled = true
                }
            } catch (e: Exception) {
                Log.e(TAG, "Login exception: ${e.message}", e)
                tvError.text = "An unexpected error occurred: ${e.message}"
                tvError.visibility = View.VISIBLE
                btnLogin.isEnabled = true
            }
        }
    }

    private fun navigateToMainActivity() {
        val intent = Intent(this, MainActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }
}
