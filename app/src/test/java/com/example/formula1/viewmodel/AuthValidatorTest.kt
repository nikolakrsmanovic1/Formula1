package com.example.formula1.viewmodel

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/** Pravila za polja prijave i registracije (cista logika, bez Androida i mreze). */
class AuthValidatorTest {

    private val minPassword = 6

    @Test
    fun `ispravan email prolazi`() {
        assertNull(AuthValidator.email("ana@ftn.kg.ac.rs"))
    }

    @Test
    fun `email bez majmuna ne prolazi`() {
        assertEquals(FieldError.EMAIL_INVALID, AuthValidator.email("ana.ftn.rs"))
    }

    // Granica: najmanja dozvoljena lozinka ima 6 znakova
    @Test
    fun `lozinka od 5 znakova je prekratka`() {
        assertEquals(FieldError.PASSWORD_TOO_SHORT, AuthValidator.newPassword("abc12", minPassword))
    }

    @Test
    fun `lozinka od 6 znakova prolazi`() {
        assertNull(AuthValidator.newPassword("abc123", minPassword))
    }
}
