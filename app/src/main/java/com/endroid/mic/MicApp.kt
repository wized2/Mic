package com.endroid.mic

import android.app.Application
import com.endroid.mic.data.SettingsRepository

class MicApp : Application() {
    lateinit var settingsRepository: SettingsRepository
        private set

    override fun onCreate() {
        super.onCreate()
        settingsRepository = SettingsRepository(this)
    }
}
