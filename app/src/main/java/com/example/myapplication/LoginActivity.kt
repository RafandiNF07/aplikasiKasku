package com.example.myapplication

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.myapplication.data.CashflowRepository
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import kotlinx.coroutines.launch

class LoginActivity : AppCompatActivity() {

    private val repository = CashflowRepository()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        val etUsername = findViewById<TextInputEditText>(R.id.etUsername)
        val etPassword = findViewById<TextInputEditText>(R.id.etPassword)
        val btnLogin = findViewById<MaterialButton>(R.id.btnLogin)

        btnLogin.setOnClickListener {
            val username = etUsername.text?.toString()?.trim().orEmpty()
            val password = etPassword.text?.toString()?.trim().orEmpty()

            if (username.isBlank() || password.isBlank()) {
                Toast.makeText(this, getString(R.string.login_failed), Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            lifecycleScope.launch {
                runCatching {
                    repository.authenticate(username, password)
                }.onSuccess { user ->
                    if (user == null) {
                        Toast.makeText(this@LoginActivity, getString(R.string.login_failed), Toast.LENGTH_SHORT).show()
                        return@onSuccess
                    }

                    startActivity(
                        Intent(this@LoginActivity, DashboardActivity::class.java).apply {
                            putExtra(DashboardActivity.EXTRA_USER_ID, user.id)
                            putExtra(DashboardActivity.EXTRA_DISPLAY_NAME, user.displayName)
                        }
                    )
                    finish()
                }.onFailure { error ->
                    Toast.makeText(
                        this@LoginActivity,
                        error.message ?: getString(R.string.login_failed),
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }
    }
}