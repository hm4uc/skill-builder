package com.example.skillbuilder.data.remote.dto

import com.google.gson.annotations.SerializedName

data class GoalsListResponse(
    @SerializedName("code") val code: Int,
    @SerializedName("message") val message: String,
    @SerializedName("results") val results: GoalsListResults?
)

data class GoalsListResults(
    @SerializedName("data") val data: List<GoalSummary>,
    @SerializedName("pagination") val pagination: Pagination?
)

// Updated GoalSummary to match the new API response
data class GoalSummary(
    @SerializedName("lrn_id") val id: String,
    @SerializedName("lrn_title") val title: String,
    @SerializedName("lrn_status") val status: String,
    @SerializedName("lrn_process") val processPercent: Int,
    @SerializedName("lrn_estimated_hours") val estimatedHours: Int,
    @SerializedName("lrn_created_at") val createdAt: String,
    @SerializedName("total_skills") val totalSkills: Int,
    @SerializedName("completed_skills") val completedSkills: Int
)

data class Pagination(
    @SerializedName("page") val page: Int,
    @SerializedName("limit") val limit: Int,
    @SerializedName("total_items") val totalItems: Int,
    @SerializedName("total_pages") val totalPages: Int
)