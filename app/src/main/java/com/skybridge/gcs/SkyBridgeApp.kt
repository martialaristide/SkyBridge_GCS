package com.skybridge.gcs

import android.app.Application
import android.content.Context
import android.util.Log
import dagger.hilt.android.HiltAndroidApp

/**
 * Application principale de SkyBridge GCS.
 * Note: Helper.install() du SDK DJI est commenté — sera réactivé quand le SDK DJI
 * est configuré avec la clé API dans gradle.properties (DJI_SDK_KEY).
 * En attendant, DjiDroneController utilise une simulation (mock) réaliste.
 */
@HiltAndroidApp
class SkyBridgeApp : Application() {

    override fun attachBaseContext(base: Context) {
        super.attachBaseContext(base)
        // SDK DJI Helper — décommenter quand le SDK DJI est activé:
        // com.secneo.sdk.Helper.install(this)
    }

    override fun onCreate() {
        super.onCreate()
        Log.d("SkyBridgeApp", "SkyBridge GCS démarré (mode simulation)")
    }
}