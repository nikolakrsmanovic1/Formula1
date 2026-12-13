package com.example.formula1.viewmodel

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import com.example.formula1.data.auth.AuthRepository
import com.example.formula1.model.AuthError
import com.example.formula1.testutil.FakeAuthDataSource
import com.example.formula1.testutil.MainDispatcherRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

/** Ekran prijave bez Firebase-a i bez pravog cekanja. */
@OptIn(ExperimentalCoroutinesApi::class)
class AuthViewModelTest {

    @get:Rule val instant = InstantTaskExecutorRule()
    @get:Rule val main = MainDispatcherRule()

    private val source = FakeAuthDataSource()
    private val viewModel = AuthViewModel(AuthRepository(source))

    @Test
    fun `uspesna prijava prolazi kroz Loading`() = runTest {
        source.delayMillis = 1500

        viewModel.login("ana@ftn.rs", "abc123")
        assertEquals(AuthState.Loading, viewModel.state.value)

        advanceUntilIdle()
        assertTrue(viewModel.state.value is AuthState.Success)
    }

    @Test
    fun `pogresna lozinka daje gresku INVALID_CREDENTIALS`() = runTest {
        source.error = AuthError.INVALID_CREDENTIALS

        viewModel.login("ana@ftn.rs", "pogresna1")

        assertEquals(AuthState.Failed(AuthError.INVALID_CREDENTIALS), viewModel.state.value)
    }
}
