package com.example.data.local

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.AppLocale
import com.example.data.model.BrandConfig
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.time.LocalDate

private val Context.dataStore by preferencesDataStore(name = "unreal_prefs")

class SessionPreferences(private val context: Context) {
    private val keyUserId = stringPreferencesKey("active_user_id")
    private val keyLocale = stringPreferencesKey("locale")
    private val keyFreeDate = stringPreferencesKey("free_ai_date")
    private val keyFreeCount = intPreferencesKey("free_ai_count")

    val activeUserId: Flow<String?> = context.dataStore.data.map { it[keyUserId] }
    val locale: Flow<AppLocale> = context.dataStore.data.map { prefs ->
        if (prefs[keyLocale] == "bn") AppLocale.BN else AppLocale.EN
    }

    val freeMessagesRemainingToday: Flow<Int> = context.dataStore.data.map { prefs ->
        val today = LocalDate.now().toString()
        val storedDate = prefs[keyFreeDate]
        val used = if (storedDate == today) prefs[keyFreeCount] ?: 0 else 0
        (BrandConfig.DAILY_FREE_AI_MESSAGES - used).coerceAtLeast(0)
    }

    suspend fun setActiveUserId(userId: String?) {
        context.dataStore.edit { prefs ->
            if (userId == null) prefs.remove(keyUserId) else prefs[keyUserId] = userId
        }
    }

    suspend fun setLocale(locale: AppLocale) {
        context.dataStore.edit { prefs ->
            prefs[keyLocale] = locale.code
        }
    }

    suspend fun consumeFreeMessageIfAvailable(): Int? {
        val today = LocalDate.now().toString()
        var remainingAfter: Int? = null
        context.dataStore.edit { prefs ->
            val storedDate = prefs[keyFreeDate]
            val used = if (storedDate == today) prefs[keyFreeCount] ?: 0 else 0
            if (used < BrandConfig.DAILY_FREE_AI_MESSAGES) {
                val nextUsed = used + 1
                prefs[keyFreeDate] = today
                prefs[keyFreeCount] = nextUsed
                remainingAfter = BrandConfig.DAILY_FREE_AI_MESSAGES - nextUsed
            }
        }
        return remainingAfter
    }

    suspend fun getRemainingFreeNow(): Int {
        return freeMessagesRemainingToday.first()
    }
}
