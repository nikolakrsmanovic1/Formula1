package com.example.formula1

import android.app.Application
import com.example.formula1.data.ServiceLocator
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/** Pokrece se pre svih ekrana; ovde sklapamo sloj podataka i pocinjemo da ga zagrevamo. */
class F1App : Application() {
    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.Main)

    override fun onCreate() {
        super.onCreate()
        // Tema (svetla/tamna) mora da se postavi pre nego sto se ijedan ekran otvori
        ThemeSettings.apply(this)
        ServiceLocator.init(this)
        // U pozadini ucitamo spisak, poredak i sampione, da ekrani posle budu brzi
        appScope.launch { ServiceLocator.repository.warmUp() }
    }
}
