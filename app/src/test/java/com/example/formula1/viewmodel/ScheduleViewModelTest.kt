package com.example.formula1.viewmodel

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import com.example.formula1.data.F1Repository
import com.example.formula1.model.ErrorKind
import com.example.formula1.testutil.FakeF1DataSource
import com.example.formula1.testutil.MainDispatcherRule
import com.example.formula1.testutil.TestData
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

/** Ekran Raspored: lista trka sezone. */
@OptIn(ExperimentalCoroutinesApi::class)
class ScheduleViewModelTest {

    @get:Rule val instant = InstantTaskExecutorRule()
    @get:Rule val main = MainDispatcherRule()

    private val source = FakeF1DataSource()
    private val repository = F1Repository(source)

    @Test
    fun `sve trke sezone se prikazuju u listi`() = runTest {
        source.raceList = listOf(TestData.race(1, 0, "Prva"), TestData.race(2, 0, "Druga"))

        val items = (ScheduleViewModel(repository).state.value as UiState.Success).data

        assertEquals(listOf("Prva", "Druga"), items.map { it.name })
    }

    @Test
    fun `prazan raspored daje stanje Empty`() = runTest {
        source.raceList = emptyList()

        assertEquals(UiState.Empty, ScheduleViewModel(repository).state.value)
    }

    @Test
    fun `greska servera daje stanje Error`() = runTest {
        source.error = ErrorKind.SERVER

        assertEquals(UiState.Error(ErrorKind.SERVER), ScheduleViewModel(repository).state.value)
    }
}
