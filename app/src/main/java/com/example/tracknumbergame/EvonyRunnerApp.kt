package com.example.tracknumbergame

import android.app.Application
import com.example.tracknumbergame.app.AppStateManager

class EvonyRunnerApp : Application() {
    override fun onCreate() {
        super.onCreate()
        AppStateManager.init(this)
    }
}

