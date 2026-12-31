package io.github.jqssun.airplay

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class AirPlayApp : Application() {
    override fun onCreate() {
        super.onCreate()
        val settings = getSharedPreferences(Prefs.NAME, MODE_PRIVATE)
        if (settings.getString(Prefs.SERVER_NAME, null) == "FireMirror") {
            settings.edit().putString(Prefs.SERVER_NAME, Prefs.DEF_SERVER_NAME).apply()
        }
    }
}
