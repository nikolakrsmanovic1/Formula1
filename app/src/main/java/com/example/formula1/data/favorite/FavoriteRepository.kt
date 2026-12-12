package com.example.formula1.data.favorite

import com.example.formula1.model.FavoriteDriver

class FavoriteRepository(private val source: FavoriteDataSource) {

    suspend fun save(uid: String, driver: FavoriteDriver) = source.set(uid, driver)

    suspend fun clear(uid: String) = source.clear(uid)

    /**
     * Usaglasava ono sto je sacuvano na telefonu (local) sa Firestore-om i vraca konacan izbor.
     * - Ako ga Firestore ima, on pobedjuje (to je izbor sa drugog uredjaja).
     * - Ako ga Firestore nema, a ovaj telefon ga je do sada samo lokalno pamtio (prvo
     *   usaglasavanje), izbor se otprema u Firestore.
     * - Ako ga Firestore nema, a telefon je vec bio usaglasen, izbor je uklonjen na drugom
     *   uredjaju, pa se uklanja i ovde (vraca null).
     */
    suspend fun sync(uid: String, local: FavoriteDriver?, neverSynced: Boolean): FavoriteDriver? {
        val remote = source.get(uid)
        if (remote != null) return remote
        if (local != null && neverSynced) {
            source.set(uid, local)
            return local
        }
        return null
    }
}
