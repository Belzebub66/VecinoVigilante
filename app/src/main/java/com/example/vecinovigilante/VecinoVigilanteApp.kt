package com.example.vecinovigilante

import android.app.Application
import android.content.Context
import dagger.hilt.android.HiltAndroidApp
import org.osmdroid.config.Configuration
import java.io.File

@HiltAndroidApp
class VecinoVigilanteApp : Application() {
    override fun onCreate() {
        super.onCreate()

        // Configuración de OpenStreetMap para cumplir con la política de uso de OSM
        val config = Configuration.getInstance()
        val prefs = getSharedPreferences("osmdroid_prefs", Context.MODE_PRIVATE)
        config.load(this, prefs)
        config.userAgentValue = "VecinoVigilanteApp/1.0 (contact: support@vecinovigilante.org; Android)"
        config.osmdroidBasePath = cacheDir
        config.osmdroidTileCache = File(cacheDir, "osmdroid/tiles")
    }
}
