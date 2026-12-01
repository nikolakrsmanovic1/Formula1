package com.example.formula1.data.auth

import android.util.Log
import com.example.formula1.model.AppUser
import com.example.formula1.model.AuthError
import com.example.formula1.model.AuthException
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.UserProfileChangeRequest
import kotlinx.coroutines.tasks.await
import kotlin.coroutines.cancellation.CancellationException

/** Prijava i registracija preko Firebase Authentication (email + lozinka). */
class FirebaseAuthDataSource(
    private val auth: FirebaseAuth = FirebaseAuth.getInstance()
) : AuthDataSource {

    override fun currentUser(): AppUser? = auth.currentUser?.toAppUser()

    override suspend fun login(email: String, password: String): AppUser = call {
        val user = auth.signInWithEmailAndPassword(email, password).await().user
        user?.toAppUser() ?: throw AuthException(AuthError.UNKNOWN)
    }

    override suspend fun register(name: String, email: String, password: String): AppUser = call {
        val user = auth.createUserWithEmailAndPassword(email, password).await().user
            ?: throw AuthException(AuthError.UNKNOWN)
        // Ime se upisuje u profil naloga; ako to ne uspe, nalog je ipak napravljen.
        try {
            val request = UserProfileChangeRequest.Builder().setDisplayName(name).build()
            user.updateProfile(request).await()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Ime nije upisano u profil", e)
        }
        auth.currentUser?.toAppUser() ?: user.toAppUser()
    }

    override fun logout() = auth.signOut()

    /** Firebase izuzetke pretvara u nasu AuthException, da ostatak aplikacije ne zna za Firebase. */
    private suspend fun <T> call(block: suspend () -> T): T = try {
        block()
    } catch (e: CancellationException) {
        throw e
    } catch (e: AuthException) {
        throw e
    } catch (e: Exception) {
        Log.e(TAG, "Greska pri prijavi", e)
        throw AuthException(e.toAuthError(), e)
    }

    private fun Exception.toAuthError(): AuthError = when (this) {
        is FirebaseAuthInvalidCredentialsException,
        is FirebaseAuthInvalidUserException -> AuthError.INVALID_CREDENTIALS
        is FirebaseAuthUserCollisionException -> AuthError.EMAIL_IN_USE
        is FirebaseAuthWeakPasswordException -> AuthError.WEAK_PASSWORD
        is FirebaseNetworkException -> AuthError.NETWORK
        else -> AuthError.UNKNOWN
    }

    private fun FirebaseUser.toAppUser() = AppUser(
        uid = uid,
        name = displayName.orEmpty(),
        email = email.orEmpty()
    )

    private companion object {
        const val TAG = "F1Auth"
    }
}
