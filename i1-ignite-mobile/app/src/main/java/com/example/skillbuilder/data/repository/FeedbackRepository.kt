package com.example.skillbuilder.data.repository

import android.net.http.HttpException
import android.os.Build
import androidx.annotation.RequiresExtension
import com.example.skillbuilder.data.local.datastore.FeedbackDataStore
import com.example.skillbuilder.data.remote.api.ApiService
import com.example.skillbuilder.data.remote.dto.FeedbackCreateRequest
import com.example.skillbuilder.data.remote.dto.FeedbackCreateResponse
import com.example.skillbuilder.data.remote.dto.FeedbackItem
import jakarta.inject.Inject
import kotlinx.coroutines.flow.first
import java.io.IOException


class FeedbackRepository @Inject constructor(
    private val apiService: ApiService,
    private val feedbackDataStore: FeedbackDataStore
) {
    @RequiresExtension(extension = Build.VERSION_CODES.S, version = 7)
    suspend fun createFeedback(content: String): Result<FeedbackCreateResponse> {
        return try {
            val response = apiService.createFeedback(FeedbackCreateRequest(content))
            if (response.isSuccessful && response.body() != null) {
                // Refresh the feedback list cache
                getMyFeedback()
                Result.success(response.body()!!)
            } else {
                val errorMessage = response.errorBody()?.string() ?: "Failed to create feedback"
                Result.failure(Exception(errorMessage))
            }
        } catch (e: IOException) {
            Result.failure(Exception("Network error: ${e.message}"))
        } catch (e: HttpException) {
            Result.failure(Exception("HTTP error: ${e.message}"))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    @RequiresExtension(extension = Build.VERSION_CODES.S, version = 7)
    suspend fun getMyFeedback(): Result<List<FeedbackItem>> {
        // First try to get from cache
        val cachedFeedback = feedbackDataStore.cachedFeedback.first()
        if (cachedFeedback.isNotEmpty()) {
            return Result.success(cachedFeedback)
        }

        return try {
            val response = apiService.getMyFeedback()
            if (response.isSuccessful && response.body() != null) {
                val feedbackList = response.body()!!
                // Save to cache
                feedbackDataStore.saveFeedbackList(feedbackList)
                Result.success(feedbackList)
            } else {
                val errorMessage = response.errorBody()?.string() ?: "Failed to fetch feedback"
                Result.failure(Exception(errorMessage))
            }
        } catch (e: IOException) {
            Result.failure(Exception("Network error: ${e.message}"))
        } catch (e: HttpException) {
            Result.failure(Exception("HTTP error: ${e.message}"))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun clearFeedbackCache() {
        feedbackDataStore.clearFeedbackCache()
    }
}