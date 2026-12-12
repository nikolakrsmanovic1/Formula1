package com.example.formula1.viewmodel

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import com.example.formula1.data.auth.AuthRepository
import com.example.formula1.model.AuthError
import com.example.formula1.testutil.FakeAuthDataSource
import com.example.formula1.testutil.MainDispatcherRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.currentTime
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

/** Ekran prijave i registracije bez Firebase-a i bez pravog cekanja. */
@OptIn(ExperimentalCoroutinesApi::class)
class AuthViewModelTest {

    @get:Rule val instant = InstantTaskExecutorRule()
    @get:Rule val main = MainDispatcherRule()

    private val source = FakeAuthDataSource()
    private val viewModel = AuthViewModel(AuthRepository(source))

    @Test
    fun `pocetno stanje je Idle`() {
        assertEquals(AuthState.Idle, viewModel.state.value)
    }

    @Test
    fun `uspesna prijava prolazi kroz Loading`() = runTest {
        source.delayMillis = 1500

        viewModel.login("ana@ftn.rs", "abc123")
        assertEquals(AuthState.Loading, viewModel.state.value)

        advanceUntilIdle()
        val state = viewModel.state.value
        assertTrue(state is AuthState.Success)
        assertEquals("ana@ftn.rs", (state as AuthState.Success).user.email)
        assertEquals(1500, currentTime)   // virtuelno vreme, test traje milisekunde
    }

    @Test
    fun `pogresna lozinka daje gresku INVALID_CREDENTIALS`() = runTest {
        source.error = AuthError.INVALID_CREDENTIALS

        viewModel.login("ana@ftn.rs", "pogresna1")

        assertEquals(AuthState.Failed(AuthError.INVALID_CREDENTIALS), viewModel.state.value)
    }

    @Test
    fun `bez mreze stize greska NETWORK`() = runTest {
        source.error = AuthError.NETWORK

        viewModel.login("ana@ftn.rs", "abc123")

        assertEquals(AuthState.Failed(AuthError.NETWORK), viewModel.state.value)
    }

    @Test
    fun `registracija sa zauzetim emailom daje EMAIL_IN_USE`() = runTest {
        source.error = AuthError.EMAIL_IN_USE

        viewModel.register("Ana", "ana@ftn.rs", "abc123")

        assertEquals(AuthState.Failed(AuthError.EMAIL_IN_USE), viewModel.state.value)
    }

    @Test
    fun `drugi klik dok prijava traje se ignorise`() = runTest {
        source.delayMillis = 1000

        viewModel.login("ana@ftn.rs", "abc123")
        viewModel.login("ana@ftn.rs", "abc123")
        advanceUntilIdle()

        assertEquals(1, source.loginCalls)
    }

    @Test
    fun `razmaci oko emaila se skidaju pre slanja`() = runTest {
        viewModel.login("  ana@ftn.rs ", "abc123")

        assertEquals("ana@ftn.rs", source.lastEmail)
    }
}
