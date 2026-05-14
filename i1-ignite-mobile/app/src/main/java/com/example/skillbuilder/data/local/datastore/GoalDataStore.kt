package com.example.skillbuilder.data.local.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.skillbuilder.data.remote.dto.GoalSummary
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

// Khởi tạo DataStore sử dụng extension property
private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "goal_cache")

@Singleton
class GoalDataStore @Inject constructor(
    @ApplicationContext private val context: Context,
    private val gson: Gson
) {
    // Định nghĩa key để lưu danh sách goals
    companion object {
        private val GOALS_LIST_KEY = stringPreferencesKey("goals_list_cache")
    }

    // Luu danh sách GoalSummary vào DataStore dưới dạng JSON
    suspend fun saveGoals(goals: List<GoalSummary>) {
        val jsonString = gson.toJson(goals)
        context.dataStore.edit { preferences ->
            preferences[GOALS_LIST_KEY] = jsonString
        }
    }

    // Lấy danh sách GoalSummary từ DataStore
    // Trả về một Flow, khi dữ liệu thay đổi, Flow sẽ phát ra giá trị mới
    val cachedGoals: Flow<List<GoalSummary>> = context.dataStore.data
        .map { preferences ->
            val jsonString = preferences[GOALS_LIST_KEY]
            if (jsonString != null) {
                // Sử dụng TypeToken để Gson biết cách chuyển đổi JSON array thành List<GoalSummary>
                val type = object : TypeToken<List<GoalSummary>>() {}.type
                gson.fromJson(jsonString, type)
            } else {
                emptyList() // Trả về danh sách rỗng nếu không có cache
            }
        }

    // Xóa toàn bộ cache
    suspend fun clearCache() {
        context.dataStore.edit { preferences ->
            preferences.clear()
        }
    }
}