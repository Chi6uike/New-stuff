package com.example.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.CapsuleSettings
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map

private val Context.capsuleDataStore by preferencesDataStore(name = "material_capsule_prefs")

class CapsuleRepository(private val context: Context) {

    private val moshi: Moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val adapter = moshi.adapter(CapsuleSettings::class.java)
    private val settingsKey = stringPreferencesKey("capsule_settings_json")

    val settingsFlow: Flow<CapsuleSettings> = context.capsuleDataStore.data
        .catch { emit(androidx.datastore.preferences.core.emptyPreferences()) }
        .map { prefs ->
            val raw = prefs[settingsKey]
            if (raw.isNullOrBlank()) {
                CapsuleSettings()
            } else {
                runCatching { adapter.fromJson(raw) }.getOrNull() ?: CapsuleSettings()
            }
        }

    suspend fun updateSettings(transform: (CapsuleSettings) -> CapsuleSettings) {
        context.capsuleDataStore.edit { prefs ->
            val current = prefs[settingsKey]?.let {
                runCatching { adapter.fromJson(it) }.getOrNull()
            } ?: CapsuleSettings()
            val updated = transform(current)
            prefs[settingsKey] = adapter.toJson(updated)
        }
    }

    suspend fun saveSettings(settings: CapsuleSettings) {
        context.capsuleDataStore.edit { prefs ->
            prefs[settingsKey] = adapter.toJson(settings)
        }
    }

    companion object {
        @Volatile
        private var INSTANCE: CapsuleRepository? = null

        fun getInstance(context: Context): CapsuleRepository {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: CapsuleRepository(context.applicationContext).also { INSTANCE = it }
            }
        }
    }
}
