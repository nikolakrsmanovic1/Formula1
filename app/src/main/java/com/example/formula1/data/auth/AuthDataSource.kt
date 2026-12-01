package com.example.formula1.data.auth

import com.example.formula1.model.AppUser

/** Izvor prijave. Danas je to Firebase, ali ostatak aplikacije to ne zna. */
interface AuthDataSource {
    fun currentUser(): AppUser?
    suspend fun login(email: String, password: String): AppUser
    suspend fun register(name: String, email: String, password: String): AppUser
    fun logout()
}
