package com.example.skillbuilder.data.repository

import android.util.Log
import com.example.skillbuilder.data.local.datastore.UnitDataStore
import com.example.skillbuilder.data.remote.api.ApiService
import jakarta.inject.Inject
import kotlinx.coroutines.flow.first

class UnitRepository @Inject constructor(
    private val api: ApiService,
    private val unitDataStore: UnitDataStore
) {
    // Lấy chi tiết nội dung bài học, ưu tiên từ cache, nếu không có thì từ API, nếu API không có thì tạo mới
    suspend fun getUnitDetail(unitId: String): String {
        Log.d("UnitRepository", "Request unitId: $unitId")

        // Kiểm tra cache trước
        val cachedContent = unitDataStore.getUnitContent(unitId).first()
        if (cachedContent != null) {
            Log.d("UnitRepository", "Found cached content for unit: $unitId")
            return cachedContent
        }

        // Nếu không có cache, thử lấy nội dung có sẵn từ API
        Log.d(
            "UnitRepository",
            "No cache found. Fetching existing content from API for unit: $unitId"
        )
        try {
            val response = api.getUnitDetail(unitId)
            if (response.isSuccessful) {
                response.body()?.results?.unitText?.takeIf { it.isNotBlank() }?.let { content ->
                    Log.d(
                        "UnitRepository",
                        "SUCCESS: Fetched existing content from API. Caching now..."
                    )
                    // THAY ĐỔI: Lưu nội dung vừa lấy được vào DataStore
                    unitDataStore.saveUnitContent(unitId, content)
                    return content
                }
            }
        } catch (e: Exception) {
            Log.e("UnitRepository", "Error fetching existing unit detail: ${e.message}")
        }


        // Nếu API không có nội dung sẵn, thì tạo nội dung mới
        Log.d(
            "UnitRepository",
            "No existing content on server. Generating new content for unit: $unitId"
        )
        val generatedContent = generateUnitContent(unitId)

        // THAY ĐỔI: Lưu nội dung vừa tạo được vào DataStore
        // (chỉ lưu nếu nó không phải là tin nhắn mặc định)
        if (generatedContent != "Nội dung đang được cập nhật") {
            Log.d("UnitRepository", "SUCCESS: Generated new content. Caching now...")
            unitDataStore.saveUnitContent(unitId, generatedContent)
        }

        return generatedContent
    }

    private suspend fun generateUnitContent(unitId: String): String {
        Log.d("UnitRepository", "Generating content for unitId: $unitId")
        return try {
            val response = api.generateUnitContent(unitId)
            if (response.isSuccessful) {
                val generateResponse = response.body()
                if (generateResponse?.results?.success == true && generateResponse.results.data?.unitText != null) {
                    generateResponse.results.data.unitText
                } else {
                    Log.e(
                        "UnitRepository",
                        "Failed to generate content: ${generateResponse?.message}"
                    )
                    "Nội dung đang được cập nhật"
                }
            } else {
                Log.e(
                    "UnitRepository",
                    "Error generating content: ${response.errorBody()?.string()}"
                )
                "Nội dung đang được cập nhật"
            }
        } catch (e: Exception) {
            Log.e("UnitRepository", "Exception during content generation: ${e.message}")
            "Nội dung đang được cập nhật"
        }
    }

    suspend fun clearUnitCache() {
        unitDataStore.clearUnitCache()
    }
}