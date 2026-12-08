package com.example.formula1.data.favorite

import android.util.Log
import com.example.formula1.model.DataException
import com.example.formula1.model.ErrorKind
import com.example.formula1.model.FavoriteDriver
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.tasks.await
import kotlin.coroutines.cancellation.CancellationException

/**
 * Omiljeni vozac u Cloud Firestore-u: dokument users/{uid} sa poljima
 * favoriteDriverId i favoriteDriverName.
 */
class FirestoreFavoriteDataSource(
    private val db: FirebaseFirestore = FirebaseFirestore.getInstance()
) : FavoriteDataSource {

    private fun document(uid: String) = db.collection(COLLECTION).document(uid)

    override suspend fun get(uid: String): FavoriteDriver? = call {
        val snapshot = document(uid).get().await()
        val id = snapshot.getString(FIELD_ID)
        if (id.isNullOrBlank()) null else FavoriteDriver(id, snapshot.getString(FIELD_NAME).orEmpty())
    }

    override suspend fun set(uid: String, driver: FavoriteDriver) = call {
        val data = mapOf(FIELD_ID to driver.id, FIELD_NAME to driver.name)
        document(uid).set(data, SetOptions.merge()).await()
        Unit
    }

    override suspend fun clear(uid: String) = call {
        val data = mapOf(FIELD_ID to FieldValue.delete(), FIELD_NAME to FieldValue.delete())
        document(uid).set(data, SetOptions.merge()).await()
        Unit
    }

    private suspend fun <T> call(block: suspend () -> T): T = try {
        block()
    } catch (e: CancellationException) {
        throw e
    } catch (e: FirebaseNetworkException) {
        Log.e(TAG, "Firestore: nema mreze", e)
        throw DataException(ErrorKind.NETWORK, e)
    } catch (e: FirebaseFirestoreException) {
        Log.e(TAG, "Firestore greska: ${e.code}", e)
        val kind = if (e.code == FirebaseFirestoreException.Code.UNAVAILABLE) ErrorKind.NETWORK else ErrorKind.SERVER
        throw DataException(kind, e)
    } catch (e: Exception) {
        Log.e(TAG, "Neocekivana greska", e)
        throw DataException(ErrorKind.UNKNOWN, e)
    }

    private companion object {
        const val TAG = "F1"
        const val COLLECTION = "users"
        const val FIELD_ID = "favoriteDriverId"
        const val FIELD_NAME = "favoriteDriverName"
    }
}
