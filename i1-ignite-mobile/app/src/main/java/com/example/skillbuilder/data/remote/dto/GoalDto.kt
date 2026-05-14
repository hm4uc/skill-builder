package com.example.skillbuilder.data.remote.dto

import com.google.gson.annotations.SerializedName

// DTO cho response Goal Detail va Generate Plan
data class Goal(
    @SerializedName("lrn_id") val id: String,
    @SerializedName("user_id") val userId: String?,
    @SerializedName("lrn_title") val title: String,
    @SerializedName("lrn_status") val status: String?,
    @SerializedName("lrn_process") val processPercent: Int?,
    @SerializedName("lrn_estimated_hours") val estimatedHours: Int,
    @SerializedName("lrn_created_at") val createdAt: String?,
    @SerializedName("lrn_updated_at") val updatedAt: String?,
    @SerializedName("lrn_deleted_at") val deletedAt: String?,
    @SerializedName("skills") val skills: List<Skill>,
    @SerializedName("total_skills") val totalSkills: Int? = 0,
    @SerializedName("completed_skills") val completedSkills: Int? = 0
)


// Request for generating a learning plan
data class GeneratePlanRequest(
    @SerializedName("goal") val title: String,
    @SerializedName("level") val level: String?,
    @SerializedName("estimated_hours") val estimatedHours: Int,
    @SerializedName("description") val description: String?,
)

// Response for generating a learning plan
data class GeneratePlanResponse(
    @SerializedName("code") val code: Int,
    @SerializedName("message") val message: String,
    @SerializedName("results") val results: Goal?
)

// Response for Goal Detail
data class GoalDetailResponse(
    @SerializedName("code") val code: Int,
    @SerializedName("message") val message: String,
    @SerializedName("results") val results: GoalDetailResults?
)

data class GoalDetailResults(
    @SerializedName("data") val data: Goal
)

// DTOs for Delete Goal Response
data class DeleteGoalResponse(
    @SerializedName("code") val code: Int,
    @SerializedName("message") val message: String,
    @SerializedName("results") val results: DeleteGoalResult?
)

data class DeleteGoalResult(
    @SerializedName("message") val message: String
)
