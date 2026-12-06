package com.example.formula1

import android.content.Context
import com.example.formula1.data.ServiceLocator

/**
 * Cuva omiljenog vozaca u SharedPreferences: njegov id sa API-ja (npr. "max_verstappen")
 * i ime, da se ime moze prikazati i bez interneta.
 *
 * Omiljeni vozac je vezan za prijavljenog korisnika: kljuc sadrzi njegov Firebase UID
 * (npr. "driver_id_AbC123"), pa svaki nalog ima svoj izbor, i na istom telefonu.
 */
object Favorites {
    private const val PREFS_NAME = "favorites"
    private const val KEY_ID = "driver_id"
    private const val KEY_NAME = "driver_name"
    private const val NO_USER = "guest"

    fun getId(context: Context): String? = prefs(context).getString(key(KEY_ID), null)

    fun getName(context: Context): String? = prefs(context).getString(key(KEY_NAME), null)

    fun set(context: Context, id: String, name: String) {
        prefs(context).edit().putString(key(KEY_ID), id).putString(key(KEY_NAME), name).apply()
    }

    fun clear(context: Context) {
        prefs(context).edit().remove(key(KEY_ID)).remove(key(KEY_NAME)).apply()
    }

    /** "driver_id" + UID prijavljenog korisnika. */
    private fun key(base: String): String {
        val uid = ServiceLocator.authRepository.currentUser()?.uid ?: NO_USER
        return "${base}_$uid"
    }

    private fun prefs(context: Context) =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
}
