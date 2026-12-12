package com.example.formula1

import android.content.Context
import android.util.Log
import com.example.formula1.data.ServiceLocator
import com.example.formula1.model.DataException
import com.example.formula1.model.FavoriteDriver
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeout

/**
 * Omiljeni vozac prijavljenog korisnika.
 *
 * Pravi izvor je Cloud Firestore (users/{uid}), pa se izbor prenosi na svaki uredjaj na kojem
 * se korisnik prijavi. Radi brzine i rada bez interneta, izbor se pamti i lokalno u
 * SharedPreferences (kljucevi sa uid-om, npr. "driver_id_AbC123"), pa ekrani ga citaju odmah.
 *
 * - set() / clear(): upisuju lokalno i u pozadini salju u Firestore.
 * - sync(): preuzima izbor iz Firestore-a i osvezava lokalnu kopiju (zove se na Pocetnoj).
 */
object Favorites {
    private const val PREFS_NAME = "favorites"
    private const val KEY_ID = "driver_id"
    private const val KEY_NAME = "driver_name"
    private const val KEY_SYNCED = "synced"
    private const val NO_USER = "guest"
    private const val TAG = "F1"
    private const val SYNC_TIMEOUT_MILLIS = 8000L

    // Slanje u Firestore ne sme da zavisi od ekrana (korisnik moze odmah da ga zatvori)
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    fun getId(context: Context): String? = prefs(context).getString(key(KEY_ID), null)

    fun getName(context: Context): String? = prefs(context).getString(key(KEY_NAME), null)

    fun set(context: Context, id: String, name: String) {
        writeLocal(context, FavoriteDriver(id, name))
        val uid = currentUid() ?: return
        launchRemote { ServiceLocator.favoriteRepository.save(uid, FavoriteDriver(id, name)) }
    }

    fun clear(context: Context) {
        writeLocal(context, null)
        val uid = currentUid() ?: return
        launchRemote { ServiceLocator.favoriteRepository.clear(uid) }
    }

    /**
     * Usaglasava lokalni izbor sa Firestore-om. Vraca true ako se lokalni izbor promenio
     * (ekran tada treba da se osvezi). Bez interneta ne menja nista.
     */
    suspend fun sync(context: Context): Boolean {
        val uid = currentUid() ?: return false
        val id = getId(context)
        val local = if (id == null) null else FavoriteDriver(id, getName(context).orEmpty())
        val neverSynced = !prefs(context).getBoolean(key(KEY_SYNCED), false)
        val merged = try {
            withTimeout(SYNC_TIMEOUT_MILLIS) {
                ServiceLocator.favoriteRepository.sync(uid, local, neverSynced)
            }
        } catch (e: TimeoutCancellationException) {
            return false
        } catch (e: DataException) {
            return false
        }
        prefs(context).edit().putBoolean(key(KEY_SYNCED), true).apply()
        if (merged == local) return false
        writeLocal(context, merged)
        return true
    }

    private fun writeLocal(context: Context, driver: FavoriteDriver?) {
        val editor = prefs(context).edit()
        if (driver == null) {
            editor.remove(key(KEY_ID)).remove(key(KEY_NAME))
        } else {
            editor.putString(key(KEY_ID), driver.id).putString(key(KEY_NAME), driver.name)
        }
        editor.apply()
    }

    private fun launchRemote(block: suspend () -> Unit) {
        scope.launch {
            try {
                block()
            } catch (e: DataException) {
                Log.e(TAG, "Omiljeni vozac nije poslat u Firestore", e)
            }
        }
    }

    private fun currentUid(): String? = ServiceLocator.authRepository.currentUser()?.uid

    /** "driver_id" + UID prijavljenog korisnika. */
    private fun key(base: String): String = "${base}_${currentUid() ?: NO_USER}"

    private fun prefs(context: Context) =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
}
