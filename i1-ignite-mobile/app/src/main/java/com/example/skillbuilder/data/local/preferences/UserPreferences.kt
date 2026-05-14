package com.example.skillbuilder.data.local.preferences

import android.content.Context
import android.content.SharedPreferences
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton
import androidx.core.content.edit

@Singleton
class UserPreferences @Inject constructor(
    @ApplicationContext context: Context
) {
    companion object {
        private const val PREF_NAME = "skill_builder_preferences"
        private const val ACCESS_TOKEN = "access_token"
        private const val REFRESH_TOKEN = "refresh_token"
        private const val IS_LOGGED_IN = "is_logged_in"
        private const val ONBOARDING_COMPLETED = "onboarding_completed"
        private const val DARK_MODE_PREFERENCE = "dark_mode_preference"
        private const val NOTIFICATIONS_ENABLED_MASTER_SWITCH = "notifications_enabled_master_switch"
        private const val NOTIFY_AT_TIME = "notify_at_time"
        private const val NOTIFY_10_MIN_BEFORE = "notify_10_min_before"
        private const val NOTIFY_30_MIN_BEFORE = "notify_30_min_before"
    }

    private val sharedPreferences: SharedPreferences = context.getSharedPreferences(
        PREF_NAME, Context.MODE_PRIVATE
    )

    fun saveLoginTokens(accessToken: String, refreshToken: String) {
        sharedPreferences.edit {
            putString(ACCESS_TOKEN, accessToken)
            putString(REFRESH_TOKEN, refreshToken)
            putBoolean(IS_LOGGED_IN, true)
        }
    }

    fun setOnboardingStatus(isCompleted: Boolean) {
        sharedPreferences.edit {
            putBoolean(ONBOARDING_COMPLETED, isCompleted)
        }
    }

    fun hasCompletedOnboarding(): Boolean {
        // Mặc định là true để không ảnh hưởng đến người dùng cũ đã có tài khoản
        return sharedPreferences.getBoolean(ONBOARDING_COMPLETED, true)
    }

    fun getAccessToken(): String? {
        return sharedPreferences.getString(ACCESS_TOKEN, null)
    }

    // chua xu ly token refresh
    fun getRefreshToken(): String? {
        return sharedPreferences.getString(REFRESH_TOKEN, null)
    }

    fun isLoggedIn(): Boolean {
        return sharedPreferences.getBoolean(IS_LOGGED_IN, false)
    }

    fun clearSession() {
        sharedPreferences.edit(commit = true) {
            remove(ACCESS_TOKEN)
            remove(REFRESH_TOKEN)
            putBoolean(IS_LOGGED_IN, false)
        }
    }

    fun saveDarkModePreference(value: Int) {
        sharedPreferences.edit {
            putInt(DARK_MODE_PREFERENCE, value)
        }
    }

    fun getDarkModePreference(): Int {
        return sharedPreferences.getInt(DARK_MODE_PREFERENCE, -1) // -1 = system default
    }

    // Lưu trạng thái công tắc tổng
    fun setNotificationsEnabled(isEnabled: Boolean) {
        sharedPreferences.edit {
            putBoolean(NOTIFICATIONS_ENABLED_MASTER_SWITCH, isEnabled)
        }
    }

    // Lấy trạng thái công tắc tổng, mặc định là bật
    fun areNotificationsEnabled(): Boolean {
        return sharedPreferences.getBoolean(NOTIFICATIONS_ENABLED_MASTER_SWITCH, true)
    }

    // Phương thức lưu các cài đặt thông báo
    fun saveNotificationPreferences(notifyAtTime: Boolean, notify10MinBefore: Boolean, notify30MinBefore: Boolean) {
        sharedPreferences.edit {
            putBoolean(NOTIFY_AT_TIME, notifyAtTime)
            putBoolean(NOTIFY_10_MIN_BEFORE, notify10MinBefore)
            putBoolean(NOTIFY_30_MIN_BEFORE, notify30MinBefore)
        }
    }

    // Phương thức lấy các cài đặt thông báo
    fun getNotificationPreferences(): Map<String, Boolean> {
        return mapOf(
            "at_time" to sharedPreferences.getBoolean(NOTIFY_AT_TIME, true), // Mặc định bật
            "10_min_before" to sharedPreferences.getBoolean(NOTIFY_10_MIN_BEFORE, false),
            "30_min_before" to sharedPreferences.getBoolean(NOTIFY_30_MIN_BEFORE, false)
        )
    }
}