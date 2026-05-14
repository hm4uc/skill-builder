package com.example.skillbuilder.data.remote.dto

import com.google.gson.annotations.SerializedName

// class lay du lieu
data class UserProfileResponse(
    @SerializedName("code") val code: Int,
    @SerializedName("message") val message: String,
    @SerializedName("results") val results: UserProfile
)

data class UserProfile(
    @SerializedName("user_id") val userId: String,
    @SerializedName("usr_name") val name: String?,
    @SerializedName("usr_email") val email: String,
    @SerializedName("usr_age") val age: Int?,
    @SerializedName("usr_job") val job: String?,
    @SerializedName("usr_field") val field: String?,
    @SerializedName("usr_free_time") val freeTime: Int?,
    @SerializedName("created_at") val createdAt: String,
    @SerializedName("account_age_days") val accountAgeDays: Int,
    @SerializedName("streak_count") val streakCount: Int,
    @SerializedName("completed_goals") val completedGoals: Int
)

// class post du lieu
data class UpdateProfileRequest(
    @SerializedName("usr_fullname") val fullName: String,
    @SerializedName("usr_age") val age: Int,
    @SerializedName("usr_job") val job: String,
    @SerializedName("usr_field") val field: String,
    @SerializedName("usr_free_time") val freeTime: Int
)

data class UpdateProfileResponse(
    @SerializedName("code") val code: Int,
    @SerializedName("message") val message: String,
    @SerializedName("results") val results: UpdatedProfile
)

data class UpdatedProfile(
    @SerializedName("user_id") val userId: String,
    @SerializedName("user_fullname") val fullName: String,
    @SerializedName("usr_age") val age: Int,
    @SerializedName("usr_job") val job: String,
    @SerializedName("usr_field") val field: String,
    @SerializedName("usr_free_time") val freeTime: Int
)