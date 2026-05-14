package com.example.skillbuilder.data.repository

import com.example.skillbuilder.data.local.preferences.UserPreferences
import com.example.skillbuilder.data.remote.api.ApiService
import com.example.skillbuilder.data.remote.dto.LoginRequest
import com.example.skillbuilder.data.remote.dto.LoginData
import javax.inject.Inject


class LoginRepository @Inject constructor(
    private val apiService: ApiService,
    private val userPreferences: UserPreferences,
    private val goalRepository: GoalRepository
) {
    suspend fun loginUser(
        email: String,
        password: String,
        rememberMe: Boolean = false
    ): Result<LoginData> {
        return try {
            val response = apiService.loginUser(LoginRequest(email, password, rememberMe))
            if (response.isSuccessful) {
                val loginData = response.body()?.results?.data
                if (loginData != null) {
                    // Lưu token
                    userPreferences.saveLoginTokens(loginData.accessToken, loginData.refreshToken)
                    // Xóa cache cũ và làm mới dữ liệu goals
                    goalRepository.clearAllCache()
                    goalRepository.refreshGoalsFromApi()

                    Result.success(loginData)
                } else {
                    Result.failure(Exception("Dữ liệu đăng nhập không hợp lệ"))
                }
            } else {
                when (response.code()) {
                    400 -> Result.failure(Exception("Dữ liệu không hợp lệ"))
                    401 -> Result.failure(Exception("Email hoặc mật khẩu không đúng"))
                    403 -> Result.failure(Exception("Tài khoản bị khóa hoặc không đủ quyền"))
                    500 -> Result.failure(Exception("Lỗi hệ thống"))
                    else -> Result.failure(Exception("Lỗi không xác định: ${response.code()}"))
                }
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }


    // Thêm phương thức để kiểm tra đăng nhập
    fun isUserLoggedIn(): Boolean {
        return userPreferences.isLoggedIn()
    }

    // Thêm phương thức đăng xuất
    suspend fun logout() {
        // Xóa session và cache khi logout
        userPreferences.clearSession()
        goalRepository.clearAllCache()
    }
}