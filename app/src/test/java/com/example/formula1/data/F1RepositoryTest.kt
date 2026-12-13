package com.example.formula1.data

import com.example.formula1.model.DataException
import com.example.formula1.model.ErrorKind
import com.example.formula1.testutil.FakeF1DataSource
import com.example.formula1.testutil.TestData
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** Repository sa lazanim izvorom podataka: bez interneta, uvek isti podaci. */
class F1RepositoryTest {

    private val source = FakeF1DataSource()
    private val repository = F1Repository(source)

    @Test
    fun `nepostojeca runda vraca null`() = runTest {
        source.raceList = listOf(TestData.race(1, 0))

        assertNull(repository.getRace(99))
    }

    @Test
    fun `prazan raspored vraca praznu listu`() = runTest {
        assertTrue(repository.getRaces().isEmpty())
    }

    @Test
    fun `lista trka se ucitava samo jednom`() = runTest {
        source.raceList = listOf(TestData.race(1, 0))

        repository.getRaces()
        repository.getRaces()

        assertEquals(1, source.racesCalls)
    }

    @Test
    fun `greska izvora stize kao DataException`() = runTest {
        source.error = ErrorKind.NETWORK

        val error = runCatching { repository.getRaces() }.exceptionOrNull()

        assertTrue(error is DataException)
        assertEquals(ErrorKind.NETWORK, (error as DataException).kind)
    }
}
