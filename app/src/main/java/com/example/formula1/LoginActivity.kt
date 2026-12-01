package com.example.formula1

import android.content.Intent
import android.os.Bundle
import android.util.Patterns
import android.view.View
import android.widget.EditText
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.example.formula1.data.ServiceLocator
import com.example.formula1.viewmodel.AuthState
import com.example.formula1.viewmodel.AuthViewModel
import com.example.formula1.viewmodel.ViewModelFactory

class LoginActivity : AppCompatActivity() {

    private val viewModel: AuthViewModel by viewModels {
        ViewModelFactory { AuthViewModel(ServiceLocator.authRepository) }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Vec prijavljen korisnik ide pravo na Pocetnu
        if (viewModel.currentUser() != null) {
            openHome()
            return
        }

        setContentView(R.layout.activity_login)
        applyInsets()

        val button = findViewById<View>(R.id.btnLogin)
        button.setOnClickListener {
            if (validate()) {
                viewModel.login(
                    findViewById<EditText>(R.id.etEmail).text.toString(),
                    findViewById<EditText>(R.id.etPassword).text.toString()
                )
            }
        }

        // Nemaš nalog? Registruj se -> Registracija
        findViewById<View>(R.id.tvRegister).setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
        }

        viewModel.state.observe(this) { state ->
            button.isEnabled = state !is AuthState.Loading
            when (state) {
                is AuthState.Success -> openHome()
                is AuthState.Failed ->
                    Toast.makeText(this, authErrorMessageRes(state.error), Toast.LENGTH_LONG).show()
                else -> Unit
            }
        }
    }

    private fun validate(): Boolean {
        val email = findViewById<EditText>(R.id.etEmail)
        val password = findViewById<EditText>(R.id.etPassword)
        var ok = true

        email.error = null
        if (email.text.isNullOrBlank()) {
            email.error = getString(R.string.error_required)
            ok = false
        } else if (!Patterns.EMAIL_ADDRESS.matcher(email.text.toString().trim()).matches()) {
            email.error = getString(R.string.error_email_invalid)
            ok = false
        }

        password.error = null
        if (password.text.isNullOrEmpty()) {
            password.error = getString(R.string.error_required)
            ok = false
        }
        return ok
    }

    private fun openHome() {
        val intent = Intent(this, HomeActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
    }
}
