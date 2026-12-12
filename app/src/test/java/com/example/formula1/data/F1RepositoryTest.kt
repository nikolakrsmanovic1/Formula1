package com.example.formula1.data

import com.example.formula1.model.DataException
import com.example.formula1.model.ErrorKind
import com.example.formula1.testutil.FakeF1DataSource
import com.example.formula1.testutil.TestData
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** Repository sa lazanim izvorom podataka: bez interneta, uvek isti podaci. */
class F1RepositoryTest {

    private val source = FakeF1DataSource()
    private val repository = F1Repository(source)

    @Test
    fun `trka se nalazi po rundi`() = runTest {
        source.raceList = listOf(TestData.race(1, 0, "Prva"), TestData.race(2, 0, "Druga"))

        assertEquals("Druga", repository.getRace(2)?.name)
    }

    @Test
    fun `nepostojeca runda vraca null`() = runTest {
        source.raceList = listOf(TestData.race(1, 0))

        assertNull(repository.getRace(99))
    }

    @Test
    fun `prazan raspored vraca praznu listu`() = runTest {
        assertTrue(repository.getRaces().isEmpty())
        assertNull(repository.getRace(1))
    }

    @Test
    fun `lista trka se ucitava samo jednom`() = runTest {
        source.raceList = listOf(TestData.race(1, 0))

        repository.getRaces()
        repository.getRaces()

        assertEquals(1, source.racesCalls)
    }

    @Test
    fun `vozaci tima su samo iz tog tima`() = runTest {
        source.driverList = listOf(
            TestData.driver(1, "norris", "Lando", "Norris", teamId = "mclaren"),
            TestData.driver(2, "verstappen", "Max", "Verstappen", teamId = "red_bull"),
            TestData.driver(3, "piastri", "Oscar", "Piastri", teamId = "mclaren")
        )

        val ids = repository.getDriversOfTeam("mclaren").map { it.driverId }

        assertEquals(listOf("norris", "piastri"), ids)
    }

    @Test
    fun `greska izvora stize kao DataException`() = runTest {
        source.error = ErrorKind.NETWORK

        val error = runCatching { repository.getRaces() }.exceptionOrNull()

        assertTrue(error is DataException)
        assertEquals(ErrorKind.NETWORK, (error as DataException).kind)
    }

    @Test
    fun `neuspesan poziv se ne pamti pa sledeci pokusaj uspeva`() = runTest {
        source.raceList = listOf(TestData.race(1, 0))
        source.error = ErrorKind.SERVER
        runCatching { repository.getRaces() }

        source.error = null

        assertEquals(1, repository.getRaces().size)
        assertEquals(2, source.racesCalls)
    }

    @Test
    fun `rezultati trke koja nije odrzana se ne pamte`() = runTest {
        source.resultList = emptyList()

        repository.getRaceResults(5)
        repository.getRaceResults(5)

        assertEquals(2, source.resultsCalls)
    }

    @Test
    fun `rezultati odrzane trke se pamte`() = runTest {
        source.resultList = listOf(TestData.result(1, "norris"))

        repository.getRaceResults(5)
        val again = repository.getRaceResults(5)

        assertEquals(1, source.resultsCalls)
        assertNotNull(again.firstOrNull())
    }
}
