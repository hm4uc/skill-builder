package com.example.skillbuilder.data.repository

import android.R.attr.data
import android.util.Log
import com.example.skillbuilder.data.local.preferences.UserPreferences
import com.example.skillbuilder.data.model.User
import com.example.skillbuilder.data.remote.api.ApiService
import com.example.skillbuilder.data.remote.dto.GoogleCodeRequest
import jakarta.inject.Inject

class GoogleAuthRepository @Inject constructor(
    private val api: ApiService,
    private val userPreferences: UserPreferences // Thêm dòng này

) {
    suspend fun getAuthUrl(): Pair<String, String> {
        try {
            val response = api.getGoogleAuthUrl()
            if (response.isSuccessful) {
                val authUrlData = response.body()?.results?.data
                    ?: throw Exception("Empty authorization URL data")

                val url = authUrlData.url
                val codeVerifier = authUrlData.code_verifier

                return Pair(url, codeVerifier)
            } else {
                val errorBody = response.errorBody()?.string() ?: "Unknown error"
                throw Exception("Failed to get Google Auth URL: $errorBody")
            }
        } catch (e: Exception) {
            throw Exception("Network error: ${e.message}")
        }
    }

    suspend fun loginWithCode(code: String, codeVerifier: String): User {
        try {
            val response = api.sendGoogleAuthCode(GoogleCodeRequest(code, codeVerifier))
            if (response.isSuccessful) {
                val authResponse = response.body()
                val loginData = authResponse?.results?.data

                return if (loginData != null) {
                    // LƯU TOKEN VÀO PREFERENCES
                    userPreferences.saveLoginTokens(
                        loginData.accessToken,
                        loginData.refreshToken
                    )
                    // Tạo user từ dữ liệu nhận được
                    User(
                        id = loginData.userId ?: "",
                        username = loginData.username ?: "",
                        email = loginData.email ?: "",
                        token = loginData.accessToken
                    )
                } else {
                    throw Exception("Empty authentication data")
                }
            } else {
                val errorBody = response.errorBody()?.string() ?: "Unknown error"
                Log.e("GoogleAuthRepository", "Failed to login with code: $errorBody")
                throw Exception("Google login failed: $errorBody")
            }
        } catch (e: Exception) {
            throw Exception("Network error: ${e.message}")
        }
    }
}