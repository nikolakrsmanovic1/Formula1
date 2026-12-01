package com.example.formula1

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.EditText
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.example.formula1.data.ServiceLocator
import com.example.formula1.viewmodel.AuthState
import com.example.formula1.viewmodel.AuthValidator
import com.example.formula1.viewmodel.AuthViewModel
import com.example.formula1.viewmodel.ViewModelFactory

class RegisterActivity : AppCompatActivity() {

    private val viewModel: AuthViewModel by viewModels {
        ViewModelFactory { AuthViewModel(ServiceLocator.authRepository) }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_register)
        applyInsets()

        // Strelica nazad i link "Prijavi se" -> vraća na Prijavu
        findViewById<View>(R.id.btnBack).setOnClickListener { finish() }
        findViewById<View>(R.id.tvHaveAccount).setOnClickListener { finish() }

        listOf(R.id.etName, R.id.etEmail, R.id.etPassword, R.id.etConfirm).forEach {
            findViewById<EditText>(it).clearErrorOnTyping()
        }

        // Registruj se -> provera polja, pa nalog u Firebase-u, pa Početna
        val button = findViewById<View>(R.id.btnRegister)
        button.setOnClickListener {
            if (validate()) {
                viewModel.register(
                    findViewById<EditText>(R.id.etName).text.toString(),
                    findViewById<EditText>(R.id.etEmail).text.toString(),
                    findViewById<EditText>(R.id.etPassword).text.toString()
                )
            }
        }

        viewModel.state.observe(this) { state ->
            button.isEnabled = state !is AuthState.Loading
            when (state) {
                is AuthState.Success -> {
                    Toast.makeText(this, R.string.toast_registered, Toast.LENGTH_SHORT).show()
                    val intent = Intent(this, HomeActivity::class.java)
                    intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                    startActivity(intent)
                }
                is AuthState.Failed ->
                    Toast.makeText(this, authErrorMessageRes(state.error), Toast.LENGTH_LONG).show()
                else -> Unit
            }
        }
    }

    /** Proverava polja i prikazuje poruku uz svako polje koje nije u redu. */
    private fun validate(): Boolean {
        val name = findViewById<EditText>(R.id.etName)
        val email = findViewById<EditText>(R.id.etEmail)
        val password = findViewById<EditText>(R.id.etPassword)
        val confirm = findViewById<EditText>(R.id.etConfirm)

        val results = listOf(
            name to name.showError(AuthValidator.name(name.text.toString())),
            email to email.showError(AuthValidator.email(email.text.toString())),
            password to password.showError(
                AuthValidator.newPassword(
                    password.text.toString(),
                    resources.getInteger(R.integer.min_password_length)
                )
            ),
            confirm to confirm.showError(
                AuthValidator.confirm(password.text.toString(), confirm.text.toString())
            )
        )
        // Fokus na prvo polje koje nije u redu
        results.firstOrNull { !it.second }?.first?.requestFocus()
        return results.all { it.second }
    }
}
