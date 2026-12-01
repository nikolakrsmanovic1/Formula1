package com.example.formula1.data.auth

import com.example.formula1.model.AppUser

class AuthRepository(private val source: AuthDataSource) {

    fun currentUser(): AppUser? = source.currentUser()

    suspend fun login(email: String, password: String): AppUser =
        source.login(email.trim(), password)

    suspend fun register(name: String, email: String, password: String): AppUser =
        source.register(name.trim(), email.trim(), password)

    fun logout() = source.logout()
}
