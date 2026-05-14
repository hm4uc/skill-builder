package com.example.skillbuilder.data.remote.interceptor

import com.example.skillbuilder.data.local.preferences.UserPreferences
import okhttp3.Interceptor
import okhttp3.Response
import javax.inject.Inject


/*
    Flow của data:
    UserPreferences được inject vào AuthInterceptor
    AuthInterceptor được inject vào OkHttpClient
    OkHttpClient được sử dụng để tạo Retrofit instance
    Retrofit instance tạo ApiService
    ApiService được inject vào các Repository
*/

class AuthInterceptor @Inject constructor(
    private val userPreferences: UserPreferences
) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val originalRequest = chain.request()

        // Lấy token từ UserPreferences
        val token = userPreferences.getAccessToken()

        // Chỉ thêm Authorization header nếu có token
        val modifiedRequest = if (!token.isNullOrEmpty()) {
            originalRequest.newBuilder()
                .header("Authorization", "Bearer $token")
                .build()
        } else {
            originalRequest
        }

        return chain.proceed(modifiedRequest)
    }
}