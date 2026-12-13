package com.example.formula1.testutil

import com.example.formula1.data.auth.AuthDataSource
import com.example.formula1.model.AppUser
import com.example.formula1.model.AuthError
import com.example.formula1.model.AuthException
import kotlinx.coroutines.delay

/** Lazna prijava umesto Firebase-a: uspeh, greska ili spora mreza, po izboru testa. */
class FakeAuthDataSource : AuthDataSource {
    var user: AppUser? = null
    var error: AuthError? = null
    var delayMillis = 0L

    var loginCalls = 0
    var lastEmail: String? = null

    override fun currentUser(): AppUser? = user

    override suspend fun login(email: String, password: String): AppUser {
        loginCalls++
        lastEmail = email
        return answer(email)
    }

    override suspend fun register(name: String, email: String, password: String): AppUser {
        lastEmail = email
        return answer(email, name)
    }

    override fun logout() {
        user = null
    }

    private suspend fun answer(email: String, name: String = "Ana"): AppUser {
        if (delayMillis > 0) delay(delayMillis)
        error?.let { throw AuthException(it) }
        return AppUser(uid = "uid-1", name = name, email = email).also { user = it }
    }
}
