package com.example.skillbuilder.data.local.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.skillbuilder.data.remote.dto.UserProfile
import com.google.gson.Gson
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.profileDataStore: DataStore<Preferences> by preferencesDataStore(name = "profile_cache")

@Singleton
class ProfileDataStore @Inject constructor(
    @ApplicationContext private val context: Context,
    private val gson: Gson
) {
    companion object {
        private val USER_PROFILE_KEY = stringPreferencesKey("user_profile_cache")
    }

    suspend fun saveUserProfile(profile: UserProfile) {
        val jsonString = gson.toJson(profile)
        context.profileDataStore.edit { preferences ->
            preferences[USER_PROFILE_KEY] = jsonString
        }
    }

    val cachedUserProfile: Flow<UserProfile?> = context.profileDataStore.data
        .map { preferences ->
            val jsonString = preferences[USER_PROFILE_KEY]
            if (jsonString != null) {
                gson.fromJson(jsonString, UserProfile::class.java)
            } else {
                null
            }
        }

    suspend fun clearCache() {
        context.profileDataStore.edit { preferences ->
            preferences.clear()
        }
    }
}
