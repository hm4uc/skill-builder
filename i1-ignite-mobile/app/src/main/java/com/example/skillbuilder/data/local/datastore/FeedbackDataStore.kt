package com.example.skillbuilder.data.local.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.skillbuilder.data.remote.dto.FeedbackItem
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.feedbackDataStore: DataStore<Preferences> by preferencesDataStore(name = "feedback_cache")

@Singleton
class FeedbackDataStore @Inject constructor(
    @ApplicationContext private val context: Context,
    private val gson: Gson
) {
    companion object {
        private val FEEDBACK_LIST_KEY = stringPreferencesKey("feedback_list_cache")
    }

    suspend fun saveFeedbackList(feedbackList: List<FeedbackItem>) {
        val jsonString = gson.toJson(feedbackList)
        context.feedbackDataStore.edit { preferences ->
            preferences[FEEDBACK_LIST_KEY] = jsonString
        }
    }

    val cachedFeedback: Flow<List<FeedbackItem>> = context.feedbackDataStore.data
        .map { preferences ->
            val jsonString = preferences[FEEDBACK_LIST_KEY]
            if (jsonString != null) {
                val type = object : TypeToken<List<FeedbackItem>>() {}.type
                gson.fromJson(jsonString, type)
            } else {
                emptyList()
            }
        }

    suspend fun clearFeedbackCache() {
        context.feedbackDataStore.edit { preferences ->
            preferences.remove(FEEDBACK_LIST_KEY)
        }
    }
}