package com.fpfomento.adosmontecastelo

import android.app.Application
import android.content.res.Configuration
import android.util.Log

/**
 * Clase Application personalizada (T3, parte 2). Declarada en el AndroidManifest con android:name.
 * Código y comentarios generados con IA (Claude Code) y revisados por el autor.
 */
class AdosApplication : Application() {

    override fun onCreate() {
        super.onCreate()
        // Se ejecuta una sola vez al crearse el proceso, antes que cualquier Activity.
        Log.d(TAG, "Application.onCreate: proceso de la aplicación iniciado")
    }

    @Deprecated("Deprecado desde API 34; se mantiene porque lo pide la tarea y sigue invocándose")
    override fun onLowMemory() {
        super.onLowMemory()
        Log.w(TAG, "Application.onLowMemory: el sistema tiene poca memoria")
    }

    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        Log.d(TAG, "Application.onConfigurationChanged: orientación=${newConfig.orientation}")
    }

    private companion object {
        const val TAG = "ADOS_APP"
    }
}
