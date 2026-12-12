package com.example.formula1.data

import com.example.formula1.data.favorite.FavoriteDataSource
import com.example.formula1.data.favorite.FavoriteRepository
import com.example.formula1.model.FavoriteDriver
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/** Lazni Firestore: mapa uid -> omiljeni vozac. */
class FakeFavoriteDataSource : FavoriteDataSource {
    val db = HashMap<String, FavoriteDriver>()
    override suspend fun get(uid: String): FavoriteDriver? = db[uid]
    override suspend fun set(uid: String, driver: FavoriteDriver) {
        db[uid] = driver
    }
    override suspend fun clear(uid: String) {
        db.remove(uid)
    }
}

/** Usaglasavanje omiljenog vozaca izmedju telefona i Firestore-a. */
class FavoriteRepositoryTest {

    private val cloud = FakeFavoriteDataSource()
    private val repository = FavoriteRepository(cloud)

    private val max = FavoriteDriver("max_verstappen", "Max Verstappen")
    private val lando = FavoriteDriver("norris", "Lando Norris")

    @Test
    fun `prvo usaglasavanje otprema lokalni izbor u oblak`() = runTest {
        val result = repository.sync("u1", local = max, neverSynced = true)

        assertEquals(max, result)
        assertEquals(max, cloud.db["u1"])
    }

    @Test
    fun `izbor iz oblaka pobedjuje lokalni`() = runTest {
        cloud.db["u1"] = max

        val result = repository.sync("u1", local = lando, neverSynced = false)

        assertEquals(max, result)
    }

    @Test
    fun `izbor uklonjen na drugom uredjaju se uklanja i ovde`() = runTest {
        val result = repository.sync("u1", local = max, neverSynced = false)

        assertNull(result)
    }

    @Test
    fun `novi nalog bez izbora ostaje bez izbora`() = runTest {
        assertNull(repository.sync("u2", local = null, neverSynced = true))
        assertNull(cloud.db["u2"])
    }

    @Test
    fun `svaki korisnik ima svog omiljenog vozaca`() = runTest {
        repository.save("u1", max)
        repository.save("u2", lando)

        assertEquals(max, cloud.db["u1"])
        assertEquals(lando, cloud.db["u2"])
    }

    @Test
    fun `brisanje uklanja izbor samo tom korisniku`() = runTest {
        repository.save("u1", max)
        repository.save("u2", lando)

        repository.clear("u1")

        assertNull(cloud.db["u1"])
        assertEquals(lando, cloud.db["u2"])
    }
}
