package com.example.skillbuilder.data.local.datastore

import android.content.Context
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.skillbuilder.data.model.LearningPlan
import com.google.gson.Gson
import com.google.gson.GsonBuilder
import com.google.gson.TypeAdapter
import com.google.gson.reflect.TypeToken
import com.google.gson.stream.JsonReader
import com.google.gson.stream.JsonWriter
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.LocalDateTime
import javax.inject.Inject
import javax.inject.Singleton

private val Context.calendarDataStore: DataStore<Preferences> by preferencesDataStore(name = "calendar_cache")

// Adapter để Gson hiểu cách xử lý LocalDateTime
class LocalDateTimeAdapter : TypeAdapter<LocalDateTime>() {
    override fun write(out: JsonWriter, value: LocalDateTime?) {
        out.value(value?.toString())
    }

    @RequiresApi(Build.VERSION_CODES.O)
    override fun read(input: JsonReader): LocalDateTime? {
        return if (input.peek() == null) {
            null
        } else {
            LocalDateTime.parse(input.nextString())
        }
    }
}

@Singleton
class CalendarDataStore @Inject constructor(
    @ApplicationContext private val context: Context
) {
    companion object {
        private val LEARNING_PLANS_KEY = stringPreferencesKey("learning_plans_cache")
    }

    // Tạo Gson instance với adapter cho LocalDateTime
    @RequiresApi(Build.VERSION_CODES.O)
    private val gson: Gson = GsonBuilder()
        .registerTypeAdapter(LocalDateTime::class.java, LocalDateTimeAdapter())
        .create()

    @RequiresApi(Build.VERSION_CODES.O)
    suspend fun saveLearningPlans(plans: List<LearningPlan>) {
        val jsonString = gson.toJson(plans)
        context.calendarDataStore.edit { preferences ->
            preferences[LEARNING_PLANS_KEY] = jsonString
        }
    }

    @RequiresApi(Build.VERSION_CODES.O)
    val cachedLearningPlans: Flow<List<LearningPlan>> = context.calendarDataStore.data
        .map { preferences ->
            val jsonString = preferences[LEARNING_PLANS_KEY]
            if (jsonString != null) {
                val type = object : TypeToken<List<LearningPlan>>() {}.type
                gson.fromJson(jsonString, type) ?: emptyList()
            } else {
                emptyList()
            }
        }

    suspend fun clearCache() {
        context.calendarDataStore.edit { preferences ->
            preferences.clear()
        }
    }
}
