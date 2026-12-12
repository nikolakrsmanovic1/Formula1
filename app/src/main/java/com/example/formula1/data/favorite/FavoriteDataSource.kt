package com.example.formula1.data.favorite

import com.example.formula1.model.FavoriteDriver

/**
 * Izvor omiljenog vozaca za jednog korisnika (po njegovom uid-u). Danas je to Firestore,
 * a u testu se moze ubaciti lazni izvor. Sve funkcije bacaju samo DataException.
 */
interface FavoriteDataSource {
    /** Sacuvani omiljeni vozac ili null ako ga korisnik nema. */
    suspend fun get(uid: String): FavoriteDriver?
    suspend fun set(uid: String, driver: FavoriteDriver)
    suspend fun clear(uid: String)
}
