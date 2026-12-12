package com.example.formula1.viewmodel

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/** Pravila za polja prijave i registracije (cista logika, bez Androida i mreze). */
class AuthValidatorTest {

    private val minPassword = 6

    // ---------- email
    @Test
    fun `ispravan email prolazi`() {
        assertNull(AuthValidator.email("ana@ftn.kg.ac.rs"))
    }

    @Test
    fun `email bez majmuna ne prolazi`() {
        assertEquals(FieldError.EMAIL_INVALID, AuthValidator.email("ana.ftn.rs"))
    }

    @Test
    fun `email bez domena ne prolazi`() {
        assertEquals(FieldError.EMAIL_INVALID, AuthValidator.email("ana@"))
        assertEquals(FieldError.EMAIL_INVALID, AuthValidator.email("ana@ftn"))
    }

    @Test
    fun `prazan email trazi unos`() {
        assertEquals(FieldError.REQUIRED, AuthValidator.email(""))
        assertEquals(FieldError.REQUIRED, AuthValidator.email("    "))
    }

    @Test
    fun `razmaci oko emaila se ignorisu`() {
        assertNull(AuthValidator.email("  ana@ftn.rs  "))
    }

    // ---------- lozinka (granica izmedju 5 i 6 znakova)
    @Test
    fun `lozinka od 5 znakova je prekratka`() {
        assertEquals(FieldError.PASSWORD_TOO_SHORT, AuthValidator.newPassword("abc12", minPassword))
    }

    @Test
    fun `lozinka od 6 znakova prolazi`() {
        assertNull(AuthValidator.newPassword("abc123", minPassword))
    }

    @Test
    fun `lozinka bez cifre je slaba`() {
        assertEquals(FieldError.PASSWORD_WEAK, AuthValidator.newPassword("abcdefgh", minPassword))
    }

    @Test
    fun `lozinka sa razmakom ne prolazi`() {
        assertEquals(FieldError.PASSWORD_HAS_SPACES, AuthValidator.newPassword("abc 1234", minPassword))
    }

    @Test
    fun `lozinka od 64 znaka prolazi a od 65 je predugacka`() {
        val sixtyFour = "a1" + "x".repeat(62)
        assertNull(AuthValidator.newPassword(sixtyFour, minPassword))
        assertEquals(FieldError.PASSWORD_TOO_LONG, AuthValidator.newPassword(sixtyFour + "x", minPassword))
    }

    @Test
    fun `za prijavu je dovoljna bilo koja neprazna lozinka`() {
        assertNull(AuthValidator.loginPassword("a"))
        assertEquals(FieldError.REQUIRED, AuthValidator.loginPassword(""))
    }

    @Test
    fun `potvrda lozinke mora da se poklapa`() {
        assertNull(AuthValidator.confirm("abc123", "abc123"))
        assertEquals(FieldError.PASSWORD_MISMATCH, AuthValidator.confirm("abc123", "abc124"))
        assertEquals(FieldError.REQUIRED, AuthValidator.confirm("abc123", ""))
    }

    // ---------- ime (granice 1/2 i 50/51 slova)
    @Test
    fun `ime od 1 slova je prekratko a od 2 prolazi`() {
        assertEquals(FieldError.NAME_TOO_SHORT, AuthValidator.name("A"))
        assertNull(AuthValidator.name("Al"))
    }

    @Test
    fun `ime od 51 slova je predugacko`() {
        assertNull(AuthValidator.name("A" + "a".repeat(49)))
        assertEquals(FieldError.NAME_INVALID, AuthValidator.name("A" + "a".repeat(50)))
    }

    @Test
    fun `ime sa ciframa nije ispravno`() {
        assertEquals(FieldError.NAME_INVALID, AuthValidator.name("Ana1"))
    }
}
