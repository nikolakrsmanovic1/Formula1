package com.example.formula1.model

/** Prijavljeni korisnik, bez ikakvih Firebase tipova. */
data class AppUser(val uid: String, val name: String, val email: String)

/** Sta je moglo poci po zlu pri prijavi ili registraciji. */
enum class AuthError { INVALID_CREDENTIALS, EMAIL_IN_USE, WEAK_PASSWORD, NETWORK, UNKNOWN }

/** Jedina greska koju sloj za prijavu baca ostatku aplikacije (kao DataException za podatke). */
class AuthException(val error: AuthError, cause: Throwable? = null) : Exception(cause)
