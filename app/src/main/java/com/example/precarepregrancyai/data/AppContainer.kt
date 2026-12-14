package com.example.precarepregrancyai.data

import android.content.Context
import com.example.precarepregrancyai.network.ApiClient

/** Manual dependency injection: one instance of each service for the whole app. */
class AppContainer(context: Context) {
    private val appContext = context.applicationContext
    val session = SessionStore(appContext)
    val preferences = AppPreferences(appContext)
    val apiClient = ApiClient(session)
    val repository = PreCareRepository(apiClient, session, appContext.contentResolver)
    val location = LocationProvider(appContext)
}
