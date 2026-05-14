package com.example.skillbuilder.data.remote.dto

import com.google.gson.annotations.SerializedName

// Updated Skill DTO based on new API responses
data class Skill(
    @SerializedName("skl_id") val id: String,
    @SerializedName("lrn_id") val learningPlanId: String?,
    @SerializedName("skl_name") val name: String,
    @SerializedName("skl_description") val description: String?,
    @SerializedName("skl_current_level") val currentLevel: String?,
    @SerializedName("skl_target_level") val targetLevel: String?,
    @SerializedName("skl_status") val status: String?,
    @SerializedName("skl_start_date") val startDate: String?,
    @SerializedName("skl_end_date") val endDate: String?,
    @SerializedName("skl_created_at") val createdAt: String?,
    @SerializedName("skl_updated_at") val updatedAt: String?,
    @SerializedName("skl_deleted_at") val deletedAt: String?,
    @SerializedName("skl_process") val process: Int?,
    @SerializedName("units") val units: List<UnitInfo>
)