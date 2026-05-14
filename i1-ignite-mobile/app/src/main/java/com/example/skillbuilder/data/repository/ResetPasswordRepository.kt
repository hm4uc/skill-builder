package com.example.skillbuilder.data.repository

import com.example.skillbuilder.data.remote.api.ApiService
import com.example.skillbuilder.data.remote.dto.ResetPasswordRequest
import javax.inject.Inject

class ResetPasswordRepository @Inject constructor(
    private val apiService: ApiService
) {
    suspend fun resetPassword(
        email: String,
        newPassword: String,
        confirmPassword: String,
        otp: String
    ): Result<String> {
        return try {
            val response = apiService.resetPassword(
                platform = "mobile",
                request = ResetPasswordRequest(
                    email = email,
                    newPassword = newPassword,
                    confirmPassword = confirmPassword,
                    otp = otp
                )
            )

            if (response.isSuccessful) {
                val responseBody = response.body()
                if (responseBody != null && responseBody.code == 200) {
                    val message = responseBody.results?.message ?: "Đặt lại mật khẩu thành công"
                    Result.success(message)
                } else {
                    // val errorMessage = responseBody?.message ?: "OTP không hợp lệ hoặc đã hết hạn"
                    val errorMessage = "OTP không hợp lệ hoặc đã hết hạn"
                    Result.failure(Exception(errorMessage))
                }
            } else {
                when (response.code()) {
                    400 -> Result.failure(Exception("Dữ liệu gửi lên không hợp lệ"))
                    401 -> Result.failure(Exception("Chưa xác thực"))
                    404 -> Result.failure(Exception("API không tồn tại"))
                    500 -> Result.failure(Exception("Lỗi hệ thống từ máy chủ"))
                    else -> Result.failure(Exception("Lỗi không xác định: ${response.code()}"))
                }
            }
        } catch (e: Exception) {
            Result.failure(Exception("Không thể kết nối đến máy chủ: ${e.message}"))
        }
    }
}