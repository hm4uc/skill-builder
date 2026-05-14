package com.example.skillbuilder.data.repository


// test
import com.example.skillbuilder.data.remote.api.ApiService
import com.example.skillbuilder.data.remote.dto.HelloResponse
import javax.inject.Inject

class HelloRepository @Inject constructor(
    private val apiService: ApiService
) {
    suspend fun getHelloMessage(): Result<String> {
        return try {
            val response = apiService.getHelloMessage()
            if (response.isSuccessful) {
                Result.success(response.body()?.message ?: "No message")
            } else {
                Result.failure(Exception("Error: ${response.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}