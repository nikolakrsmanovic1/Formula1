package com.example.formula1

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.example.formula1.data.ServiceLocator
import com.example.formula1.viewmodel.AuthViewModel
import com.example.formula1.viewmodel.ViewModelFactory

class ProfileActivity : AppCompatActivity() {

    private val viewModel: AuthViewModel by viewModels {
        ViewModelFactory { AuthViewModel(ServiceLocator.authRepository) }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_profile)
        applyInsets()

        // Strelica nazad -> vraća na Početnu
        findViewById<View>(R.id.btnBack).setOnClickListener { finish() }

        // Tema: dodir otvara izbor Svetla / Tamna / Prema sistemu
        findViewById<View>(R.id.settingRow1).setOnClickListener { showThemeDialog() }

        // Omiljeni vozac: otvara ga ako je izabran, a ako nije vodi na Poredak
        findViewById<View>(R.id.settingRow2).setOnClickListener {
            val favoriteId = Favorites.getId(this)
            if (favoriteId == null) {
                startActivity(Intent(this, StandingsActivity::class.java))
            } else {
                openDriver(favoriteId)
            }
        }

        // Ime i e-mail prijavljenog korisnika
        viewModel.currentUser()?.let { user ->
            findViewById<TextView>(R.id.tvProfileName).text =
                user.name.ifBlank { getString(R.string.profile_name) }
            findViewById<TextView>(R.id.tvProfileEmail).text = user.email
        }

        // Odjavi se -> Prijava (briše istoriju ekrana)
        findViewById<View>(R.id.btnLogout).setOnClickListener {
            viewModel.logout()
            val intent = Intent(this, LoginActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
        }
    }

    /** Osvezava red Omiljeni vozac kad se vratimo sa drugog ekrana. */
    override fun onResume() {
        super.onResume()
        val themeRow = findViewById<View>(R.id.settingRow1)
        themeRow.findViewById<TextView>(R.id.tvSettingTitle).setText(R.string.setting_theme)
        themeRow.findViewById<TextView>(R.id.tvSettingValue).setText(ThemeSettings.get(this).labelRes)

        val row = findViewById<View>(R.id.settingRow2)
        row.findViewById<TextView>(R.id.tvSettingTitle).setText(R.string.setting_favorite)
        row.findViewById<TextView>(R.id.tvSettingValue).text =
            Favorites.getName(this) ?: getString(R.string.setting_favorite_none)
    }

    private fun showThemeDialog() {
        val modes = ThemeMode.entries
        val labels = modes.map { getString(it.labelRes) }.toTypedArray()
        AlertDialog.Builder(this)
            .setTitle(R.string.theme_dialog_title)
            .setSingleChoiceItems(labels, modes.indexOf(ThemeSettings.get(this))) { dialog, which ->
                dialog.dismiss()
                // Primena teme sama ponovo iscrta ekran
                ThemeSettings.set(this, modes[which])
            }
            .show()
    }
}
