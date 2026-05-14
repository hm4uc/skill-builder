package com.example.skillbuilder.data.local.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton



private val Context.unitDataStore: DataStore<Preferences> by preferencesDataStore(name = "unit_cache")

@Singleton
class UnitDataStore @Inject constructor(
    @ApplicationContext private val context: Context,
    private val gson: Gson,
) {

    // Key to store the entire map as a JSON string
    companion object {
        private val UNIT_CONTENT_KEY = stringPreferencesKey("unit_content_cache")
    }

    suspend fun saveUnitContent(unitId: String, content: String) {
        val currentCache = getUnitCacheMap()
        currentCache[unitId] = content
        saveUnitCacheMap(currentCache)
    }

    fun getUnitContent(unitId: String): Flow<String?> {
        return context.unitDataStore.data.map { preferences ->
            val jsonString = preferences[UNIT_CONTENT_KEY]
            if (jsonString != null) {
                val type = object : TypeToken<Map<String, String>>() {}.type
                val cacheMap = gson.fromJson<Map<String, String>>(jsonString, type)
                cacheMap[unitId]
            } else {
                null
            }
        }
    }

    suspend fun clearUnitCache() {
        context.unitDataStore.edit { preferences ->
            preferences.remove(UNIT_CONTENT_KEY)
        }
    }

    private suspend fun getUnitCacheMap(): MutableMap<String, String> {
        val jsonString = context.unitDataStore.data
            .map { it[UNIT_CONTENT_KEY] }
            .first() ?: return mutableMapOf()

        val type = object : TypeToken<Map<String, String>>() {}.type
        return gson.fromJson<Map<String, String>>(jsonString, type).toMutableMap()
    }

    private suspend fun saveUnitCacheMap(cacheMap: Map<String, String>) {
        val jsonString = gson.toJson(cacheMap)
        context.unitDataStore.edit { preferences ->
            preferences[UNIT_CONTENT_KEY] = jsonString
        }
    }
}