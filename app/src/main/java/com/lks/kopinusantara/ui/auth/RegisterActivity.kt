package com.lks.kopinusantara.ui.auth

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.lks.kopinusantara.databinding.ActivityRegisterBinding
import com.lks.kopinusantara.model.RegisterRequest
import com.lks.kopinusantara.network.ApiClient
import kotlinx.coroutines.launch

class RegisterActivity : AppCompatActivity() {

    private lateinit var binding: ActivityRegisterBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRegisterBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnBack.setOnClickListener { finish() }

        binding.btnRegister.setOnClickListener {
            val name      = binding.etFullName.text.toString().trim()
            val email     = binding.etEmail.text.toString().trim()
            val password  = binding.etPassword.text.toString().trim()
            val confirm   = binding.etConfirmPassword.text.toString().trim()

            if (!validateInput(name, email, password, confirm)) return@setOnClickListener
            performRegister(name, email, password)
        }
    }

    private fun validateInput(
        name: String, email: String, password: String, confirm: String
    ): Boolean {
        var isValid = true

        if (name.isEmpty()) {
            binding.tilFullName.error = "Nama tidak boleh kosong"
            isValid = false
        } else { binding.tilFullName.error = null }

        if (email.isEmpty()) {
            binding.tilEmail.error = "Email tidak boleh kosong"
            isValid = false
        } else if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            binding.tilEmail.error = "Format email tidak valid"
            isValid = false
        } else { binding.tilEmail.error = null }

        if (password.isEmpty()) {
            binding.tilPassword.error = "Password tidak boleh kosong"
            isValid = false
        } else if (password.length < 6) {
            binding.tilPassword.error = "Password minimal 6 karakter"
            isValid = false
        } else { binding.tilPassword.error = null }

        if (confirm != password) {
            binding.tilConfirmPassword.error = "Password tidak cocok"
            isValid = false
        } else { binding.tilConfirmPassword.error = null }

        return isValid
    }

    private fun performRegister(name: String, email: String, password: String) {
        showLoading(true)
        lifecycleScope.launch {
            try {
                val response = ApiClient.apiService.register(RegisterRequest(name, email, password))
                showLoading(false)

                if (response.isSuccessful && response.body()?.success == true) {
                    Toast.makeText(
                        this@RegisterActivity,
                        "Registrasi berhasil! Silakan login.",
                        Toast.LENGTH_SHORT
                    ).show()
                    finish()
                } else {
                    Toast.makeText(
                        this@RegisterActivity,
                        response.body()?.message ?: "Registrasi gagal",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            } catch (e: Exception) {
                showLoading(false)
                Toast.makeText(
                    this@RegisterActivity,
                    "Gagal terhubung ke server: ${e.localizedMessage}",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    private fun showLoading(isLoading: Boolean) {
        binding.progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
        binding.btnRegister.isEnabled  = !isLoading
    }
}
