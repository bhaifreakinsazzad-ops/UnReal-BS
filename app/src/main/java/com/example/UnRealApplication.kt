package com.example

import android.app.Application
import com.example.data.local.SessionPreferences
import com.example.data.local.UnRealDatabase
import com.example.data.remote.AiServiceClient
import com.example.data.repository.UnRealRepository

class UnRealApplication : Application() {
    val database: UnRealDatabase by lazy { UnRealDatabase.getInstance(this) }
    val sessionPreferences: SessionPreferences by lazy { SessionPreferences(this) }
    val aiServiceClient: AiServiceClient by lazy { AiServiceClient() }
    val repository: UnRealRepository by lazy {
        UnRealRepository(
            dao = database.dao(),
            prefs = sessionPreferences,
            aiClient = aiServiceClient
        )
    }
}
