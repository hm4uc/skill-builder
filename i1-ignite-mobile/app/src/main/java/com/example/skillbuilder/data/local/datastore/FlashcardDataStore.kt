package com.example.skillbuilder.data.local.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.skillbuilder.data.remote.dto.Flashcard
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.flashcardDataStore: DataStore<Preferences> by preferencesDataStore(name = "flashcard_cache")

@Singleton
class FlashcardDataStore @Inject constructor(
    @ApplicationContext private val context: Context,
    private val gson: Gson
) {
    companion object {
        private val FLASHCARDS_KEY = stringPreferencesKey("flashcards_cache")
    }

    suspend fun saveFlashcards(unitId: String, flashcards: List<Flashcard>) {
        val currentCache = getFlashcardCacheMap()
        currentCache[unitId] = flashcards
        saveFlashcardCacheMap(currentCache)
    }

    fun getFlashcards(unitId: String): Flow<List<Flashcard>?> {
        return context.flashcardDataStore.data
            .map { preferences ->
                val jsonString = preferences[FLASHCARDS_KEY]
                if (jsonString != null) {
                    val type = object : TypeToken<Map<String, List<Flashcard>>>() {}.type
                    val cacheMap = gson.fromJson<Map<String, List<Flashcard>>>(jsonString, type)
                    cacheMap[unitId]
                } else {
                    null
                }
            }
    }

    suspend fun clearFlashcardCache() {
        context.flashcardDataStore.edit { preferences ->
            preferences.remove(FLASHCARDS_KEY)
        }
    }

    private suspend fun getFlashcardCacheMap(): MutableMap<String, List<Flashcard>> {
        val jsonString = context.flashcardDataStore.data
            .map { it[FLASHCARDS_KEY] }
            .first() ?: return mutableMapOf()

        val type = object : TypeToken<Map<String, List<Flashcard>>>() {}.type
        return gson.fromJson<Map<String, List<Flashcard>>>(jsonString, type).toMutableMap()
    }

    private suspend fun saveFlashcardCacheMap(cacheMap: Map<String, List<Flashcard>>) {
        val jsonString = gson.toJson(cacheMap)
        context.flashcardDataStore.edit { preferences ->
            preferences[FLASHCARDS_KEY] = jsonString
        }
    }
}