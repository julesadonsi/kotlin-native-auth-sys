package com.example.authapp.ui

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.authapp.auth.TokenManager
import com.example.authapp.api.ApiClient
import com.example.authapp.api.AuthApi
import com.example.authapp.model.LoginRequest
import com.example.authapp.model.LoginResponse
import kotlinx.coroutines.launch
import com.example.authapp.MainActivity
import com.example.authapp.R

class LoginActivity : AppCompatActivity() {

    private lateinit var emailField: EditText
    private lateinit var passwordField: EditText
    private lateinit var loginBtn: Button

    private lateinit var signupLink: TextView

    private lateinit var tokenManager: TokenManager
    private lateinit var authApi: AuthApi

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        emailField = findViewById(R.id.emailField)
        passwordField = findViewById(R.id.passwordField)
        loginBtn = findViewById(R.id.loginBtn)

        signupLink = findViewById(R.id.signupLink)

        tokenManager = TokenManager(applicationContext)
        val retrofit = ApiClient.create(tokenManager)
        authApi = retrofit.create(AuthApi::class.java)

        if (!tokenManager.getAccessToken().isNullOrEmpty()) {
            navigateToMain()
            return
        }
        loginBtn.setOnClickListener {
            performLogin()
        }

        signupLink.setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
            finish()
        }

    }

    private fun performLogin() {
        val email = emailField.text.toString().trim()
        val password = passwordField.text.toString().trim()

        // Validation des champs
        if (email.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Veuillez remplir tous les champs", Toast.LENGTH_SHORT).show()
            return
        }

        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            Toast.makeText(this, "Email invalide", Toast.LENGTH_SHORT).show()
            return
        }

        // Désactiver le bouton pendant la requête
        loginBtn.isEnabled = false
        loginBtn.text = "Connexion..."

        lifecycleScope.launch {
            try {
                val response = authApi.login(LoginRequest(email, password))

                if (response.isSuccessful && response.body() != null) {
                    val body: LoginResponse = response.body()!!
                    tokenManager.saveTokens(body.token, body.refreshToken)
                    Toast.makeText(this@LoginActivity, "Connexion réussie", Toast.LENGTH_SHORT).show()
                    navigateToMain()
                } else {
                    val errorMessage = when (response.code()) {
                        401 -> "Email ou mot de passe incorrect"
                        404 -> "Service non disponible"
                        500 -> "Erreur serveur"
                        else -> "Connexion échouée (${response.code()})"
                    }
                    Toast.makeText(this@LoginActivity, errorMessage, Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Toast.makeText(this@LoginActivity, "Erreur: ${e.message}", Toast.LENGTH_SHORT).show()
            } finally {
                // Réactiver le bouton
                loginBtn.isEnabled = true
                loginBtn.text = getString(R.string.login)
            }
        }
    }

    private fun navigateToMain() {
        startActivity(Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        })
        finish()
    }
}