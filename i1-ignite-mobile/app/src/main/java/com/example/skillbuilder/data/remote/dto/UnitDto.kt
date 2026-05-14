package com.example.skillbuilder.data.remote.dto

import com.google.gson.annotations.SerializedName

// Represents a learning unit
data class UnitInfo(
    @SerializedName("unit_id") val id: String,
    @SerializedName("skl_id") val skillId: String?,
    @SerializedName("unit_name") val name: String,
    @SerializedName("unit_url") val url: String?,
    @SerializedName("unit_text") val text: String?,
    @SerializedName("unit_progress") val status: String,
    @SerializedName("unit_created_at") val createdAt: String?,
    @SerializedName("unit_updated_at") val updatedAt: String?,
    @SerializedName("unit_deleted_at") val deletedAt: String?,

    // --- BẮT ĐẦU THAY ĐỔI ---
    // Thêm trực tiếp các trường kế hoạch vào UnitInfo để khớp với JSON
    @SerializedName("pln_date") val planDate: String?,
    @SerializedName("pln_start_time") val startTime: String?,
    @SerializedName("pln_end_time") val endTime: String?,
    @SerializedName("pln_is_completed") val isCompleted: Boolean?,
    // Giữ lại `plans` trong trường hợp API khác sử dụng, nhưng nó sẽ không được điền từ API getLearningGoalDetail
    @SerializedName("plans") val plans: List<Plan> = emptyList()
    // --- KẾT THÚC THAY ĐỔI ---
)

// Represents the schedule for a unit
data class Plan(
    @SerializedName("pln_id") val id: String,
    @SerializedName("unit_id") val unitId: String,
    // Handle the camelCase field name from the new API response
    @SerializedName("plnDate") val date: String?,
    // Fallback for old name, just in case
    @SerializedName("pln_date") val planDate: String?,
    @SerializedName("pln_start_time") val startTime: String?,
    @SerializedName("pln_end_time") val endTime: String?,
    @SerializedName("pln_is_completed") val isCompleted: Boolean,
    @SerializedName("pln_status") val status: String,
    @SerializedName("pln_created_at") val createdAt: String,
    @SerializedName("pln_updated_at") val updatedAt: String,
    @SerializedName("pln_deleted_at") val deletedAt: String?
)
// UnitDto.kt
// Add these new classes at the bottom

data class GenerateUnitContentResponse(
    @SerializedName("code") val code: Int,
    @SerializedName("message") val message: String,
    @SerializedName("results") val results: GenerateUnitContentResult?
)

data class GenerateUnitContentResult(
    @SerializedName("success") val success: Boolean,
    @SerializedName("data") val data: UnitDetail?
)

data class UnitDetailResponse(
    @SerializedName("code") val code: Int,
    @SerializedName("message") val message: String,
    @SerializedName("results") val results: UnitDetail?
)

data class UnitDetail(
    @SerializedName("unit_text") val unitText: String
)