package com.example.precarepregrancyai

import android.app.Application
import com.example.precarepregrancyai.data.AppContainer

class PreCareApplication : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
