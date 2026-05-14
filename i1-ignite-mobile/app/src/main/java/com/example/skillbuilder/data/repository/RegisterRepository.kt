package com.example.skillbuilder.data.repository

import com.example.skillbuilder.data.remote.api.ApiService
import com.example.skillbuilder.data.remote.dto.RegisterRequest
import javax.inject.Inject

class RegisterRepository @Inject constructor(
    private val apiService: ApiService
) {
    suspend fun registerUser(
        username: String,
        email: String,
        password: String
    ): Result<Unit> {
        return try {
            val response = apiService.registerUser(RegisterRequest(username, email, password))
            if (response.isSuccessful) {
                Result.success(Unit)
            } else {
                when (response.code()) {
                    400 -> Result.failure(Exception("Dữ liệu không hợp lệ"))
                    409 -> Result.failure(Exception("Email hoặc username đã tồn tại"))
                    500 -> Result.failure(Exception("Lỗi hệ thống"))
                    else -> Result.failure(Exception("Lỗi không xác định: ${response.code()}"))
                }
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}