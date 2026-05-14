package com.example.skillbuilder.data.remote.interceptor

import com.example.skillbuilder.data.local.preferences.UserPreferences
import com.example.skillbuilder.data.remote.api.ApiService
import com.example.skillbuilder.data.remote.dto.RefreshTokenRequest
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import okhttp3.Authenticator
import okhttp3.Request
import okhttp3.Response
import okhttp3.Route
import javax.inject.Inject
import javax.inject.Provider
import com.example.skillbuilder.di.AuthEventBus
import com.example.skillbuilder.di.AuthEvent
import kotlinx.coroutines.launch

class TokenAuthenticator @Inject constructor(
    private val userPreferences: UserPreferences,
    private val apiServiceProvider: Provider<ApiService>,
    private val authEventBus: AuthEventBus
) : Authenticator {

    private val mutex = Mutex()

    override fun authenticate(route: Route?, response: Response): Request? {
        if (response.code != 502) {
            return null
        }

        val currentRefreshToken = userPreferences.getRefreshToken() ?: return null
        
        return runBlocking {
            mutex.withLock {
                val newAccessToken = userPreferences.getAccessToken()
                val originalAccessToken = response.request.header("Authorization")?.substring(7)

                if (newAccessToken != null && newAccessToken != originalAccessToken) {
                    return@runBlocking response.request.newBuilder()
                        .header("Authorization", "Bearer $newAccessToken")
                        .build()
                }

                try {
                    val refreshResponse = apiServiceProvider.get().refreshToken(
                        RefreshTokenRequest(currentRefreshToken)
                    )

                    if (refreshResponse.isSuccessful) {
                        val loginData = refreshResponse.body()
                        if (loginData != null) {
                            userPreferences.saveLoginTokens(loginData.accessToken, loginData.refreshToken)
                            return@runBlocking response.request.newBuilder()
                                .header("Authorization", "Bearer ${loginData.accessToken}")
                                .build()
                        }
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                }

                // Nếu refresh thất bại (response không thành công hoặc có lỗi)
                // Xóa session và coi như người dùng đã đăng xuất
                userPreferences.clearSession()
                // Gửi sự kiện SessionExpired đi.
                launch {
                    authEventBus.postEvent(AuthEvent.SessionExpired)
                }
                null
            }
        }
    }
}