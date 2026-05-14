package com.example.skillbuilder.data.local.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.skillbuilder.data.remote.dto.QuestionAnswerResponse
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.qnaDataStore: DataStore<Preferences> by preferencesDataStore(name = "qna_cache")

@Singleton
class QnADataStore @Inject constructor(
    @ApplicationContext private val context: Context,
    private val gson: Gson
) {
    companion object {
        private val QNA_RESPONSE_KEY = stringPreferencesKey("qna_response_cache")
    }

    suspend fun saveQnAResponse(unitId: String, response: QuestionAnswerResponse) {
        val currentCache = getQnACacheMap()
        currentCache[unitId] = response
        saveQnACacheMap(currentCache)
    }

    fun getQnAResponse(unitId: String): Flow<QuestionAnswerResponse?> {
        return context.qnaDataStore.data
            .map { preferences ->
                val jsonString = preferences[QNA_RESPONSE_KEY]
                if (jsonString != null) {
                    val type = object : TypeToken<Map<String, QuestionAnswerResponse>>() {}.type
                    val cacheMap = gson.fromJson<Map<String, QuestionAnswerResponse>>(jsonString, type)
                    cacheMap[unitId]
                } else {
                    null
                }
            }
    }

    suspend fun clearQnACache() {
        context.qnaDataStore.edit { preferences ->
            preferences.remove(QNA_RESPONSE_KEY)
        }
    }

    private suspend fun getQnACacheMap(): MutableMap<String, QuestionAnswerResponse> {
        val jsonString = context.qnaDataStore.data
            .map { it[QNA_RESPONSE_KEY] }
            .first() ?: return mutableMapOf()

        val type = object : TypeToken<Map<String, QuestionAnswerResponse>>() {}.type
        return gson.fromJson<Map<String, QuestionAnswerResponse>>(jsonString, type).toMutableMap()
    }

    private suspend fun saveQnACacheMap(cacheMap: Map<String, QuestionAnswerResponse>) {
        val jsonString = gson.toJson(cacheMap)
        context.qnaDataStore.edit { preferences ->
            preferences[QNA_RESPONSE_KEY] = jsonString
        }
    }
}