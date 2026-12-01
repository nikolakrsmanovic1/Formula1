package com.example.formula1.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.formula1.data.auth.AuthRepository
import com.example.formula1.model.AppUser
import com.example.formula1.model.AuthError
import com.example.formula1.model.AuthException
import kotlinx.coroutines.launch

/** Stanje prijave ili registracije. */
sealed class AuthState {
    object Idle : AuthState()
    object Loading : AuthState()
    data class Success(val user: AppUser) : AuthState()
    data class Failed(val error: AuthError) : AuthState()
}

/** Zajednicki ViewModel za ekrane Prijava i Registracija. */
class AuthViewModel(private val repository: AuthRepository) : ViewModel() {

    private val _state = MutableLiveData<AuthState>(AuthState.Idle)
    val state: LiveData<AuthState> get() = _state

    fun currentUser(): AppUser? = repository.currentUser()

    fun login(email: String, password: String) = run { repository.login(email, password) }

    fun register(name: String, email: String, password: String) =
        run { repository.register(name, email, password) }

    fun logout() = repository.logout()

    private fun run(action: suspend () -> AppUser) {
        if (_state.value == AuthState.Loading) return
        viewModelScope.launch {
            _state.value = AuthState.Loading
            _state.value = try {
                AuthState.Success(action())
            } catch (e: AuthException) {
                AuthState.Failed(e.error)
            }
        }
    }
}
