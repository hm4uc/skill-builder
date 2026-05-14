package com.example.skillbuilder.data.repository

import android.util.Log
import com.example.skillbuilder.data.local.datastore.QnADataStore
import com.example.skillbuilder.data.remote.api.ApiService
import com.example.skillbuilder.data.remote.dto.GenerateQuestionRequest
import com.example.skillbuilder.data.remote.dto.QuestionAnswerResponse
import com.example.skillbuilder.data.remote.dto.SubmitAnswerRequest
import com.example.skillbuilder.data.remote.dto.SubmitAnswerResponse
import jakarta.inject.Inject
import kotlinx.coroutines.flow.first

class QnARepository @Inject constructor(
    private val api: ApiService,
    private val qnaDataStore: QnADataStore
) {
    suspend fun getQuestionsByUnit(unitId: String): QuestionAnswerResponse {
        Log.d("QnARepository", "Fetching questions for unitId: $unitId")

        // First try to get from cache
        val cacheResponse = qnaDataStore.getQnAResponse(unitId).first()
        if (cacheResponse != null) {
            Log.d("QnARepository", "Found cached questions for unit: $unitId")
            return cacheResponse
        }

        // If no cache, try to get existing questions from API
        val existingResponse = try {
            api.getQuestionByUnit(unitId).body()
        } catch (e: Exception) {
            null
        }
        // If existing questions found, return them
        if (existingResponse != null && existingResponse.results.questions.isNotEmpty()) {
            Log.d("QnARepository", "Found existing questions from API for: $unitId")
            qnaDataStore.saveQnAResponse(unitId, existingResponse)
            return existingResponse
        }

        // If no existing questions, generate new ones and return them directly (do NOT call GET again)
        val generateRequest = GenerateQuestionRequest(questionCount = 10)
        val generateResponse = api.generateUnitQuestions(unitId, generateRequest).body()
            ?: throw Exception("Failed to generate questions")

        Log.d("QnARepository", "No existing questions, generated new questions for: $unitId")
        qnaDataStore.saveQnAResponse(unitId, generateResponse)
        return generateResponse
    }

    suspend fun submitAnswers(unitId: String, request: SubmitAnswerRequest): SubmitAnswerResponse {
        Log.d("QnARepository", "Submitting answers for: $unitId")
        return api.submitAnswers(unitId, request).body() ?: throw Exception("Failed to submit answers")
    }

    suspend fun clearQnACache() {
        qnaDataStore.clearQnACache()
    }
}