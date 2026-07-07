package com.example.nexora

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class NexoraApp : Application() {
    override fun onCreate() {
        super.onCreate()
        // Initialize things here if needed
    }
}
