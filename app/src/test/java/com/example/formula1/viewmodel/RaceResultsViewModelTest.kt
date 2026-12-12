package com.example.formula1.viewmodel

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import com.example.formula1.data.F1Repository
import com.example.formula1.model.ErrorKind
import com.example.formula1.testutil.FakeF1DataSource
import com.example.formula1.testutil.MainDispatcherRule
import com.example.formula1.testutil.TestData.result
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

/** Ekran Rezultati trke: plasman od prvog do poslednjeg mesta. */
@OptIn(ExperimentalCoroutinesApi::class)
class RaceResultsViewModelTest {

    @get:Rule val instant = InstantTaskExecutorRule()
    @get:Rule val main = MainDispatcherRule()

    private val source = FakeF1DataSource()
    private val repository = F1Repository(source)

    private fun items(): List<ResultItem> {
        val viewModel = RaceResultsViewModel(repository, round = 5)
        return (viewModel.state.value as UiState.Success).data
    }

    @Test
    fun `rezultati idu od prvog do poslednjeg mesta`() = runTest {
        source.resultList = listOf(result(1, "norris"), result(2, "piastri"), result(3, "leclerc"))

        assertEquals(listOf(1, 2, 3), items().map { it.position })
        assertEquals(listOf("NORRIS", "PIASTRI", "LECLERC"), items().map { it.driverName })
    }

    @Test
    fun `trka koja nije odrzana daje stanje Empty`() = runTest {
        source.resultList = emptyList()

        val viewModel = RaceResultsViewModel(repository, round = 24)

        assertEquals(UiState.Empty, viewModel.state.value)
    }

    @Test
    fun `pobednik ima vreme a ostali zaostatak`() = runTest {
        source.resultList = listOf(
            result(1, "norris", time = "1:30:13.000", points = "25"),
            result(2, "piastri", time = "+5.123", points = "18")
        )

        assertEquals("1:30:13.000", items()[0].detail)
        assertEquals("+5.123", items()[1].detail)
    }

    @Test
    fun `vozac koji je odustao ima oznaku RETIRED i razlog`() = runTest {
        source.resultList = listOf(
            result(1, "norris", time = "1:30:13.000"),
            result(2, "piastri", positionText = "R", status = "Collision")
        )

        val retired = items()[1]

        assertEquals(ResultMarker.RETIRED, retired.marker)
        assertEquals("Collision", retired.detail)
    }

    @Test
    fun `diskvalifikovan vozac ima oznaku DISQUALIFIED`() = runTest {
        source.resultList = listOf(result(1, "norris", positionText = "D", status = "Disqualified"))

        assertEquals(ResultMarker.DISQUALIFIED, items()[0].marker)
    }

    @Test
    fun `greska servera daje stanje Error`() = runTest {
        source.error = ErrorKind.SERVER

        val viewModel = RaceResultsViewModel(repository, round = 5)

        assertEquals(UiState.Error(ErrorKind.SERVER), viewModel.state.value)
    }

    @Test
    fun `dok traje ucitavanje stanje je Loading`() = runTest {
        source.resultList = listOf(result(1, "norris"))
        source.delayMillis = 2000

        val viewModel = RaceResultsViewModel(repository, round = 5)
        assertEquals(UiState.Loading, viewModel.state.value)

        advanceUntilIdle()
        assertTrue(viewModel.state.value is UiState.Success<*>)
    }
}
