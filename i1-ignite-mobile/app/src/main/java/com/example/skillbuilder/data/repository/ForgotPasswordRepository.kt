package com.example.skillbuilder.data.repository

import com.example.skillbuilder.data.remote.api.ApiService
import com.example.skillbuilder.data.remote.dto.ForgotPasswordRequest
import javax.inject.Inject

class ForgotPasswordRepository @Inject constructor(
    private val apiService: ApiService
) {
    suspend fun forgotPassword(email: String): Result<String> {
        return try {
            val response = apiService.forgotPassword(ForgotPasswordRequest(email = email, platform = "mobile"))
            if (response.isSuccessful) {
                val message = response.body()?.message ?: "Email đặt lại mật khẩu đã được gửi"
                Result.success(message)
            } else {
                when (response.code()) {
                    400 -> Result.failure(Exception("Email không hợp lệ"))
                    404 -> Result.failure(Exception("Không tìm thấy người dùng với email này"))
                    500 -> Result.failure(Exception("Lỗi hệ thống"))
                    else -> Result.failure(Exception("Lỗi không xác định: ${response.code()}"))
                }
            }
        } catch (e: Exception) {
            Result.failure(Exception("Không thể kết nối đến máy chủ: ${e.message}"))
        }
    }
}