package com.example.formula1

import android.content.Context
import androidx.appcompat.app.AppCompatDelegate
import androidx.annotation.StringRes

/** Teme koje korisnik moze da izabere u Profilu. */
enum class ThemeMode(val key: String, val nightMode: Int, @StringRes val labelRes: Int) {
    LIGHT("light", AppCompatDelegate.MODE_NIGHT_NO, R.string.theme_light),
    DARK("dark", AppCompatDelegate.MODE_NIGHT_YES, R.string.theme_dark),
    SYSTEM("system", AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM, R.string.theme_system);

    companion object {
        /** Nepoznata ili prazna vrednost daje tamnu temu (tako je aplikacija i do sada izgledala). */
        fun fromKey(key: String?): ThemeMode = entries.firstOrNull { it.key == key } ?: DARK
    }
}

/**
 * Izabrana tema se pamti u SharedPreferences i primenjuje pri pokretanju aplikacije (F1App).
 * Boje za svetlu temu su u values/colors.xml, a za tamnu u values-night/colors.xml.
 */
object ThemeSettings {
    private const val PREFS_NAME = "settings"
    private const val KEY_THEME = "theme"

    fun get(context: Context): ThemeMode =
        ThemeMode.fromKey(prefs(context).getString(KEY_THEME, null))

    /** Cuva izbor i odmah ga primenjuje (otvoreni ekran se sam ponovo iscrta). */
    fun set(context: Context, mode: ThemeMode) {
        prefs(context).edit().putString(KEY_THEME, mode.key).apply()
        AppCompatDelegate.setDefaultNightMode(mode.nightMode)
    }

    /** Poziva se jednom pri startu aplikacije. */
    fun apply(context: Context) {
        AppCompatDelegate.setDefaultNightMode(get(context).nightMode)
    }

    private fun prefs(context: Context) =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
}
