package com.example.formula1.viewmodel

/** Sta nije u redu sa jednim poljem. Ekran svaku vrstu pretvara u poruku iz strings.xml. */
enum class FieldError {
    REQUIRED,
    NAME_TOO_SHORT,
    NAME_INVALID,
    EMAIL_INVALID,
    PASSWORD_TOO_SHORT,
    PASSWORD_TOO_LONG,
    PASSWORD_HAS_SPACES,
    PASSWORD_WEAK,
    PASSWORD_MISMATCH
}

/**
 * Pravila za polja prijave i registracije. Cista Kotlin logika (bez Android klasa),
 * pa se lako testira. Vraca null kad je polje u redu.
 */
object AuthValidator {

    const val MIN_NAME_LENGTH = 2
    const val MAX_NAME_LENGTH = 50
    const val MAX_EMAIL_LENGTH = 254
    const val MAX_PASSWORD_LENGTH = 64

    private val NAME_PATTERN = Regex("^\\p{L}[\\p{L} .'-]*$")
    private val EMAIL_PATTERN = Regex("^[A-Za-z0-9._%+-]+@[A-Za-z0-9-]+(\\.[A-Za-z0-9-]+)*\\.[A-Za-z]{2,}$")

    fun name(value: String): FieldError? {
        val name = value.trim()
        return when {
            name.isEmpty() -> FieldError.REQUIRED
            name.length < MIN_NAME_LENGTH -> FieldError.NAME_TOO_SHORT
            name.length > MAX_NAME_LENGTH || !NAME_PATTERN.matches(name) -> FieldError.NAME_INVALID
            else -> null
        }
    }

    fun email(value: String): FieldError? {
        val email = value.trim()
        return when {
            email.isEmpty() -> FieldError.REQUIRED
            email.length > MAX_EMAIL_LENGTH || !EMAIL_PATTERN.matches(email) -> FieldError.EMAIL_INVALID
            else -> null
        }
    }

    /** Za prijavu je dovoljno da lozinka nije prazna (pravila vaze samo pri registraciji). */
    fun loginPassword(value: String): FieldError? =
        if (value.isEmpty()) FieldError.REQUIRED else null

    fun newPassword(value: String, minLength: Int): FieldError? = when {
        value.isEmpty() -> FieldError.REQUIRED
        value.any { it.isWhitespace() } -> FieldError.PASSWORD_HAS_SPACES
        value.length < minLength -> FieldError.PASSWORD_TOO_SHORT
        value.length > MAX_PASSWORD_LENGTH -> FieldError.PASSWORD_TOO_LONG
        !(value.any { it.isLetter() } && value.any { it.isDigit() }) -> FieldError.PASSWORD_WEAK
        else -> null
    }

    fun confirm(password: String, confirm: String): FieldError? = when {
        confirm.isEmpty() -> FieldError.REQUIRED
        confirm != password -> FieldError.PASSWORD_MISMATCH
        else -> null
    }
}
