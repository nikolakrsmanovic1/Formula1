package com.example.formula1.viewmodel

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import com.example.formula1.data.F1Repository
import com.example.formula1.model.ErrorKind
import com.example.formula1.testutil.FakeF1DataSource
import com.example.formula1.testutil.MainDispatcherRule
import com.example.formula1.testutil.TestData
import com.example.formula1.testutil.TestData.DAY_MILLIS
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test

/** Pocetna: sledeca trka, top 3 i omiljeni vozac. */
@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModelTest {

    @get:Rule val instant = InstantTaskExecutorRule()
    @get:Rule val main = MainDispatcherRule()

    private val source = FakeF1DataSource()
    private val repository = F1Repository(source)

    private fun fiveDrivers() = listOf(
        TestData.driver(1, "norris", "Lando", "Norris"),
        TestData.driver(2, "piastri", "Oscar", "Piastri"),
        TestData.driver(3, "verstappen", "Max", "Verstappen"),
        TestData.driver(4, "leclerc", "Charles", "Leclerc"),
        TestData.driver(5, "russell", "George", "Russell")
    )

    @Test
    fun `sledeca trka je prva koja tek treba da se vozi`() = runTest {
        source.raceList = listOf(
            TestData.race(1, -7 * DAY_MILLIS),
            TestData.race(2, 3 * DAY_MILLIS),
            TestData.race(3, 10 * DAY_MILLIS)
        )

        val state = HomeViewModel(repository).nextRace.value

        assertEquals("Trka 2", (state as UiState.Success).data.name)
    }

    @Test
    fun `kad su sve trke odvozene nema sledece trke`() = runTest {
        source.raceList = listOf(TestData.race(1, -14 * DAY_MILLIS), TestData.race(2, -7 * DAY_MILLIS))

        assertEquals(UiState.Empty, HomeViewModel(repository).nextRace.value)
    }

    @Test
    fun `top 3 prikazuje samo prva tri vozaca`() = runTest {
        source.driverList = fiveDrivers()

        val top = (HomeViewModel(repository).top3.value as UiState.Success).data

        assertEquals(listOf("norris", "piastri", "verstappen"), top.map { it.id })
    }

    @Test
    fun `prazan poredak daje Empty za top 3`() = runTest {
        source.driverList = emptyList()

        assertEquals(UiState.Empty, HomeViewModel(repository).top3.value)
    }

    @Test
    fun `greska mreze se prikazuje i za trku i za top 3`() = runTest {
        source.error = ErrorKind.NETWORK

        val viewModel = HomeViewModel(repository)

        assertEquals(UiState.Error(ErrorKind.NETWORK), viewModel.nextRace.value)
        assertEquals(UiState.Error(ErrorKind.NETWORK), viewModel.top3.value)
    }

    @Test
    fun `omiljeni vozac se nalazi u poretku`() = runTest {
        source.driverList = fiveDrivers()
        val viewModel = HomeViewModel(repository)

        viewModel.setFavoriteId("leclerc")

        assertEquals("Charles Leclerc", viewModel.favorite.value?.title)
    }

    @Test
    fun `nepoznat omiljeni vozac daje null`() = runTest {
        source.driverList = fiveDrivers()
        val viewModel = HomeViewModel(repository)

        viewModel.setFavoriteId("nepostojeci")

        assertNull(viewModel.favorite.value)
    }
}
