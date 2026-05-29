package io.github.pandaakira.opencodeandroid

import android.app.Application
import io.github.pandaakira.opencodeandroid.data.Settings
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob

class OpenCodeApp : Application() {
    lateinit var settings: Settings
        private set

    val appScope = CoroutineScope(SupervisorJob() + Dispatchers.Main)

    override fun onCreate() {
        super.onCreate()
        settings = Settings(this)
    }
}
