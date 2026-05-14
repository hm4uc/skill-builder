package com.example.skillbuilder.data.remote.dto

import com.google.gson.annotations.SerializedName

data class FeedbackCreateRequest(
    @SerializedName("content") val content: String
)

data class FeedbackCreateResponse(
    @SerializedName("fb_id") val id: String,
    @SerializedName("fb_type") val type: String,
    @SerializedName("fb_content") val content: String,
    @SerializedName("fb_response") val response: String?,
    @SerializedName("fb_created_at") val createdAt: String,
    @SerializedName("fb_updated_at") val updatedAt: String,
    @SerializedName("user_id") val userId: String
)

data class FeedbackItem(
    @SerializedName("fb_id") val id: String,
    @SerializedName("fb_type") val type: String,
    @SerializedName("fb_content") val content: String,
    @SerializedName("fb_response") val response: String?,
    @SerializedName("fb_created_at") val createdAt: String,
    @SerializedName("fb_updated_at") val updatedAt: String,
    @SerializedName("user_id") val userId: String
)
